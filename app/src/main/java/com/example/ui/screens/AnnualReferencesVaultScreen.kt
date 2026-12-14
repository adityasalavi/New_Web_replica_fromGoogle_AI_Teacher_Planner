package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.MaharashtraCurriculum
import com.example.data.model.SavedAnnualPlanEntry
import com.example.ui.components.AcademicLedgerCard
import com.example.ui.components.MarathiSelectDropdown
import com.example.ui.theme.Blue700
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Red700
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900

@Composable
fun AnnualReferencesVaultScreen(
    entries: List<SavedAnnualPlanEntry>,
    onSaveEntry: (grade: String, subject: String, title: String, contentText: String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onUseEntryInCreate: (SavedAnnualPlanEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var grade by remember { mutableStateOf("इयत्ता ६ वी") }
    var subject by remember { mutableStateOf("मराठी") }
    var title by remember { mutableStateOf("") }
    var contentText by remember { mutableStateOf("") }

    val availableSubjects = remember(grade) {
        MaharashtraCurriculum.getSubjectsForGrade(grade).map { it.value }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "वार्षिक नियोजन संदर्भ संग्रह (२०२६-२७)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Slate900
                    )
                    Text(
                        text = "तुमच्या शाळेचे अधिकृत वार्षिक नियोजन येथे एकदाच जतन करा. जून ते एप्रिल प्रत्येक महिन्याचे नियोजन करताना ते थेट वापरता येईल.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )
                    HorizontalDivider(color = Slate300)
                }
            }

            item {
                AcademicLedgerCard {
                    Text(
                        text = "नवीन वार्षिक संदर्भ जोडा",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate900
                    )
                    Spacer(Modifier.heightIn(min = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MarathiSelectDropdown(
                            label = "इयत्ता",
                            selectedText = grade,
                            options = MaharashtraCurriculum.GRADES.map { it.value },
                            optionLabel = { it },
                            onSelect = { nextGrade ->
                                grade = nextGrade
                                val nextSubjects = MaharashtraCurriculum.getSubjectsForGrade(nextGrade).map { it.value }
                                if (!nextSubjects.contains(subject)) {
                                    subject = nextSubjects.firstOrNull() ?: "मराठी"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "vault_grade_dropdown"
                        )
                        MarathiSelectDropdown(
                            label = "विषय",
                            selectedText = subject,
                            options = availableSubjects,
                            optionLabel = { it },
                            onSelect = { subject = it },
                            modifier = Modifier.weight(1f),
                            testTag = "vault_subject_dropdown"
                        )
                    }
                    Spacer(Modifier.heightIn(min = 10.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("संदर्भाचे नाव *") },
                        placeholder = { Text("उदा. शाळा वार्षिक नियोजन २०२६-२७") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_title_input")
                    )
                    Spacer(Modifier.heightIn(min = 10.dp))
                    OutlinedTextField(
                        value = contentText,
                        onValueChange = { contentText = it },
                        label = { Text("महिन्यानुसार पाठ / घटक यादी *") },
                        placeholder = { Text("जून: १. ...\nजुलै: २. ..., ३. ...\nऑगस्ट: ४. ...") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_content_input")
                    )
                    Spacer(Modifier.heightIn(min = 12.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank() && contentText.isNotBlank()) {
                                onSaveEntry(grade, subject, title, contentText)
                                title = ""
                                contentText = ""
                            }
                        },
                        enabled = title.isNotBlank() && contentText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue700, contentColor = PureWhite),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("vault_save_button")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("वार्षिक संदर्भ जतन करा")
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    AcademicLedgerCard {
                        Text(
                            text = "अद्याप कोणताही वार्षिक संदर्भ जतन केलेला नाही. वरील फॉर्म भरून तुम्ही इयत्तानिहाय वार्षिक नियोजन जतन करू शकता.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate600
                        )
                    }
                }
            } else {
                items(entries, key = { it.id }) { entry ->
                    AcademicLedgerCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900
                                )
                                Text(
                                    text = "${entry.grade} · ${entry.subject} · ${entry.academicYear}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate600
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = { onUseEntryInCreate(entry) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Blue700, contentColor = PureWhite),
                                    modifier = Modifier.testTag("use_annual_ref_${entry.id}")
                                ) {
                                    Text("नियोजनात वापरा")
                                }
                                IconButton(
                                    onClick = { onDeleteEntry(entry.id) },
                                    modifier = Modifier.testTag("delete_annual_ref_${entry.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "संदर्भ हटवा",
                                        tint = Red700
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.heightIn(min = 8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Slate50,
                            border = BorderStroke(1.dp, Slate200),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = entry.contentText,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate700,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
