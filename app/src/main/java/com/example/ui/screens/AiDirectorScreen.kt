package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AtelierCatalog
import com.example.ui.AtelierUiState
import com.example.ui.ConsultationUiState
import com.example.ui.components.AtelierDropdownField
import com.example.ui.components.AtelierOutlinedButton
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.AtelierTextField
import com.example.ui.components.EditorialCard
import com.example.ui.components.EyebrowLabel
import com.example.ui.components.NoticeBanner
import com.example.ui.theme.AtelierCardInner
import com.example.ui.theme.AtelierDanger
import com.example.ui.theme.AtelierGold
import com.example.ui.theme.AtelierIvory
import com.example.ui.theme.AtelierLine
import com.example.ui.theme.AtelierMuted

@Composable
fun AiDirectorScreen(
    uiState: AtelierUiState,
    onTaskChanged: (String) -> Unit,
    onContextChanged: (String) -> Unit,
    onPhotoChanged: (android.net.Uri?) -> Unit,
    onBriefChanged: (String) -> Unit,
    onGenerateBrief: () -> Unit,
    onRunConsultation: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val singlePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoChanged(uri)
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Operating Brief & Request Setup Card
            item {
                EditorialCard {
                    EyebrowLabel(text = "Your stylist's operating brief")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AI Style Director",
                        style = MaterialTheme.typography.headlineMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Generate a personal instruction brief using your saved Style DNA and wardrobe, or preview a sample consultation below.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AtelierMuted
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AtelierDropdownField(
                        label = "What do you want help with now?",
                        selectedValue = uiState.directorTask,
                        options = AtelierCatalog.directorTasks,
                        onSelected = onTaskChanged
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AtelierTextField(
                        label = "Additional context",
                        value = uiState.directorContext,
                        onValueChange = onContextChanged,
                        placeholder = "Optional: weather, occasion, item you want to wear, constraints...",
                        singleLine = false,
                        minLines = 3
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    if (uiState.directorPhotoUri != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AtelierCardInner,
                            border = BorderStroke(1.dp, AtelierLine),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = uiState.directorPhotoUri,
                                    contentDescription = "Attached outfit or inspiration photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Reference photo attached",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AtelierIvory
                                    )
                                    Text(
                                        text = "Stored locally for this session",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AtelierMuted
                                    )
                                }
                                IconButton(onClick = { onPhotoChanged(null) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove attached photo",
                                        tint = AtelierMuted
                                    )
                                }
                            }
                        }
                    } else {
                        AtelierOutlinedButton(
                            text = "Attach outfit or reference photo (optional)",
                            icon = Icons.Outlined.AddPhotoAlternate,
                            onClick = {
                                singlePhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AtelierPrimaryButton(
                            text = "Generate brief",
                            icon = Icons.Outlined.Description,
                            onClick = onGenerateBrief,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("generate_brief_button")
                        )
                        AtelierOutlinedButton(
                            text = "Sample consult",
                            icon = Icons.Outlined.AutoAwesome,
                            contentColor = AtelierGold,
                            borderColor = AtelierGold.copy(alpha = 0.5f),
                            onClick = onRunConsultation,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sample_consult_button")
                        )
                    }
                }
            }

            // Firebase Notice (clearly shown where AI output lives)
            if (!uiState.isLiveAiConnected) {
                item {
                    NoticeBanner(
                        title = "AI features require Firebase",
                        text = stringResource(R.string.ai_firebase_notice)
                    )
                }
            }

            // Sample Consultation Output Card
            val consultState = uiState.consultationState
            if (consultState != ConsultationUiState.Idle) {
                item {
                    EditorialCard {
                        when (consultState) {
                            is ConsultationUiState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = AtelierGold
                                    )
                                    Text(
                                        text = "Preparing sample consultation...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AtelierMuted
                                    )
                                }
                            }
                            is ConsultationUiState.Error -> {
                                Text(
                                    text = consultState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AtelierDanger
                                )
                            }
                            is ConsultationUiState.Success -> {
                                EyebrowLabel(
                                    text = if (consultState.result.isPlaceholder) {
                                        "Placeholder response · ${consultState.result.task}"
                                    } else {
                                        consultState.result.task
                                    }
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = consultState.result.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AtelierIvory
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = consultState.result.body,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AtelierMuted
                                )
                            }
                            else -> Unit
                        }
                    }
                }
            }

            // Generated Instruction Brief Card
            item {
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            EyebrowLabel(text = "Copyable prompt")
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Generated instruction",
                                style = MaterialTheme.typography.headlineSmall,
                                color = AtelierIvory
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    AtelierTextField(
                        label = "Operating brief (${uiState.wardrobe.size} wardrobe · ${uiState.inspirations.size} references)",
                        value = uiState.generatedBrief,
                        onValueChange = onBriefChanged,
                        placeholder = "Your personal AI stylist brief will appear here...",
                        singleLine = false,
                        minLines = 8,
                        maxLines = 18
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AtelierPrimaryButton(
                            text = "Copy brief",
                            icon = Icons.Outlined.ContentCopy,
                            enabled = uiState.generatedBrief.isNotBlank(),
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Atelier Stylist Brief", uiState.generatedBrief))
                                onNotify("Stylist brief copied to clipboard.")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("copy_brief_button")
                        )
                        AtelierOutlinedButton(
                            text = "Share",
                            icon = Icons.Outlined.Share,
                            onClick = {
                                if (uiState.generatedBrief.isBlank()) {
                                    onNotify("Generate a brief first.")
                                    return@AtelierOutlinedButton
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "ATELIER Stylist Brief")
                                    putExtra(Intent.EXTRA_TEXT, uiState.generatedBrief)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Stylist Brief"))
                            },
                            modifier = Modifier.testTag("share_brief_button")
                        )
                    }
                }
            }

            // Usage Tip Card
            item {
                EditorialCard(containerColor = AtelierCardInner) {
                    Text(
                        text = "How to use your brief",
                        style = MaterialTheme.typography.titleMedium,
                        color = AtelierIvory
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Copy or share the generated brief into your preferred AI assistant alongside your outfit or reference photos. Ask it to separate visible observations from assumptions and preserve your real facial identity in image-editing requests.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AtelierMuted
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
