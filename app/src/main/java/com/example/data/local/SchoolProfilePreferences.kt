package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SchoolProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.schoolProfileDataStore by preferencesDataStore(name = "school_profile_prefs")

class SchoolProfilePreferences(private val context: Context) {
    private object Keys {
        val ACADEMIC_YEAR = stringPreferencesKey("academic_year")
        val SCHOOL_NAME = stringPreferencesKey("school_name")
        val KENDRA_NAME = stringPreferencesKey("kendra_name")
        val TALUKA = stringPreferencesKey("taluka")
        val DISTRICT = stringPreferencesKey("district")
    }

    val schoolProfile: Flow<SchoolProfile> = context.schoolProfileDataStore.data.map { prefs ->
        SchoolProfile(
            academicYear = prefs[Keys.ACADEMIC_YEAR] ?: "2026-27",
            schoolName = prefs[Keys.SCHOOL_NAME] ?: "",
            kendraName = prefs[Keys.KENDRA_NAME] ?: "",
            taluka = prefs[Keys.TALUKA] ?: "",
            district = prefs[Keys.DISTRICT] ?: ""
        )
    }

    suspend fun saveSchoolProfile(profile: SchoolProfile) {
        context.schoolProfileDataStore.edit { prefs ->
            prefs[Keys.ACADEMIC_YEAR] = profile.academicYear.ifBlank { "2026-27" }
            prefs[Keys.SCHOOL_NAME] = profile.schoolName
            prefs[Keys.KENDRA_NAME] = profile.kendraName
            prefs[Keys.TALUKA] = profile.taluka
            prefs[Keys.DISTRICT] = profile.district
        }
    }
}
