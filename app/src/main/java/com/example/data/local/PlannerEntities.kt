package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_plans")
data class SavedPlanEntity(
    @PrimaryKey val id: String,
    val grade: String,
    val subject: String,
    val month: String,
    val academicYear: String,
    val updatedAt: String,
    val planJson: String
)

@Entity(tableName = "annual_references")
data class AnnualReferenceEntity(
    @PrimaryKey val id: String,
    val grade: String,
    val subject: String,
    val academicYear: String,
    val title: String,
    val contentText: String,
    val updatedAt: String
)
