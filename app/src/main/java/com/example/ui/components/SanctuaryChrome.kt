package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DoorFront
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.AppConfig
import com.example.R
import com.example.ui.InnerRoomTab
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.EditorialElevated
import com.example.ui.theme.EditorialOrange
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.HairlineDark
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PillInk
import com.example.ui.theme.PureWhitePill
import com.example.ui.theme.WarmWhite
import com.example.util.ShareHelper
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Subtle warm editorial film toning for photography on soft charcoal surfaces.
 */
fun rememberWarmSepiaColorFilter(): ColorFilter {
    val b = 0.90f
    val s = 0.08f
    val inv = 1f - s
    val matrix = ColorMatrix(
        floatArrayOf(
            b * (inv + s * 0.393f), b * (s * 0.769f), b * (s * 0.189f), 0f, 0f,
            b * (s * 0.349f), b * (inv + s * 0.686f), b * (s * 0.168f), 0f, 0f,
            b * (s * 0.272f), b * (s * 0.534f), b * (inv + s * 0.131f), 0f, -2f,
            0f, 0f, 0f, 1f, 0f
        )
    )
    return ColorFilter.colorMatrix(matrix)
}

@Composable
fun WarmFilteredBannerImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    imageAlpha: Float = 1f
) {
    val filter = remember { rememberWarmSepiaColorFilter() }
    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        colorFilter = filter,
        alpha = imageAlpha,
        modifier = modifier
    )
}

@Composable
fun WarmPaperGrainOverlay(modifier: Modifier = Modifier) {
    // Editorial library aesthetic stays crisp and quiet without decorative grain noise.
    Spacer(modifier = modifier.size(0.dp))
}

@Composable
fun BurntOrangeUnderline(
    width: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    // Thin crisp editorial rule
    Box(
        modifier = modifier
            .width(width)
            .height(1.dp)
            .background(WarmWhite.copy(alpha = 0.35f))
    )
}

@Composable
fun SanctuaryLogoImage(
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String = "INNER ROOM logo"
) {
    Image(
        painter = painterResource(id = R.drawable.ic_inner_room_logo),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

@Composable
fun SanctuarySplashScreen(
    onEnterClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "splash_logo_fade"
    )

    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EditorialBg)
            .testTag("startup_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        WarmFilteredBannerImage(
            drawableRes = R.drawable.img_sanctuary_hero,
            contentDescription = "",
            imageAlpha = 0.22f,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle warm center light line hinting at parting wooden doors
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .width(120.dp)
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFFFFE4BD).copy(alpha = 0.08f * contentAlpha),
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            EditorialBg.copy(alpha = 0.72f),
                            EditorialBg.copy(alpha = 0.65f),
                            EditorialBg.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SanctuaryLogoImage(
                size = 152.dp,
                contentDescription = "INNER ROOM open door logo"
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = DisplaySerifFamily,
                    fontSize = 26.sp,
                    letterSpacing = 0.6.sp
                ),
                color = WarmWhite,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    letterSpacing = 1.6.sp
                ),
                color = EditorialOrange,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(1.dp)
                    .background(WarmWhite.copy(alpha = 0.45f))
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.motto_ref),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = DisplaySerifFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp
                ),
                color = WarmWhite.copy(alpha = 0.88f),
                textAlign = TextAlign.Center
            )
            if (onEnterClick != null) {
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = onEnterClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhitePill,
                        contentColor = PillInk
                    ),
                    contentPadding = PaddingValues(horizontal = 36.dp, vertical = 12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("splash_enter_button")
                ) {
                    Text(
                        text = "ENTER",
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 1.8.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SanctuaryLoadingState(
    message: String = "Entering the quiet room…",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SanctuaryLogoImage(size = 36.dp)
        CircularProgressIndicator(
            color = WarmWhite,
            trackColor = HairlineDark,
            strokeWidth = 2.dp,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = DisplaySerifFamily,
                fontStyle = FontStyle.Italic
            ),
            color = MutedGrey
        )
    }
}

