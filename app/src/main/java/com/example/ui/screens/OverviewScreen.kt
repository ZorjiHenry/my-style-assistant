package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AtelierCatalog
import com.example.data.parseCommaList
import com.example.ui.AtelierTab
import com.example.ui.AtelierUiState
import com.example.ui.components.AtelierOutlinedButton
import com.example.ui.components.AtelierPaletteSwatch
import com.example.ui.components.AtelierRule
import com.example.ui.components.EditorialCard
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.LocalDrawableImage
import com.example.ui.components.NoticeBanner
import com.example.ui.theme.AtelierGold
import com.example.ui.theme.AtelierIvory
import com.example.ui.theme.AtelierLine
import com.example.ui.theme.AtelierMuted
import com.example.ui.theme.AtelierObsidian
import com.example.ui.theme.AtelierPanel
import com.example.ui.theme.CormorantGaramondFontFamily

@Composable
fun OverviewScreen(
    uiState: AtelierUiState,
    onNavigateTab: (AtelierTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeStyles = parseCommaList(uiState.styleDna.selectedStyles)
    val directionHeadline = if (activeStyles.isNotEmpty()) {
        activeStyles.take(2).joinToString(". ") + "."
    } else {
        "Minimal luxury. Cinematic restraint."
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Banner with Bespoke Atelier Photography
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10.5f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(AtelierPanel)
                ) {
                    LocalDrawableImage(
                        resId = R.drawable.img_atelier_hero_1798199406881,
                        contentDescription = "Tailored charcoal wool blazer and espresso leather detail in dimly lit atelier",
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        AtelierObsidian.copy(alpha = 0.25f),
                                        AtelierObsidian.copy(alpha = 0.55f),
                                        AtelierObsidian.copy(alpha = 0.96f)
                                    )
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        AtelierObsidian.copy(alpha = 0.85f),
                                        AtelierObsidian.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        EyebrowLabel(text = stringResource(R.string.hero_eyebrow))
                        Text(
                            text = stringResource(R.string.hero_title_line1),
                            style = MaterialTheme.typography.displayMedium,
                            color = AtelierIvory
                        )
                        Text(
                            text = stringResource(R.string.hero_title_line2),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = CormorantGaramondFontFamily,
                                fontStyle = FontStyle.Italic
                            ),
                            color = AtelierGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = AtelierIvory.copy(alpha = 0.82f),
                            maxLines = 2
                        )
                    }
                }
            }

            // Profile Snapshot Row (3 interactive counters)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SnapshotStatTile(
                        count = uiState.inspirations.size,
                        label = "References",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_references_tile"),
                        onClick = { onNavigateTab(AtelierTab.INSPIRATION) }
                    )
                    SnapshotStatTile(
                        count = uiState.wardrobe.size,
                        label = "Wardrobe",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_wardrobe_tile"),
                        onClick = { onNavigateTab(AtelierTab.WARDROBE) }
                    )
                    SnapshotStatTile(
                        count = uiState.lookbook.size,
                        label = "Saved looks",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_looks_tile"),
                        onClick = { onNavigateTab(AtelierTab.LOOKBOOK) }
                    )
                }
            }

            // Current Direction & Signature Swatches
            item {
                EditorialCard {
                    EyebrowLabel(text = "Your current direction")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = directionHeadline,
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "A foundation of tailored silhouettes, tactile fabrics, deep neutrals and understated details. Inspired by refined Hollywood menswear rather than trend-led streetwear.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierMuted
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    // 3x2 Swatch Grid matching the Atelier signature palette
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AtelierCatalog.paletteSwatches.chunked(3).forEach { rowSwatches ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSwatches.forEach { swatch ->
                                    AtelierPaletteSwatch(
                                        spec = swatch,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Style Principles
            item {
                EditorialCard {
                    EyebrowLabel(text = "Style principles")
                    Spacer(modifier = Modifier.height(12.dp))
                    AtelierCatalog.stylePrinciples.forEachIndexed { idx, (number, principle) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = number,
                                style = MaterialTheme.typography.labelLarge,
                                color = AtelierGold
                            )
                            Text(
                                text = principle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AtelierIvory
                            )
                        }
                        if (idx < AtelierCatalog.stylePrinciples.lastIndex) {
                            AtelierRule()
                        }
                    }
                }
            }

            // Working Budget & Profile Edit CTA
            item {
                EditorialCard {
                    EyebrowLabel(text = "Working budget")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = uiState.styleDna.budget.ifBlank { "₹2,000–₹3,000 per outfit" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Prioritise fit and versatile pieces; invest selectively in shoes, outerwear and tailoring.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierMuted
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AtelierOutlinedButton(
                            text = "Edit style profile",
                            icon = Icons.Outlined.Edit,
                            onClick = { onNavigateTab(AtelierTab.DNA) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("overview_edit_dna_button")
                        )
                        AtelierOutlinedButton(
                            text = "Open Director",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentColor = AtelierGold,
                            borderColor = AtelierGold.copy(alpha = 0.5f),
                            onClick = { onNavigateTab(AtelierTab.DIRECTOR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("overview_open_director_button")
                        )
                    }
                }
            }

            // Local-First Notice
            item {
                NoticeBanner(text = stringResource(R.string.local_storage_notice))
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun SnapshotStatTile(
    count: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = AtelierPanel,
        border = BorderStroke(1.dp, AtelierLine)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.displaySmall,
                    color = AtelierGold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open $label",
                    tint = AtelierMuted.copy(alpha = 0.6f),
                    modifier = Modifier.height(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = AtelierMuted,
                maxLines = 1
            )
        }
    }
}
