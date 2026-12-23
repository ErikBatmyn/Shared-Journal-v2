package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.JournalEntryEntity
import com.example.data.model.DailyContent
import com.example.ui.components.PrimaryBlackButton
import com.example.ui.components.PrivacyFooterNote
import com.example.ui.components.QuietOutlineButton
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SanctuaryEmptyStateCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.StaggeredFadeUp
import com.example.ui.components.TopicPill
import com.example.ui.components.WarmFilteredBannerImage
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.EditorialElevated
import com.example.ui.theme.EditorialError
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.HairlineDark
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PillInk
import com.example.ui.theme.PureWhitePill
import com.example.ui.theme.SubtleGrey
import com.example.ui.theme.WarmWhite
import com.example.util.ShareHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JournalScreen(
    entries: List<JournalEntryEntity>,
    prefilledPrompt: String?,
    onConsumePrefilledPrompt: () -> Unit,
    onSaveEntry: (existingId: Long?, title: String, prompt: String, body: String, feelingLabel: String, existingCreatedAt: Long?) -> Unit,
    onDeleteEntry: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showComposer by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var editingCreatedAt by remember { mutableStateOf<Long?>(null) }
    var draftTitle by remember { mutableStateOf("") }
    var draftPrompt by remember { mutableStateOf(DailyContent.journalPrompts.first()) }
    var draftBody by remember { mutableStateOf("") }
    var draftFeeling by remember { mutableStateOf(DailyContent.feelingOptions.first().label) }
    var entryToDelete by remember { mutableStateOf<JournalEntryEntity?>(null) }

    LaunchedEffect(prefilledPrompt) {
        if (!prefilledPrompt.isNullOrBlank()) {
            editingId = null
            editingCreatedAt = null
            draftTitle = ""
            draftPrompt = prefilledPrompt
            draftBody = ""
            showComposer = true
            onConsumePrefilledPrompt()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(EditorialBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // JOURNAL BANNER
        item(key = "journal_banner") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = EditorialSurface,
                border = BorderStroke(1.dp, HairlineDark)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    WarmFilteredBannerImage(
                        drawableRes = R.drawable.img_journal_banner,
                        contentDescription = stringResource(R.string.cd_journal_banner),
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        EditorialBg.copy(alpha = 0.56f),
                                        EditorialBg.copy(alpha = 0.80f),
                                        EditorialBg.copy(alpha = 0.94f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        SectionEyebrow("Private Pages", color = WarmWhite.copy(alpha = 0.78f))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Your Journal",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = DisplaySerifFamily,
                                fontSize = 28.sp
                            ),
                            color = WarmWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Unfiltered thought without an audience. Write slowly, honestly, and only for yourself.",
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = WarmWhite.copy(alpha = 0.84f)
                        )
                    }
                }
            }
        }

        // ACTION TO TOGGLE COMPOSER
        item(key = "journal_action") {
            if (!showComposer) {
                StaggeredFadeUp(index = 2, baseDelayMs = 80) {
                    PrimaryBlackButton(
                        text = "New Journal Entry",
                        leadingIcon = Icons.Outlined.Add,
                        onClick = {
                            editingId = null
                            editingCreatedAt = null
                            draftTitle = ""
                            draftPrompt = DailyContent.journalPrompts.first()
                            draftBody = ""
                            showComposer = true
                        },
                        modifier = Modifier.testTag("new_journal_entry_button")
                    )
                }
            }
        }

        // COMPOSER CARD
        item(key = "journal_composer") {
            AnimatedVisibility(visible = showComposer) {
                SanctuaryCard(
                    containerColor = EditorialSurface,
                    borderColor = HairlineDark
                ) {
                    SectionEyebrow(if (editingId != null) "Edit Entry" else "Write Quietly", color = MutedGrey)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("journal_title_input"),
                        singleLine = true,
                        placeholder = { Text("Title (optional)", color = SubtleGrey) },
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = DisplaySerifFamily,
                            color = WarmWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = EditorialElevated,
                            unfocusedContainerColor = EditorialElevated,
                            focusedBorderColor = WarmWhite.copy(alpha = 0.5f),
                            unfocusedBorderColor = HairlineDark,
                            cursorColor = WarmWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "CHOOSE A GUIDING PROMPT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.3.sp
                        ),
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DailyContent.journalPrompts.take(4).forEachIndexed { idx, prompt ->
                            val selected = prompt == draftPrompt
                            Surface(
                                shape = CircleShape,
                                color = if (selected) PureWhitePill else Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) PureWhitePill else HairlineDark),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .clickable { draftPrompt = prompt }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "PROMPT ${idx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            letterSpacing = 1.1.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (selected) PillInk else WarmWhite
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EditorialElevated,
                        border = BorderStroke(1.dp, HairlineDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = draftPrompt,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = DisplaySerifFamily,
                                fontStyle = FontStyle.Italic,
                                lineHeight = 22.sp
                            ),
                            color = WarmWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "MOOD TONE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.3.sp
                        ),
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DailyContent.feelingOptions.forEach { feeling ->
                            val selected = draftFeeling == feeling.label
                            Surface(
                                shape = CircleShape,
                                color = if (selected) PureWhitePill else Color.Transparent,
                                border = BorderStroke(1.dp, if (selected) PureWhitePill else HairlineDark),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .clickable { draftFeeling = feeling.label }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${feeling.emoji} ${feeling.label}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = if (selected) PillInk else WarmWhite
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = draftBody,
                        onValueChange = { draftBody = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 160.dp)
                            .testTag("journal_body_input"),
                        placeholder = { Text("Begin your thought here...", color = SubtleGrey) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = WarmWhite),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = EditorialElevated,
                            unfocusedContainerColor = EditorialElevated,
                            focusedBorderColor = WarmWhite.copy(alpha = 0.5f),
                            unfocusedBorderColor = HairlineDark,
                            cursorColor = WarmWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryBlackButton(
                        text = if (editingId != null) "Update Entry" else "Save Entry",
                        onClick = {
                            if (draftBody.isNotBlank()) {
                                onSaveEntry(editingId, draftTitle, draftPrompt, draftBody, draftFeeling, editingCreatedAt)
                                showComposer = false
                                editingId = null
                                editingCreatedAt = null
                                draftTitle = ""
                                draftBody = ""
                            } else {
                                onSaveEntry(editingId, draftTitle, draftPrompt, draftBody, draftFeeling, editingCreatedAt)
                            }
                        },
                        modifier = Modifier.testTag("save_journal_entry_button")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    QuietOutlineButton(
                        text = "Cancel",
                        borderColor = WarmWhite.copy(alpha = 0.35f),
                        onClick = {
                            showComposer = false
                            editingId = null
                            editingCreatedAt = null
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PrivacyFooterNote()
                }
            }
        }

        // ENTRIES LIST
        item(key = "journal_entries_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved Reflections",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite
                )
                Text(
                    text = "${entries.size} ${if (entries.size == 1) "PAGE" else "PAGES"}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = MutedGrey
                )
            }
        }

        if (entries.isEmpty()) {
            item(key = "journal_empty") {
                SanctuaryEmptyStateCard(
                    message = "Your first quiet thought begins here.",
                    testTag = "journal_empty_state"
                )
            }
        } else {
            itemsIndexed(entries, key = { _, entry -> "journal_${entry.id}" }) { idx, entry ->
                StaggeredFadeUp(index = idx, baseDelayMs = 60, stepDelayMs = 60) {
                    JournalEntryCard(
                        entry = entry,
                        onEdit = {
                            editingId = entry.id
                            editingCreatedAt = entry.createdAt
                            draftTitle = entry.title
                            draftPrompt = entry.prompt
                            draftBody = entry.body
                            draftFeeling = entry.feelingLabel
                            showComposer = true
                        },
                        onShare = {
                            ShareHelper.shareText(
                                context = context,
                                title = "INNER ROOM — ${entry.title}",
                                text = "${entry.title}\n\n${entry.prompt}\n\n${entry.body}\n\n— THINK DEEPER • GROW HIGHER"
                            )
                        },
                        onDeleteRequest = { entryToDelete = entry }
                    )
                }
            }
        }

        item(key = "journal_bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    entryToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            containerColor = EditorialSurface,
            title = {
                Text(
                    "Delete journal page?",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite
                )
            },
            text = {
                Text(
                    text = "“${target.title}” will be removed permanently from your phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGrey
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteEntry(target.id)
                        entryToDelete = null
                    }
                ) {
                    Text("Delete", color = EditorialError, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text("Keep", color = WarmWhite)
                }
            }
        )
    }
}

