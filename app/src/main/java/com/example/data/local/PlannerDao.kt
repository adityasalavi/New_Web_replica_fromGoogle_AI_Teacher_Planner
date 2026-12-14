package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerDao {
    @Query("SELECT * FROM saved_plans ORDER BY updatedAt DESC")
    fun observeSavedPlans(): Flow<List<SavedPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedPlan(entity: SavedPlanEntity)

    @Query("DELETE FROM saved_plans WHERE id = :planId")
    suspend fun deleteSavedPlan(planId: String)

    @Query("SELECT * FROM annual_references ORDER BY updatedAt DESC")
    fun observeAnnualReferences(): Flow<List<AnnualReferenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnualReference(entity: AnnualReferenceEntity)

    @Query("DELETE FROM annual_references WHERE id = :id")
    suspend fun deleteAnnualReference(id: String)
}
