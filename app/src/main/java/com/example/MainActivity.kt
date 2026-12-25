package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Skateboarding
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Skateboarding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TricksScreen
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AcidLimeContainer
import com.example.ui.theme.AsphaltNight
import com.example.ui.theme.ConcreteSurface
import com.example.ui.theme.GiroFlipTheme
import com.example.ui.theme.SmokeMuted
import com.example.viewmodel.GameViewModel

private enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    PLAY(
        labelRes = R.string.nav_play,
        selectedIcon = Icons.Filled.Skateboarding,
        unselectedIcon = Icons.Outlined.Skateboarding,
        testTag = "nav_play"
    ),
    TRICKS(
        labelRes = R.string.nav_tricks,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tricks"
    ),
    STATS(
        labelRes = R.string.nav_stats,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_stats"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            GiroFlipTheme {
                GiroFlipApp()
            }
        }
    }
}

@Composable
private fun GiroFlipApp(
    gameViewModel: GameViewModel = viewModel()
) {
    val state by gameViewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.PLAY) }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> gameViewModel.onResume()
                Lifecycle.Event.ON_PAUSE -> gameViewModel.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(currentTab) {
        gameViewModel.setOnPlayTab(currentTab == AppTab.PLAY)
    }

    if (currentTab != AppTab.PLAY) {
        BackHandler {
            currentTab = AppTab.PLAY
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = ConcreteSurface,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = stringResource(tab.labelRes)
                                )
                            },
                            label = { Text(stringResource(tab.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = AcidLime,
                                selectedTextColor = AcidLime,
                                indicatorColor = AcidLimeContainer,
                                unselectedIconColor = SmokeMuted,
                                unselectedTextColor = SmokeMuted
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    TabContent(
                        currentTab = currentTab,
                        state = state,
                        gameViewModel = gameViewModel,
                        onNavigateToPlay = { currentTab = AppTab.PLAY }
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = AsphaltNight,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    NavigationBar(
                        containerColor = ConcreteSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = AcidLime,
                                    selectedTextColor = AcidLime,
                                    indicatorColor = AcidLimeContainer,
                                    unselectedIconColor = SmokeMuted,
                                    unselectedTextColor = SmokeMuted
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    TabContent(
                        currentTab = currentTab,
                        state = state,
                        gameViewModel = gameViewModel,
                        onNavigateToPlay = { currentTab = AppTab.PLAY }
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    currentTab: AppTab,
    state: com.example.viewmodel.GameUiState,
    gameViewModel: GameViewModel,
    onNavigateToPlay: () -> Unit
) {
    when (currentTab) {
        AppTab.PLAY -> PlayScreen(
            state = state,
            onToggleSound = gameViewModel::toggleSound,
            onToggleSafetyMode = gameViewModel::toggleSafetyMode,
            onCalibrate = gameViewModel::calibrateNeutral,
            onRestartRun = gameViewModel::restartRun,
            onSimulateTrick = gameViewModel::simulateTrick,
            onSimulateRandom = gameViewModel::simulateRandomTrick,
            onSimulateBail = gameViewModel::simulateBail,
            onDismissSafetyDialog = gameViewModel::dismissSafetyDialog
        )

        AppTab.TRICKS -> TricksScreen(
            stats = state.stats,
            isSafetyMode = state.isSafetyMode,
            onTryTrickInSafety = { trick ->
                onNavigateToPlay()
                gameViewModel.simulateTrick(trick)
            }
        )

        AppTab.STATS -> StatsScreen(
            stats = state.stats,
            onToggleSound = gameViewModel::toggleSound,
            onToggleHaptics = gameViewModel::toggleHaptics,
            onChangeSensitivity = gameViewModel::setSensitivity,
            onResetRecords = gameViewModel::resetRecords
        )
    }
}
