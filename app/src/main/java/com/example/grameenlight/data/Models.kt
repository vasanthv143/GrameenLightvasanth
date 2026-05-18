package com.example.grameenlight.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PoleStatus {
    WORKING, FUSED, BURNING_IN_DAY, LOW_BATTERY, SENSOR_FAULT
}

enum class RepairStatus {
    PENDING, ASSIGNED, FIXED
}

@Entity(tableName = "poles")
data class Pole(
    @PrimaryKey val id: String,
    val latitude: Double,
    val longitude: Double,
    val status: PoleStatus = PoleStatus.WORKING,
    val lastUpdated: Long = System.currentTimeMillis(),
    
    // IoT Sensor Data
    val luxLevel: Float = 0f, // Ambient light intensity
    val motionDetected: Boolean = false,
    val internalTemp: Float = 25f,
    
    // Solar Panel Data
    val batteryPercentage: Int = 100,
    val solarCharging: Boolean = false,
    val voltage: Float = 12.0f,
    
    // AI/Automation
    val autoDimmable: Boolean = true,
    val brightness: Int = 100 // 0-100%
)

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey val complaintId: String,
    val poleId: String,
    val statusReported: PoleStatus,
    val repairStatus: RepairStatus = RepairStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis(),
    val aiDiagnostic: String? = null // AI-generated reason for the fault
)
