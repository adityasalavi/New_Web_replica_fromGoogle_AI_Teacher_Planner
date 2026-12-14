package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.model.PlannerFormInput
import com.example.data.model.PlanningMode
import com.example.data.model.ReferenceRole
import com.example.data.model.SavedAnnualPlanEntry
import com.example.ui.components.AcademicLedgerCard
import com.example.ui.components.FirebaseRequiredNoticeBanner
import com.example.ui.components.MarathiSelectDropdown
import com.example.ui.components.StatusPillBanner
import com.example.ui.theme.Amber700
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue700
import com.example.ui.theme.Blue800
import com.example.ui.theme.Blue900
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Red200
import com.example.ui.theme.Red50
import com.example.ui.theme.Red700
import com.example.ui.theme.Red800
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlannerFormScreen(
    formData: PlannerFormInput,
    isGenerating: Boolean,
    errorMessage: String?,
    generationStatus: String?,
    fileError: String?,
    savedAnnualRefs: List<SavedAnnualPlanEntry>,
    onUpdateForm: ((PlannerFormInput) -> PlannerFormInput) -> Unit,
    onUpdateGrade: (String) -> Unit,
    onSetPlanningMode: (PlanningMode) -> Unit,
    onToggleCombinedSubject: (String) -> Unit,
    onApplyPresetPair: () -> Unit,
    onAddUploadedDocument: (Uri, ReferenceRole) -> Unit,
    onRemoveUploadedFile: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAdvancedSources by remember { mutableStateOf(true) }
    var uploadRole by remember { mutableStateOf(ReferenceRole.ANNUAL_PLAN) }
    var isCustomSubject by remember { mutableStateOf(false) }
    var customCombinedInput by remember { mutableStateOf("") }
    var districtMenuExpanded by remember { mutableStateOf(false) }

    val selectedGradeMeta = remember(formData.grade) {
        MaharashtraCurriculum.GRADES.find { it.value == formData.grade }
    }
    val gradeSubjects = remember(formData.grade) {
        MaharashtraCurriculum.getSubjectsForGrade(formData.grade)
    }
    val isCombinedMode = formData.planningMode == PlanningMode.COMBINED
    val activeSubjectLabel = if (isCombinedMode) {
        formData.selectedSubjects.joinToString(", ")
    } else {
        formData.subject
    }
    val selectedSubjectMeta = remember(isCombinedMode, formData.selectedSubjects, formData.subject) {
        MaharashtraCurriculum.getSubjectMeta(
            if (isCombinedMode) formData.selectedSubjects.firstOrNull() ?: "गणित" else formData.subject
        )
    }
    val selectedMonthMeta = remember(formData.month) {
        MaharashtraCurriculum.MONTHS.find { it.value == formData.month }
    }

    val matchingAnnualRefs = remember(savedAnnualRefs, formData.grade, formData.subject, formData.selectedSubjects, isCombinedMode) {
        savedAnnualRefs.filter { entry ->
            if (entry.grade != formData.grade) false
            else if (isCombinedMode) formData.selectedSubjects.contains(entry.subject)
            else entry.subject == formData.subject
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onAddUploadedDocument(uri, uploadRole)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Required School & Class Metadata
            AcademicLedgerCard {
                Text(
                    text = "१. शाळा, इयत्ता व महिन्याचा तपशील",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "मासिक नियोजन पत्रकाच्या अधिकृत शीर्षकासाठी खालील सर्व ८ आवश्यक नोंदी भरा.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Slate200)

                BoxWithConstraints {
                    val isWide = maxWidth >= 600.dp
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (isWide) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MarathiSelectDropdown(
                                    label = "शैक्षणिक वर्ष *",
                                    selectedText = formData.academicYear,
                                    options = MaharashtraCurriculum.ACADEMIC_YEARS,
                                    optionLabel = { it },
                                    onSelect = { yr -> onUpdateForm { it.copy(academicYear = yr) } },
                                    modifier = Modifier.weight(1f),
                                    testTag = "academic_year_dropdown"
                                )
                                MarathiSelectDropdown(
                                    label = "इयत्ता (१ ली ते ८ वी) *",
                                    selectedText = formData.grade,
                                    options = MaharashtraCurriculum.GRADES.map { it.value },
                                    optionLabel = { it },
                                    onSelect = onUpdateGrade,
                                    modifier = Modifier.weight(1f),
                                    testTag = "grade_dropdown"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PlanningModeSelector(
                                    isCombinedMode = isCombinedMode,
                                    onSelectMode = onSetPlanningMode,
                                    modifier = Modifier.weight(1f)
                                )
                                MarathiSelectDropdown(
                                    label = "महिना (जून २०२६ – एप्रिल २०२७) *",
                                    selectedText = "${formData.month} ${selectedMonthMeta?.yearTag ?: ""}",
                                    options = MaharashtraCurriculum.MONTHS,
                                    optionLabel = { "${it.value} ${it.yearTag}" },
                                    onSelect = { m -> onUpdateForm { it.copy(month = m.value) } },
                                    modifier = Modifier.weight(1f),
                                    testTag = "month_dropdown"
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MarathiSelectDropdown(
                                    label = "शैक्षणिक वर्ष *",
                                    selectedText = formData.academicYear,
                                    options = MaharashtraCurriculum.ACADEMIC_YEARS,
                                    optionLabel = { it },
                                    onSelect = { yr -> onUpdateForm { it.copy(academicYear = yr) } },
                                    modifier = Modifier.weight(1f),
                                    testTag = "academic_year_dropdown"
                                )
                                MarathiSelectDropdown(
                                    label = "इयत्ता (१ ली ते ८ वी) *",
                                    selectedText = formData.grade,
                                    options = MaharashtraCurriculum.GRADES.map { it.value },
                                    optionLabel = { it },
                                    onSelect = onUpdateGrade,
                                    modifier = Modifier.weight(1f),
                                    testTag = "grade_dropdown"
                                )
                            }
                            PlanningModeSelector(
                                isCombinedMode = isCombinedMode,
                                onSelectMode = onSetPlanningMode
                            )
                            MarathiSelectDropdown(
                                label = "महिना (जून २०२६ – एप्रिल २०२७) *",
                                selectedText = "${formData.month} ${selectedMonthMeta?.yearTag ?: ""}",
                                options = MaharashtraCurriculum.MONTHS,
                                optionLabel = { "${it.value} ${it.yearTag}" },
                                onSelect = { m -> onUpdateForm { it.copy(month = m.value) } },
                                testTag = "month_dropdown"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Subject Selection (Single vs Combined)
                if (!isCombinedMode) {
                    val subjectOptions = gradeSubjects.map { it.value } + "इतर विषय (स्वतः नाव लिहा)"
                    val selectedDisplay = if (isCustomSubject || gradeSubjects.none { it.value == formData.subject }) {
                        "इतर विषय (स्वतः नाव लिहा)"
                    } else {
                        formData.subject
                    }
                    MarathiSelectDropdown(
                        label = "विषय निवडा (स्वतंत्र नियोजन) *",
                        selectedText = selectedDisplay,
                        options = subjectOptions,
                        optionLabel = { it },
                        onSelect = { chosen ->
                            if (chosen == "इतर विषय (स्वतः नाव लिहा)") {
                                isCustomSubject = true
                                onUpdateForm { it.copy(subject = "") }
                            } else {
                                isCustomSubject = false
                                onUpdateForm { it.copy(subject = chosen) }
                            }
                        },
                        testTag = "subject_dropdown"
                    )
                    if (isCustomSubject || gradeSubjects.none { it.value == formData.subject }) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = formData.subject,
                            onValueChange = { txt -> onUpdateForm { it.copy(subject = txt) } },
                            label = { Text("इतर विषयाचे नाव *") },
                            placeholder = { Text("उदा. संस्कृत / संगणक / सामान्य ज्ञान") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_subject_input")
                        )
                    }
                } else {
                    HorizontalDivider(color = Slate200)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "एकत्रित नियोजनासाठी विषय निवडा (किमान २ विषय) * (${formData.selectedSubjects.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Slate700,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onApplyPresetPair,
                            modifier = Modifier.testTag("preset_pair_button")
                        ) {
                            Text("गणित + विज्ञान/परिसर", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                onUpdateForm { it.copy(selectedSubjects = gradeSubjects.map { s -> s.value }) }
                            },
                            modifier = Modifier.testTag("select_all_subjects_button")
                        ) {
                            Text("सर्व विषय निवडा", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onUpdateForm { it.copy(selectedSubjects = emptyList()) } },
                            modifier = Modifier.testTag("clear_subjects_button")
                        ) {
                            Text("साफ करा", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    val allChoices = remember(gradeSubjects, formData.selectedSubjects) {
                        (gradeSubjects.map { it.value } + formData.selectedSubjects).distinct()
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allChoices.forEach { subjName ->
                            val checked = formData.selectedSubjects.contains(subjName)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (checked) Blue50 else PureWhite,
                                border = BorderStroke(1.dp, if (checked) Blue700 else Slate300),
                                modifier = Modifier
                                    .clickable { onToggleCombinedSubject(subjName) }
                                    .testTag("combined_subject_${subjName}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(end = 12.dp, top = 2.dp, bottom = 2.dp)
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { onToggleCombinedSubject(subjName) },
                                        colors = CheckboxDefaults.colors(checkedColor = Blue700)
                                    )
                                    Text(
                                        text = subjName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (checked) Blue900 else Slate700
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customCombinedInput,
                            onValueChange = { customCombinedInput = it },
                            placeholder = { Text("इतर विषय नाव (उदा. संस्कृत)") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_combined_subject_input")
                        )
                        OutlinedButton(
                            onClick = {
                                val trimmed = customCombinedInput.trim()
                                if (trimmed.isNotEmpty() && !formData.selectedSubjects.contains(trimmed)) {
                                    onUpdateForm { it.copy(selectedSubjects = it.selectedSubjects + trimmed) }
                                }
                                customCombinedInput = ""
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_custom_combined_button")
                        ) {
                            Text("जोडा")
                        }
                    }

                    if (formData.selectedSubjects.size < 2) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "एकत्रित नियोजनासाठी कृपया किमान २ विषय निवडा, किंवा वरील \"स्वतंत्र विषय\" पद्धत निवडा.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Amber700
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // School, Kendra, Taluka, District, Working Days
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = formData.schoolName,
                        onValueChange = { v -> onUpdateForm { it.copy(schoolName = v) } },
                        label = { Text("शाळेचे नाव *") },
                        placeholder = { Text("उदा. जिल्हा परिषद प्राथमिक शाळा, वाघोली") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("school_name_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = formData.kendraName,
                            onValueChange = { v -> onUpdateForm { it.copy(kendraName = v) } },
                            label = { Text("केंद्राचे नाव *") },
                            placeholder = { Text("उदा. वाघोली केंद्र") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kendra_name_input")
                        )
                        OutlinedTextField(
                            value = formData.taluka,
                            onValueChange = { v -> onUpdateForm { it.copy(taluka = v) } },
                            label = { Text("तालुका *") },
                            placeholder = { Text("उदा. हवेली") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("taluka_input")
                        )
                    }

                    Box {
                        OutlinedTextField(
                            value = formData.district,
                            onValueChange = { v -> onUpdateForm { it.copy(district = v) } },
                            label = { Text("जिल्हा *") },
                            placeholder = { Text("उदा. पुणे") },
                            singleLine = true,
                            trailingIcon = {
                                TextButton(onClick = { districtMenuExpanded = true }) {
                                    Text("यादी", color = Blue700)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("district_input")
                        )
                        DropdownMenu(
                            expanded = districtMenuExpanded,
                            onDismissRequest = { districtMenuExpanded = false },
                            modifier = Modifier.heightIn(max = 320.dp)
                        ) {
                            MaharashtraCurriculum.MAHARASHTRA_DISTRICTS.forEach { dist ->
                                DropdownMenuItem(
                                    text = { Text(dist) },
                                    onClick = {
                                        onUpdateForm { it.copy(district = dist) }
                                        districtMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = formData.workingDaysNote,
                        onValueChange = { v -> onUpdateForm { it.copy(workingDaysNote = v) } },
                        label = { Text("शालेय दिवस, सुट्ट्या व परीक्षा कालावधी (ऐच्छिक)") },
                        placeholder = { Text("उदा. २२ कामकाजाचे दिवस, १५ ऑगस्ट व गणेशोत्सव सुट्टी") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("working_days_input")
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Slate200)

                // Pedagogical Context Strip
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${selectedGradeMeta?.levelLabel.orEmpty()}: ${selectedGradeMeta?.pedagogyNote.orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    Text(
                        text = "विषय गाभा: ${
                            if (isCombinedMode) {
                                activeSubjectLabel.ifBlank { "कृपया किमान २ विषय निवडा" }
                            } else {
                                selectedSubjectMeta.subtitle
                            }
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    Text(
                        text = "मासिक संदर्भ: ${selectedMonthMeta?.academicContext.orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Slate200)
                Text(
                    text = "नोंद : ${MaharashtraCurriculum.CURRICULUM_UNIT_NOTE}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700
                )
            }

            // Section 2: Optional Priority Sources
            AcademicLedgerCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "२. वार्षिक नियोजन व शैक्षणिक संदर्भ साहित्य",
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate900
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "अधिकृत वार्षिक नियोजन (PDF/प्रतिमा/मजकूर) दिल्यास त्याच नावांचे पाठ वापरले जातील.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600
                        )
                    }
                    TextButton(
                        onClick = { showAdvancedSources = !showAdvancedSources },
                        modifier = Modifier.testTag("toggle_sources_button")
                    ) {
                        Text(
                            text = if (showAdvancedSources) "लपवा" else "दाखवा",
                            color = Blue700
                        )
                    }
                }

                AnimatedVisibility(visible = showAdvancedSources) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (matchingAnnualRefs.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Slate50,
                                border = BorderStroke(1.dp, Slate200),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.FolderOpen,
                                            contentDescription = "जतन वार्षिक संदर्भ",
                                            tint = Blue700,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "${formData.grade} साठी जतन वार्षिक संदर्भ:",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Slate900
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        matchingAnnualRefs.forEach { entry ->
                                            OutlinedButton(
                                                onClick = {
                                                    onUpdateForm { it.copy(annualPlanText = entry.contentText) }
                                                }
                                            ) {
                                                Text("\"${entry.title}\" लोड करा")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = formData.annualPlanText,
                            onValueChange = { v -> onUpdateForm { it.copy(annualPlanText = v) } },
                            label = { Text("प्राधान्य १: अधिकृत वार्षिक नियोजन (मजकूर पेस्ट करा)") },
                            placeholder = { Text("उदा. जून: १. भौमितिक रचना, २. पूर्णांक संख्यांचा गुणाकार व भागाकार...") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("annual_plan_text_input")
                        )

                        OutlinedTextField(
                            value = formData.textbookUnitsText,
                            onValueChange = { v -> onUpdateForm { it.copy(textbookUnitsText = v) } },
                            label = { Text("प्राधान्य २: पाठ्यपुस्तकातील नेमके पाठ किंवा संदर्भ घटक") },
                            placeholder = { Text("हवे असल्यास नेमक्या पाठांची नावे येथे लिहा.") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("textbook_units_input")
                        )

                        // Document Attachment Bar (Zero-Permission SAF OpenDocument)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Slate50,
                            border = BorderStroke(1.dp, Slate300),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MarathiSelectDropdown(
                                    label = "दस्तऐवजाचा प्रकार",
                                    selectedText = uploadRole.label,
                                    options = MaharashtraCurriculum.REFERENCE_ROLES,
                                    optionLabel = { it.label },
                                    onSelect = { uploadRole = it },
                                    testTag = "upload_role_dropdown"
                                )
                                OutlinedButton(
                                    onClick = {
                                        documentPickerLauncher.launch(
                                            arrayOf(
                                                "application/pdf",
                                                "image/*",
                                                "text/plain",
                                                "text/csv",
                                                "text/markdown"
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("upload_document_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.UploadFile,
                                        contentDescription = "फाईल जोडा",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.size(8.dp))
                                    Text("PDF / प्रतिमा / TXT फाईल जोडा")
                                }

                                if (!fileError.isNullOrBlank()) {
                                    Text(
                                        text = fileError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Red700
                                    )
                                }

                                if (formData.uploadedFiles.isNotEmpty()) {
                                    HorizontalDivider(color = Slate200)
                                    formData.uploadedFiles.forEach { file ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AttachFile,
                                                    contentDescription = "संलग्न फाईल",
                                                    tint = Slate500,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = file.name,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Slate900,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${file.role.label} · ${formatSize(file.sizeBytes)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Slate600
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = { onRemoveUploadedFile(file.id) },
                                                modifier = Modifier.testTag("remove_file_${file.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Delete,
                                                    contentDescription = "${file.name} काढा",
                                                    tint = Red700
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = formData.teacherInstructions,
                            onValueChange = { v -> onUpdateForm { it.copy(teacherInstructions = v) } },
                            label = { Text("अतिरिक्त शिक्षक सूचना (ऐच्छिक)") },
                            placeholder = { Text("उदा. ग्रामीण भागातील स्थानिक साहित्यावर आधारित गटकार्य अधिक ठेवा.") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("teacher_instructions_input")
                        )
                    }
                }
            }

            FirebaseRequiredNoticeBanner()

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Red50,
                    border = BorderStroke(1.dp, Red200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Red800,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (!generationStatus.isNullOrBlank()) {
                StatusPillBanner(text = generationStatus)
            }

            // Primary Submit CTA
            Button(
                onClick = onSubmit,
                enabled = !isGenerating,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue700,
                    contentColor = PureWhite
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("generate_plan_button")
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(10.dp))
                    Text("१० स्तंभी मासिक नियोजन तयार होत आहे...")
                } else {
                    Text("अध्ययन निष्पत्ती आधारित नियोजन तयार करा")
                }
            }

            Text(
                text = "आउटपुटमध्ये मूळ १० स्तंभांची रचना, क्रम व शुद्ध मराठी भाषा कायम ठेवली जाईल.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PlanningModeSelector(
    isCombinedMode: Boolean,
    onSelectMode: (PlanningMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "नियोजन पद्धत *",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = Slate700,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Slate100,
            border = BorderStroke(1.dp, Slate200),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModeSegmentButton(
                    label = "स्वतंत्र विषय",
                    selected = !isCombinedMode,
                    onClick = { onSelectMode(PlanningMode.SINGLE) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_single_button")
                )
                ModeSegmentButton(
                    label = "एकत्रित विषय",
                    selected = isCombinedMode,
                    onClick = { onSelectMode(PlanningMode.COMBINED) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("mode_combined_button")
                )
            }
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (selected) PureWhite else Slate100,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 40.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Blue800 else Slate600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatSize(bytes: Long): String {
    return when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${"%.1f".format(bytes / 1024.0)} KB"
        else -> "${"%.1f".format(bytes / (1024.0 * 1024.0))} MB"
    }
}
