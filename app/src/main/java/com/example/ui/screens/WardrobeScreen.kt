package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Add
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AtelierCatalog
import com.example.data.WardrobeItemEntity
import com.example.ui.components.AtelierDropdownField
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.AtelierTagChip
import com.example.ui.components.AtelierTextField
import com.example.ui.components.EditorialCard
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.LocalDrawableImage
import com.example.ui.theme.AtelierCardInner
import com.example.ui.theme.AtelierDanger
import com.example.ui.theme.AtelierIvory
import com.example.ui.theme.AtelierLine
import com.example.ui.theme.AtelierMuted
import com.example.ui.theme.AtelierWhiteHairline

@Composable
fun WardrobeScreen(
    items: List<WardrobeItemEntity>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    onAddItem: (name: String, category: String, colorName: String, notes: String) -> Boolean,
    onRemoveItem: (WardrobeItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AtelierCatalog.wardrobeCategories.first()) }
    var colorName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val filterOptions = remember { listOf("All") + AtelierCatalog.wardrobeCategories }
    val filteredItems = remember(items, selectedCategory) {
        if (selectedCategory == "All") items else items.filter { it.category == selectedCategory }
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
                    EyebrowLabel(text = "Personal inventory")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Wardrobe inventory",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Add pieces you already own so outfit suggestions prioritize your real wardrobe.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierMuted
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AtelierTextField(
                        label = "Item name",
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "e.g. charcoal straight-fit trousers"
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AtelierDropdownField(
                            label = "Category",
                            selectedValue = category,
                            options = AtelierCatalog.wardrobeCategories,
                            onSelected = { category = it },
                            modifier = Modifier.weight(1f)
                        )
                        AtelierTextField(
                            label = "Colour",
                            value = colorName,
                            onValueChange = { colorName = it },
                            placeholder = "e.g. charcoal",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    AtelierTextField(
                        label = "Notes",
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Fit, fabric, condition..."
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AtelierPrimaryButton(
                        text = "Add wardrobe item",
                        icon = Icons.Rounded.Add,
                        onClick = {
                            if (onAddItem(name, category, colorName, notes)) {
                                name = ""
                                colorName = ""
                                notes = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_wardrobe_button")
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EyebrowLabel(
                        text = "Your pieces (${filteredItems.size})",
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filterOptions) { filter ->
                            AtelierTagChip(
                                label = filter,
                                selected = selectedCategory == filter,
                                onClick = { onSelectCategory(filter) }
                            )
                        }
                    }
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    EditorialCard {
                        LocalDrawableImage(
                            resId = R.drawable.img_wardrobe_empty_1798199406705,
                            contentDescription = "Minimalist menswear capsule wardrobe hanging on dark walnut hangers",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (selectedCategory == "All") {
                                "Your wardrobe archive is empty"
                            } else {
                                "No $selectedCategory pieces yet"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = AtelierIvory
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Start by adding your go-to trousers, shirts, and shoes to unlock sharper outfit briefs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AtelierMuted
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    WardrobeItemCard(
                        item = item,
                        onRemove = { onRemoveItem(item) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun WardrobeItemCard(
    item: WardrobeItemEntity,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = AtelierCardInner,
        border = BorderStroke(1.dp, AtelierLine)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AtelierCatalog.colorForName(item.colorName))
                    .border(1.dp, AtelierWhiteHairline, CircleShape)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = AtelierIvory
                )
                Text(
                    text = buildString {
                        append(item.category)
                        if (item.colorName.isNotBlank()) {
                            append(" · ")
                            append(item.colorName)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = AtelierMuted
                )
                if (item.notes.isNotBlank()) {
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = AtelierMuted.copy(alpha = 0.85f)
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Remove ${item.name}",
                    tint = AtelierDanger,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
