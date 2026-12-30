package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AlarmEntity
import com.example.i18n.LocalAppStrings
import com.example.ui.AlarmViewModel
import com.example.ui.screens.AlarmEditorScreen
import com.example.ui.screens.AlarmHubScreen
import com.example.ui.screens.ChallengeLabScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.theme.AwakeIQTheme
import com.example.ui.theme.IndigoMutedText
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.OnSunrise
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.SunriseContainer

private enum class MainTab {
    ALARMS,
    LAB,
    CALCULATOR
}

class MainActivity : ComponentActivity() {

    private val alarmViewModel: AlarmViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            val preferences by alarmViewModel.preferences.collectAsStateWithLifecycle()
            AwakeIQTheme(language = preferences.language) {
                AwakeIQApp(viewModel = alarmViewModel)
            }
        }
    }
}

@Composable
private fun AwakeIQApp(viewModel: AlarmViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalAppStrings.current

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    val cachedQuestions by viewModel.cachedQuestions.collectAsStateWithLifecycle()
    val isGeneratingPack by viewModel.isGeneratingPack.collectAsStateWithLifecycle()
    val canScheduleExact by viewModel.canScheduleExactAlarms.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MainTab.ALARMS) }
    var isEditorOpen by remember { mutableStateOf(false) }
    var editingAlarm by remember { mutableStateOf<AlarmEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Request POST_NOTIFICATIONS runtime permission on Android 13+
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Graceful: app continues even if denied */ }
    )
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Refresh exact alarm permission when returning from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshExactAlarmPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (isEditorOpen) {
        AlarmEditorScreen(
            existingAlarm = editingAlarm,
            defaultGradualVolume = preferences.gradualVolumeDefault,
            previewProvider = viewModel::previewExample,
            onSave = { updated ->
                viewModel.saveAlarm(updated, strings.alarmSavedToast)
                isEditorOpen = false
                editingAlarm = null
            },
            onDelete = { id ->
                viewModel.deleteAlarm(id, strings.alarmDeletedToast)
                isEditorOpen = false
                editingAlarm = null
            },
            onBack = {
                isEditorOpen = false
                editingAlarm = null
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MidnightBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentTab == MainTab.ALARMS) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            editingAlarm = null
                            isEditorOpen = true
                        },
                        modifier = Modifier.testTag("add_alarm_fab"),
                        shape = RoundedCornerShape(18.dp),
                        containerColor = SunriseAmber,
                        contentColor = OnSunrise,
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = strings.addAlarmButton
                            )
                        },
                        text = {
                            Text(
                                text = strings.addAlarmButton,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MidnightSurface,
                    tonalElevation = 4.dp
                ) {
                    NavigationBarItem(
                        selected = currentTab == MainTab.ALARMS,
                        onClick = { currentTab = MainTab.ALARMS },
                        modifier = Modifier.testTag("nav_tab_alarms"),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.ALARMS) Icons.Filled.Alarm else Icons.Outlined.Alarm,
                                contentDescription = strings.navAlarms
                            )
                        },
                        label = { Text(text = strings.navAlarms) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SunriseAmber,
                            selectedTextColor = SunriseAmber,
                            indicatorColor = SunriseContainer,
                            unselectedIconColor = IndigoMutedText,
                            unselectedTextColor = IndigoMutedText
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.LAB,
                        onClick = { currentTab = MainTab.LAB },
                        modifier = Modifier.testTag("nav_tab_lab"),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.LAB) Icons.Filled.Science else Icons.Outlined.Science,
                                contentDescription = strings.navLab
                            )
                        },
                        label = { Text(text = strings.navLab) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SunriseAmber,
                            selectedTextColor = SunriseAmber,
                            indicatorColor = SunriseContainer,
                            unselectedIconColor = IndigoMutedText,
                            unselectedTextColor = IndigoMutedText
                        )
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.CALCULATOR,
                        onClick = { currentTab = MainTab.CALCULATOR },
                        modifier = Modifier.testTag("nav_tab_calculator"),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.CALCULATOR) Icons.Filled.Calculate else Icons.Outlined.Calculate,
                                contentDescription = strings.navCalculator
                            )
                        },
                        label = { Text(text = strings.navCalculator) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SunriseAmber,
                            selectedTextColor = SunriseAmber,
                            indicatorColor = SunriseContainer,
                            unselectedIconColor = IndigoMutedText,
                            unselectedTextColor = IndigoMutedText
                        )
                    )
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = currentTab,
                modifier = Modifier.padding(innerPadding),
                label = "main_tab_transition"
            ) { tab ->
                when (tab) {
                    MainTab.ALARMS -> AlarmHubScreen(
                        alarms = alarms,
                        emergencyQuota = preferences.emergencyQuota,
                        canScheduleExactAlarms = canScheduleExact,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onRequestExactAlarmPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val settingsIntent = Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(settingsIntent)
                            }
                        },
                        onCreateAlarm = {
                            editingAlarm = null
                            isEditorOpen = true
                        },
                        onEditAlarm = { alarm ->
                            editingAlarm = alarm
                            isEditorOpen = true
                        },
                        onToggleAlarm = viewModel::toggleAlarmEnabled,
                        onTestRingAlarm = viewModel::triggerTestRing
                    )
                    MainTab.LAB -> ChallengeLabScreen(
                        preferences = preferences,
                        cachedQuestions = cachedQuestions,
                        isGeneratingPack = isGeneratingPack,
                        onGenerateSamplePack = {
                            viewModel.generateSampleAiPack(strings.samplePackGeneratedToast)
                        },
                        onLaunchPracticeRing = { type, difficulty, count ->
                            viewModel.triggerAdHocTestRing(
                                type = type,
                                difficulty = difficulty,
                                questionCount = count,
                                label = strings.defaultAlarmLabel
                            )
                        },
                        onSetLanguage = viewModel::setLanguage,
                        onSetGradualVolume = viewModel::setGradualVolumeDefault
                    )
                    MainTab.CALCULATOR -> CalculatorScreen()
                }
            }
        }
    }
}
