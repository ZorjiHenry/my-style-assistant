package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AtelierCatalog
import com.example.data.StyleDnaEntity
import com.example.data.parseCommaList
import com.example.ui.components.AtelierDropdownField
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.AtelierTagChip
import com.example.ui.components.AtelierTextField
import com.example.ui.components.EditorialCard
import com.example.ui.components.EyebrowLabel
import com.example.ui.theme.AtelierGold
import com.example.ui.theme.AtelierIvory
import com.example.ui.theme.AtelierMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleDnaScreen(
    dna: StyleDnaEntity,
    savedFlag: Boolean,
    onClearSavedFlag: () -> Unit,
    onSaveDna: (StyleDnaEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStyles by remember(dna.updatedAt) { mutableStateOf(parseCommaList(dna.selectedStyles)) }
    var selectedColors by remember(dna.updatedAt) { mutableStateOf(parseCommaList(dna.selectedColors)) }
    var silhouette by remember(dna.updatedAt) { mutableStateOf(dna.silhouette) }
    var details by remember(dna.updatedAt) { mutableStateOf(dna.details) }
    var influences by remember(dna.updatedAt) { mutableStateOf(dna.influences) }
    var budget by remember(dna.updatedAt) { mutableStateOf(dna.budget) }
    var typicalUse by remember(dna.updatedAt) { mutableStateOf(dna.typicalUse) }
    var build by remember(dna.updatedAt) { mutableStateOf(dna.build) }
    var fitNotes by remember(dna.updatedAt) { mutableStateOf(dna.fitNotes) }
    var grooming by remember(dna.updatedAt) { mutableStateOf(dna.grooming) }

    LaunchedEffect(savedFlag) {
        if (savedFlag) {
            onClearSavedFlag()
        }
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
                    EyebrowLabel(text = "Aesthetic identity")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Define your Style DNA",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select what genuinely appeals to you. Update this as your taste evolves.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierMuted
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "Your style influences",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtelierMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AtelierCatalog.styleOptions.forEach { option ->
                            val isSelected = option in selectedStyles
                            AtelierTagChip(
                                label = option,
                                selected = isSelected,
                                onClick = {
                                    selectedStyles = if (isSelected) selectedStyles - option else selectedStyles + option
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Preferred colour direction",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtelierMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AtelierCatalog.colorOptions.forEach { colorName ->
                            val isSelected = colorName in selectedColors
                            AtelierTagChip(
                                label = colorName,
                                selected = isSelected,
                                leadingDotColor = AtelierCatalog.colorForName(colorName),
                                onClick = {
                                    selectedColors = if (isSelected) selectedColors - colorName else selectedColors + colorName
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    AtelierDropdownField(
                        label = "Silhouette",
                        selectedValue = silhouette,
                        options = AtelierCatalog.silhouetteOptions,
                        onSelected = { silhouette = it }
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierTextField(
                        label = "Favourite details and fabrics",
                        value = details,
                        onValueChange = { details = it },
                        placeholder = "e.g. suede, merino knit, wool coats, open collars, minimal watches...",
                        singleLine = false,
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierTextField(
                        label = "Style references / actors / films",
                        value = influences,
                        onValueChange = { influences = it },
                        placeholder = "Actors, characters, films or designers whose styling you admire.",
                        singleLine = false,
                        minLines = 3
                    )
                }
            }

            item {
                EditorialCard {
                    EyebrowLabel(text = "Practical parameters")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your practical profile",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AtelierTextField(
                        label = "Outfit budget",
                        value = budget,
                        onValueChange = { budget = it },
                        placeholder = "₹2,000–₹3,000 per outfit"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierTextField(
                        label = "Typical use",
                        value = typicalUse,
                        onValueChange = { typicalUse = it },
                        placeholder = "College, everyday and occasions"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierDropdownField(
                        label = "Body build",
                        selectedValue = build,
                        options = AtelierCatalog.buildOptions,
                        onSelected = { build = it }
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierTextField(
                        label = "Fit preferences / sizing notes",
                        value = fitNotes,
                        onValueChange = { fitNotes = it },
                        placeholder = "Optional: height, usual sizes, fit issues, preferred trouser break...",
                        singleLine = false,
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierTextField(
                        label = "Grooming preferences",
                        value = grooming,
                        onValueChange = { grooming = it },
                        placeholder = "Hair length, beard preference, clean-shaven or stubble...",
                        singleLine = false,
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    AtelierPrimaryButton(
                        text = "Save Style DNA",
                        icon = Icons.Rounded.Check,
                        onClick = {
                            onSaveDna(
                                dna.copy(
                                    selectedStyles = selectedStyles.joinToString(","),
                                    selectedColors = selectedColors.joinToString(","),
                                    silhouette = silhouette,
                                    details = details.trim(),
                                    influences = influences.trim(),
                                    budget = budget.trim(),
                                    typicalUse = typicalUse.trim(),
                                    build = build,
                                    fitNotes = fitNotes.trim(),
                                    grooming = grooming.trim()
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_dna_button")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (dna.isSaved) "Style DNA saved on this device." else "Profile using Atelier default foundation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (dna.isSaved) AtelierGold else AtelierMuted
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
