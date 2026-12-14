package com.example.data.repository

import com.example.data.local.AnnualReferenceEntity
import com.example.data.local.PlannerDao
import com.example.data.local.SavedPlanEntity
import com.example.data.local.SchoolProfilePreferences
import com.example.data.model.GeneratedMonthlyPlan
import com.example.data.model.SavedAnnualPlanEntry
import com.example.data.model.SchoolProfile
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlannerLocalRepository(
    private val dao: PlannerDao,
    private val profilePreferences: SchoolProfilePreferences,
    private val gson: Gson = Gson()
) {
    val schoolProfile: Flow<SchoolProfile> = profilePreferences.schoolProfile

    val savedPlans: Flow<List<GeneratedMonthlyPlan>> = dao.observeSavedPlans().map { entities ->
        entities.mapNotNull { entity ->
            runCatching {
                gson.fromJson(entity.planJson, GeneratedMonthlyPlan::class.java)
            }.getOrNull()
        }
    }

    val annualReferences: Flow<List<SavedAnnualPlanEntry>> =
        dao.observeAnnualReferences().map { entities ->
            entities.map { entity ->
                SavedAnnualPlanEntry(
                    id = entity.id,
                    grade = entity.grade,
                    subject = entity.subject,
                    academicYear = entity.academicYear,
                    title = entity.title,
                    contentText = entity.contentText,
                    updatedAt = entity.updatedAt
                )
            }
        }

    suspend fun saveSchoolProfile(profile: SchoolProfile) {
        profilePreferences.saveSchoolProfile(profile)
    }

    suspend fun savePlan(plan: GeneratedMonthlyPlan) {
        val entity = SavedPlanEntity(
            id = plan.id,
            grade = plan.header.grade,
            subject = plan.header.subject,
            month = plan.header.month,
            academicYear = plan.header.academicYear,
            updatedAt = plan.updatedAt,
            planJson = gson.toJson(plan)
        )
        dao.upsertSavedPlan(entity)
    }

    suspend fun deletePlan(planId: String) {
        dao.deleteSavedPlan(planId)
    }

    suspend fun saveAnnualReference(entry: SavedAnnualPlanEntry) {
        dao.upsertAnnualReference(
            AnnualReferenceEntity(
                id = entry.id,
                grade = entry.grade,
                subject = entry.subject,
                academicYear = entry.academicYear,
                title = entry.title,
                contentText = entry.contentText,
                updatedAt = entry.updatedAt
            )
        )
    }

    suspend fun deleteAnnualReference(id: String) {
        dao.deleteAnnualReference(id)
    }
}
