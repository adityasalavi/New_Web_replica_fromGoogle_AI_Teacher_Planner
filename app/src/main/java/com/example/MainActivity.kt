package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.TableView
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PlannerDatabase
import com.example.data.local.SchoolProfilePreferences
import com.example.data.repository.PlaceholderPlannerAiRepository
import com.example.data.repository.PlannerLocalRepository
import com.example.ui.AppSection
import com.example.ui.PlannerViewModel
import com.example.ui.screens.AnnualReferencesVaultScreen
import com.example.ui.screens.PlanWorkspaceScreen
import com.example.ui.screens.PlannerFormScreen
import com.example.ui.screens.SavedPlansLibraryScreen
import com.example.ui.theme.Blue50
import com.example.ui.theme.Blue700
import com.example.ui.theme.Blue800
import com.example.ui.theme.CanvasBg
import com.example.ui.theme.MonthlyPlannerTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate900

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = PlannerDatabase.getInstance(applicationContext)
        val profilePrefs = SchoolProfilePreferences(applicationContext)
        val localRepository = PlannerLocalRepository(
            dao = database.plannerDao(),
            profilePreferences = profilePrefs
        )
        val aiRepository = PlaceholderPlannerAiRepository()

        setContent {
            MonthlyPlannerTheme {
                val plannerViewModel: PlannerViewModel = viewModel(
                    factory = PlannerViewModel.Factory(localRepository, aiRepository)
                )
                MonthlyPlannerApp(viewModel = plannerViewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyPlannerApp(viewModel: PlannerViewModel) {
    val context = LocalContext.current
    val activeSection by viewModel.activeSection.collectAsStateWithLifecycle()
    val formData by viewModel.formData.collectAsStateWithLifecycle()
    val activePlan by viewModel.activePlan.collectAsStateWithLifecycle()
    val savedPlans by viewModel.savedPlans.collectAsStateWithLifecycle()
    val annualRefs by viewModel.annualReferences.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val generationStatus by viewModel.generationStatus.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val fileError by viewModel.fileError.collectAsStateWithLifecycle()
    val isRefiningUnit by viewModel.isRefiningUnit.collectAsStateWithLifecycle()
    val refineError by viewModel.refineError.collectAsStateWithLifecycle()

    val isCurrentPlanSaved = activePlan != null && savedPlans.any { it.id == activePlan?.id }

    BackHandler(enabled = activeSection != AppSection.CREATE) {
        viewModel.navigateTo(AppSection.CREATE)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        val useNavigationRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = CanvasBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column {
                    // Dignified Academic Ledger Top Border Accent
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Blue800)
                    )
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = "Smart Monthly Planner AI",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "महाराष्ट्र राज्य शालेय शिक्षण विभाग (२०२६-२७)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate600,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            Button(
                                onClick = { viewModel.startNewPlan() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Blue700,
                                    contentColor = PureWhite
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .testTag("top_new_plan_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null
                                )
                                Text(
                                    text = "नवीन नियोजन",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = PureWhite,
                            titleContentColor = Slate900
                        )
                    )
                    HorizontalDivider(color = Slate300)
                }
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = PureWhite,
                        tonalElevation = 0.dp
                    ) {
                        val items = navItems(hasActivePlan = activePlan != null, savedCount = savedPlans.size)
                        items.forEach { item ->
                            val selected = activeSection == item.section
                            NavigationBarItem(
                                selected = selected,
                                enabled = item.enabled,
                                onClick = { viewModel.navigateTo(item.section) },
                                icon = {
                                    if (item.badgeCount > 0) {
                                        BadgedBox(badge = { Badge { Text("${item.badgeCount}") } }) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Blue700,
                                    selectedTextColor = Blue700,
                                    indicatorColor = Blue50,
                                    unselectedIconColor = Slate600,
                                    unselectedTextColor = Slate600
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = PureWhite,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        val items = navItems(hasActivePlan = activePlan != null, savedCount = savedPlans.size)
                        items.forEach { item ->
                            val selected = activeSection == item.section
                            NavigationRailItem(
                                selected = selected,
                                enabled = item.enabled,
                                onClick = { viewModel.navigateTo(item.section) },
                                icon = {
                                    if (item.badgeCount > 0) {
                                        BadgedBox(badge = { Badge { Text("${item.badgeCount}") } }) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Blue700,
                                    selectedTextColor = Blue700,
                                    indicatorColor = Blue50
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (activeSection) {
                        AppSection.CREATE -> {
                            PlannerFormScreen(
                                formData = formData,
                                isGenerating = isGenerating,
                                errorMessage = errorMessage,
                                generationStatus = generationStatus,
                                fileError = fileError,
                                savedAnnualRefs = annualRefs,
                                onUpdateForm = viewModel::updateForm,
                                onUpdateGrade = viewModel::updateGrade,
                                onSetPlanningMode = viewModel::setPlanningMode,
                                onToggleCombinedSubject = viewModel::toggleCombinedSubject,
                                onApplyPresetPair = viewModel::applyPresetPair,
                                onAddUploadedDocument = { uri, role ->
                                    viewModel.addUploadedDocument(context, uri, role)
                                },
                                onRemoveUploadedFile = viewModel::removeUploadedFile,
                                onSubmit = viewModel::generatePlan
                            )
                        }
                        AppSection.REGISTER -> {
                            val plan = activePlan
                            if (plan != null) {
                                PlanWorkspaceScreen(
                                    plan = plan,
                                    isSaved = isCurrentPlanSaved,
                                    isRefiningUnit = isRefiningUnit,
                                    refineError = refineError,
                                    onSavePlan = viewModel::saveCurrentPlan,
                                    onUpdateCell = viewModel::updateUnitCell,
                                    onRefineUnit = viewModel::refineUnit,
                                    onAddUnit = viewModel::addUnit,
                                    onDeleteUnit = viewModel::deleteUnit,
                                    onBackToForm = { viewModel.navigateTo(AppSection.CREATE) }
                                )
                            }
                        }
                        AppSection.LIBRARY -> {
                            SavedPlansLibraryScreen(
                                plans = savedPlans,
                                onOpenPlan = viewModel::openSavedPlan,
                                onDeletePlan = viewModel::deleteSavedPlan,
                                onGoToCreate = { viewModel.navigateTo(AppSection.CREATE) }
                            )
                        }
                        AppSection.ANNUAL -> {
                            AnnualReferencesVaultScreen(
                                entries = annualRefs,
                                onSaveEntry = viewModel::saveAnnualReference,
                                onDeleteEntry = viewModel::deleteAnnualReference,
                                onUseEntryInCreate = viewModel::useAnnualReferenceInCreate
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavDestinationItem(
    val section: AppSection,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val enabled: Boolean,
    val badgeCount: Int,
    val testTag: String
)

private fun navItems(hasActivePlan: Boolean, savedCount: Int): List<NavDestinationItem> = listOf(
    NavDestinationItem(
        section = AppSection.CREATE,
        label = "निर्मिती",
        selectedIcon = Icons.Filled.EditNote,
        unselectedIcon = Icons.Outlined.EditNote,
        enabled = true,
        badgeCount = 0,
        testTag = "nav_create"
    ),
    NavDestinationItem(
        section = AppSection.REGISTER,
        label = "१० स्तंभ",
        selectedIcon = Icons.Filled.TableView,
        unselectedIcon = Icons.Outlined.TableView,
        enabled = hasActivePlan,
        badgeCount = 0,
        testTag = "nav_register"
    ),
    NavDestinationItem(
        section = AppSection.LIBRARY,
        label = "जतन",
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        enabled = true,
        badgeCount = savedCount,
        testTag = "nav_library"
    ),
    NavDestinationItem(
        section = AppSection.ANNUAL,
        label = "वार्षिक",
        selectedIcon = Icons.Filled.AddCircle,
        unselectedIcon = Icons.Outlined.Add,
        enabled = true,
        badgeCount = 0,
        testTag = "nav_annual"
    )
)
