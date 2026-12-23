package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Visibility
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.AppConfig
import com.example.data.model.DailyLesson
import com.example.data.remote.FirebaseRtdbRepository
import com.example.ui.auth.onGoogleSignInClicked
import com.example.ui.components.PrimaryBlackButton
import com.example.ui.components.QuietOutlineButton
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.SectionEyebrow
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.EditorialElevated
import com.example.ui.theme.EditorialError
import com.example.ui.theme.EditorialErrorBg
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.HairlineDark
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PillInk
import com.example.ui.theme.PureWhitePill
import com.example.ui.theme.WarmWhite
import com.example.util.ShareHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

const val OWNER_ADMIN_EMAIL = AppConfig.OWNER_EMAIL

fun isVerifiedOwnerSignedIn(): Boolean {
    val user = Firebase.auth.currentUser ?: return false
    return user.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
}

@Composable
fun AdminAccessGateDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EditorialSurface,
            border = BorderStroke(1.dp, HairlineDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionEyebrow("Owner Verification", color = MutedGrey)
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = MutedGrey
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Admin Access",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = DisplaySerifFamily
                    ),
                    color = WarmWhite
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Verify with the app owner's Google account to unlock session-only admin tools.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGrey
                )

                if (statusError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EditorialErrorBg,
                        border = BorderStroke(1.dp, EditorialError.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = EditorialError,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                PrimaryBlackButton(
                    text = if (isVerifying) "Verifying…" else "Verify Owner Account",
                    enabled = !isVerifying,
                    onClick = {
                        if (isVerifiedOwnerSignedIn()) {
                            onUnlocked()
                        } else {
                            isVerifying = true
                            statusError = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = {
                                    isVerifying = false
                                    if (isVerifiedOwnerSignedIn()) {
                                        onUnlocked()
                                    } else {
                                        statusError = "Access denied. Only the verified owner account can open Admin Mode."
                                    }
                                },
                                onAuthError = { msg ->
                                    isVerifying = false
                                    statusError = "Access denied: $msg"
                                },
                                onAuthCancelled = {
                                    isVerifying = false
                                }
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                QuietOutlineButton(
                    text = "Cancel",
                    borderColor = WarmWhite.copy(alpha = 0.35f),
                    onClick = onDismiss
                )
            }
        }
    }
}

@Composable
fun AdminPanelDialog(
    currentLesson: DailyLesson,
    currentPrinciples: String,
    reportedPostIds: Set<String>,
    onSaveTodayOverride: (title: String, text: String, thoughtQuestion: String, journalPrompt: String) -> Unit,
    onSavePrinciples: (String) -> Unit,
    onUnhidePost: (String) -> Unit,
    onLogoutAdmin: () -> Unit,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rtdbRepo = remember(context) { FirebaseRtdbRepository(context) }

    var lessonTitle by remember { mutableStateOf(currentLesson.title) }
    var lessonText by remember { mutableStateOf(currentLesson.text) }
    var thoughtQuestion by remember { mutableStateOf(currentLesson.thoughtQuestion) }
    var journalPrompt by remember { mutableStateOf(currentLesson.journalPrompt) }
    var principlesText by remember { mutableStateOf(currentPrinciples) }
    var postIdToDelete by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 20.dp),
            shape = RoundedCornerShape(18.dp),
            color = EditorialBg,
            border = BorderStroke(1.dp, HairlineDark)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PureWhitePill
                        ) {
                            Text(
                                text = "ADMIN PANEL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp
                                ),
                                color = PillInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = WarmWhite)
                        }
                    }
                    Text(
                        text = "Owner Controls",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = DisplaySerifFamily
                        ),
                        color = WarmWhite
                    )
                    Text(
                        text = "Session-only owner access. Resets automatically when app closes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey
                    )
                }

                // Edit Today Lesson
                item {
                    SanctuaryCard(containerColor = EditorialSurface, borderColor = HairlineDark) {
                        SectionEyebrow("Edit Today's Lesson", color = MutedGrey)
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminField("Title", lessonTitle) { lessonTitle = it }
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminField("Lesson Text", lessonText, minHeight = 84) { lessonText = it }
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminField("Thought Question", thoughtQuestion) { thoughtQuestion = it }
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminField("Journal Prompt", journalPrompt) { journalPrompt = it }
                        Spacer(modifier = Modifier.height(12.dp))
                        PrimaryBlackButton(
                            text = "Save Today's Override",
                            onClick = {
                                onSaveTodayOverride(lessonTitle, lessonText, thoughtQuestion, journalPrompt)
                                scope.launch {
                                    val cloud = rtdbRepo.saveTodayOverride(
                                        lessonTitle, lessonText, thoughtQuestion, journalPrompt
                                    )
                                    onShowMessage(
                                        if (cloud.isSuccess) "Today's lesson saved to Firebase."
                                        else "Today's lesson updated locally."
                                    )
                                }
                            }
                        )
                    }
                }

                // Edit Community Principles
                item {
                    SanctuaryCard(containerColor = EditorialSurface, borderColor = HairlineDark) {
                        SectionEyebrow("Community Principles", color = MutedGrey)
                        Spacer(modifier = Modifier.height(8.dp))
                        AdminField("Principles Text", principlesText, minHeight = 88) { principlesText = it }
                        Spacer(modifier = Modifier.height(12.dp))
                        SecondaryGoldButton(
                            text = "Save Principles",
                            onClick = {
                                onSavePrinciples(principlesText)
                                scope.launch {
                                    val cloud = rtdbRepo.saveCommunityPrinciples(principlesText)
                                    onShowMessage(
                                        if (cloud.isSuccess) "Community Principles saved to Firebase."
                                        else "Community Principles updated locally."
                                    )
                                }
                            }
                        )
                    }
                }

                // Reported / Hidden Posts
                item {
                    SanctuaryCard(containerColor = EditorialSurface, borderColor = HairlineDark) {
                        SectionEyebrow("Reported & Hidden Posts", color = MutedGrey)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (reportedPostIds.isEmpty()) {
                            Text(
                                text = "No hidden/reported posts on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGrey
                            )
                        } else {
                            reportedPostIds.forEach { postId ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = postId.take(20),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarmWhite
                                    )
                                    QuietOutlineButton(
                                        text = "Unhide",
                                        leadingIcon = Icons.Outlined.Visibility,
                                        borderColor = WarmWhite.copy(alpha = 0.35f),
                                        onClick = { onUnhidePost(postId) },
                                        modifier = Modifier.fillMaxWidth(0.5f)
                                    )
                                }
                                HorizontalDivider(color = HairlineDark)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AdminField("Delete live post ID (optional)", postIdToDelete) { postIdToDelete = it }
                        Spacer(modifier = Modifier.height(8.dp))
                        QuietOutlineButton(
                            text = "Delete Post for Everyone",
                            leadingIcon = Icons.Outlined.DeleteOutline,
                            borderColor = EditorialError.copy(alpha = 0.6f),
                            contentColor = EditorialError,
                            onClick = {
                                val id = postIdToDelete.trim()
                                if (id.isNotEmpty()) {
                                    scope.launch {
                                        val res = rtdbRepo.deleteSharedRoomMessage(id)
                                        if (res.isSuccess) {
                                            postIdToDelete = ""
                                            onShowMessage("Deleted post $id from Shared Room.")
                                        } else {
                                            onShowMessage("Could not delete post: check ID and connection.")
                                        }
                                    }
                                }
                            }
                        )
                    }
                }

                // Export Full Backup + Shared Room + Logout Admin
                item {
                    SanctuaryCard(containerColor = EditorialSurface, borderColor = HairlineDark) {
                        PrimaryBlackButton(
                            text = "Export Full Backup (JSON)",
                            leadingIcon = Icons.Outlined.Download,
                            onClick = {
                                scope.launch {
                                    rtdbRepo.refreshSharedRoomAndPresence()
                                    val posts = rtdbRepo.sharedRoomMessages.value
                                    val cloudReports = rtdbRepo.fetchReportsForBackup()

                                    val backup = JSONObject().apply {
                                        put("version", AppConfig.APP_VERSION)
                                        put("exportedAt", Date().toString())
                                        put("shared_room", JSONArray().apply {
                                            posts.forEach { p ->
                                                put(
                                                    JSONObject().apply {
                                                        put("id", p.id)
                                                        put("senderName", p.senderName)
                                                        put("text", p.text)
                                                        put("time", p.time)
                                                    }
                                                )
                                            }
                                        })
                                        put("reports", JSONArray().apply {
                                            cloudReports.forEach { r ->
                                                put(
                                                    JSONObject().apply {
                                                        put("postId", r["postId"] ?: "")
                                                        put("reporterId", r["reporterId"] ?: "")
                                                        put("reportedAt", r["reportedAt"] ?: "")
                                                    }
                                                )
                                            }
                                        })
                                        put("reported_post_ids_local", JSONArray().apply {
                                            reportedPostIds.forEach { put(it) }
                                        })
                                        put("today_override", JSONObject().apply {
                                            put("title", lessonTitle)
                                            put("text", lessonText)
                                            put("thoughtQuestion", thoughtQuestion)
                                            put("journalPrompt", journalPrompt)
                                        })
                                        put("community_principles", principlesText)
                                    }

                                    ShareHelper.shareJsonFile(
                                        context = context,
                                        fileName = "inner_room_full_backup.json",
                                        jsonContent = backup.toString(2),
                                        chooserTitle = "Export INNER ROOM Full Backup"
                                    )
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        SecondaryGoldButton(
                            text = "Export Shared Room Posts (JSON)",
                            leadingIcon = Icons.Outlined.Download,
                            onClick = {
                                scope.launch {
                                    val ok = rtdbRepo.refreshSharedRoomAndPresence()
                                    if (!ok) {
                                        onShowMessage("Unable to fetch live posts right now.")
                                        return@launch
                                    }
                                    val arr = JSONArray()
                                    rtdbRepo.sharedRoomMessages.value.forEach { p ->
                                        arr.put(
                                            JSONObject().apply {
                                                put("id", p.id)
                                                put("senderName", p.senderName)
                                                put("text", p.text)
                                                put("time", p.time)
                                            }
                                        )
                                    }
                                    ShareHelper.shareJsonFile(
                                        context = context,
                                        fileName = "inner_room_shared_posts.json",
                                        jsonContent = arr.toString(2),
                                        chooserTitle = "Export Shared Room Posts"
                                    )
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        QuietOutlineButton(
                            text = "Logout Admin",
                            leadingIcon = Icons.Outlined.Logout,
                            borderColor = EditorialError.copy(alpha = 0.6f),
                            contentColor = EditorialError,
                            onClick = {
                                onLogoutAdmin()
                                onDismiss()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminField(
    label: String,
    value: String,
    minHeight: Int = 52,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp
                ),
                color = MutedGrey
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight.dp),
        textStyle = MaterialTheme.typography.bodySmall.copy(color = WarmWhite),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = EditorialElevated,
            unfocusedContainerColor = EditorialElevated,
            focusedBorderColor = WarmWhite.copy(alpha = 0.5f),
            unfocusedBorderColor = HairlineDark,
            cursorColor = WarmWhite
        )
    )
}
