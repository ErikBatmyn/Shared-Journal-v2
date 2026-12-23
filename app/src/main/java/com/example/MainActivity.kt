package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.InnerRoomTab
import com.example.ui.InnerRoomViewModel
import com.example.ui.components.DoorTransitionOverlay
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.RoomEntranceContainer
import com.example.ui.components.SanctuaryBottomNav
import com.example.ui.components.SanctuarySplashScreen
import com.example.ui.components.SanctuaryTopHeader
import com.example.ui.components.rememberReduceMotion
import com.example.ui.screens.AdminAccessGateDialog
import com.example.ui.screens.AdminPanelDialog
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LegalInfoPage
import com.example.ui.screens.LegalInfoScreen
import com.example.ui.screens.MyRoomScreen
import com.example.ui.screens.SharedRoomScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.EditorialOrange
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.InnerRoomTheme
import com.example.ui.theme.WarmWhite
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#121212")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#121212"))
        )
        setContent {
            InnerRoomTheme {
                InnerRoomApp()
            }
        }
    }
}

@Composable
fun InnerRoomApp(
    viewModel: InnerRoomViewModel = viewModel()
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val selectedFeeling by viewModel.selectedFeeling.collectAsStateWithLifecycle()
    val gratitudeDraftText by viewModel.gratitudeDraftText.collectAsStateWithLifecycle()
    val draftPhotoUri by viewModel.draftPhotoUri.collectAsStateWithLifecycle()
    val gratitudeMoments by viewModel.gratitudeMoments.collectAsStateWithLifecycle()
    val filteredBooks by viewModel.filteredBooks.collectAsStateWithLifecycle()
    val savedBooks by viewModel.savedBooks.collectAsStateWithLifecycle()
    val savedBookIds by viewModel.savedBookIds.collectAsStateWithLifecycle()
    val selectedTopic by viewModel.selectedTopic.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val journalEntries by viewModel.journalEntries.collectAsStateWithLifecycle()
    val prefilledPrompt by viewModel.prefilledJournalPrompt.collectAsStateWithLifecycle()
    val sharedReflections by viewModel.sharedReflections.collectAsStateWithLifecycle()
    val reportedPostIds by viewModel.reportedPostIds.collectAsStateWithLifecycle()
    val sharedRoomMessages by viewModel.sharedRoomMessages.collectAsStateWithLifecycle()
    val onlineUsers by viewModel.onlineUsers.collectAsStateWithLifecycle()
    val sharedRoomStatus by viewModel.sharedRoomStatus.collectAsStateWithLifecycle()
    val sharedRoomError by viewModel.sharedRoomError.collectAsStateWithLifecycle()
    val isPostingShared by viewModel.isPostingShared.collectAsStateWithLifecycle()
    val activeLesson by viewModel.activeLesson.collectAsStateWithLifecycle()
    val communityPrinciples by viewModel.communityPrinciples.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.adminUnlocked.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.setAppForeground(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.setAppForeground(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.setAppForeground(false)
        }
    }

    val reduceMotion = rememberReduceMotion()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSplash by remember { mutableStateOf(true) }
    var activeLegalPage by remember { mutableStateOf<LegalInfoPage?>(null) }
    var showAdminGate by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }

    // Door transition coordination
    var doorTrigger by remember { mutableIntStateOf(0) }
    var isSplashDoor by remember { mutableStateOf(false) }
    var pendingTab by remember { mutableStateOf<InnerRoomTab?>(null) }
    var roomEnterKey by remember { mutableIntStateOf(0) }
    var isDoorAnimating by remember { mutableStateOf(false) }

    fun enterFromSplash(fromUserTap: Boolean) {
        if (!showSplash) return
        if (fromUserTap) {
            viewModel.unlockAudio()
            viewModel.playSplashEnterSound()
        }
        isSplashDoor = true
        isDoorAnimating = true
        pendingTab = null
        showSplash = false
        roomEnterKey += 1
        doorTrigger += 1
    }

    fun navigateWithDoorTransition(targetTab: InnerRoomTab, userInitiated: Boolean = true) {
        if (userInitiated) {
            viewModel.unlockAudio()
        }
        val leavingLegal = activeLegalPage != null
        activeLegalPage = null
        if (targetTab == currentTab && !leavingLegal) return
        if (isDoorAnimating) {
            viewModel.selectTab(targetTab)
            roomEnterKey += 1
            return
        }
        isSplashDoor = false
        isDoorAnimating = true
        pendingTab = targetTab
        if (userInitiated) {
            viewModel.playRoomTransitionSound(targetTab)
        }
        doorTrigger += 1
    }

    LaunchedEffect(Unit) {
        delay(2500L)
        if (showSplash) {
            enterFromSplash(fromUserTap = false)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = !showSplash && activeLegalPage == null && currentTab != InnerRoomTab.TODAY) {
        navigateWithDoorTransition(InnerRoomTab.TODAY, userInitiated = true)
    }

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(EditorialBg),
                containerColor = EditorialBg,
                topBar = {
                    SanctuaryTopHeader(
                        soundEnabled = soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        onHeaderLogoLongPress = {
                            if (isAdminUnlocked) showAdminPanel = true else showAdminGate = true
                        }
                    )
                },
                bottomBar = {
                    SanctuaryBottomNav(
                        currentTab = currentTab,
                        onSelectTab = { tab ->
                            navigateWithDoorTransition(tab, userInitiated = true)
                        }
                    )
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = EditorialSurface,
                            contentColor = WarmWhite,
                            actionColor = EditorialOrange,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(EditorialBg)
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxWidth()
                    ) {
                        val legalPage = activeLegalPage
                        if (legalPage != null) {
                            LegalInfoScreen(
                                page = legalPage,
                                communityPrinciples = communityPrinciples,
                                onBack = { activeLegalPage = null },
                                onShowMessage = viewModel::emitMessage
                            )
                        } else {
                            RoomEntranceContainer(
                                tab = currentTab,
                                enterKey = roomEnterKey
                            ) {
                                when (currentTab) {
                                    InnerRoomTab.TODAY -> TodayScreen(
                                        selectedFeeling = selectedFeeling,
                                        gratitudeDraftText = gratitudeDraftText,
                                        draftPhotoUri = draftPhotoUri,
                                        gratitudeMoments = gratitudeMoments,
                                        onSelectFeeling = viewModel::selectFeeling,
                                        onUpdateGratitudeText = viewModel::updateGratitudeText,
                                        onSetDraftPhotoUri = viewModel::setDraftPhotoUri,
                                        onSaveMoment = viewModel::saveTodayMoment,
                                        onDeleteMoment = viewModel::deleteGratitudeMoment,
                                        onReflectInJournal = { prompt ->
                                            viewModel.unlockAudio()
                                            viewModel.openJournalWithPrompt(prompt, switchTab = false)
                                            navigateWithDoorTransition(InnerRoomTab.JOURNAL, userInitiated = true)
                                        },
                                        onShowMessage = viewModel::emitMessage,
                                        activeLesson = activeLesson
                                    )

                                    InnerRoomTab.EXPLORE -> ExploreScreen(
                                        books = filteredBooks,
                                        savedBookIds = savedBookIds,
                                        selectedTopic = selectedTopic,
                                        searchQuery = searchQuery,
                                        onSelectTopic = viewModel::selectTopic,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onToggleSaveBook = viewModel::toggleSavedBook,
                                        onShowMessage = viewModel::emitMessage
                                    )

                                    InnerRoomTab.JOURNAL -> JournalScreen(
                                        entries = journalEntries,
                                        prefilledPrompt = prefilledPrompt,
                                        onConsumePrefilledPrompt = viewModel::clearPrefilledPrompt,
                                        onSaveEntry = viewModel::saveJournalEntry,
                                        onDeleteEntry = viewModel::deleteJournalEntry
                                    )

                                    InnerRoomTab.SHARED -> SharedRoomScreen(
                                        currentUserId = viewModel.currentUserId,
                                        userName = userName,
                                        messages = sharedRoomMessages,
                                        onlineUsers = onlineUsers,
                                        connectionStatus = sharedRoomStatus,
                                        errorMessage = sharedRoomError,
                                        isPosting = isPostingShared,
                                        savedIdeas = sharedReflections,
                                        reportedPostIds = reportedPostIds,
                                        isAdminUnlocked = isAdminUnlocked,
                                        onPostMessage = viewModel::postSharedRoomMessage,
                                        onDeleteMessage = viewModel::deleteSharedRoomMessage,
                                        onMarkPostReported = viewModel::markPostReported,
                                        onSaveIdeaFromLive = viewModel::saveIdeaFromLive,
                                        onDeleteSavedIdea = viewModel::deleteSharedReflection
                                    )

                                    InnerRoomTab.MY_ROOM -> MyRoomScreen(
                                        savedBooks = savedBooks,
                                        gratitudeMoments = gratitudeMoments,
                                        journalEntries = journalEntries,
                                        savedIdeas = sharedReflections,
                                        isAdminUnlocked = isAdminUnlocked,
                                        userName = userName,
                                        onUpdateUserName = viewModel::updateUserName,
                                        soundEnabled = soundEnabled,
                                        onToggleSound = viewModel::toggleSound,
                                        onRemoveBook = viewModel::removeSavedBook,
                                        onDeleteSavedIdea = viewModel::deleteSharedReflection,
                                        onNavigateToTab = { tab ->
                                            navigateWithDoorTransition(tab, userInitiated = true)
                                        },
                                        onExportJson = viewModel::buildLocalExportJson,
                                        onDeleteAllData = viewModel::deleteAllLocalData,
                                        onOpenLegalPage = { activeLegalPage = it },
                                        onVersionFiveTap = {
                                            if (isAdminUnlocked) showAdminPanel = true else showAdminGate = true
                                        },
                                        onOpenAdminPanel = { showAdminPanel = true },
                                        onShowMessage = viewModel::emitMessage
                                    )
                                }
                            }
                        }
                    }
                }
            }

            DoorTransitionOverlay(
                triggerCount = doorTrigger,
                isSplashEnter = isSplashDoor,
                onMidpointSwap = {
                    val target = pendingTab
                    if (target != null) {
                        viewModel.selectTab(target)
                        roomEnterKey += 1
                        pendingTab = null
                    }
                },
                onFinished = {
                    isDoorAnimating = false
                }
            )

            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut(animationSpec = tween(durationMillis = 280))
            ) {
                SanctuarySplashScreen(
                    onEnterClick = { enterFromSplash(fromUserTap = true) }
                )
            }
        }
    }

    if (showAdminGate) {
        AdminAccessGateDialog(
            onDismiss = { showAdminGate = false },
            onUnlocked = {
                showAdminGate = false
                viewModel.setAdminUnlocked(true)
                showAdminPanel = true
                viewModel.emitMessage("Owner Admin Mode unlocked for this session.")
            }
        )
    }

    if (showAdminPanel && isAdminUnlocked) {
        AdminPanelDialog(
            currentLesson = activeLesson,
            currentPrinciples = communityPrinciples,
            reportedPostIds = reportedPostIds,
            onSaveTodayOverride = viewModel::saveTodayOverrideLocal,
            onSavePrinciples = viewModel::savePrinciplesLocal,
            onUnhidePost = viewModel::unhidePost,
            onLogoutAdmin = {
                viewModel.setAdminUnlocked(false)
                viewModel.emitMessage("Logged out of Admin Mode.")
            },
            onDismiss = { showAdminPanel = false },
            onShowMessage = viewModel::emitMessage
        )
    }
}