@Composable
private fun JournalEntryCard(
    entry: JournalEntryEntity,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val dateLabel = remember(entry.updatedAt) {
        SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(entry.updatedAt))
    }
    val emoji = remember(entry.feelingLabel) {
        DailyContent.feelingOptions.find { it.label == entry.feelingLabel }?.emoji ?: "🕯️"
    }

    SanctuaryCard(
        containerColor = EditorialSurface,
        borderColor = HairlineDark
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopicPill(text = "$emoji ${entry.feelingLabel}")
            Text(
                text = dateLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 0.9.sp
                ),
                color = MutedGrey
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = entry.title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = DisplaySerifFamily
            ),
            color = WarmWhite
        )
        if (entry.prompt.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.prompt,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = DisplaySerifFamily,
                    fontStyle = FontStyle.Italic
                ),
                color = MutedGrey,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = entry.body,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
            color = WarmWhite.copy(alpha = 0.88f)
        )
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = HairlineDark)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SecondaryGoldButton(
                text = "Edit",
                leadingIcon = Icons.Outlined.Edit,
                onClick = onEdit,
                modifier = Modifier.weight(1f)
            )
            QuietOutlineButton(
                text = "Share",
                leadingIcon = Icons.Outlined.Share,
                borderColor = WarmWhite.copy(alpha = 0.35f),
                onClick = onShare,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onDeleteRequest,
                modifier = Modifier.testTag("delete_journal_${entry.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete journal entry",
                    tint = MutedGrey
                )
            }
        }
    }
}
