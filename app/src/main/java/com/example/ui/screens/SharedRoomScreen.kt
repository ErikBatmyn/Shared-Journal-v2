package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SharedReflectionEntity
import com.example.data.remote.RtdbConnectionStatus
import com.example.data.remote.RtdbPresenceUser
import com.example.data.remote.RtdbSharedMessage
import com.example.data.remote.SharedRoomModeration
import com.example.ui.components.PrimaryBlackButton
import com.example.ui.components.PrivacyFooterNote
import com.example.ui.components.QuietOutlineButton
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SanctuaryEmptyStateCard
import com.example.ui.components.SanctuaryLoadingState
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.StaggeredFadeUp
import com.example.ui.components.TopicPill
import com.example.ui.components.WarmFilteredBannerImage
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.EditorialElevated
import com.example.ui.theme.EditorialError
import com.example.ui.theme.EditorialErrorBg
import com.example.ui.theme.EditorialOrange
import com.example.ui.theme.EditorialSage
import com.example.ui.theme.EditorialSageBg
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.HairlineDark
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.SubtleGrey
import com.example.ui.theme.WarmWhite
import com.example.util.ShareHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SharedRoomScreen(
    currentUserId: String,
    userName: String,
    messages: List<RtdbSharedMessage>,
    onlineUsers: List<RtdbPresenceUser>,
    connectionStatus: RtdbConnectionStatus,
    errorMessage: String?,
    isPosting: Boolean,
    savedIdeas: List<SharedReflectionEntity>,
    reportedPostIds: Set<String>,
    isAdminUnlocked: Boolean,
    onPostMessage: (text: String, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onMarkPostReported: (String) -> Unit,
    onSaveIdeaFromLive: (text: String, senderName: String) -> Unit,
    onDeleteSavedIdea: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var draftText by remember { mutableStateOf("") }
    var moderationError by remember { mutableStateOf<String?>(null) }

    val statusText = when (connectionStatus) {
        RtdbConnectionStatus.LIVE -> "LIVE — Connected"
        RtdbConnectionStatus.CONNECTING -> "Connecting to live room…"
        RtdbConnectionStatus.ERROR -> "Connection paused"
    }
    val isLive = connectionStatus == RtdbConnectionStatus.LIVE

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(EditorialBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "shared_header_live") {
            SharedRoomHeroHeader(
                statusText = statusText,
                isLive = isLive,
                onlineUsers = onlineUsers
            )
        }

        item(key = "shared_composer_live") {
            SanctuaryCard(
                containerColor = EditorialSurface,
                borderColor = HairlineDark
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionEyebrow("Post as $userName", color = MutedGrey)
                    Text(
                        text = "${draftText.trim().length} / ${SharedRoomModeration.MAX_LENGTH}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (draftText.trim().length > SharedRoomModeration.MAX_LENGTH) EditorialError else MutedGrey
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = draftText,
                    onValueChange = {
                        draftText = it
                        moderationError = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 112.dp)
                        .testTag("shared_reflection_input"),
                    placeholder = {
                        Text(
                            text = "Write a quiet thought worth sharing (10–500 characters)...",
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

                AnimatedVisibility(visible = moderationError != null) {
                    moderationError?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EditorialErrorBg,
                            border = BorderStroke(1.dp, EditorialError.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = EditorialError,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                PrimaryBlackButton(
                    text = if (isPosting) "Posting Live…" else "Post Live",
                    enabled = !isPosting,
                    onClick = {
                        onPostMessage(
                            draftText,
                            {
                                draftText = ""
                                moderationError = null
                            },
                            { msg ->
                                moderationError = msg
                            }
                        )
                    },
                    modifier = Modifier.testTag("post_live_button")
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrivacyFooterNote("Synced live via Firebase Realtime Database every 3 seconds.")
            }
        }

        item(key = "shared_live_feed_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Thoughts",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite
                )
                Text(
                    text = "${messages.count { !reportedPostIds.contains(it.id) }} MESSAGES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = MutedGrey
                )
            }
        }

        when (connectionStatus) {
            RtdbConnectionStatus.CONNECTING -> {
                item(key = "shared_loading") {
                    SanctuaryCard {
                        SanctuaryLoadingState(message = "Connecting to the live Shared Room…")
                    }
                }
            }
            RtdbConnectionStatus.ERROR -> {
                if (messages.isEmpty()) {
                    item(key = "shared_error") {
                        SanctuaryCard(
                            containerColor = EditorialErrorBg,
                            borderColor = EditorialError.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = "Could not sync live feed",
                                style = MaterialTheme.typography.titleMedium,
                                color = EditorialError
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = errorMessage ?: "Check your internet connection and Firebase Realtime Database rules.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmWhite
                            )
                        }
                    }
                }
            }
            RtdbConnectionStatus.LIVE -> Unit
        }

        val visiblePosts = messages.filterNot { reportedPostIds.contains(it.id) }
        if (connectionStatus != RtdbConnectionStatus.CONNECTING && visiblePosts.isEmpty() && connectionStatus != RtdbConnectionStatus.ERROR) {
            item(key = "shared_live_empty") {
                SanctuaryEmptyStateCard(
                    message = "Be the first to leave a thought in the room.",
                    testTag = "shared_room_empty_state"
                )
            }
        } else if (visiblePosts.isNotEmpty()) {
            itemsIndexed(visiblePosts, key = { _, post -> "live_${post.id}" }) { idx, post ->
                StaggeredFadeUp(index = idx, baseDelayMs = 40, stepDelayMs = 50) {
                    LiveSharedPostCard(
                        post = post,
                        canDelete = (post.userId.isNotEmpty() && post.userId == currentUserId) || isAdminUnlocked,
                        onSaveIdea = { onSaveIdeaFromLive(post.text, post.senderName) },
                        onReportHide = { onMarkPostReported(post.id) },
                        onDelete = { onDeleteMessage(post.id) },
                        onShare = {
                            ShareHelper.shareText(
                                context = context,
                                title = "INNER ROOM — Shared Room",
                                text = "“${post.text}”\n\n— ${post.senderName} • INNER ROOM"
                            )
                        }
                    )
                }
            }
        }

        if (savedIdeas.isNotEmpty()) {
            item(key = "saved_ideas_header_live") {
                Text(
                    text = "Saved Ideas",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(savedIdeas, key = { "saved_idea_${it.id}" }) { idea ->
                SavedIdeaCard(idea = idea, onDelete = { onDeleteSavedIdea(idea.id) })
            }
        }

        item(key = "shared_bottom_spacer_live") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SharedRoomHeroHeader(
    statusText: String,
    isLive: Boolean,
    onlineUsers: List<RtdbPresenceUser>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = EditorialSurface,
        border = BorderStroke(1.dp, HairlineDark)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            WarmFilteredBannerImage(
                drawableRes = R.drawable.shared_room_banner_1797985975563,
                contentDescription = "Quiet circle of chairs in the Shared Room",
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
                    Surface(
                        shape = CircleShape,
                        color = if (isLive) EditorialSageBg else EditorialBg.copy(alpha = 0.7f),
                        border = BorderStroke(
                            1.dp,
                            if (isLive) EditorialSage.copy(alpha = 0.55f) else HairlineDark
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isLive) EditorialSage else EditorialOrange)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = statusText.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = if (isLive) EditorialSage else WarmWhite
                            )
                        }
                    }

                    // Live online presence counter
                    Surface(
                        shape = CircleShape,
                        color = EditorialBg.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, HairlineDark)
                    ) {
                        Text(
                            text = "${onlineUsers.size.coerceAtLeast(if (isLive) 1 else 0)} IN ROOM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                letterSpacing = 1.1.sp
                            ),
                            color = WarmWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Shared Room",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = DisplaySerifFamily,
                        fontSize = 28.sp
                    ),
                    color = WarmWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Quiet thoughts from thinkers in real time. No likes, no followers, no rankings, no selfies.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = WarmWhite.copy(alpha = 0.84f)
                )

                if (onlineUsers.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.testTag("shared_room_presence_row")
                    ) {
                        items(onlineUsers, key = { "online_${it.userId}" }) { user ->
                            Surface(
                                shape = CircleShape,
                                color = EditorialElevated.copy(alpha = 0.88f),
                                border = BorderStroke(1.dp, HairlineDark)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(EditorialSage)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = user.name,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp
                                        ),
                                        color = WarmWhite.copy(alpha = 0.86f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveSharedPostCard(
    post: RtdbSharedMessage,
    canDelete: Boolean,
    onSaveIdea: () -> Unit,
    onReportHide: () -> Unit,
    onDelete: () -> Unit,
    onShare: () -> Unit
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
            TopicPill(text = post.senderName)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = post.time.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        letterSpacing = 0.9.sp
                    ),
                    color = MutedGrey
                )
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete post",
                            tint = EditorialError
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .width(2.dp)
                    .height(40.dp)
                    .background(EditorialOrange.copy(alpha = 0.8f))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = post.text,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                color = WarmWhite,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = HairlineDark)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SecondaryGoldButton(
                    text = "Save Idea",
                    leadingIcon = Icons.Outlined.BookmarkBorder,
                    onClick = onSaveIdea,
                    modifier = Modifier.testTag("save_idea_${post.id}")
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                QuietOutlineButton(
                    text = "Report / Hide",
                    leadingIcon = Icons.Outlined.Flag,
                    borderColor = EditorialError.copy(alpha = 0.55f),
                    contentColor = EditorialError,
                    onClick = onReportHide,
                    modifier = Modifier.testTag("report_post_${post.id}")
                )
            }
            IconButton(onClick = onShare) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share thought",
                    tint = WarmWhite
                )
            }
        }
    }
}

@Composable
private fun SavedIdeaCard(
    idea: SharedReflectionEntity,
    onDelete: () -> Unit
) {
    val dateLabel = remember(idea.createdAt) {
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(idea.createdAt))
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
            TopicPill(text = idea.theme)
            Text(
                text = dateLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 1.sp
                ),
                color = MutedGrey
            )
        }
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
                IconButton(onClick = onDelete) {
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
