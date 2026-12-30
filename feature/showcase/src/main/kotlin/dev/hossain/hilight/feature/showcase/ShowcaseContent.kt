package dev.hossain.hilight.feature.showcase

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slack.circuit.codegen.annotations.CircuitInject
import dev.hossain.hilight.core.designsystem.component.ambientRadialScrim
import dev.hossain.hilight.core.designsystem.theme.DevicePreviews
import dev.hossain.hilight.core.designsystem.theme.HiLightTheme
import dev.hossain.hilight.core.designsystem.theme.ThemePreviews
import dev.hossain.hilight.core.highlight.ComposeHighlightInfo
import dev.hossain.hilight.core.highlight.theme.HiLightThemeRegistry
import dev.hossain.hilight.core.highlight.ui.CodeBlock
import dev.hossain.hilight.core.highlight.ui.StreamingCodeBlock
import dev.hossain.hilight.core.model.AppearanceSettings
import dev.hossain.hilight.core.screens.ShowcaseScreen
import dev.hossain.hilight.feature.showcase.model.ShowcaseSample
import dev.hossain.hilight.feature.showcase.model.ShowcaseSamples
import dev.zacsweers.metro.AppScope
import dev.hossain.hilight.core.designsystem.R as DesignR

private const val LIBRARY_DOCS_URL = "https://hossain-khan.github.io/android-compose-highlight/"
private val LIBRARY_VERSION = ComposeHighlightInfo.VERSION

@CircuitInject(ShowcaseScreen::class, AppScope::class)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShowcaseContent(
    state: ShowcaseState,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(state.userMessage) {
        val message = state.userMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            state.eventSink(ShowcaseEvent.DismissMessage)
        }
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection).testTag("showcase-screen"),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    painter = painterResource(DesignR.drawable.slideshow_24dp),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "Showcase",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { state.eventSink(ShowcaseEvent.NavigateUp) }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Navigate back",
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { state.eventSink(ShowcaseEvent.SetApiRecipesSheetVisible(true)) },
                                modifier = Modifier.testTag("showcase-api-recipes-action"),
                            ) {
                                Icon(
                                    painter = painterResource(DesignR.drawable.code_24dp),
                                    contentDescription = "API Recipes",
                                )
                            }
                        },
                        scrollBehavior = scrollBehavior,
                        colors =
                            TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                    )
                    PrimaryScrollableTabRow(
                        selectedTabIndex = state.selectedSection.ordinal,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        contentColor = MaterialTheme.colorScheme.primary,
                        edgePadding = 16.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ShowcaseSection.entries.forEach { section ->
                            Tab(
                                selected = state.selectedSection == section,
                                onClick = { state.eventSink(ShowcaseEvent.SelectSection(section)) },
                                text = {
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (state.selectedSection == section) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val targetSectionGlow =
            when (state.selectedSection) {
                ShowcaseSection.THEMES -> MaterialTheme.colorScheme.primary
                ShowcaseSection.LANGUAGES -> MaterialTheme.colorScheme.secondary
                ShowcaseSection.LINES -> MaterialTheme.colorScheme.primaryContainer
                ShowcaseSection.STREAMING -> MaterialTheme.colorScheme.tertiary
            }
        val sectionGlow by animateColorAsState(
            targetValue = targetSectionGlow,
            animationSpec = tween(durationMillis = 220),
            label = "ShowcaseSectionGlowColor",
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .ambientRadialScrim(color = sectionGlow),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Hero Card crediting compose-highlight
                    ShowcaseHeroCard(
                        onOpenLibDocs = { uriHandler.openUri(LIBRARY_DOCS_URL) },
                        onOpenApiRecipes = { state.eventSink(ShowcaseEvent.SetApiRecipesSheetVisible(true)) },
                    )

                    // Active Tab Content with directional animated transition
                    AnimatedContent(
                        targetState = state.selectedSection,
                        transitionSpec = {
                            if (targetState.ordinal > initialState.ordinal) {
                                (slideInHorizontally { width -> width / 3 } + fadeIn(animationSpec = tween(220)))
                                    .togetherWith(slideOutHorizontally { width -> -width / 3 } + fadeOut(animationSpec = tween(180)))
                            } else {
                                (slideInHorizontally { width -> -width / 3 } + fadeIn(animationSpec = tween(220)))
                                    .togetherWith(slideOutHorizontally { width -> width / 3 } + fadeOut(animationSpec = tween(180)))
                            }.using(SizeTransform(clip = false))
                        },
                        label = "ShowcaseSectionAnimation",
                    ) { section ->
                        when (section) {
                            ShowcaseSection.THEMES -> {
                                ThemeGallerySection(
                                    state = state,
                                )
                            }

                            ShowcaseSection.LANGUAGES -> {
                                LanguageMatrixSection(
                                    state = state,
                                )
                            }

                            ShowcaseSection.LINES -> {
                                LineHighlightSection(
                                    state = state,
                                )
                            }

                            ShowcaseSection.STREAMING -> {
                                StreamingReplaySection(
                                    state = state,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (state.isApiRecipesSheetVisible) {
        ShowcaseApiRecipesSheet(
            state = state,
            onDismiss = { state.eventSink(ShowcaseEvent.SetApiRecipesSheetVisible(false)) },
        )
    }
}

@ThemePreviews
@DevicePreviews
@Composable
private fun ShowcaseContentPreview() {
    HiLightTheme {
        ShowcaseContent(
            state =
                ShowcaseState(
                    selectedSection = ShowcaseSection.THEMES,
                    availableThemes = HiLightThemeRegistry.themes,
                    selectedThemeId = "tomorrow-night",
                    activeHighlightTheme = HiLightThemeRegistry.resolveOrDefault("tomorrow-night", isDark = true),
                    availableSamples = ShowcaseSamples.allSamples,
                    selectedSample = ShowcaseSamples.pythonSample,
                    appearanceSettings = AppearanceSettings.Default,
                    streamingCode = ShowcaseSamples.streamingSample.take(120),
                    isStreamingActive = true,
                    streamingSpeedMultiplier = 1.0f,
                    parseDurationMs = 18L,
                    isEngineWarmed = true,
                    eventSink = {},
                ),
        )
    }
}
