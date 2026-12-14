package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.model.GeneratedMonthlyPlan
import com.example.ui.components.AcademicLedgerCard
import com.example.ui.components.MarathiSelectDropdown
import com.example.ui.theme.Blue700
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Red700
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900
import com.example.utils.PlanExporter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavedPlansLibraryScreen(
    plans: List<GeneratedMonthlyPlan>,
    onOpenPlan: (GeneratedMonthlyPlan) -> Unit,
    onDeletePlan: (String) -> Unit,
    onGoToCreate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var gradeFilter by remember { mutableStateOf("सर्व इयत्ता") }
    var subjectFilter by remember { mutableStateOf("सर्व विषय") }
    var monthFilter by remember { mutableStateOf("सर्व महिने") }

    val allSubjectOptions = remember(plans) {
        listOf("सर्व विषय") + (MaharashtraCurriculum.SUBJECTS.map { it.value } +
            plans.map { it.header.subject }.filter { it.isNotBlank() }).distinct()
    }
    val gradeOptions = remember { listOf("सर्व इयत्ता") + MaharashtraCurriculum.GRADES.map { it.value } }
    val monthOptions = remember { listOf("सर्व महिने") + MaharashtraCurriculum.MONTHS.map { it.value } }

    val filteredPlans = remember(plans, gradeFilter, subjectFilter, monthFilter) {
        plans.filter { p ->
            val gradeOk = gradeFilter == "सर्व इयत्ता" || p.header.grade == gradeFilter
            val subjectOk = subjectFilter == "सर्व विषय" ||
                p.header.subject == subjectFilter ||
                p.header.subjects.contains(subjectFilter)
            val monthOk = monthFilter == "सर्व महिने" || p.header.month == monthFilter
            gradeOk && subjectOk && monthOk
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 960.dp)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "जतन केलेली मासिक नियोजने",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Slate900
                    )
                    Text(
                        text = "तुमच्या डिव्हाइसवर सुरक्षितपणे जतन केलेली सर्व मासिक नियोजने येथून पुन्हा उघडा किंवा एक्सपोर्ट करा.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MarathiSelectDropdown(
                            label = "",
                            selectedText = gradeFilter,
                            options = gradeOptions,
                            optionLabel = { it },
                            onSelect = { gradeFilter = it },
                            modifier = Modifier.widthIn(min = 140.dp),
                            testTag = "library_grade_filter"
                        )
                        MarathiSelectDropdown(
                            label = "",
                            selectedText = subjectFilter,
                            options = allSubjectOptions,
                            optionLabel = { it },
                            onSelect = { subjectFilter = it },
                            modifier = Modifier.widthIn(min = 150.dp),
                            testTag = "library_subject_filter"
                        )
                        MarathiSelectDropdown(
                            label = "",
                            selectedText = monthFilter,
                            options = monthOptions,
                            optionLabel = { it },
                            onSelect = { monthFilter = it },
                            modifier = Modifier.widthIn(min = 140.dp),
                            testTag = "library_month_filter"
                        )
                    }
                    HorizontalDivider(color = Slate300)
                }
            }

            if (plans.isEmpty()) {
                item {
                    AcademicLedgerCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = "रिकामी यादी",
                                tint = Slate500,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "अद्याप कोणतेही मासिक नियोजन जतन केलेले नाही.",
                                style = MaterialTheme.typography.titleSmall,
                                color = Slate900
                            )
                            Text(
                                text = "नियोजन तयार केल्यानंतर \"जतन करा\" बटणावर क्लिक केल्यास ते येथे कायमस्वरूपी दिसेल.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                            Button(
                                onClick = onGoToCreate,
                                colors = ButtonDefaults.buttonColors(containerColor = Blue700, contentColor = PureWhite),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("create_first_plan_button")
                            ) {
                                Text("पहिले नियोजन तयार करा")
                            }
                        }
                    }
                }
            } else if (filteredPlans.isEmpty()) {
                item {
                    AcademicLedgerCard {
                        Text(
                            text = "निवडलेल्या फिल्टरनुसार कोणतेही नियोजन सापडले नाही.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate600,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            } else {
                items(filteredPlans, key = { it.id }) { plan ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, Slate300),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${plan.header.grade} · ${plan.header.subject} · ${plan.header.month} ${plan.header.academicYear}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = "${plan.header.schoolName} · ता. ${plan.header.taluka}, जि. ${plan.header.district} · ${plan.units.size} घटक",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenPlan(plan) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Blue700, contentColor = PureWhite),
                                    modifier = Modifier.testTag("open_plan_${plan.id}")
                                ) {
                                    Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("उघडा")
                                }
                                OutlinedButton(
                                    onClick = { PlanExporter.exportPlanToCsv(context, plan) },
                                    modifier = Modifier.testTag("csv_plan_${plan.id}")
                                ) {
                                    Icon(Icons.Outlined.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("CSV")
                                }
                                OutlinedButton(
                                    onClick = { PlanExporter.exportPlanToWordDoc(context, plan) },
                                    modifier = Modifier.testTag("word_plan_${plan.id}")
                                ) {
                                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.size(6.dp))
                                    Text("Word")
                                }
                                IconButton(
                                    onClick = { onDeletePlan(plan.id) },
                                    modifier = Modifier.testTag("delete_plan_${plan.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "नियोजन हटवा",
                                        tint = Red700
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
