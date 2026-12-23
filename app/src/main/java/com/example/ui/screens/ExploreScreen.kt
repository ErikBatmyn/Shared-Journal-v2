package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LibraryBook
import com.example.data.model.LibraryCatalog
import com.example.ui.components.PrimaryBlackButton
import com.example.ui.components.QuietOutlineButton
import com.example.ui.components.SanctuaryCard
import com.example.ui.components.SecondaryGoldButton
import com.example.ui.components.StaggeredFadeUp
import com.example.ui.theme.DisplaySerifFamily
import com.example.ui.theme.EditorialBg
import com.example.ui.theme.EditorialElevated
import com.example.ui.theme.EditorialOrange
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.HairlineDark
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PillInk
import com.example.ui.theme.PureWhitePill
import com.example.ui.theme.SubtleGrey
import com.example.ui.theme.WarmWhite
import com.example.util.ShareHelper

@Composable
fun ExploreScreen(
    books: List<LibraryBook>,
    savedBookIds: Set<String>,
    selectedTopic: String,
    searchQuery: String,
    onSelectTopic: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSaveBook: (LibraryBook) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchExpanded by remember { mutableStateOf(searchQuery.isNotBlank()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(EditorialBg),
        contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // EDITORIAL "MY LIBRARY" HEADER — serif title left, search icon right
        item(key = "library_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Library",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = DisplaySerifFamily,
                                fontSize = 30.sp,
                                lineHeight = 36.sp
                            ),
                            color = WarmWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "CURATED CLASSICS  •  ${books.size} ${if (books.size == 1) "BOOK" else "BOOKS"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                letterSpacing = 1.4.sp
                            ),
                            color = MutedGrey
                        )
                    }
                    IconButton(
                        onClick = {
                            if (searchExpanded && searchQuery.isNotEmpty()) {
                                onSearchQueryChange("")
                            }
                            searchExpanded = !searchExpanded
                        },
                        modifier = Modifier.testTag("library_search_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Outlined.Close else Icons.Outlined.Search,
                            contentDescription = if (searchExpanded) "Close search" else "Search library",
                            tint = WarmWhite
                        )
                    }
                }

                AnimatedVisibility(visible = searchExpanded || searchQuery.isNotBlank()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp)
                            .testTag("library_search_input"),
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Search title, author, or theme...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SubtleGrey
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MutedGrey
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.cd_search_clear),
                                        tint = MutedGrey
                                    )
                                }
                            }
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = WarmWhite),
                        shape = CircleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = EditorialSurface,
                            unfocusedContainerColor = EditorialSurface,
                            focusedBorderColor = WarmWhite.copy(alpha = 0.55f),
                            unfocusedBorderColor = HairlineDark,
                            cursorColor = WarmWhite
                        )
                    )
                }
            }
        }

        // HORIZONTAL PILL FILTER CHIPS — active white fill / black text, others transparent
        item(key = "library_filter_chips") {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_topic_chip_row"),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LibraryCatalog.topics, key = { it }) { topic ->
                    val isSelected = topic == selectedTopic
                    val chipLabel = if (topic == "All Topics") "All" else topic
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectTopic(topic) }
                            .testTag("library_chip_${chipLabel.lowercase().replace(" ", "_")}"),
                        shape = CircleShape,
                        color = if (isSelected) PureWhitePill else Color.Transparent,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) PureWhitePill else HairlineDark
                        )
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = chipLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    letterSpacing = 1.2.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) PillInk else WarmWhite.copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item(key = "library_divider") {
            HorizontalDivider(
                color = HairlineDark,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (books.isEmpty()) {
            item(key = "library_empty") {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SanctuaryCard(
                        containerColor = EditorialSurface,
                        borderColor = HairlineDark
                    ) {
                        Text(
                            text = "No books match that filter.",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DisplaySerifFamily
                            ),
                            color = WarmWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try searching another author or switching back to All.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedGrey
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        SecondaryGoldButton(
                            text = "Reset Filters",
                            onClick = {
                                onSearchQueryChange("")
                                onSelectTopic("All Topics")
                            }
                        )
                    }
                }
            }
        } else {
            itemsIndexed(books, key = { _, book -> book.id }) { idx, book ->
                val isSaved = savedBookIds.contains(book.id)
                StaggeredFadeUp(
                    index = idx,
                    baseDelayMs = 60,
                    stepDelayMs = 60,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    LibraryBookCard(
                        book = book,
                        isSaved = isSaved,
                        onReadOrBorrow = {
                            val opened = ShareHelper.openExternalUrl(context, book.url)
                            if (!opened) {
                                onShowMessage("No browser available to open this book link.")
                            }
                        },
                        onToggleSave = { onToggleSaveBook(book) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryBookCard(
    book: LibraryBook,
    isSaved: Boolean,
    onReadOrBorrow: () -> Unit,
    onToggleSave: () -> Unit
) {
    val isFreePdf = book.type.contains("PDF", ignoreCase = true)

    SanctuaryCard(
        containerColor = EditorialSurface,
        borderColor = HairlineDark
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = book.topic.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp
                ),
                color = MutedGrey
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isFreePdf) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(EditorialOrange)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = book.type.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = if (isFreePdf) WarmWhite else MutedGrey
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = DisplaySerifFamily,
                fontSize = 22.sp,
                lineHeight = 28.sp
            ),
            color = WarmWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "by ${book.author}",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = DisplaySerifFamily,
                fontStyle = FontStyle.Italic
            ),
            color = MutedGrey
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = book.description,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            color = MutedGrey
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = HairlineDark)
        Spacer(modifier = Modifier.height(14.dp))

        PrimaryBlackButton(
            text = if (isFreePdf) "Read Free PDF" else "Borrow / View Book",
            leadingIcon = Icons.AutoMirrored.Outlined.MenuBook,
            onClick = onReadOrBorrow,
            modifier = Modifier.testTag("read_book_${book.id}")
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (isSaved) {
            QuietOutlineButton(
                text = "Saved in My Room",
                leadingIcon = Icons.Outlined.BookmarkAdded,
                borderColor = WarmWhite.copy(alpha = 0.5f),
                contentColor = WarmWhite,
                containerColor = EditorialElevated,
                onClick = onToggleSave,
                modifier = Modifier.testTag("save_book_${book.id}")
            )
        } else {
            SecondaryGoldButton(
                text = "Save to My Room",
                leadingIcon = Icons.Outlined.BookmarkBorder,
                onClick = onToggleSave,
                modifier = Modifier.testTag("save_book_${book.id}")
            )
        }
    }
}
