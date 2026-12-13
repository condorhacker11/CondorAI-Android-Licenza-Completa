package com.aistudio.condorai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.condorai.data.ZipExporter
import com.aistudio.condorai.model.AppScreen
import com.aistudio.condorai.model.LicenseTier
import com.aistudio.condorai.ui.components.CondorHeader
import com.aistudio.condorai.ui.components.PinActivationDialog
import com.aistudio.condorai.ui.screens.DashboardScreen
import com.aistudio.condorai.ui.screens.EditorScreen
import com.aistudio.condorai.ui.screens.PricingScreen
import com.aistudio.condorai.ui.theme.CondorAITheme
import com.aistudio.condorai.ui.theme.CondorDark
import com.aistudio.condorai.ui.theme.CondorHeaderBg
import com.aistudio.condorai.ui.theme.CondorOrange
import com.aistudio.condorai.viewmodel.CondorViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CondorAITheme {
                val vm: CondorViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                val context = LocalContext.current
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state.toastMessage) {
                    val msg = state.toastMessage
                    if (!msg.isNullOrBlank()) {
                        snackbarHostState.showSnackbar(msg)
                        vm.clearToast()
                    }
                }

                BackHandler(enabled = state.currentScreen != AppScreen.DASHBOARD) {
                    vm.navigateTo(AppScreen.DASHBOARD)
                }

                Scaffold(
                    containerColor = CondorDark,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = CondorHeaderBg,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            NavigationBarItem(
                                selected = state.currentScreen == AppScreen.DASHBOARD,
                                onClick = { vm.navigateTo(AppScreen.DASHBOARD) },
                                icon = { Icon(Icons.Default.FolderOpen, contentDescription = "Progetti") },
                                label = { Text("Progetti") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = CondorOrange,
                                    indicatorColor = CondorOrange
                                )
                            )
                            NavigationBarItem(
                                selected = state.currentScreen == AppScreen.EDITOR,
                                onClick = { vm.navigateTo(AppScreen.EDITOR) },
                                icon = { Icon(Icons.Default.Code, contentDescription = "Editor AI") },
                                label = { Text("Editor AI") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = CondorOrange,
                                    indicatorColor = CondorOrange
                                )
                            )
                            NavigationBarItem(
                                selected = state.currentScreen == AppScreen.PRICING,
                                onClick = { vm.navigateTo(AppScreen.PRICING) },
                                icon = { Icon(Icons.Default.Sell, contentDescription = "Listino") },
                                label = { Text("Listino") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color.Black,
                                    selectedTextColor = CondorOrange,
                                    indicatorColor = CondorOrange
                                )
                            )
                        }
                    }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        CondorHeader(
                            credits = state.credits,
                            onGoHome = { vm.navigateTo(AppScreen.DASHBOARD) },
                            onOpenPinDialog = { vm.openPinDialog() }
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            when (state.currentScreen) {
                                AppScreen.DASHBOARD -> DashboardScreen(
                                    projects = state.projects,
                                    credits = state.credits,
                                    onCreateNew = { vm.openNewProject() },
                                    onOpenProject = { vm.openProject(it) },
                                    onDeleteProject = { vm.deleteProject(it) },
                                    onExportProject = { ZipExporter.exportAndShareProject(context, it) },
                                    onOpenPricing = { vm.navigateTo(AppScreen.PRICING) },
                                    onOpenPinDialog = { vm.openPinDialog() }
                                )

                                AppScreen.EDITOR -> EditorScreen(
                                    state = state,
                                    onPromptChange = { vm.updatePrompt(it) },
                                    onAppendChip = { vm.appendChipToPrompt(it) },
                                    onTemplateChange = { vm.updateTemplate(it) },
                                    onPotenzia = { vm.potenziaPrompt() },
                                    onGenerate = { vm.generateWebsite() },
                                    onToggleShowCode = { vm.setEditorShowCode(it) },
                                    onToggleViewport = { vm.setMobileViewport(it) },
                                    onSave = { vm.saveCurrentProject() },
                                    onExportZip = {
                                        val proj = vm.saveCurrentProject()
                                        ZipExporter.exportAndShareProject(context, proj)
                                    },
                                    onAnalyzeSeo = { vm.analyzeSeo() }
                                )

                                AppScreen.PRICING -> PricingScreen(
                                    plans = state.pricingPlans,
                                    credits = state.credits,
                                    onPurchase = { plan, buyer -> vm.completePurchase(plan, buyer) },
                                    onUpdatePlans = { vm.updatePricingPlans(it) },
                                    onOpenPinDialog = { vm.openPinDialog() }
                                )
                            }
                        }
                    }

                    if (state.showPinDialog) {
                        PinActivationDialog(
                            isDismissible = state.credits.licenseType != LicenseTier.LOCKED,
                            errorMessage = state.pinError,
                            onActivate = { vm.activatePin(it) },
                            onOpenPricing = { vm.navigateTo(AppScreen.PRICING) },
                            onDismiss = { vm.dismissPinDialog() }
                        )
                    }
                }
            }
        }
    }
}