@Composable
fun SanctuaryTopHeader(
    onHeaderLogoLongPress: () -> Unit = {},
    soundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorialBg)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SanctuaryLogoImage(
                size = 34.dp,
                contentDescription = "INNER ROOM header logo",
                modifier = Modifier
                    .testTag("header_logo")
                    .pointerInput(onHeaderLogoLongPress) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            val released = withTimeoutOrNull(3000L) {
                                waitForUpOrCancellation()
                            }
                            if (released == null) {
                                onHeaderLogoLongPress()
                            }
                        }
                    }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = DisplaySerifFamily,
                        fontSize = 17.sp,
                        letterSpacing = 0.2.sp
                    ),
                    color = WarmWhite
                )
                Text(
                    text = stringResource(R.string.tagline),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        letterSpacing = 1.4.sp
                    ),
                    color = MutedGrey
                )
            }
            androidx.compose.material3.IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("header_sound_toggle")
            ) {
                Icon(
                    imageVector = if (soundEnabled) {
                        Icons.AutoMirrored.Outlined.VolumeUp
                    } else {
                        Icons.AutoMirrored.Outlined.VolumeOff
                    },
                    contentDescription = if (soundEnabled) "Sound On" else "Sound Off",
                    tint = if (soundEnabled) WarmWhite.copy(alpha = 0.85f) else MutedGrey,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        HorizontalDivider(thickness = 1.dp, color = HairlineDark)
    }
}

@Composable
fun SanctuaryBottomNav(
    currentTab: InnerRoomTab,
    onSelectTab: (InnerRoomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = EditorialBg,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            HorizontalDivider(thickness = 1.dp, color = HairlineDark)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                InnerRoomTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val activeIcon: ImageVector
                    val inactiveIcon: ImageVector
                    when (tab) {
                        InnerRoomTab.TODAY -> {
                            activeIcon = Icons.Filled.WbSunny
                            inactiveIcon = Icons.Outlined.WbSunny
                        }
                        InnerRoomTab.EXPLORE -> {
                            activeIcon = Icons.Filled.AutoStories
                            inactiveIcon = Icons.Outlined.AutoStories
                        }
                        InnerRoomTab.JOURNAL -> {
                            activeIcon = Icons.Filled.EditNote
                            inactiveIcon = Icons.Outlined.EditNote
                        }
                        InnerRoomTab.SHARED -> {
                            activeIcon = Icons.Filled.Forum
                            inactiveIcon = Icons.Outlined.Forum
                        }
                        InnerRoomTab.MY_ROOM -> {
                            activeIcon = Icons.Filled.DoorFront
                            inactiveIcon = Icons.Outlined.DoorFront
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 62.dp)
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.route}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth(0.55f)
                                    .height(2.dp)
                                    .background(WarmWhite)
                            )
                        }
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (selected) activeIcon else inactiveIcon,
                                contentDescription = tab.label,
                                tint = if (selected) WarmWhite else MutedGrey,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    letterSpacing = 0.9.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (selected) WarmWhite else MutedGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SanctuaryCard(
    modifier: Modifier = Modifier,
    containerColor: Color = EditorialSurface,
    borderColor: Color = HairlineDark,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            horizontalAlignment = Alignment.Start,
            content = content
        )
    }
}

@Composable
fun SanctuaryEmptyStateCard(
    message: String,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    headerContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    SanctuaryCard(
        modifier = if (testTag != null) modifier.testTag(testTag) else modifier,
        containerColor = EditorialSurface,
        borderColor = HairlineDark,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp)
    ) {
        if (headerContent != null) {
            headerContent()
            Spacer(modifier = Modifier.height(16.dp))
        }
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(1.dp)
                .background(WarmWhite.copy(alpha = 0.4f))
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = DisplaySerifFamily,
                fontStyle = FontStyle.Italic,
                lineHeight = 26.sp
            ),
            color = WarmWhite,
            textAlign = TextAlign.Start
        )
    }
}

