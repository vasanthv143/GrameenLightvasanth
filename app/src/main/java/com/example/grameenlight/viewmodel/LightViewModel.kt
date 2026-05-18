package com.example.grameenlight.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.grameenlight.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class LightViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).poleDao()

    val allPoles: StateFlow<List<Pole>> = dao.getAllPoles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allComplaints: StateFlow<List<Complaint>> = dao.getAllComplaints()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            // Reset to match requested stats from image: 12 Working, 6 Fused, 6 Day-On, 5 Low-Batt (Total 29)
            dao.deleteAllPoles()
            
            val poles = mutableListOf<Pole>()
            
            // 12 Working
            repeat(12) { i ->
                poles.add(Pole("W${i+1}", 16.3067, 80.4365, PoleStatus.WORKING, batteryPercentage = 85 + Random.nextInt(10)))
            }
            // 6 Fused
            repeat(6) { i ->
                poles.add(Pole("F${i+1}", 16.3070, 80.4370, PoleStatus.FUSED, batteryPercentage = 0))
            }
            // 6 Day-On
            repeat(6) { i ->
                poles.add(Pole("D${i+1}", 16.3075, 80.4380, PoleStatus.BURNING_IN_DAY, luxLevel = 700f, brightness = 100))
            }
            // 5 Low Battery (Total 29)
            repeat(5) { i ->
                poles.add(Pole("L${i+1}", 16.3080, 80.4390, PoleStatus.LOW_BATTERY, batteryPercentage = 5 + Random.nextInt(5)))
            }

            dao.insertPoles(poles)
            simulateIoTUpdates()
        }
    }

    private fun simulateIoTUpdates() {
        viewModelScope.launch {
            while (true) {
                delay(20000)
                val currentPoles = allPoles.value
                if (currentPoles.isNotEmpty()) {
                    val randomPole = currentPoles.random()
                    dao.updatePole(randomPole.copy(
                        batteryPercentage = (randomPole.batteryPercentage + Random.nextInt(-1, 2)).coerceIn(0, 100),
                        motionDetected = if (randomPole.status == PoleStatus.WORKING) Random.nextBoolean() else false
                    ))
                }
            }
        }
    }

    fun reportStatus(poleId: String, status: PoleStatus) {
        viewModelScope.launch {
            val aiDiagnostic = when(status) {
                PoleStatus.FUSED -> "AI Analysis: Filament failure detected."
                PoleStatus.BURNING_IN_DAY -> "AI Analysis: Sensor obstruction detected."
                else -> "AI Analysis: Field manual report."
            }

            val complaint = Complaint(
                complaintId = "CMP-" + UUID.randomUUID().toString().take(6).uppercase(),
                poleId = poleId,
                statusReported = status,
                aiDiagnostic = aiDiagnostic
            )
            dao.insertComplaint(complaint)
            
            val pole = allPoles.value.find { it.id == poleId }
            pole?.let {
                dao.updatePole(it.copy(status = status, lastUpdated = System.currentTimeMillis()))
            }
        }
    }

    suspend fun getEnergySaved(): Int = allPoles.value.count { it.status == PoleStatus.WORKING && !it.motionDetected } * 3
}
