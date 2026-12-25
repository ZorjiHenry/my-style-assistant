package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.InspirationRefEntity
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.AtelierTextField
import com.example.ui.components.EditorialCard
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.LocalDrawableImage
import com.example.ui.theme.AtelierCardInner
import com.example.ui.theme.AtelierDanger
import com.example.ui.theme.AtelierDashedBorder
import com.example.ui.theme.AtelierGold
import com.example.ui.theme.AtelierIvory
import com.example.ui.theme.AtelierLine
import com.example.ui.theme.AtelierMuted
import com.example.ui.theme.AtelierObsidian
import com.example.ui.theme.AtelierPanel
import java.io.File

@Composable
fun InspirationScreen(
    inspirations: List<InspirationRefEntity>,
    stagedUris: List<Uri>,
    isSaving: Boolean,
    onStageUris: (List<Uri>) -> Unit,
    onRemoveStagedUri: (Uri) -> Unit,
    onCommitStaged: (String) -> Unit,
    onRemoveInspiration: (InspirationRefEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var note by remember { mutableStateOf("") }
    var previewRef by remember { mutableStateOf<InspirationRefEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<InspirationRefEntity?>(null) }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        onStageUris(uris)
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
                    EyebrowLabel(text = "Visual archive")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Inspiration studio",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Collect looks you love: actors, film stills, runway references, haircuts, shoes and details.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierMuted
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Dashed Upload Well
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AtelierCardInner)
                            .drawBehind {
                                drawRoundRect(
                                    color = AtelierDashedBorder,
                                    cornerRadius = CornerRadius(14.dp.toPx()),
                                    style = Stroke(
                                        width = 1.2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                    )
                                )
                            }
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(vertical = 26.dp, horizontal = 16.dp)
                            .testTag("pick_inspiration_photos_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                contentDescription = "Select inspiration photographs",
                                tint = AtelierGold,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = if (stagedUris.isEmpty()) {
                                    "Add inspiration photographs"
                                } else {
                                    "${stagedUris.size} photo${if (stagedUris.size == 1) "" else "s"} selected · Tap to add more"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = AtelierIvory
                            )
                            Text(
                                text = "Choose images privately from your device",
                                style = MaterialTheme.typography.bodySmall,
                                color = AtelierMuted
                            )
                        }
                    }

                    // Preview Strip for Staged Photos
                    if (stagedUris.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(stagedUris) { uri ->
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, AtelierLine, RoundedCornerShape(10.dp))
                                ) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Selected inspiration preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    IconButton(
                                        onClick = { onRemoveStagedUri(uri) },
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(AtelierObsidian.copy(alpha = 0.85f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove selected image",
                                                tint = AtelierIvory,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierTextField(
                        label = "What should this reference teach your stylist?",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "e.g. Love the monochrome palette and relaxed tailoring"
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    AtelierPrimaryButton(
                        text = if (isSaving) "Saving..." else "Add selected references",
                        enabled = !isSaving && stagedUris.isNotEmpty(),
                        onClick = {
                            onCommitStaged(note)
                            note = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_inspiration_button")
                    )
                    if (isSaving) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = AtelierGold
                            )
                            Text(
                                text = "Copying images into private device storage...",
                                style = MaterialTheme.typography.bodySmall,
                                color = AtelierMuted
                            )
                        }
                    }
                }
            }

            // Empty State Artwork OR 2-Column Reference Gallery
            if (inspirations.isEmpty()) {
                item {
                    EditorialCard {
                        LocalDrawableImage(
                            resId = R.drawable.img_inspiration_empty_1798199406310,
                            contentDescription = "Minimalist menswear fabric swatches in dark neutral palette",
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No references archived yet",
                            style = MaterialTheme.typography.headlineSmall,
                            color = AtelierIvory
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Start with 3–5 film stills, silhouettes, or texture details that capture the exact tone you want to build toward.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AtelierMuted
                        )
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EyebrowLabel(text = "Saved board (${inspirations.size})")
                    }
                }

                items(inspirations.chunked(2)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { ref ->
                            InspirationCard(
                                ref = ref,
                                onClick = { previewRef = ref },
                                onDeleteClick = { pendingDelete = ref },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    // Full-Size Reference Viewer Dialog
    val activePreview = previewRef
    if (activePreview != null) {
        Dialog(onDismissRequest = { previewRef = null }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = AtelierPanel,
                border = BorderStroke(1.dp, AtelierLine)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    AsyncImage(
                        model = File(activePreview.filePath),
                        contentDescription = activePreview.displayName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = activePreview.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = AtelierIvory
                    )
                    if (activePreview.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activePreview.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = AtelierMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { previewRef = null }) {
                            Text("Close", color = AtelierGold)
                        }
                    }
                }
            }
        }
    }

    // Delete Confirmation
    val toDelete = pendingDelete
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = AtelierPanel,
            title = { Text("Remove reference?", color = AtelierIvory) },
            text = { Text("This image will be removed from your local Inspiration Studio.", color = AtelierMuted) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveInspiration(toDelete)
                        pendingDelete = null
                    }
                ) {
                    Text("Remove", color = AtelierDanger)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel", color = AtelierIvory)
                }
            }
        )
    }
}

@Composable
private fun InspirationCard(
    ref: InspirationRefEntity,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = AtelierCardInner,
        border = BorderStroke(1.dp, AtelierLine)
    ) {
        Column {
            AsyncImage(
                model = File(ref.filePath),
                contentDescription = ref.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 3.4f)
            )
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                Text(
                    text = ref.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = AtelierIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ref.note.ifBlank { "No note" },
                    style = MaterialTheme.typography.bodySmall,
                    color = AtelierMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove reference",
                            tint = AtelierDanger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
