package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.TempleBuddhist
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.TempleBuddhist
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.WorkspacePremium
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppTab
import com.example.ui.QemerViewModel
import com.example.ui.screens.CraftScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.ShrineScreen
import com.example.ui.screens.StampsScreen
import com.example.ui.theme.BasaltDeep
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.QemerTheme
import kotlinx.coroutines.delay

private data class NavDestination(
    val tab: AppTab,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
)

private val destinations = listOf(
    NavDestination(AppTab.PLAY, "Play", Icons.Filled.GridView, Icons.Outlined.GridView),
    NavDestination(AppTab.SHRINE, "Shrine", Icons.Filled.TempleBuddhist, Icons.Outlined.TempleBuddhist),
    NavDestination(AppTab.STAMPS, "Stamps", Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium),
    NavDestination(AppTab.CRAFT, "Craft", Icons.Filled.Tune, Icons.Outlined.Tune),
)

class MainActivity : ComponentActivity() {
    private val viewModel: QemerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QemerTheme {
                QemerAppHost(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun QemerAppHost(viewModel: QemerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2_400L)
            viewModel.dismissToast()
        }
    }

    if (uiState.showLanding) {
        LandingScreen(
            progress = progress,
            onStartClick = viewModel::startJourney,
        )
        return
    }

    BackHandler {
        if (uiState.selectedTab != AppTab.PLAY) {
            viewModel.selectTab(AppTab.PLAY)
        } else {
            viewModel.returnToLanding()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(BasaltVoid)) {
        val useRail = maxWidth >= 700.dp

        val mainContent: @Composable (Modifier) -> Unit = { contentMod ->
            Box(modifier = contentMod.fillMaxSize()) {
                when (uiState.selectedTab) {
                    AppTab.PLAY -> GameScreen(
                        session = uiState.session,
                        progress = progress,
                        onTileClick = viewModel::onTileTapped,
                        onReplayPattern = viewModel::replayPattern,
                        onRequestHint = viewModel::requestHint,
                        onNextBoard = viewModel::nextBoard,
                        onToggleAudio = viewModel::toggleAudio,
                    )
                    AppTab.SHRINE -> ShrineScreen(
                        progress = progress,
                        onLaunchChapter = viewModel::launchSpecificChapterLevel,
                    )
                    AppTab.STAMPS -> StampsScreen(
                        progress = progress,
                        history = history,
                    )
                    AppTab.CRAFT -> CraftScreen(
                        progress = progress,
                        onSelectSkin = viewModel::selectOrBuySkin,
                        onSelectPack = viewModel::selectOrBuySoundPack,
                        onPreviewPack = viewModel::previewSoundPack,
                        onToggleHighContrast = viewModel::toggleHighContrast,
                        onToggleRelaxedPacing = viewModel::toggleRelaxedPacing,
                        onToggleAssistCues = viewModel::toggleAssistCues,
                        onToggleLargeType = viewModel::toggleLargeType,
                        onToggleAudio = viewModel::toggleAudio,
                        onToggleHaptics = viewModel::toggleHaptics,
                        onResetJourney = viewModel::resetJourneyToLevelOne,
                    )
                }

                // Floating celebratory toast banner
                AnimatedVisibility(
                    visible = uiState.toastMessage != null,
                    enter = fadeIn() + slideInVertically { -it },
                    exit = fadeOut() + slideOutVertically { -it },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(BasaltDeep.copy(alpha = 0.96f))
                            .border(1.dp, BrassGold.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 18.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = uiState.toastMessage.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = BrassBright,
                        )
                    }
                }
            }
        }

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = BasaltDeep,
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    destinations.forEach { dest ->
                        val selected = uiState.selectedTab == dest.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.activeIcon else dest.inactiveIcon,
                                    contentDescription = dest.label,
                                )
                            },
                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = BrassBright,
                                selectedTextColor = BrassBright,
                                indicatorColor = BasaltSurface,
                                unselectedIconColor = ParchmentMuted,
                                unselectedTextColor = ParchmentMuted,
                            ),
                            modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                        )
                    }
                }
                mainContent(Modifier.weight(1f))
            }
        } else {
            Scaffold(
                containerColor = BasaltVoid,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(
                        containerColor = BasaltDeep,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        destinations.forEach { dest ->
                            val selected = uiState.selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.activeIcon else dest.inactiveIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BrassBright,
                                    selectedTextColor = BrassBright,
                                    indicatorColor = BasaltSurface,
                                    unselectedIconColor = ParchmentMuted,
                                    unselectedTextColor = ParchmentMuted,
                                ),
                                modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}"),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                mainContent(Modifier.padding(innerPadding))
            }
        }
    }
}
