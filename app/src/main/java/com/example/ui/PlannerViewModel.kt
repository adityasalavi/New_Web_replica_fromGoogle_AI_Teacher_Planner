package com.example.ui

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.model.GeneratedMonthlyPlan
import com.example.data.model.MonthlyPlanUnit
import com.example.data.model.PlannerFormInput
import com.example.data.model.PlanningMode
import com.example.data.model.ReferenceRole
import com.example.data.model.SavedAnnualPlanEntry
import com.example.data.model.SchoolProfile
import com.example.data.model.UnitColumnKey
import com.example.data.model.UploadedReferenceFile
import com.example.data.repository.PlannerAiRepository
import com.example.data.repository.PlannerLocalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant

enum class AppSection {
    CREATE,
    REGISTER,
    LIBRARY,
    ANNUAL
}

class PlannerViewModel(
    private val localRepository: PlannerLocalRepository,
    private val aiRepository: PlannerAiRepository
) : ViewModel() {

    private val _activeSection = MutableStateFlow(AppSection.CREATE)
    val activeSection: StateFlow<AppSection> = _activeSection.asStateFlow()

    private val _formData = MutableStateFlow(PlannerFormInput())
    val formData: StateFlow<PlannerFormInput> = _formData.asStateFlow()

    private val _activePlan = MutableStateFlow<GeneratedMonthlyPlan?>(null)
    val activePlan: StateFlow<GeneratedMonthlyPlan?> = _activePlan.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationStatus = MutableStateFlow<String?>(null)
    val generationStatus: StateFlow<String?> = _generationStatus.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _fileError = MutableStateFlow<String?>(null)
    val fileError: StateFlow<String?> = _fileError.asStateFlow()

    private val _isRefiningUnit = MutableStateFlow(false)
    val isRefiningUnit: StateFlow<Boolean> = _isRefiningUnit.asStateFlow()

    private val _refineError = MutableStateFlow<String?>(null)
    val refineError: StateFlow<String?> = _refineError.asStateFlow()

    val savedPlans: StateFlow<List<GeneratedMonthlyPlan>> = localRepository.savedPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val annualReferences: StateFlow<List<SavedAnnualPlanEntry>> = localRepository.annualReferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val savedProfile = localRepository.schoolProfile.first()
            _formData.update { current ->
                current.copy(
                    academicYear = savedProfile.academicYear.ifBlank { "2026-27" },
                    schoolName = savedProfile.schoolName,
                    kendraName = savedProfile.kendraName,
                    taluka = savedProfile.taluka,
                    district = savedProfile.district
                )
            }
        }
    }

    fun navigateTo(section: AppSection) {
        if (section == AppSection.REGISTER && _activePlan.value == null) return
        _activeSection.value = section
    }

    fun updateForm(transform: (PlannerFormInput) -> PlannerFormInput) {
        _formData.update { prev ->
            val next = transform(prev)
            if (next.academicYear != prev.academicYear ||
                next.schoolName != prev.schoolName ||
                next.kendraName != prev.kendraName ||
                next.taluka != prev.taluka ||
                next.district != prev.district
            ) {
                persistProfileAsync(
                    SchoolProfile(
                        academicYear = next.academicYear,
                        schoolName = next.schoolName,
                        kendraName = next.kendraName,
                        taluka = next.taluka,
                        district = next.district
                    )
                )
            }
            next
        }
    }

    private fun persistProfileAsync(profile: SchoolProfile) {
        viewModelScope.launch {
            localRepository.saveSchoolProfile(profile)
        }
    }

    fun updateGrade(nextGrade: String) {
        updateForm { prev ->
            val nextGradeSubjects = MaharashtraCurriculum.getSubjectsForGrade(nextGrade).map { it.value }
            val nextSubject = if (nextGradeSubjects.contains(prev.subject)) {
                prev.subject
            } else {
                nextGradeSubjects.firstOrNull() ?: "मराठी"
            }
            val filteredCombined = prev.selectedSubjects.filter { nextGradeSubjects.contains(it) }
            val nextCombined = when {
                filteredCombined.size >= 2 -> filteredCombined
                nextGradeSubjects.contains("गणित") && nextGradeSubjects.contains("सामान्य विज्ञान") ->
                    listOf("गणित", "सामान्य विज्ञान")
                else -> nextGradeSubjects.take(2)
            }
            prev.copy(
                grade = nextGrade,
                subject = nextSubject,
                selectedSubjects = nextCombined
            )
        }
    }

    fun setPlanningMode(mode: PlanningMode) {
        updateForm { prev ->
            if (mode == PlanningMode.COMBINED && prev.selectedSubjects.size < 2) {
                val available = MaharashtraCurriculum.getSubjectsForGrade(prev.grade).map { it.value }
                val defaultPair = when {
                    available.contains("गणित") && available.contains("सामान्य विज्ञान") ->
                        listOf("गणित", "सामान्य विज्ञान")
                    available.contains("गणित") && available.contains("परिसर अभ्यास - भाग १") ->
                        listOf("गणित", "परिसर अभ्यास - भाग १")
                    else -> available.take(2)
                }
                prev.copy(planningMode = mode, selectedSubjects = defaultPair)
            } else {
                prev.copy(planningMode = mode)
            }
        }
    }

    fun toggleCombinedSubject(subjectName: String) {
        updateForm { prev ->
            val next = if (prev.selectedSubjects.contains(subjectName)) {
                prev.selectedSubjects - subjectName
            } else {
                prev.selectedSubjects + subjectName
            }
            prev.copy(selectedSubjects = next)
        }
    }

    fun applyPresetPair() {
        updateForm { prev ->
            val available = MaharashtraCurriculum.getSubjectsForGrade(prev.grade).map { it.value }
            val pair = when {
                available.contains("गणित") && available.contains("सामान्य विज्ञान") ->
                    listOf("गणित", "सामान्य विज्ञान")
                available.contains("गणित") && available.contains("परिसर अभ्यास - भाग १") ->
                    listOf("गणित", "परिसर अभ्यास - भाग १")
                available.contains("गणित") && available.contains("परिसर अभ्यास") ->
                    listOf("गणित", "परिसर अभ्यास")
                else -> available.take(2)
            }
            prev.copy(selectedSubjects = pair)
        }
    }

    fun addUploadedDocument(context: Context, uri: Uri, role: ReferenceRole) {
        _fileError.value = null
        viewModelScope.launch {
            try {
                val resolver = context.contentResolver
                var fileName = "संदर्भ_दस्तऐवज"
                var fileSize = 0L
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                        if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
                    }
                }

                if (fileSize > 10 * 1024 * 1024) {
                    _fileError.value = "\"$fileName\" फाईल १० MB पेक्षा मोठी आहे. कृपया लहान फाईल निवडा."
                    return@launch
                }

                val mimeType = resolver.getType(uri) ?: "application/octet-stream"
                val isTextLike = mimeType.startsWith("text/") ||
                    fileName.endsWith(".txt", ignoreCase = true) ||
                    fileName.endsWith(".csv", ignoreCase = true) ||
                    fileName.endsWith(".md", ignoreCase = true)

                val textContent = if (isTextLike) {
                    resolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                } else {
                    null
                }

                val newFile = UploadedReferenceFile(
                    id = "file_${System.currentTimeMillis()}",
                    name = fileName,
                    mimeType = mimeType,
                    sizeBytes = fileSize,
                    role = role,
                    textContent = textContent
                )
                updateForm { prev -> prev.copy(uploadedFiles = prev.uploadedFiles + newFile) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _fileError.value = e.localizedMessage ?: "फाईल वाचताना त्रुटी आली."
            }
        }
    }

    fun removeUploadedFile(fileId: String) {
        updateForm { prev ->
            prev.copy(uploadedFiles = prev.uploadedFiles.filterNot { it.id == fileId })
        }
    }

    fun generatePlan() {
        val current = _formData.value
        _errorMessage.value = null
        _generationStatus.value = null

        if (current.planningMode == PlanningMode.COMBINED && current.selectedSubjects.size < 2) {
            _errorMessage.value = "एकत्रित नियोजनासाठी कृपया किमान २ विषय निवडा."
            return
        }

        viewModelScope.launch {
            _isGenerating.value = true
            _generationStatus.value = "१० स्तंभी मासिक नियोजन तयार होत आहे..."
            try {
                val plan = aiRepository.generatePlan(current)
                _activePlan.value = plan
                _generationStatus.value = null
                _activeSection.value = AppSection.REGISTER
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _generationStatus.value = null
                _errorMessage.value =
                    e.message ?: "मासिक नियोजन तयार करताना अनपेक्षित त्रुटी आली."
            } finally {
                _isGenerating.value = false
            }
        }
    }

    fun updateUnitCell(unitId: String, columnKey: UnitColumnKey, value: String) {
        val plan = _activePlan.value ?: return
        val updatedPlan = plan.copy(
            updatedAt = Instant.now().toString(),
            units = plan.units.map { u ->
                if (u.id == unitId) u.withUpdatedColumn(columnKey, value) else u
            }
        )
        syncPlanUpdate(updatedPlan)
    }

    fun addUnit(subjectName: String? = null) {
        val plan = _activePlan.value ?: return
        val resolvedSubject = subjectName
            ?: plan.header.subjects.firstOrNull()
            ?: plan.header.subject
        val blankUnit = MonthlyPlanUnit(
            id = "unit_${System.currentTimeMillis()}",
            subjectName = resolvedSubject,
            lessonUnit = if (subjectName != null) "[$subjectName] नवीन पाठ / घटक" else "नवीन पाठ / घटक"
        )
        val updatedPlan = plan.copy(
            updatedAt = Instant.now().toString(),
            units = plan.units + blankUnit
        )
        syncPlanUpdate(updatedPlan)
    }

    fun deleteUnit(unitId: String) {
        val plan = _activePlan.value ?: return
        if (plan.units.size <= 1) return
        val updatedPlan = plan.copy(
            updatedAt = Instant.now().toString(),
            units = plan.units.filterNot { it.id == unitId }
        )
        syncPlanUpdate(updatedPlan)
    }

    fun refineUnit(unit: MonthlyPlanUnit, instruction: String, onSuccess: () -> Unit) {
        val plan = _activePlan.value ?: return
        _refineError.value = null
        viewModelScope.launch {
            _isRefiningUnit.value = true
            try {
                val refined = aiRepository.regenerateUnit(
                    grade = plan.header.grade,
                    subject = unit.subjectName.ifBlank { plan.header.subject },
                    month = plan.header.month,
                    unit = unit,
                    refinementInstruction = instruction
                )
                val updatedPlan = plan.copy(
                    updatedAt = Instant.now().toString(),
                    units = plan.units.map { if (it.id == unit.id) refined else it }
                )
                syncPlanUpdate(updatedPlan)
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _refineError.value = e.message ?: "घटक सुधारताना त्रुटी आली."
            } finally {
                _isRefiningUnit.value = false
            }
        }
    }

    private fun syncPlanUpdate(updatedPlan: GeneratedMonthlyPlan) {
        _activePlan.value = updatedPlan
        val isSavedAlready = savedPlans.value.any { it.id == updatedPlan.id }
        if (isSavedAlready) {
            viewModelScope.launch {
                localRepository.savePlan(updatedPlan)
            }
        }
    }

    fun saveCurrentPlan() {
        val plan = _activePlan.value ?: return
        viewModelScope.launch {
            localRepository.savePlan(plan.copy(updatedAt = Instant.now().toString()))
        }
    }

    fun openSavedPlan(plan: GeneratedMonthlyPlan) {
        _activePlan.value = plan
        _activeSection.value = AppSection.REGISTER
    }

    fun deleteSavedPlan(planId: String) {
        viewModelScope.launch {
            localRepository.deletePlan(planId)
            if (_activePlan.value?.id == planId) {
                _activePlan.value = null
                if (_activeSection.value == AppSection.REGISTER) {
                    _activeSection.value = AppSection.LIBRARY
                }
            }
        }
    }

    fun saveAnnualReference(grade: String, subject: String, title: String, contentText: String) {
        val trimmedTitle = title.trim()
        val trimmedContent = contentText.trim()
        if (trimmedTitle.isEmpty() || trimmedContent.isEmpty()) return

        viewModelScope.launch {
            localRepository.saveAnnualReference(
                SavedAnnualPlanEntry(
                    id = "annual_${System.currentTimeMillis()}",
                    grade = grade,
                    subject = subject,
                    academicYear = "2026-27",
                    title = trimmedTitle,
                    contentText = trimmedContent,
                    updatedAt = Instant.now().toString()
                )
            )
        }
    }

    fun deleteAnnualReference(id: String) {
        viewModelScope.launch {
            localRepository.deleteAnnualReference(id)
        }
    }

    fun useAnnualReferenceInCreate(entry: SavedAnnualPlanEntry) {
        updateForm { prev ->
            prev.copy(
                grade = entry.grade,
                planningMode = PlanningMode.SINGLE,
                subject = entry.subject,
                annualPlanText = entry.contentText
            )
        }
        _activeSection.value = AppSection.CREATE
    }

    fun startNewPlan() {
        _activePlan.value = null
        _errorMessage.value = null
        _generationStatus.value = null
        _activeSection.value = AppSection.CREATE
    }

    class Factory(
        private val localRepository: PlannerLocalRepository,
        private val aiRepository: PlannerAiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PlannerViewModel(localRepository, aiRepository) as T
        }
    }
}
