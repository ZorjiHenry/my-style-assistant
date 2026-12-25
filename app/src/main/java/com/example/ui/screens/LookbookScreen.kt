package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.example.data.AtelierCatalog
import com.example.data.LookbookEntryEntity
import com.example.ui.components.AtelierDropdownField
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.AtelierRule
import com.example.ui.components.AtelierTagChip
import com.example.ui.components.AtelierTextField
import com.example.ui.components.EditorialCard
import com.example.ui.components.EyebrowLabel
import com.example.ui.theme.AtelierCardInner
import com.example.ui.theme.AtelierDanger
import com.example.ui.theme.AtelierGold
import com.example.ui.theme.AtelierIvory
import com.example.ui.theme.AtelierLine
import com.example.ui.theme.AtelierMuted

@Composable
fun LookbookScreen(
    looks: List<LookbookEntryEntity>,
    selectedOccasion: String,
    onSelectOccasion: (String) -> Unit,
    onAddLook: (title: String, occasion: String, description: String, whyItWorks: String) -> Boolean,
    onRemoveLook: (LookbookEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var occasion by remember { mutableStateOf(AtelierCatalog.occasions.first()) }
    var description by remember { mutableStateOf("") }
    var whyItWorks by remember { mutableStateOf("") }

    val context = LocalContext.current
    val filterOptions = remember { listOf("All") + AtelierCatalog.occasions }
    val filteredLooks = remember(looks, selectedOccasion) {
        if (selectedOccasion == "All") looks else looks.filter { it.occasion == selectedOccasion }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                EditorialCard {
                    EyebrowLabel(text = "Curated archive")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Save a look",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    AtelierTextField(
                        label = "Look title",
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "The charcoal evening look"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AtelierDropdownField(
                        label = "Occasion",
                        selectedValue = occasion,
                        options = AtelierCatalog.occasions,
                        onSelected = { occasion = it }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AtelierTextField(
                        label = "Complete outfit",
                        value = description,
                        onValueChange = { description = it },
                        placeholder = "Top, trousers, shoes, outerwear, accessories and colour combination...",
                        singleLine = false,
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AtelierTextField(
                        label = "Why it works",
                        value = whyItWorks,
                        onValueChange = { whyItWorks = it },
                        placeholder = "Silhouette, colour harmony, mood, grooming...",
                        singleLine = false,
                        minLines = 2
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AtelierPrimaryButton(
                        text = "Save to lookbook",
                        icon = Icons.Rounded.BookmarkAdd,
                        onClick = {
                            if (onAddLook(title, occasion, description, whyItWorks)) {
                                title = ""
                                description = ""
                                whyItWorks = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_look_button")
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EyebrowLabel(
                        text = "Saved looks (${filteredLooks.size})",
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filterOptions) { filter ->
                            AtelierTagChip(
                                label = filter,
                                selected = selectedOccasion == filter,
                                onClick = { onSelectOccasion(filter) }
                            )
                        }
                    }
                }
            }

            if (filteredLooks.isEmpty()) {
                item {
                    EditorialCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Style,
                                contentDescription = null,
                                tint = AtelierGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Your saved outfits will appear here.",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AtelierIvory
                                )
                                Text(
                                    text = "Document winning combinations so dressing well becomes effortless.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AtelierMuted
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredLooks, key = { it.id }) { look ->
                    LookbookEntryCard(
                        look = look,
                        onShare = {
                            val shareText = buildString {
                                appendLine("${look.title} (${look.occasion})")
                                appendLine()
                                appendLine(look.description)
                                if (look.whyItWorks.isNotBlank()) {
                                    appendLine()
                                    append("Why it works: ${look.whyItWorks}")
                                }
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, look.title)
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Look"))
                        },
                        onDelete = { onRemoveLook(look) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun LookbookEntryCard(
    look: LookbookEntryEntity,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = AtelierCardInner,
        border = BorderStroke(1.dp, AtelierLine)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    EyebrowLabel(text = look.occasion)
                    Text(
                        text = look.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = AtelierIvory
                    )
                }
                Row {
                    IconButton(onClick = onShare) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share ${look.title}",
                            tint = AtelierMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete ${look.title}",
                            tint = AtelierDanger,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = look.description,
                style = MaterialTheme.typography.bodyMedium,
                color = AtelierMuted
            )
            if (look.whyItWorks.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                AtelierRule()
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = look.whyItWorks,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = AtelierIvory.copy(alpha = 0.8f)
                )
            }
        }
    }
}
