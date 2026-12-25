package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AtelierRule
import com.example.ui.screens.AiDirectorScreen
import com.example.ui.screens.InspirationScreen
import com.example.ui.screens.LookbookScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.StyleDnaScreen
import com.example.ui.screens.WardrobeScreen
import com.example.ui.theme.AtelierGold
import com.example.ui.theme.AtelierGoldContainer
import com.example.ui.theme.AtelierGoldDark
import com.example.ui.theme.AtelierIvory
import com.example.ui.theme.AtelierLine
import com.example.ui.theme.AtelierMuted
import com.example.ui.theme.AtelierObsidian
import com.example.ui.theme.AtelierPanel
import kotlinx.coroutines.flow.collectLatest

private fun AtelierTab.icon(selected: Boolean): ImageVector = when (this) {
    AtelierTab.OVERVIEW -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    AtelierTab.DNA -> if (selected) Icons.Filled.Palette else Icons.Outlined.Palette
    AtelierTab.INSPIRATION -> if (selected) Icons.Filled.PhotoLibrary else Icons.Outlined.PhotoLibrary
    AtelierTab.WARDROBE -> if (selected) Icons.Filled.Checkroom else Icons.Outlined.Checkroom
    AtelierTab.LOOKBOOK -> if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
    AtelierTab.DIRECTOR -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
}

@Composable
fun AtelierApp(viewModel: AtelierViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dnaSavedFlag by viewModel.dnaSavedFlag.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Return to Overview on Back from any secondary tab
    BackHandler(enabled = uiState.currentTab != AtelierTab.OVERVIEW) {
        viewModel.navigateBackToOverview()
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(AtelierObsidian),
        containerColor = AtelierObsidian,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = AtelierGoldContainer,
                    contentColor = AtelierIvory,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            val isWideScreen = maxWidth >= 600.dp

            if (isWideScreen) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = AtelierPanel,
                        contentColor = AtelierIvory,
                        header = {
                            Column(
                                modifier = Modifier.padding(vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "A",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = AtelierGold
                                )
                            }
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AtelierTab.entries.forEach { tab ->
                            val selected = uiState.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon(selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp)
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = AtelierGold,
                                    selectedTextColor = AtelierIvory,
                                    indicatorColor = AtelierGoldContainer,
                                    unselectedIconColor = AtelierMuted,
                                    unselectedTextColor = AtelierMuted
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(AtelierLine)
                    )

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        AtelierTopHeader(showBadge = true)
                        AtelierRule()
                        AtelierTabContent(
                            uiState = uiState,
                            dnaSavedFlag = dnaSavedFlag,
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    AtelierTopHeader(showBadge = false)
                    AtelierRule()
                    AtelierPillTabStrip(
                        currentTab = uiState.currentTab,
                        onSelectTab = viewModel::selectTab
                    )
                    AtelierRule()
                    AtelierTabContent(
                        uiState = uiState,
                        dnaSavedFlag = dnaSavedFlag,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AtelierTopHeader(showBadge: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = stringResource(R.string.brand_wordmark),
                style = MaterialTheme.typography.titleLarge,
                color = AtelierIvory
            )
            Text(
                text = stringResource(R.string.brand_submark),
                style = MaterialTheme.typography.labelSmall,
                color = AtelierMuted
            )
        }

        if (showBadge) {
            Text(
                text = stringResource(R.string.brand_badge).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = AtelierGold
            )
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AtelierGoldContainer,
                border = BorderStroke(1.dp, AtelierGold.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "LOCAL",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = AtelierGold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun AtelierPillTabStrip(
    currentTab: AtelierTab,
    onSelectTab: (AtelierTab) -> Unit
) {
    val listState = rememberLazyListState()
    val currentIndex = AtelierTab.entries.indexOf(currentTab)

    LaunchedEffect(currentIndex) {
        if (currentIndex >= 0) {
            listState.animateScrollToItem(currentIndex)
        }
    }

    LazyRow(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .background(AtelierObsidian),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(AtelierTab.entries) { tab ->
            val selected = tab == currentTab
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(30.dp))
                    .clickable { onSelectTab(tab) }
                    .testTag("tab_${tab.route}"),
                shape = RoundedCornerShape(30.dp),
                color = if (selected) AtelierIvory else AtelierObsidian,
                border = BorderStroke(1.dp, if (selected) AtelierIvory else AtelierLine)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = tab.icon(selected),
                        contentDescription = null,
                        tint = if (selected) AtelierGoldDark else AtelierMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        ),
                        color = if (selected) AtelierGoldDark else AtelierMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun AtelierTabContent(
    uiState: AtelierUiState,
    dnaSavedFlag: Boolean,
    viewModel: AtelierViewModel,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = uiState.currentTab,
        animationSpec = tween(220),
        modifier = modifier,
        label = "atelierTabCrossfade"
    ) { tab ->
        when (tab) {
            AtelierTab.OVERVIEW -> OverviewScreen(
                uiState = uiState,
                onNavigateTab = viewModel::selectTab
            )
            AtelierTab.DNA -> StyleDnaScreen(
                dna = uiState.styleDna,
                savedFlag = dnaSavedFlag,
                onClearSavedFlag = viewModel::clearDnaSavedFlag,
                onSaveDna = viewModel::saveStyleDna
            )
            AtelierTab.INSPIRATION -> InspirationScreen(
                inspirations = uiState.inspirations,
                stagedUris = uiState.stagedRefUris,
                isSaving = uiState.isSavingRefs,
                onStageUris = viewModel::stageInspirationUris,
                onRemoveStagedUri = viewModel::removeStagedUri,
                onCommitStaged = viewModel::commitStagedReferences,
                onRemoveInspiration = viewModel::removeInspiration
            )
            AtelierTab.WARDROBE -> WardrobeScreen(
                items = uiState.wardrobe,
                selectedCategory = uiState.selectedWardrobeCategory,
                onSelectCategory = viewModel::selectWardrobeCategory,
                onAddItem = viewModel::addWardrobeItem,
                onRemoveItem = viewModel::removeWardrobeItem
            )
            AtelierTab.LOOKBOOK -> LookbookScreen(
                looks = uiState.lookbook,
                selectedOccasion = uiState.selectedLookbookOccasion,
                onSelectOccasion = viewModel::selectLookbookOccasion,
                onAddLook = viewModel::addLookbookEntry,
                onRemoveLook = viewModel::removeLookbookEntry
            )
            AtelierTab.DIRECTOR -> AiDirectorScreen(
                uiState = uiState,
                onTaskChanged = viewModel::updateDirectorTask,
                onContextChanged = viewModel::updateDirectorContext,
                onPhotoChanged = viewModel::updateDirectorPhoto,
                onBriefChanged = viewModel::updateGeneratedBrief,
                onGenerateBrief = viewModel::generateStylistBrief,
                onRunConsultation = viewModel::runStylistConsultation,
                onNotify = viewModel::showToast
            )
        }
    }
}
