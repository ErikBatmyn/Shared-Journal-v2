package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.GratitudeMomentEntity
import com.example.data.model.DailyContent
import com.example.data.model.DailyLesson
import com.example.data.model.FeelingOption
import com.example.ui.components.PrimaryBlackButton
import com.example.ui.components.PrivacyFooterNote
import com.example.ui.components.QuietOutlineButton
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SanctuaryEmptyStateCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.StaggeredFadeUp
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
import com.example.ui.theme.SubtleGrey
import com.example.ui.theme.WarmWhite
import com.example.util.ShareHelper
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TodayScreen(
    selectedFeeling: FeelingOption,
    gratitudeDraftText: String,
    draftPhotoUri: Uri?,
    gratitudeMoments: List<GratitudeMomentEntity>,
    onSelectFeeling: (FeelingOption) -> Unit,
    onUpdateGratitudeText: (String) -> Unit,
    onSetDraftPhotoUri: (Uri?) -> Unit,
    onSaveMoment: () -> Unit,
    onDeleteMoment: (GratitudeMomentEntity) -> Unit,
    onReflectInJournal: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    activeLesson: DailyLesson = DailyContent.lesson,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var momentToDelete by remember { mutableStateOf<GratitudeMomentEntity?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSetDraftPhotoUri(uri)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(EditorialBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // EDITORIAL COVER HERO
        item(key = "hero_banner") {
            EditorialCoverHero(
                dayNumber = activeLesson.dayNumber,
                theme = activeLesson.theme,
                onBeginReflection = { onReflectInJournal(activeLesson.journalPrompt) }
            )
        }

        // TODAY'S LESSON CARD
        item(key = "todays_lesson") {
            StaggeredFadeUp(index = 4, baseDelayMs = 80) {
                val lesson = activeLesson
                SanctuaryCard(
                    containerColor = EditorialSurface,
                    borderColor = HairlineDark
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionEyebrow("Today's Lesson", color = MutedGrey)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(EditorialOrange)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DAY ${lesson.dayNumber} • ${lesson.theme.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = MutedGrey
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = lesson.text,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                    color = MutedGrey
                )

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = HairlineDark)
                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionEyebrow("Thought Question", color = MutedGrey)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lesson.thoughtQuestion,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = DisplaySerifFamily,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 24.sp
                        ),
                        color = WarmWhite
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EditorialElevated,
                    border = BorderStroke(1.dp, HairlineDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        SectionEyebrow("Journal Prompt", color = MutedGrey)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lesson.journalPrompt,
                            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                            color = WarmWhite
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SecondaryGoldButton(
                            text = "Write to This Prompt",
                            leadingIcon = Icons.Outlined.EditNote,
                            onClick = { onReflectInJournal(lesson.journalPrompt) },
                            modifier = Modifier.testTag("write_todays_prompt_button")
                        )
                    }
                }
            }
            }
        }

        // STOICISM CARD
        item(key = "stoicism_card") {
            val stoic = DailyContent.stoicism
            SanctuaryCard(
                containerColor = EditorialSurface,
                borderColor = HairlineDark
            ) {
                SectionEyebrow("Daily Philosophy", color = MutedGrey)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stoic.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stoic.definition,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = DisplaySerifFamily,
                        fontStyle = FontStyle.Italic
                    ),
                    color = MutedGrey
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = HairlineDark)
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stoic.lessonTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stoic.lessonBody,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                    color = MutedGrey
                )

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = EditorialElevated,
                        border = BorderStroke(1.dp, WarmWhite.copy(alpha = 0.22f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "IN YOUR CONTROL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                color = WarmWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            stoic.inYourControl.forEach { item ->
                                Text(
                                    text = "• $item",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 19.sp
                                    ),
                                    color = WarmWhite,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = EditorialElevated,
                        border = BorderStroke(1.dp, HairlineDark)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "LET GO",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                color = MutedGrey
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            stoic.notInYourControl.forEach { item ->
                                Text(
                                    text = "• $item",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = MutedGrey,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionEyebrow("Thought Question", color = MutedGrey)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stoic.thoughtQuestion,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = DisplaySerifFamily,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 23.sp
                        ),
                        color = WarmWhite
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                SectionEyebrow("Words to Carry", color = MutedGrey)
                Spacer(modifier = Modifier.height(10.dp))
                stoic.quotes.forEachIndexed { idx, quote ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .width(2.dp)
                                .height(42.dp)
                                .background(if (idx == 0) EditorialOrange else WarmWhite.copy(alpha = 0.3f))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "“${quote.text}”",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = DisplaySerifFamily,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 23.sp
                                ),
                                color = WarmWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = quote.author.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp
                                ),
                                color = MutedGrey
                            )
                        }
                    }
                    if (idx < stoic.quotes.lastIndex) {
                        HorizontalDivider(
                            color = HairlineDark,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // TODAY'S FEELING & GRATITUDE CARD
        item(key = "gratitude_composer") {
            SanctuaryCard(
                containerColor = EditorialSurface,
                borderColor = HairlineDark,
                contentPadding = PaddingValues(18.dp)
            ) {
                SectionEyebrow("Today's Feeling & Gratitude", color = MutedGrey)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No selfie needed. Share a picture that reminds you of gratitude.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = DisplaySerifFamily,
                        lineHeight = 25.sp
                    ),
                    color = WarmWhite
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "HOW IS YOUR SPIRIT RIGHT NOW?",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.3.sp
                    ),
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DailyContent.feelingOptions.forEach { feeling ->
                        val isSelected = feeling.label == selectedFeeling.label
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable { onSelectFeeling(feeling) }
                                .testTag("feeling_chip_${feeling.label.lowercase()}"),
                            shape = CircleShape,
                            color = if (isSelected) PureWhitePill else Color.Transparent,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) PureWhitePill else HairlineDark
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = feeling.emoji, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = feeling.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 12.sp,
                                        letterSpacing = 0.4.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) PillInk else WarmWhite
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EditorialElevated,
                    border = BorderStroke(1.dp, HairlineDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SELECTED: ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = MutedGrey
                        )
                        Text(
                            text = "${selectedFeeling.emoji} ${selectedFeeling.label}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = WarmWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = gratitudeDraftText,
                    onValueChange = onUpdateGratitudeText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 104.dp)
                        .testTag("gratitude_text_input"),
                    placeholder = {
                        Text(
                            text = "What are you grateful for today?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SubtleGrey
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = WarmWhite),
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
                    text = "Choose a picture that reminds you of gratitude — a sunset, your Bible, your room, food, family, nature — NOT a selfie.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(10.dp))

                AnimatedVisibility(visible = draftPhotoUri != null) {
                    draftPhotoUri?.let { uri ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Selected gratitude picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            IconButton(
                                onClick = { onSetDraftPhotoUri(null) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(EditorialBg.copy(alpha = 0.78f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.cd_clear_photo),
                                    tint = WarmWhite
                                )
                            }
                        }
                    }
                }

                QuietOutlineButton(
                    text = if (draftPhotoUri == null) "Choose Gratitude Picture" else "Change Gratitude Picture",
                    leadingIcon = Icons.Outlined.AddPhotoAlternate,
                    borderColor = WarmWhite.copy(alpha = 0.35f),
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("pick_gratitude_photo_button")
                )

                Spacer(modifier = Modifier.height(14.dp))
                PrimaryBlackButton(
                    text = "Save Today's Moment",
                    leadingIcon = Icons.Outlined.BookmarkAdded,
                    onClick = onSaveMoment,
                    modifier = Modifier.testTag("save_gratitude_moment_button")
                )
                Spacer(modifier = Modifier.height(10.dp))
                SecondaryGoldButton(
                    text = "Share Picture",
                    leadingIcon = Icons.Outlined.Share,
                    onClick = {
                        if (draftPhotoUri == null && gratitudeDraftText.isBlank()) {
                            onShowMessage("Add a gratitude note or picture to share.")
                        } else {
                            ShareHelper.shareGratitudeMoment(
                                context = context,
                                feelingLabel = selectedFeeling.label,
                                feelingEmoji = selectedFeeling.emoji,
                                noteText = gratitudeDraftText,
                                draftUri = draftPhotoUri
                            )
                        }
                    },
                    modifier = Modifier.testTag("share_draft_moment_button")
                )

                Spacer(modifier = Modifier.height(14.dp))
                PrivacyFooterNote()
            }
        }

        // YOUR GRATITUDE MOMENTS SECTION HEADER
        item(key = "moments_header") {
            Column(modifier = Modifier.padding(top = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Your Gratitude Moments",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = DisplaySerifFamily
                        ),
                        color = WarmWhite
                    )
                    Text(
                        text = "${gratitudeMoments.size} SAVED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp
                        ),
                        color = MutedGrey
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Stored only on your phone for quiet remembrance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey
                )
            }
        }

        if (gratitudeMoments.isEmpty()) {
            item(key = "moments_empty") {
                SanctuaryEmptyStateCard(
                    message = "One small gratitude for today.",
                    testTag = "gratitude_empty_state",
                    headerContent = {
                        Image(
                            painter = painterResource(R.drawable.img_gratitude_empty),
                            contentDescription = stringResource(R.string.cd_gratitude_empty),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                )
            }
        } else {
            items(gratitudeMoments, key = { "moment_${it.id}" }) { moment ->
                GratitudeMomentCard(
                    moment = moment,
                    onShare = {
                        ShareHelper.shareGratitudeMoment(
                            context = context,
                            feelingLabel = moment.feelingLabel,
                            feelingEmoji = moment.feelingEmoji,
                            noteText = moment.text,
                            imagePath = moment.imagePath
                        )
                    },
                    onDeleteRequest = { momentToDelete = moment }
                )
            }
        }

        item(key = "today_bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    momentToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { momentToDelete = null },
            containerColor = EditorialSurface,
            title = {
                Text(
                    text = "Delete this moment?",
                    style = MaterialTheme.typography.titleLarge,
                    color = WarmWhite
                )
            },
            text = {
                Text(
                    text = "This gratitude reflection will be permanently removed from your phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGrey
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMoment(target)
                        momentToDelete = null
                    }
                ) {
                    Text("Delete", color = EditorialError, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { momentToDelete = null }) {
                    Text("Keep", color = WarmWhite)
                }
            }
        )
    }
}

