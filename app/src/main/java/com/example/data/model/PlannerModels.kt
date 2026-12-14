package com.example.data.model

enum class PlanningMode {
    SINGLE,
    COMBINED
}

enum class ReferenceRole(val key: String, val label: String) {
    ANNUAL_PLAN("annual_plan", "अधिकृत वार्षिक नियोजन"),
    TEXTBOOK("textbook", "पाठ्यपुस्तक / अनुक्रमणिका"),
    OUTCOMES("outcomes", "अधिकृत अध्ययन निष्पत्ती"),
    GUIDE("guide", "शिक्षक मार्गदर्शिका / संदर्भ")
}

data class UploadedReferenceFile(
    val id: String,
    val name: String,
    val mimeType: String,
    val sizeBytes: Long,
    val role: ReferenceRole,
    val textContent: String? = null
)

data class SchoolProfile(
    val academicYear: String = "2026-27",
    val schoolName: String = "",
    val kendraName: String = "",
    val taluka: String = "",
    val district: String = ""
)

data class PlannerFormInput(
    val academicYear: String = "2026-27",
    val schoolName: String = "",
    val kendraName: String = "",
    val taluka: String = "",
    val district: String = "",
    val grade: String = "इयत्ता ६ वी",
    val planningMode: PlanningMode = PlanningMode.SINGLE,
    val subject: String = "गणित",
    val selectedSubjects: List<String> = listOf("गणित", "सामान्य विज्ञान"),
    val month: String = "जून",
    val workingDaysNote: String = "",
    val annualPlanText: String = "",
    val textbookUnitsText: String = "",
    val teacherInstructions: String = "",
    val uploadedFiles: List<UploadedReferenceFile> = emptyList()
)

enum class UnitColumnKey(val fieldName: String) {
    LESSON_UNIT("lessonUnit"),
    CONTENT("content"),
    LEARNING_OUTCOMES("learningOutcomes"),
    MICRO_OUTCOMES("microOutcomes"),
    TEACHER_GUIDED_SESSION("teacherGuidedSession"),
    GROUP_WORK_SESSION("groupWorkSession"),
    INDIVIDUAL_PRACTICE("individualPractice"),
    MATERIALS_AND_PREP("materialsAndPrep"),
    ASSESSMENT("assessment"),
    PARENT_ACTIVITIES("parentActivities")
}

data class MonthlyPlanUnit(
    val id: String,
    val subjectName: String = "",
    val lessonUnit: String = "",
    val content: String = "",
    val learningOutcomes: String = "",
    val microOutcomes: String = "",
    val teacherGuidedSession: String = "",
    val groupWorkSession: String = "",
    val individualPractice: String = "",
    val materialsAndPrep: String = "",
    val assessment: String = "",
    val parentActivities: String = ""
) {
    fun getColumnValue(key: UnitColumnKey): String = when (key) {
        UnitColumnKey.LESSON_UNIT -> lessonUnit
        UnitColumnKey.CONTENT -> content
        UnitColumnKey.LEARNING_OUTCOMES -> learningOutcomes
        UnitColumnKey.MICRO_OUTCOMES -> microOutcomes
        UnitColumnKey.TEACHER_GUIDED_SESSION -> teacherGuidedSession
        UnitColumnKey.GROUP_WORK_SESSION -> groupWorkSession
        UnitColumnKey.INDIVIDUAL_PRACTICE -> individualPractice
        UnitColumnKey.MATERIALS_AND_PREP -> materialsAndPrep
        UnitColumnKey.ASSESSMENT -> assessment
        UnitColumnKey.PARENT_ACTIVITIES -> parentActivities
    }

    fun withUpdatedColumn(key: UnitColumnKey, value: String): MonthlyPlanUnit = when (key) {
        UnitColumnKey.LESSON_UNIT -> copy(lessonUnit = value)
        UnitColumnKey.CONTENT -> copy(content = value)
        UnitColumnKey.LEARNING_OUTCOMES -> copy(learningOutcomes = value)
        UnitColumnKey.MICRO_OUTCOMES -> copy(microOutcomes = value)
        UnitColumnKey.TEACHER_GUIDED_SESSION -> copy(teacherGuidedSession = value)
        UnitColumnKey.GROUP_WORK_SESSION -> copy(groupWorkSession = value)
        UnitColumnKey.INDIVIDUAL_PRACTICE -> copy(individualPractice = value)
        UnitColumnKey.MATERIALS_AND_PREP -> copy(materialsAndPrep = value)
        UnitColumnKey.ASSESSMENT -> copy(assessment = value)
        UnitColumnKey.PARENT_ACTIVITIES -> copy(parentActivities = value)
    }
}

data class QualityVerificationItem(
    val criterion: String = "",
    val passed: Boolean = false,
    val note: String = ""
)

data class QualityCheckReport(
    val annualPlanProvided: Boolean = false,
    val annualPlanStatus: String = "",
    val sourcePriorityUsed: List<String> = emptyList(),
    val discrepancies: List<String> = emptyList(),
    val missingInfoNotices: List<String> = emptyList(),
    val verificationChecklist: List<QualityVerificationItem> = emptyList()
)

data class PlanHeaderInfo(
    val schoolName: String = "",
    val kendraName: String = "",
    val taluka: String = "",
    val district: String = "",
    val academicYear: String = "2026-27",
    val grade: String = "",
    val subject: String = "",
    val subjects: List<String> = emptyList(),
    val month: String = "",
    val workingDaysInfo: String = ""
)

data class GeneratedMonthlyPlan(
    val id: String,
    val createdAt: String,
    val updatedAt: String,
    val header: PlanHeaderInfo,
    val summaryNote: String,
    val units: List<MonthlyPlanUnit>,
    val qualityReport: QualityCheckReport,
    val isPlaceholderSample: Boolean = false
)

data class SavedAnnualPlanEntry(
    val id: String,
    val grade: String,
    val subject: String,
    val academicYear: String = "2026-27",
    val title: String,
    val contentText: String,
    val updatedAt: String
)
