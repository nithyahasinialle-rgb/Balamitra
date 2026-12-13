package com.balamitra.app

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.balamitra.ai.VoiceCommandResult
import com.balamitra.core.model.Language
import com.balamitra.ui.components.ConfirmVoiceAttendanceDialog
import com.balamitra.ui.components.VoiceListeningBanner
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PregnantWoman
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PregnantWoman
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.balamitra.core.localization.ExtendedStrings
import com.balamitra.core.model.UserRole
import com.balamitra.ui.components.DirectVoiceSaveDialog
import com.balamitra.ui.components.FamilyProfileDialog
import com.balamitra.ui.components.HealthChecklistDialog
import com.balamitra.ui.components.HealthPictureGalleryDialog
import com.balamitra.ui.components.UniversalVoiceDialog
import com.balamitra.ui.screens.MaternalScreen
import com.balamitra.ui.screens.TeacherAttendanceScreen
import com.balamitra.ui.theme.BrandYellowPrimary
import com.balamitra.ui.theme.DeepBlack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.balamitra.core.localization.LocalAppStrings
import com.balamitra.core.localization.getStrings
import com.balamitra.ui.components.ConnectTheDotsDialog
import com.balamitra.ui.components.HeaderBar
import com.balamitra.ui.components.ParentExplainDialog
import com.balamitra.ui.components.ReObserveDialog
import com.balamitra.ui.components.WhatChangedDialog
import com.balamitra.ui.components.WhyEvidenceDialog
import com.balamitra.ui.components.WorkerOverrideDialog
import com.balamitra.ui.screens.ChildrenScreen
import com.balamitra.ui.screens.HomeScreen
import com.balamitra.ui.screens.InsightsScreen
import com.balamitra.ui.screens.LoginScreen
import com.balamitra.ui.state.AppTab
import com.balamitra.ui.state.BalamitraViewModel
import com.balamitra.ui.state.BalamitraViewModelFactory
import com.balamitra.ui.theme.BalamitraTheme

class MainActivity : ComponentActivity() {

