package com.example.grameenlight.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PoleDao {
    @Query("SELECT * FROM poles")
    fun getAllPoles(): Flow<List<Pole>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoles(poles: List<Pole>)

    @Update
    suspend fun updatePole(pole: Pole)

    @Query("DELETE FROM poles")
    suspend fun deleteAllPoles()

    @Query("SELECT * FROM complaints ORDER BY timestamp DESC")
    fun getAllComplaints(): Flow<List<Complaint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: Complaint)
    
    @Query("SELECT COUNT(*) FROM complaints WHERE statusReported = :status")
    suspend fun getCountByStatus(status: PoleStatus): Int
}
