package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.curriculum.TenColumnMeta
import com.example.data.model.GeneratedMonthlyPlan
import com.example.data.model.MonthlyPlanUnit
import com.example.data.model.UnitColumnKey
import com.example.ui.components.AcademicLedgerCard
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber700
import com.example.ui.theme.Blue700
import com.example.ui.theme.Emerald200
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald700
import com.example.ui.theme.MonoTabularFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Red700
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900

@Composable
fun TenColumnRegisterSection(
    plan: GeneratedMonthlyPlan,
    onUpdateCell: (unitId: String, columnKey: UnitColumnKey, value: String) -> Unit,
    onAddUnit: () -> Unit,
    onDeleteUnit: (unitId: String) -> Unit
) {
    var editingState by remember {
        mutableStateOf<Triple<MonthlyPlanUnit, TenColumnMeta, String>?>(null)
    }
    val horizontalScrollState = rememberScrollState()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "कोणत्याही रकान्यावर टॅप करून मजकूर थेट संपादित (Edit) करा. सर्व १० स्तंभ पाहण्यासाठी आडवे स्क्रोल करा.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate600,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            OutlinedButton(
                onClick = onAddUnit,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .testTag("add_unit_row_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(4.dp))
                Text("नवीन घटक ओळ", style = MaterialTheme.typography.labelMedium)
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = PureWhite,
            border = BorderStroke(1.dp, Slate300),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                // Header Row
                Row(
                    modifier = Modifier
                        .height(IntrinsicSize.Min)
                        .background(Slate100)
                        .border(width = 0.5.dp, color = Slate200)
                ) {
                    MaharashtraCurriculum.TEN_COLUMNS.forEach { col ->
                        Box(
                            modifier = Modifier
                                .width(col.minWidthDp.dp)
                                .fillMaxHeight()
                                .border(width = 0.5.dp, color = Slate200)
                                .padding(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${col.marathiIndex}.",
                                    fontFamily = MonoTabularFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Blue700
                                )
                                Text(
                                    text = col.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900
                                )
                            }
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(64.dp)
                            .fillMaxHeight()
                            .border(width = 0.5.dp, color = Slate200)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "कृती",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                    }
                }

                // Data Rows
                plan.units.forEachIndexed { rowIndex, unit ->
                    Row(
                        modifier = Modifier
                            .height(IntrinsicSize.Min)
                            .background(if (rowIndex % 2 == 0) PureWhite else Slate50)
                    ) {
                        MaharashtraCurriculum.TEN_COLUMNS.forEachIndexed { colIdx, col ->
                            val cellValue = unit.getColumnValue(col.key)
                            Box(
                                modifier = Modifier
                                    .width(col.minWidthDp.dp)
                                    .fillMaxHeight()
                                    .border(width = 0.5.dp, color = Slate200)
                                    .clickable {
                                        editingState = Triple(unit, col, cellValue)
                                    }
                                    .padding(10.dp)
                                    .testTag("cell_${rowIndex}_${colIdx}")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = cellValue.ifBlank { "—" },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (colIdx == 0) FontWeight.SemiBold else FontWeight.Normal,
                                        color = Slate900
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = "${col.title} संपादित करा",
                                            tint = Slate500,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "संपादित करा",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate500
                                        )
                                    }
                                }
                            }
                        }

                        Box(
                            contentAlignment = Alignment.TopCenter,
                            modifier = Modifier
                                .width(64.dp)
                                .fillMaxHeight()
                                .border(width = 0.5.dp, color = Slate200)
                                .padding(top = 8.dp)
                        ) {
                            IconButton(
                                onClick = { onDeleteUnit(unit.id) },
                                enabled = plan.units.size > 1,
                                modifier = Modifier.testTag("delete_unit_${unit.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "ही ओळ काढा",
                                    tint = if (plan.units.size > 1) Red700 else Slate300
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val activeEdit = editingState
    if (activeEdit != null) {
        val (unit, col, draftText) = activeEdit
        AlertDialog(
            onDismissRequest = { editingState = null },
            title = {
                Text(
                    text = "${col.marathiIndex}. ${col.title}",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = col.purpose,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { editingState = Triple(unit, col, it) },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_cell_dialog_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateCell(unit.id, col.key, draftText.trim())
                        editingState = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Blue700, contentColor = PureWhite),
                    modifier = Modifier.testTag("edit_cell_save_button")
                ) {
                    Text("जतन")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingState = null }) {
                    Text("रद्द")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnitDetailSection(
    plan: GeneratedMonthlyPlan,
    isRefining: Boolean,
    refineError: String?,
    onUpdateCell: (unitId: String, columnKey: UnitColumnKey, value: String) -> Unit,
    onRefineUnit: (unit: MonthlyPlanUnit, instruction: String, onDone: () -> Unit) -> Unit
) {
    var selectedUnitIndex by remember(plan.id) { mutableIntStateOf(0) }
    var refinementText by remember { mutableStateOf("") }

    val safeIndex = selectedUnitIndex.coerceIn(0, (plan.units.size - 1).coerceAtLeast(0))
    val currentUnit = plan.units.getOrNull(safeIndex) ?: return

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            plan.units.forEachIndexed { idx, unit ->
                val active = idx == safeIndex
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) Blue700 else PureWhite,
                    border = BorderStroke(1.dp, if (active) Blue700 else Slate300),
                    modifier = Modifier
                        .clickable { selectedUnitIndex = idx }
                        .testTag("unit_selector_${idx}")
                ) {
                    Text(
                        text = "${idx + 1}. ${unit.lessonUnit}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) PureWhite else Slate700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        AcademicLedgerCard {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                MaharashtraCurriculum.TEN_COLUMNS.forEachIndexed { idx, col ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${col.marathiIndex}. ${col.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                        Text(
                            text = col.purpose,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                        OutlinedTextField(
                            value = currentUnit.getColumnValue(col.key),
                            onValueChange = { onUpdateCell(currentUnit.id, col.key, it) },
                            minLines = if (col.key == UnitColumnKey.LESSON_UNIT) 2 else 3,
                            maxLines = 8,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unit_detail_field_${col.key.fieldName}")
                        )
                    }
                    if (idx < MaharashtraCurriculum.TEN_COLUMNS.lastIndex) {
                        HorizontalDivider(color = Slate200)
                    }
                }
            }
        }

        AcademicLedgerCard {
            Text(
                text = "निवडलेल्या घटकामध्ये AI द्वारे सुधारणा करा",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "या एकाच पाठासाठी अधिक कृती, सोपी भाषा, अतिरिक्त क्षमताधारित प्रश्न किंवा वेगळे स्थानिक साहित्य हवे असल्यास खाली सूचना लिहा.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate600
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = refinementText,
                onValueChange = { refinementText = it },
                placeholder = { Text("उदा. मूल्यमापनामध्ये ५ व्यावहारिक उदाहरणे आणि गटकार्यासाठी दोन गट कृती जोडा.") },
                minLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("refine_unit_input")
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = {
                    onRefineUnit(currentUnit, refinementText) {
                        refinementText = ""
                    }
                },
                enabled = !isRefining,
                colors = ButtonDefaults.buttonColors(containerColor = Slate900, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("refine_unit_button")
            ) {
                if (isRefining) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("सुधारित होत आहे...")
                } else {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("हा घटक सुधारित करा (नमुना)")
                }
            }
            if (!refineError.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = refineError,
                    style = MaterialTheme.typography.bodySmall,
                    color = Red700
                )
            }
        }
    }
}

@Composable
fun QualityReportSection(plan: GeneratedMonthlyPlan) {
    val report = plan.qualityReport
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (report.annualPlanProvided) Emerald50 else Amber50,
            border = BorderStroke(1.dp, if (report.annualPlanProvided) Emerald200 else Amber200),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = if (report.annualPlanProvided) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
                    contentDescription = "वार्षिक नियोजन स्थिती",
                    tint = if (report.annualPlanProvided) Emerald700 else Amber700
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (report.annualPlanProvided) {
                            "अधिकृत वार्षिक नियोजन संदर्भ वापरला आहे"
                        } else {
                            "वार्षिक नियोजन उपलब्ध नसल्याची स्पष्ट नोंद"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Text(
                        text = report.annualPlanStatus,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate700
                    )
                    Text(
                        text = "शालेय कामकाजाचे दिवस नोंद: ${plan.header.workingDaysInfo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }
            }
        }

        AcademicLedgerCard {
            Text(
                text = "माहिती स्रोतांचा प्राधान्यक्रम",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Spacer(Modifier.height(8.dp))
            report.sourcePriorityUsed.forEachIndexed { idx, src ->
                Text(
                    text = "${idx + 1}. $src",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate700,
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }
        }

        AcademicLedgerCard {
            Text(
                text = "संदर्भ विसंगती व उपलब्ध नसलेली माहिती",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Spacer(Modifier.height(8.dp))
            if (report.discrepancies.isEmpty() && report.missingInfoNotices.isEmpty()) {
                Text(
                    text = "कोणतीही मोठी विसंगती आढळली नाही.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            } else {
                report.discrepancies.forEach { item ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = Amber700, modifier = Modifier.size(16.dp))
                        Text(text = item, style = MaterialTheme.typography.bodySmall, color = Slate700)
                    }
                }
                report.missingInfoNotices.forEach { item ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, tint = Blue700, modifier = Modifier.size(16.dp))
                        Text(text = item, style = MaterialTheme.typography.bodySmall, color = Slate700)
                    }
                }
            }
        }

        AcademicLedgerCard {
            Text(
                text = "अंतिम गुणवत्ता तपासणी अहवाल",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Spacer(Modifier.height(8.dp))
            report.verificationChecklist.forEachIndexed { idx, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${(idx + 1).toString().padStart(2, '0')}.",
                            fontFamily = MonoTabularFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                        Column {
                            Text(
                                text = item.criterion,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = Slate900
                            )
                            if (item.note.isNotBlank()) {
                                Text(
                                    text = item.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate600
                                )
                            }
                        }
                    }
                    Text(
                        text = if (item.passed) "पूर्ण / योग्य" else "तपासणी आवश्यक",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.passed) Emerald700 else Amber700
                    )
                }
                if (idx < report.verificationChecklist.lastIndex) {
                    HorizontalDivider(color = Slate200)
                }
            }
        }
    }
}
