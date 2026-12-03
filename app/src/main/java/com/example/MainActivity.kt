package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.AcasToolsScreen
import com.example.ui.AnalysisStudioScreen
import com.example.ui.EnginesModelsScreen
import com.example.ui.LiveArenaScreen
import com.example.ui.OnboardingScreen
import com.example.ui.components.AmbientObsidianBackdrop
import com.example.ui.components.FloatingGlassDock
import com.example.ui.components.GlassDockItem
import com.example.ui.components.NeumorphicIconButton
import com.example.ui.theme.AcasFontChoice
import com.example.ui.theme.AcasI18n
import com.example.ui.theme.AcasMobileTheme
import com.example.ui.theme.LocalAcasTheme
import com.example.ui.theme.appThemeById
import com.example.viewmodel.AcasMainViewModel

object AcasRoutes {
    const val LIVE_ARENA = "live_arena"
    const val ANALYSIS_STUDIO = "analysis_studio"
    const val ENGINES_MODELS = "engines_models"
    const val ACAS_TOOLS = "acas_tools"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: AcasMainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val fontChoice = AcasFontChoice.fromId(settings.selectedFontId)
            val activePalette = appThemeById(settings.selectedAppThemeId)

            LaunchedEffect(activePalette.isDark) {
                val style = if (activePalette.isDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            AcasMobileTheme(
                appThemeId = settings.selectedAppThemeId,
                fontChoice = fontChoice
            ) {
                AmbientObsidianBackdrop {
                    if (!settings.fairPlayAccepted) {
                        OnboardingScreen(
                            onAcceptAndEnter = { viewModel.acceptFairPlay() }
                        )
                    } else {
                        AcasMainShell(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun AcasMainShell(viewModel: AcasMainViewModel) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val banner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isFullscreen by viewModel.isFullscreen.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val locale = AcasI18n.bundleFor(settings.selectedLocaleCode)
    val theme = LocalAcasTheme.current

    LaunchedEffect(banner) {
        if (!banner.isNullOrBlank()) {
            snackbarHostState.showSnackbar(banner!!)
            viewModel.clearBanner()
        }
    }

    val destinations = listOf(
        GlassDockItem(
            route = AcasRoutes.LIVE_ARENA,
            label = locale.liveTab,
            selectedIcon = Icons.Filled.Language,
            unselectedIcon = Icons.Outlined.Language,
            testTag = "nav_tab_live"
        ),
        GlassDockItem(
            route = AcasRoutes.ANALYSIS_STUDIO,
            label = locale.boardTab,
            selectedIcon = Icons.Filled.GridView,
            unselectedIcon = Icons.Outlined.GridView,
            testTag = "nav_tab_board"
        ),
        GlassDockItem(
            route = AcasRoutes.ENGINES_MODELS,
            label = locale.enginesTab,
            selectedIcon = Icons.Filled.Memory,
            unselectedIcon = Icons.Outlined.Memory,
            testTag = "nav_tab_engines"
        ),
        GlassDockItem(
            route = AcasRoutes.ACAS_TOOLS,
            label = "Settings",
            selectedIcon = Icons.Filled.Tune,
            unselectedIcon = Icons.Outlined.Tune,
            testTag = "nav_tab_tools"
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: AcasRoutes.LIVE_ARENA

    fun navigateTo(route: String) {
        viewModel.setFullscreen(false)
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = theme.surfaceHigh.copy(alpha = 0.94f),
                        contentColor = theme.textPrimary,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .border(
                                1.dp,
                                Brush.linearGradient(listOf(theme.glassSpecularTop, theme.glassSpecularBottom)),
                                RoundedCornerShape(18.dp)
                            )
                    )
                }
            },
            bottomBar = {
                if (!useRail && !isFullscreen) {
                    FloatingGlassDock(
                        items = destinations,
                        currentRoute = currentRoute,
                        onSelect = { navigateTo(it) }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                if (useRail && !isFullscreen) {
                    val railShape = RoundedCornerShape(26.dp)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        modifier = Modifier
                            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp)
                            .fillMaxHeight()
                            .width(76.dp)
                            .clip(railShape)
                            .background(Brush.verticalGradient(listOf(theme.glassDockTop, theme.glassDockBottom)))
                            .border(
                                1.dp,
                                Brush.linearGradient(listOf(theme.glassSpecularTop, theme.glassSpecularBottom)),
                                railShape
                            )
                            .padding(vertical = 14.dp)
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NeumorphicIconButton(
                                icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                active = selected,
                                activeAccent = theme.accentBright,
                                tint = theme.textSecondary,
                                onClick = { navigateTo(dest.route) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = AcasRoutes.LIVE_ARENA,
                        enterTransition = { fadeIn(tween(150)) },
                        exitTransition = { fadeOut(tween(110)) }
                    ) {
                        composable(AcasRoutes.LIVE_ARENA) {
                            LiveArenaScreen(
                                viewModel = viewModel,
                                locale = locale,
                                onOpenInStudio = { navigateTo(AcasRoutes.ANALYSIS_STUDIO) }
                            )
                        }
                        composable(AcasRoutes.ANALYSIS_STUDIO) {
                            AnalysisStudioScreen(
                                viewModel = viewModel,
                                locale = locale
                            )
                        }
                        composable(AcasRoutes.ENGINES_MODELS) {
                            EnginesModelsScreen(viewModel = viewModel)
                        }
                        composable(AcasRoutes.ACAS_TOOLS) {
                            AcasToolsScreen(
                                viewModel = viewModel,
                                onOpenLoadedPositionInStudio = { navigateTo(AcasRoutes.ANALYSIS_STUDIO) }
                            )
                        }
                    }
                }
            }
        }
    }
}
