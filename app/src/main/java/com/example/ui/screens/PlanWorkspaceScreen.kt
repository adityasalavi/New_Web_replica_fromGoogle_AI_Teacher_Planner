package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.model.GeneratedMonthlyPlan
import com.example.data.model.MonthlyPlanUnit
import com.example.data.model.UnitColumnKey
import com.example.ui.components.AcademicLedgerCard
import com.example.ui.components.FirebaseRequiredNoticeBanner
import com.example.ui.theme.Amber800
import com.example.ui.theme.Blue700
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald800
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.utils.PlanExporter
import kotlinx.coroutines.delay

private enum class RegisterTab {
    TABLE,
    UNITS,
    QUALITY
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanWorkspaceScreen(
    plan: GeneratedMonthlyPlan,
    isSaved: Boolean,
    isRefiningUnit: Boolean,
    refineError: String?,
    onSavePlan: () -> Unit,
    onUpdateCell: (unitId: String, columnKey: UnitColumnKey, value: String) -> Unit,
    onRefineUnit: (unit: MonthlyPlanUnit, instruction: String, onDone: () -> Unit) -> Unit,
    onAddUnit: (subjectName: String?) -> Unit,
    onDeleteUnit: (unitId: String) -> Unit,
    onBackToForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(RegisterTab.TABLE) }
    var subjectFilter by remember(plan.id) { mutableStateOf("all") }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2200)
            copied = false
        }
    }

    val availableSubjects = remember(plan.header.subjects, plan.units) {
        val fromUnits = plan.units.map { it.subjectName.trim() }.filter { it.isNotEmpty() }
        val fromHeader = plan.header.subjects.map { it.trim() }.filter { it.isNotEmpty() }
        (fromHeader + fromUnits).distinct()
    }
    val isMultiSubject = availableSubjects.size > 1

    val filteredPlan = remember(plan, isMultiSubject, subjectFilter) {
        if (!isMultiSubject || subjectFilter == "all") {
            plan
        } else {
            val matching = plan.units.filter {
                it.subjectName.trim() == subjectFilter || it.lessonUnit.contains("[$subjectFilter]")
            }
            plan.copy(
                header = plan.header.copy(subject = subjectFilter),
                units = matching
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1120.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (plan.isPlaceholderSample) {
                FirebaseRequiredNoticeBanner()
            }

            // Tab Switcher
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Slate100,
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    WorkspaceTabButton(
                        label = "१० स्तंभी तक्ता (रजिस्टर)",
                        selected = activeTab == RegisterTab.TABLE,
                        onClick = { activeTab = RegisterTab.TABLE },
                        testTag = "workspace_tab_table"
                    )
                    WorkspaceTabButton(
                        label = "घटकनिहाय मार्गदर्शक (${filteredPlan.units.size})",
                        selected = activeTab == RegisterTab.UNITS,
                        onClick = { activeTab = RegisterTab.UNITS },
                        testTag = "workspace_tab_units"
                    )
                    WorkspaceTabButton(
                        label = "गुणवत्ता व संदर्भ नोंद",
                        selected = activeTab == RegisterTab.QUALITY,
                        onClick = { activeTab = RegisterTab.QUALITY },
                        testTag = "workspace_tab_quality"
                    )
                }
            }

            // Action Toolbar
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onBackToForm,
                    modifier = Modifier.testTag("back_to_form_button")
                ) {
                    Text("तपशील बदला")
                }

                OutlinedButton(
                    onClick = onSavePlan,
                    colors = if (isSaved) {
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = Emerald50,
                            contentColor = Emerald800
                        )
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    },
                    border = BorderStroke(1.dp, if (isSaved) Emerald200 else Slate300),
                    modifier = Modifier.testTag("save_plan_button")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Outlined.BookmarkAdded else Icons.Outlined.Save,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(if (isSaved) "जतन केले" else "जतन करा")
                }

                OutlinedButton(
                    onClick = {
                        if (PlanExporter.copyPlanToClipboard(context, filteredPlan)) {
                            copied = true
                        }
                    },
                    modifier = Modifier.testTag("copy_plan_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(if (copied) "कॉपी झाले" else "कॉपी करा")
                }

                OutlinedButton(
                    onClick = { PlanExporter.exportPlanToCsv(context, filteredPlan) },
                    modifier = Modifier.testTag("export_csv_button")
                ) {
                    Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Excel (.csv)")
                }

                OutlinedButton(
                    onClick = { PlanExporter.exportPlanToWordDoc(context, filteredPlan) },
                    modifier = Modifier.testTag("export_word_button")
                ) {
                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Word (.doc)")
                }

                Button(
                    onClick = { PlanExporter.printPlanAsPdf(context, filteredPlan) },
                    colors = ButtonDefaults.buttonColors(containerColor = Slate900, contentColor = PureWhite),
                    modifier = Modifier.testTag("print_pdf_button")
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("प्रिंट / PDF")
                }
            }

            // Multi-subject filter bar
            if (isMultiSubject) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubjectFilterChip(
                        label = "सर्व विषय एकत्र (${plan.units.size})",
                        selected = subjectFilter == "all",
                        onClick = { subjectFilter = "all" }
                    )
                    availableSubjects.forEach { subj ->
                        val count = plan.units.count {
                            it.subjectName.trim() == subj || it.lessonUnit.contains("[$subj]")
                        }
                        SubjectFilterChip(
                            label = "$subj ($count)",
                            selected = subjectFilter == subj,
                            onClick = { subjectFilter = subj }
                        )
                    }
                }
            }

            // Official Header Card
            AcademicLedgerCard {
                Text(
                    text = "अध्ययन निष्पत्तीवर आधारित मासिक नियोजन",
                    style = MaterialTheme.typography.titleLarge,
                    color = Slate900,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (plan.summaryNote.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = plan.summaryNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Slate200)

                val h = filteredPlan.header
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetaPair("शाळेचे नाव:", h.schoolName, Modifier.weight(1f))
                        MetaPair("केंद्र:", h.kendraName, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetaPair("तालुका:", h.taluka, Modifier.weight(1f))
                        MetaPair("जिल्हा:", h.district, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetaPair("शैक्षणिक वर्ष:", h.academicYear, Modifier.weight(1f))
                        MetaPair("इयत्ता:", h.grade, Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MetaPair("विषय:", h.subject, Modifier.weight(1f))
                        MetaPair("महिना:", h.month, Modifier.weight(1f))
                    }
                }

                if (!plan.qualityReport.annualPlanProvided) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Slate200)
                    Text(
                        text = "सूचना: ${plan.qualityReport.annualPlanStatus}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Amber800
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Slate200)
                Text(
                    text = "नोंद : ${MaharashtraCurriculum.CURRICULUM_UNIT_NOTE}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700
                )
            }

            // Active Body
            when (activeTab) {
                RegisterTab.TABLE -> {
                    TenColumnRegisterSection(
                        plan = filteredPlan,
                        onUpdateCell = onUpdateCell,
                        onAddUnit = { onAddUnit(subjectFilter.takeIf { it != "all" }) },
                        onDeleteUnit = onDeleteUnit
                    )
                }
                RegisterTab.UNITS -> {
                    UnitDetailSection(
                        plan = filteredPlan,
                        isRefining = isRefiningUnit,
                        refineError = refineError,
                        onUpdateCell = onUpdateCell,
                        onRefineUnit = onRefineUnit
                    )
                }
                RegisterTab.QUALITY -> {
                    QualityReportSection(plan = plan)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun WorkspaceTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) PureWhite else Slate100,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Slate900 else Slate600,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun SubjectFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (selected) Blue700 else PureWhite,
        border = BorderStroke(1.dp, if (selected) Blue700 else Slate300),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) PureWhite else Slate700,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun MetaPair(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Slate500)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = Slate900
        )
    }
}