@Composable
private fun EditorialCoverHero(
    dayNumber: Int,
    theme: String,
    onBeginReflection: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        // Large photographic visual (~55% feel) at top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            WarmFilteredBannerImage(
                drawableRes = R.drawable.img_sanctuary_hero,
                contentDescription = stringResource(R.string.cd_sanctuary_hero),
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                EditorialBg.copy(alpha = 0.08f),
                                EditorialBg.copy(alpha = 0.65f)
                            )
                        )
                    )
            )
            // Subtle bottom-left edition tag inside cover photo
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(EditorialOrange)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DAY $dayNumber • ${theme.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.6.sp
                    ),
                    color = WarmWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Small uppercase subtitle
        StaggeredFadeUp(index = 1, baseDelayMs = 60, offsetY = 10.dp) {
            Text(
                text = "${stringResource(R.string.tagline)}  •  ${stringResource(R.string.motto_ref).uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    letterSpacing = 1.4.sp
                ),
                color = MutedGrey
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Large normal-case serif headline sliding up 12dp fade in
        StaggeredFadeUp(index = 2, baseDelayMs = 80, offsetY = 12.dp) {
            Text(
                text = stringResource(R.string.hero_title),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = DisplaySerifFamily,
                    fontSize = 31.sp,
                    lineHeight = 38.sp
                ),
                color = WarmWhite
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        StaggeredFadeUp(index = 3, baseDelayMs = 80, offsetY = 10.dp) {
            Text(
                text = stringResource(R.string.hero_subtitle),
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                color = MutedGrey
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Thin warm-white editorial rule
        HorizontalDivider(
            thickness = 1.dp,
            color = WarmWhite.copy(alpha = 0.28f)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Full-width white pill button fades in last
        StaggeredFadeUp(index = 5, baseDelayMs = 100, offsetY = 8.dp) {
            PrimaryBlackButton(
                text = "Write Today's Reflection",
                leadingIcon = Icons.Outlined.EditNote,
                onClick = onBeginReflection,
                modifier = Modifier.testTag("hero_begin_reflection_button")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Calm motto quote below CTA
        Text(
            text = stringResource(R.string.motto_quote),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = DisplaySerifFamily,
                fontStyle = FontStyle.Italic,
                lineHeight = 22.sp
            ),
            color = MutedGrey
        )
    }
}

@Composable
private fun GratitudeMomentCard(
    moment: GratitudeMomentEntity,
    onShare: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    SanctuaryCard(
        containerColor = EditorialSurface,
        borderColor = HairlineDark
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = moment.dateFormatted.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = MutedGrey
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = EditorialElevated,
                    border = BorderStroke(1.dp, HairlineDark)
                ) {
                    Text(
                        text = "${moment.feelingEmoji} ${moment.feelingLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = WarmWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            IconButton(
                onClick = onDeleteRequest,
                modifier = Modifier.testTag("delete_moment_${moment.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_moment),
                    tint = MutedGrey
                )
            }
        }

        if (!moment.imagePath.isNullOrBlank()) {
            val file = remember(moment.imagePath) { File(moment.imagePath) }
            if (file.exists()) {
                Spacer(modifier = Modifier.height(12.dp))
                AsyncImage(
                    model = file,
                    contentDescription = "Saved gratitude picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }

        if (moment.text.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = moment.text,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                color = WarmWhite
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryGoldButton(
                text = "Share Picture",
                leadingIcon = Icons.Outlined.Share,
                onClick = onShare,
                modifier = Modifier
                    .weight(1.4f)
                    .testTag("share_moment_${moment.id}")
            )
            QuietOutlineButton(
                text = "Delete",
                leadingIcon = Icons.Outlined.DeleteOutline,
                onClick = onDeleteRequest,
                borderColor = EditorialError.copy(alpha = 0.6f),
                contentColor = EditorialError,
                modifier = Modifier.weight(0.9f)
            )
        }
    }
}
