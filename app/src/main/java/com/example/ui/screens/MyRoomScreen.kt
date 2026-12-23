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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.GratitudeMomentEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.SavedBookEntity
import com.example.data.local.SharedReflectionEntity
import com.example.ui.InnerRoomTab
import com.example.ui.components.FounderFeedbackCard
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
import com.example.ui.theme.EditorialOrange
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.HairlineDark
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PillInk
import com.example.ui.theme.PureWhitePill
import com.example.ui.theme.UiSansFamily
import com.example.ui.theme.WarmWhite
import com.example.util.ShareHelper

@Composable
fun MyRoomScreen(
    savedBooks: List<SavedBookEntity>,
    gratitudeMoments: List<GratitudeMomentEntity>,
    journalEntries: List<JournalEntryEntity>,
    savedIdeas: List<SharedReflectionEntity>,
    isAdminUnlocked: Boolean,
    userName: String = "Anonymous Thinker",
    onUpdateUserName: (String) -> Unit = {},
    soundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    onRemoveBook: (SavedBookEntity) -> Unit,
    onDeleteSavedIdea: (Long) -> Unit,
    onNavigateToTab: (InnerRoomTab) -> Unit,
    onExportJson: () -> String,
    onDeleteAllData: () -> Unit,
    onOpenLegalPage: (LegalInfoPage) -> Unit,
    onVersionFiveTap: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showDeleteAllDialog by remember { mutableStateOf(false) }
    var versionTapCount by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(EditorialBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // PERSONAL SANCTUARY HEADER WITH PHOTO
        item(key = "my_room_header") {
            StaggeredFadeUp(index = 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = EditorialSurface,
                    border = BorderStroke(1.dp, HairlineDark)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        WarmFilteredBannerImage(
                            drawableRes = R.drawable.my_room_banner_1797985976671,
                            contentDescription = "Quiet study desk in My Room",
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionEyebrow("Personal Sanctuary", color = WarmWhite.copy(alpha = 0.78f))
                                if (isAdminUnlocked) {
                                    Surface(
                                        shape = CircleShape,
                                        color = PureWhitePill
                                    ) {
                                        Text(
                                            text = "ADMIN",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                letterSpacing = 1.2.sp
                                            ),
                                            color = PillInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "My Room",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = DisplaySerifFamily,
                                    fontSize = 28.sp
                                ),
                                color = WarmWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Your quiet shelf of books, gratitude moments, and private pages. Nothing here is ranked, scored, or uploaded.",
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = WarmWhite.copy(alpha = 0.84f)
                            )
                        }
                    }
                }
            }
        }

        // QUIET AMBIENT SOUND TOGGLE (saved as inner_room_sound)
        item(key = "my_room_sound_card") {
            StaggeredFadeUp(index = 1) {
                SanctuaryCard(
                    containerColor = EditorialSurface,
                    borderColor = HairlineDark,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) {
                                    Icons.AutoMirrored.Outlined.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Outlined.VolumeOff
                                },
                                contentDescription = if (soundEnabled) "Sound On" else "Sound Off",
                                tint = if (soundEnabled) WarmWhite else MutedGrey
                            )
                            Column {
                                Text(
                                    text = if (soundEnabled) "Room Sound On" else "Room Sound Off",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 14.sp,
                                        letterSpacing = 0.2.sp
                                    ),
                                    color = WarmWhite
                                )
                                Text(
                                    text = "Subtle wooden door & page sounds",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedGrey
                                )
                            }
                        }
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { onToggleSound() },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PillInk,
                                checkedTrackColor = PureWhitePill,
                                uncheckedThumbColor = MutedGrey,
                                uncheckedTrackColor = EditorialElevated,
                                uncheckedBorderColor = HairlineDark
                            ),
                            modifier = Modifier.testTag("my_room_sound_toggle")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = HairlineDark)
                    Spacer(modifier = Modifier.height(12.dp))

                    var draftName by remember(userName) { mutableStateOf(userName) }
                    Text(
                        text = "YOUR NAME IN SHARED ROOM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.3.sp
                        ),
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            singleLine = true,
                            placeholder = { Text("Anonymous Thinker", color = MutedGrey) },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = WarmWhite),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = EditorialElevated,
                                unfocusedContainerColor = EditorialElevated,
                                focusedBorderColor = WarmWhite.copy(alpha = 0.5f),
                                unfocusedBorderColor = HairlineDark,
                                cursorColor = WarmWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("my_room_display_name_input")
                        )
                        TextButton(
                            onClick = { onUpdateUserName(draftName) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("my_room_save_name_button")
                        ) {
                            Text(
                                text = "SAVE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 1.1.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = WarmWhite
                            )
                        }
                    }
                }
            }
        }

        // OWNER ADMIN PANEL SHORTCUT (invisible to normal users)
        if (isAdminUnlocked) {
            item(key = "owner_admin_shortcut") {
                SanctuaryCard(
                    containerColor = EditorialSurface,
                    borderColor = WarmWhite.copy(alpha = 0.35f)
                ) {
                    PrimaryBlackButton(
                        text = "Open Admin Panel",
                        leadingIcon = Icons.Outlined.AdminPanelSettings,
                        onClick = onOpenAdminPanel,
                        modifier = Modifier.testTag("open_admin_panel_button")
                    )
                }
            }
        }

        // QUIET ARCHIVE OVERVIEW
        item(key = "my_room_summary") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ArchiveTile(
                    label = "Books",
                    count = savedBooks.size,
                    icon = Icons.Outlined.AutoStories,
                    onClick = { onNavigateToTab(InnerRoomTab.EXPLORE) },
                    modifier = Modifier.weight(1f)
                )
                ArchiveTile(
                    label = "Gratitude",
                    count = gratitudeMoments.size,
                    icon = Icons.Outlined.WbSunny,
                    onClick = { onNavigateToTab(InnerRoomTab.TODAY) },
                    modifier = Modifier.weight(1f)
                )
                ArchiveTile(
                    label = "Journal",
                    count = journalEntries.size,
                    icon = Icons.Outlined.EditNote,
                    onClick = { onNavigateToTab(InnerRoomTab.JOURNAL) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // SAVED BOOKS SHELF
        item(key = "saved_books_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved Books Shelf",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite
                )
                Text(
                    text = "${savedBooks.size} SAVED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = MutedGrey
                )
            }
        }

        if (savedBooks.isEmpty()) {
            item(key = "saved_books_empty") {
                SanctuaryCard(
                    containerColor = EditorialSurface,
                    borderColor = HairlineDark
                ) {
                    Text(
                        text = "Your reading shelf is open.",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = DisplaySerifFamily
                        ),
                        color = WarmWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Visit My Library to save classic PDFs and Open Library books you want to return to calmly.",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryBlackButton(
                        text = "Explore Library",
                        leadingIcon = Icons.Outlined.AutoStories,
                        onClick = { onNavigateToTab(InnerRoomTab.EXPLORE) },
                        modifier = Modifier.testTag("my_room_explore_button")
                    )
                }
            }
        } else {
            items(savedBooks, key = { "saved_book_${it.bookId}" }) { book ->
                val isFreePdf = book.type.contains("PDF", ignoreCase = true)
                SanctuaryCard(
                    containerColor = EditorialSurface,
                    borderColor = HairlineDark
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TopicPill(text = book.topic)
                        TopicPill(
                            text = book.type,
                            containerColor = EditorialElevated,
                            contentColor = if (isFreePdf) EditorialOrange else MutedGrey
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = DisplaySerifFamily
                        ),
                        color = WarmWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "by ${book.author}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = DisplaySerifFamily,
                            fontStyle = FontStyle.Italic
                        ),
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = book.description,
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = MutedGrey
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = HairlineDark)
                    Spacer(modifier = Modifier.height(12.dp))
                    PrimaryBlackButton(
                        text = if (isFreePdf) "Read Free PDF" else "Borrow / View Book",
                        leadingIcon = Icons.AutoMirrored.Outlined.MenuBook,
                        onClick = {
                            val opened = ShareHelper.openExternalUrl(context, book.url)
                            if (!opened) {
                                onShowMessage("No browser available to open this book link.")
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    QuietOutlineButton(
                        text = "Remove from Shelf",
                        leadingIcon = Icons.Outlined.BookmarkRemove,
                        borderColor = EditorialError.copy(alpha = 0.55f),
                        contentColor = EditorialError,
                        onClick = { onRemoveBook(book) }
                    )
                }
            }
        }

        // SAVED IDEAS SECTION
        item(key = "my_room_saved_ideas_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saved Ideas",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite
                )
                Text(
                    text = "${savedIdeas.size} SAVED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = MutedGrey
                )
            }
        }

        if (savedIdeas.isEmpty()) {
            item(key = "my_room_saved_ideas_empty") {
                SanctuaryEmptyStateCard(
                    message = "Ideas you save will live here.",
                    testTag = "my_room_saved_ideas_empty_state"
                )
            }
        } else {
            items(savedIdeas, key = { "my_room_idea_${it.id}" }) { idea ->
                SanctuaryCard(
                    containerColor = EditorialSurface,
                    borderColor = HairlineDark
                ) {
                    TopicPill(text = idea.theme)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "“${idea.reflectionText}”",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = DisplaySerifFamily,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 24.sp
                        ),
                        color = WarmWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = idea.authorNote.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = MutedGrey
                        )
                        if (idea.isUserAuthored) {
                            IconButton(onClick = { onDeleteSavedIdea(idea.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Remove saved idea",
                                    tint = MutedGrey
                                )
                            }
                        }
                    }
                }
            }
        }

        // PERSONAL EXPORT & DELETE ALL MY DATA CARD
        item(key = "privacy_export_card") {
            SanctuaryCard(
                containerColor = EditorialSurface,
                borderColor = HairlineDark
            ) {
                SectionEyebrow("Your Data Belongs to You", color = MutedGrey)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Every gratitude moment, journal page, and saved book lives privately on your phone. Export a JSON copy or delete everything anytime.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(14.dp))
                SecondaryGoldButton(
                    text = "Export My Data (JSON)",
                    leadingIcon = Icons.Outlined.Download,
                    onClick = {
                        val json = onExportJson()
                        ShareHelper.shareJsonFile(
                            context = context,
                            fileName = "inner_room_backup.json",
                            jsonContent = json,
                            chooserTitle = "Export INNER ROOM Data (JSON)"
                        )
                    },
                    modifier = Modifier.testTag("export_json_button")
                )
                Spacer(modifier = Modifier.height(10.dp))
                QuietOutlineButton(
                    text = "Share Text Summary",
                    leadingIcon = Icons.Outlined.Share,
                    borderColor = WarmWhite.copy(alpha = 0.35f),
                    onClick = {
                        val summary = buildString {
                            appendLine("INNER ROOM — Personal Sanctuary Summary")
                            appendLine("THINK DEEPER • GROW HIGHER")
                            appendLine()
                            appendLine("SAVED BOOKS (${savedBooks.size})")
                            if (savedBooks.isEmpty()) appendLine("• None saved yet")
                            else savedBooks.forEach { appendLine("• ${it.title} — ${it.author}") }
                            appendLine()
                            appendLine("GRATITUDE MOMENTS (${gratitudeMoments.size})")
                            if (gratitudeMoments.isEmpty()) appendLine("• None saved yet")
                            else gratitudeMoments.take(10).forEach {
                                appendLine("• ${it.dateFormatted} [${it.feelingEmoji} ${it.feelingLabel}]: ${it.text}")
                            }
                            appendLine()
                            appendLine("JOURNAL PAGES (${journalEntries.size})")
                            if (journalEntries.isEmpty()) appendLine("• None written yet")
                            else journalEntries.take(10).forEach { appendLine("• ${it.title}") }
                        }
                        ShareHelper.shareText(
                            context = context,
                            title = "INNER ROOM — Sanctuary Summary",
                            text = summary
                        )
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                QuietOutlineButton(
                    text = "Delete All My Data",
                    leadingIcon = Icons.Outlined.DeleteForever,
                    borderColor = EditorialError.copy(alpha = 0.55f),
                    contentColor = EditorialError,
                    onClick = { showDeleteAllDialog = true },
                    modifier = Modifier.testTag("delete_all_data_button")
                )
                Spacer(modifier = Modifier.height(12.dp))
                PrivacyFooterNote()
            }
        }

        // CONTACT & FOUNDER FEEDBACK
        item(key = "my_room_feedback") {
            FounderFeedbackCard(onShowMessage = onShowMessage)
        }

        // FOOTER LINKS: Privacy Policy • Terms • About + Version 5-tap trigger
        item(key = "my_room_footer") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalDivider(color = HairlineDark)
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onOpenLegalPage(LegalInfoPage.PRIVACY) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Privacy Policy", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                    }
                    Text("•", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                    TextButton(
                        onClick = { onOpenLegalPage(LegalInfoPage.TERMS) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Terms", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                    }
                    Text("•", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                    TextButton(
                        onClick = { onOpenLegalPage(LegalInfoPage.ABOUT) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("About", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "INNER ROOM v1.0",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = UiSansFamily,
                        fontSize = 10.sp,
                        letterSpacing = 2.0.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MutedGrey,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable {
                            versionTapCount += 1
                            if (versionTapCount >= 5) {
                                versionTapCount = 0
                                onVersionFiveTap()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("my_room_version_footer")
                )
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            containerColor = EditorialSurface,
            title = {
                Text(
                    text = "Delete all local data?",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite
                )
            },
            text = {
                Text(
                    text = "This will permanently remove your gratitude moments, photos, saved books, journal pages, and saved ideas from this phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGrey
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteAllDialog = false
                        onDeleteAllData()
                    }
                ) {
                    Text("Delete Everything", color = EditorialError, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancel", color = WarmWhite)
                }
            }
        )
    }
}

@Composable
private fun ArchiveTile(
    label: String,
    count: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = EditorialSurface,
        border = BorderStroke(1.dp, HairlineDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = WarmWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = DisplaySerifFamily
                ),
                color = WarmWhite
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.2.sp
                ),
                color = MutedGrey,
                textAlign = TextAlign.Center
            )
        }
    }
}