/**
 * Primary action: crisp white pill (#FFFFFF) rounded 999.dp with black uppercase text.
 */
@Composable
fun PrimaryBlackButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = PureWhitePill,
            contentColor = PillInk,
            disabledContainerColor = PureWhitePill.copy(alpha = 0.35f),
            disabledContentColor = PillInk.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/**
 * Secondary action: subtle editorial outline pill rounded 999.dp with warm white uppercase text.
 */
@Composable
fun SecondaryGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, if (enabled) WarmWhite.copy(alpha = 0.55f) else HairlineDark),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = WarmWhite,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = MutedGrey
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun QuietOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    borderColor: Color = HairlineDark,
    contentColor: Color = WarmWhite,
    containerColor: Color = Color.Transparent
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp)
        )
    }
}

@Composable
fun SectionEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MutedGrey
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 10.5.sp,
            letterSpacing = 1.6.sp
        ),
        color = color,
        modifier = modifier
    )
}

@Composable
fun TopicPill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = EditorialElevated,
    contentColor: Color = MutedGrey,
    borderColor: Color = HairlineDark
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 1.2.sp
            ),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PrivacyFooterNote(
    text: String = stringResource(R.string.privacy_note_local),
    modifier: Modifier = Modifier,
    color: Color = MutedGrey
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = Icons.Outlined.Lock,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = color,
            textAlign = TextAlign.Start
        )
    }
}

@Composable
fun FounderFeedbackCard(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    SanctuaryCard(
        modifier = modifier,
        containerColor = EditorialSurface,
        borderColor = HairlineDark,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp)
    ) {
        SectionEyebrow("Feedback & Contact")
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tell me how it made you feel in one word.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = DisplaySerifFamily,
                fontStyle = FontStyle.Italic
            ),
            color = WarmWhite,
            textAlign = TextAlign.Start
        )
        Spacer(modifier = Modifier.height(14.dp))
        QuietOutlineButton(
            text = "Send feedback to Erick on WhatsApp",
            leadingIcon = Icons.Outlined.ChatBubbleOutline,
            borderColor = WarmWhite.copy(alpha = 0.35f),
            onClick = {
                val opened = ShareHelper.openExternalUrl(context, AppConfig.WHATSAPP_FEEDBACK_URL)
                if (!opened) onShowMessage("WhatsApp or a browser is not available.")
            },
            modifier = Modifier.testTag("feedback_whatsapp_button")
        )
        Spacer(modifier = Modifier.height(10.dp))
        QuietOutlineButton(
            text = "Email Erick",
            leadingIcon = Icons.Outlined.Email,
            borderColor = WarmWhite.copy(alpha = 0.35f),
            onClick = {
                val opened = ShareHelper.openExternalUrl(context, AppConfig.EMAIL_FEEDBACK_URI)
                if (!opened) onShowMessage("No email app available on this device.")
            },
            modifier = Modifier.testTag("feedback_email_button")
        )
        Spacer(modifier = Modifier.height(10.dp))
        QuietOutlineButton(
            text = "Facebook",
            leadingIcon = Icons.Outlined.Public,
            borderColor = WarmWhite.copy(alpha = 0.35f),
            onClick = {
                val opened = ShareHelper.openExternalUrl(context, AppConfig.FACEBOOK_LINK)
                if (!opened) onShowMessage("No browser available to open Facebook.")
            },
            modifier = Modifier.testTag("feedback_facebook_button")
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = HairlineDark)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Built in Zambia, for quiet thinkers everywhere. — Erick",
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = DisplaySerifFamily,
                fontStyle = FontStyle.Italic,
                lineHeight = 20.sp
            ),
            color = MutedGrey,
            textAlign = TextAlign.Start
        )
    }
}