    private val viewModel: BalamitraViewModel by viewModels {
        val app = application as BalamitraApplication
        BalamitraViewModelFactory(app.repository, app.applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state by viewModel.uiState.collectAsState()
            val strings = getStrings(state.currentLanguage)

            val baseDensity = androidx.compose.ui.platform.LocalDensity.current
            // Cap text scaling between 1.0f and 1.15f to preserve clean, unclipped MVP card layouts
            val effectiveScale = when {
                state.textScale > 1.25f -> 1.15f
                state.textScale > 1.05f -> 1.08f
                else -> 1.0f
            }

            CompositionLocalProvider(
                LocalAppStrings provides strings,
                androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(
                    density = baseDensity.density,
                    fontScale = baseDensity.fontScale * effectiveScale
                )
            ) {
                BalamitraTheme {
                    if (!state.isAuthenticated) {
                        LoginScreen(viewModel = viewModel)
                    } else {
                        BalamitraApp(
                            viewModel = viewModel,
                            onShowToast = { msg ->
                                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BalamitraApp(
    viewModel: BalamitraViewModel,
    onShowToast: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val s = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    var ttsReady by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val micLabel = when (state.currentLanguage) {
        Language.TELUGU -> "వాయిస్ అసిస్టెంట్"
        Language.HINDI -> "वॉइस असिस्टेंट"
        Language.KANNADA -> "ಧ್ವನಿ ಸಹಾಯಕ"
        Language.MARATHI -> "व्हॉइस सहाय्यक"
        Language.TAMIL -> "குரல் உதவியாளர்"
        Language.ODIA -> "ଭଏସ୍ ସହାୟକ"
        Language.GUJARATI -> "વૉઇસ સહાયક"
        Language.PUNJABI -> "ਵੌਇਸ ਸਹਾਇਕ"
        Language.ENGLISH -> "Voice Assistant"
    }
    val replyTts = androidx.compose.runtime.remember(context) {
        var holder: TextToSpeech? = null
        holder = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsReady = true
            }
        }
        holder
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            try {
                replyTts.stop()
                replyTts.shutdown()
            } catch (_: Throwable) {}
        }
    }

    LaunchedEffect(state.universalVoiceReply, ttsReady) {
        if (ttsReady && state.universalVoiceReply.isNotBlank() && !state.isParentExplainDialogOpen) {
            try {
                replyTts.language = Locale.forLanguageTag(state.currentLanguage.localeTag)
                replyTts.speak(state.universalVoiceReply, TextToSpeech.QUEUE_FLUSH, null, "bm_voice_reply")
            } catch (_: Throwable) {}
        }
    }

    val systemSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.updateUniversalVoiceTranscript(spoken)
                viewModel.processUniversalVoiceCommand(spoken)
            }
        }
    }

    fun launchSystemRecognizer() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, state.currentLanguage.localeTag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "$micLabel (${state.currentLanguage.displayName})")
            }
            systemSpeechLauncher.launch(intent)
        } catch (_: Throwable) {
            viewModel.setUniversalVoiceOpen(true)
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startSingleTapVoiceListening { launchSystemRecognizer() }
        } else {
            onShowToast(s.permissionRequired)
            viewModel.setUniversalVoiceOpen(true)
        }
    }

    LaunchedEffect(state.toastMessage) {
        state.toastMessage?.let { msg ->
            onShowToast(msg)
            viewModel.dismissToast()
        }
    }

    Scaffold(
        topBar = {
            HeaderBar(state = state, viewModel = viewModel)
        },
        floatingActionButton = {
            // 3D voice button: single tap = instant voice listening; long press = typing fallback
            com.balamitra.ui.components.VoiceMicButton(
                listening = state.isUniversalVoiceListening || state.isListeningToVoice,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (state.isUniversalVoiceListening) {
                        viewModel.stopSingleTapVoiceListening()
                    } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        viewModel.startSingleTapVoiceListening { launchSystemRecognizer() }
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.setUniversalVoiceOpen(true)
                },
                contentDescription = micLabel
            )
        },
        containerColor = com.balamitra.ui.theme.WarmSandBackground,
        bottomBar = {
            val allowedTabs = when (state.userRole) {
                UserRole.ANGANWADI_WORKER -> listOf(AppTab.TODAY, AppTab.CHILDREN, AppTab.MATERNAL, AppTab.INSIGHTS)
                UserRole.PRE_PRIMARY_TEACHER -> listOf(AppTab.CHILDREN, AppTab.CLASSROOM, AppTab.INSIGHTS)
                UserRole.COMBINED -> listOf(AppTab.TODAY, AppTab.CHILDREN, AppTab.MATERNAL, AppTab.CLASSROOM, AppTab.INSIGHTS)
            }
            val tabs = allowedTabs.map { tab ->
                when (tab) {
                    AppTab.TODAY -> com.balamitra.ui.components.BarTab(tab, s.navToday, Icons.Outlined.WbSunny)
                    AppTab.CHILDREN -> com.balamitra.ui.components.BarTab(tab, s.navChildren, Icons.Outlined.SentimentSatisfied)
                    AppTab.MATERNAL -> com.balamitra.ui.components.BarTab(tab, ExtendedStrings.navMaternal(state.currentLanguage), Icons.Outlined.PregnantWoman)
                    AppTab.CLASSROOM -> com.balamitra.ui.components.BarTab(tab, ExtendedStrings.navClassroom(state.currentLanguage), Icons.Outlined.MenuBook)
                    AppTab.INSIGHTS -> com.balamitra.ui.components.BarTab(tab, s.navInsights, Icons.Outlined.Assignment)
                }
            }
            com.balamitra.ui.components.SoftTabBar(
                tabs = tabs,
                selected = state.activeTab,
                onSelect = { key ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.setActiveTab(key as AppTab)
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing))
                },
                label = "120HzTabTransition"
            ) { targetTab ->
                when (targetTab) {
                    AppTab.TODAY -> HomeScreen(state = state, viewModel = viewModel)
                    AppTab.CHILDREN -> ChildrenScreen(state = state, viewModel = viewModel)
                    AppTab.MATERNAL -> MaternalScreen(state = state, viewModel = viewModel)
                    AppTab.CLASSROOM -> TeacherAttendanceScreen(state = state, viewModel = viewModel)
                    AppTab.INSIGHTS -> InsightsScreen(state = state, viewModel = viewModel)
                }
            }

            // Hosted Dialogs
            if (state.isWhatChangedDialogOpen) {
                WhatChangedDialog(
                    result = state.whatChangedResult,
                    language = state.currentLanguage,
                    onDismiss = { viewModel.closeWhatChanged() }
                )
            }

            if (state.isConnectTheDotsDialogOpen) {
                ConnectTheDotsDialog(
                    result = state.connectTheDotsResult,
                    language = state.currentLanguage,
                    onDismiss = { viewModel.closeConnectTheDots() }
                )
            }

            if (state.isWhyDialogOpen) {
                WhyEvidenceDialog(
                    whyResult = state.currentRecommendation?.whyEvidence,
                    onDismiss = { viewModel.closeWhyDialog() }
                )
            }

            if (state.isOverrideDialogOpen) {
                WorkerOverrideDialog(
                    onDismiss = { viewModel.closeOverrideDialog() },
                    onConfirmOverride = { reason, note ->
                        viewModel.recordWorkerOverride(reason, note)
                    }
                )
            }

            if (state.isReObserveDialogOpen) {
                ReObserveDialog(
                    childName = state.selectedChild?.name ?: "Child",
                    activityTitle = state.currentRecommendation?.title ?: "Activity",
                    onDismiss = { viewModel.closeReObserveDialog() },
                    onOutcomeSelected = { outcome ->
                        viewModel.submitReObservation(outcome)
                    }
                )
            }

            if (state.isParentExplainDialogOpen) {
                ParentExplainDialog(
                    childName = state.selectedChild?.name ?: "Child",
                    messageText = state.parentExplanationText,
                    homeTip = state.parentHomeTip,
                    currentLanguage = state.parentExplainLanguage,
                    onLanguageSelected = { lang ->
                        viewModel.setParentExplainLanguage(lang)
                    },
                    onDismiss = { viewModel.closeParentExplainDialog() }
                )
            }


            
            if (state.isEvaluatorTourOpen) {
                com.balamitra.ui.components.EvaluatorTourDialog(
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.setEvaluatorTourOpen(false) }
                )
            }

            if (state.isPoshanCsvDialogOpen) {
                com.balamitra.ui.components.PoshanTrackerDialog(
                    viewModel = viewModel,
                    onDismiss = { viewModel.setPoshanCsvDialogOpen(false) }
                )
            }

            if (state.isAttendanceDialogOpen) {
                com.balamitra.ui.components.AttendanceDialog(
                    state = state,
                    viewModel = viewModel
                )
            }

            if (state.isAddChildDialogOpen) {
                com.balamitra.ui.components.AddChildDialog(
                    state = state,
                    viewModel = viewModel
                )
            }

            if (state.isUniversalVoiceOpen) {
                UniversalVoiceDialog(
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.setUniversalVoiceOpen(false) }
                )
            }

            if (state.isDirectVoiceSavePromptOpen && state.structuredDraft != null) {
                DirectVoiceSaveDialog(
                    draft = state.structuredDraft!!,
                    spokenText = state.voiceTranscript,
                    state = state,
                    onSave = { updated -> viewModel.confirmDirectVoiceDraft(updated) },
                    onDismiss = { viewModel.dismissDirectVoiceSavePrompt() }
                )
            }

            if (state.isFamilyProfileDialogOpen && state.selectedFamilyProfile != null) {
                FamilyProfileDialog(
                    family = state.selectedFamilyProfile!!,
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.closeFamilyProfileDialog() }
                )
            }

            if (state.isHealthChecklistDialogOpen && state.healthChecklistTargetChild != null) {
                HealthChecklistDialog(
                    child = state.healthChecklistTargetChild!!,
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.closeHealthChecklist() }
                )
            }

            if (state.isHealthGalleryOpen) {
                HealthPictureGalleryDialog(
                    initialChild = state.healthGalleryTargetChild,
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.closeHealthGallery() }
                )
            }

            val pendingVoice = state.pendingVoiceConfirmation
            if (!state.isUniversalVoiceOpen && pendingVoice is VoiceCommandResult.MarkAttendanceConfirm) {
                ConfirmVoiceAttendanceDialog(
                    pending = pendingVoice,
                    language = state.currentLanguage,
                    onPresenceToggle = { viewModel.setPendingAttendancePresence(it) },
                    onConfirm = { viewModel.confirmPendingVoiceAction() },
                    onDismiss = { viewModel.dismissPendingVoiceConfirmation() }
                )
            }

            if (state.isDailySummaryDialogOpen && state.dailySummaryText != null) {
                val summaryTitle = when (state.currentLanguage) {
                    Language.TELUGU -> "నేటి అంగన్‌వాడీ సారాంశం"
                    Language.HINDI -> "दैनिक आंगनवाड़ी सारांश"
                    Language.KANNADA -> "ದೈನಂದಿನ ಅಂಗನವಾಡಿ ಸಾರಾಂಶ"
                    Language.MARATHI -> "दैनिक अंगणवाडी सारांश"
                    Language.TAMIL -> "தினசரி அங்கன்வாடி சுருக்கம்"
                    Language.ODIA -> "ଦୈନିକ ଅଙ୍ଗନବାଡ଼ି ସାରାଂଶ"
                    Language.GUJARATI -> "દૈનિક આંગણવાડી સારાંશ"
                    Language.PUNJABI -> "ਰੋਜ਼ਾਨਾ ਆਂਗਨਵਾੜੀ ਸਾਰ"
                    Language.ENGLISH -> "Daily Anganwadi Summary"
                }
                val doneLabel = when (state.currentLanguage) {
                    Language.TELUGU -> "సరే"
                    Language.HINDI -> "ठीक है"
                    Language.KANNADA -> "ಸರಿ"
                    Language.MARATHI -> "ठीक आहे"
                    Language.TAMIL -> "சரி"
                    Language.ODIA -> "ଠିକ୍ ଅଛି"
                    Language.GUJARATI -> "ઠીક છે"
                    Language.PUNJABI -> "ਠੀਕ ਹੈ"
                    Language.ENGLISH -> "Done"
                }
                AlertDialog(
                    onDismissRequest = { viewModel.closeDailySummaryDialog() },
                    title = { Text(summaryTitle, fontWeight = FontWeight.Bold) },
                    text = { Text(state.dailySummaryText!!, fontSize = 12.5.sp) },
                    confirmButton = {
                        Button(onClick = { viewModel.closeDailySummaryDialog() }) { Text(doneLabel) }
                    }
                )
            }

            VoiceListeningBanner(
                visible = state.isUniversalVoiceListening,
                language = state.currentLanguage,
                partialText = state.liveVoicePartialText,
                onStopClick = { viewModel.stopSingleTapVoiceListening() },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            com.balamitra.ui.components.DataUsageMonitorDialog(
                state = state,
                viewModel = viewModel
            )
        }
    }
}
