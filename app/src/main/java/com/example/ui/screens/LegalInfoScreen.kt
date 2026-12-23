package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.BurntOrangeUnderline
import com.example.ui.components.FounderFeedbackCard
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SanctuaryLogoImage
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.WarmFilteredBannerImage
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.EditorialOrange
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.HairlineDark
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.WarmWhite

enum class LegalInfoPage {
    PRIVACY,
    TERMS,
    ABOUT
}

@Composable
fun LegalInfoScreen(
    page: LegalInfoPage,
    communityPrinciples: String,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val title = when (page) {
        LegalInfoPage.PRIVACY -> "Privacy Policy"
        LegalInfoPage.TERMS -> "Terms of Use"
        LegalInfoPage.ABOUT -> "About INNER ROOM"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EditorialBg)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = EditorialBg,
            tonalElevation = 0.dp
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = WarmWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = DisplaySerifFamily
                        ),
                        color = WarmWhite
                    )
                }
                HorizontalDivider(color = HairlineDark)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (page) {
                LegalInfoPage.PRIVACY -> {
                    item {
                        SanctuaryCard(containerColor = EditorialSurface, borderColor = HairlineDark) {
                            SectionEyebrow("Private By Design", color = MutedGrey)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Your inner life stays on your phone.",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = DisplaySerifFamily
                                ),
                                color = WarmWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            BurntOrangeUnderline()
                        }
                    }
                    item {
                        InfoSectionCard(
                            heading = "On-Device Storage",
                            body = "Your Journal entries, Gratitude moments, gratitude photos, and My Room saved books are stored strictly on your device. They are never uploaded to any server."
                        )
                    }
                    item {
                        InfoSectionCard(
                            heading = "Control Over Your Data",
                            body = "You may export a JSON copy of your personal data or delete all local data from My Room at any time."
                        )
                    }
                    item {
                        InfoSectionCard(
                            heading = "Live Shared Room",
                            body = "Thoughts posted to the live Shared Room are public anonymous reflections stored in Firebase Firestore so all signed-in thinkers can read them. Google Sign-In is used only to prevent spam and abuse; your email and name are never displayed publicly. Reported posts are reviewed privately by the owner."
                        )
                    }
                    item {
                        InfoSectionCard(
                            heading = "What We Never Do",
                            body = "No likes. No followers. No rankings. No ads. No selling data. No selfie collection."
                        )
                    }
                }

                LegalInfoPage.TERMS -> {
                    item {
                        SanctuaryCard(containerColor = EditorialSurface, borderColor = HairlineDark) {
                            SectionEyebrow("Community Principles", color = MutedGrey)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = communityPrinciples,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = DisplaySerifFamily,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 24.sp
                                ),
                                color = WarmWhite
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            BurntOrangeUnderline()
                        }
                    }
                    item {
                        InfoSectionCard(
                            heading = "Conduct in the Sanctuary",
                            body = "INNER ROOM is a quiet intellectual sanctuary. Insults, hate speech, spam, self-promotion, external links, and explicit content are prohibited. Users are responsible for the words they post."
                        )
                    }
                    item {
                        InfoSectionCard(
                            heading = "Moderation Authority",
                            body = "To protect the calm of the room, posts may be automatically filtered, hidden locally by readers, or permanently removed by the owner."
                        )
                    }
                    item {
                        InfoSectionCard(
                            heading = "Library Sources",
                            body = "All books linked in Explore Library are either free public-domain works from Project Gutenberg or legal borrow/reference pages on Open Library. Copyrighted books are never hosted inside INNER ROOM."
                        )
                    }
                }

                LegalInfoPage.ABOUT -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = EditorialSurface,
                            border = BorderStroke(1.dp, HairlineDark)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                WarmFilteredBannerImage(
                                    drawableRes = R.drawable.zambia_golden_hour_1797985977073,
                                    contentDescription = "Zambian landscape at golden hour",
                                    modifier = Modifier.matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    EditorialBg.copy(alpha = 0.56f),
                                                    EditorialBg.copy(alpha = 0.78f),
                                                    EditorialBg.copy(alpha = 0.94f)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 24.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    SanctuaryLogoImage(size = 56.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontFamily = DisplaySerifFamily,
                                            fontSize = 28.sp
                                        ),
                                        color = WarmWhite
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(R.string.tagline),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            letterSpacing = 1.5.sp
                                        ),
                                        color = EditorialOrange
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    BurntOrangeUnderline(width = 48.dp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = stringResource(R.string.motto_quote),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = DisplaySerifFamily,
                                            fontStyle = FontStyle.Italic,
                                            lineHeight = 22.sp
                                        ),
                                        color = WarmWhite
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = stringResource(R.string.motto_ref).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            letterSpacing = 1.3.sp
                                        ),
                                        color = MutedGrey
                                    )
                                }
                            }
                        }
                    }
                    item {
                        InfoSectionCard(
                            heading = "Why INNER ROOM Exists",
                            body = "If social media is the noisy street, INNER ROOM is the quiet room you go back to to remember who you are. It was built for thinkers and readers who want to learn, reflect, and grow quietly without vanity metrics."
                        )
                    }
                    item {
                        SanctuaryCard(
                            containerColor = EditorialSurface,
                            borderColor = HairlineDark
                        ) {
                            Text(
                                text = "Think deeply. Read timeless works. Notice ordinary grace. Leave the room calmer than you entered.",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = DisplaySerifFamily,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = 24.sp
                                ),
                                color = WarmWhite
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = HairlineDark)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "INNER ROOM v1.0 • Editorial Sanctuary",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.2.sp
                                ),
                                color = MutedGrey
                            )
                        }
                    }
                    item {
                        FounderFeedbackCard(onShowMessage = onShowMessage)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun InfoSectionCard(
    heading: String,
    body: String
) {
    SanctuaryCard(
        containerColor = EditorialSurface,
        borderColor = HairlineDark
    ) {
        Text(
            text = heading,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = DisplaySerifFamily
            ),
            color = WarmWhite
        )
        Spacer(modifier = Modifier.height(6.dp))
        BurntOrangeUnderline(width = 36.dp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = MutedGrey
        )
    }
}
