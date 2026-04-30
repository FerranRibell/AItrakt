package com.ribell.aitrakt.ui.screens.dashboard

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ribell.aitrakt.R
import com.ribell.aitrakt.data.local.entities.HistoryEntity
import com.ribell.aitrakt.data.local.entities.HistoryWithMedia
import com.ribell.aitrakt.data.local.entities.MediaEntity
import com.ribell.aitrakt.ui.components.shimmerBrush
import com.ribell.aitrakt.ui.theme.AiTraktTheme
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val historyGrouped by viewModel.historyGrouped.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(historyGrouped) {
        android.util.Log.d(
            "DashboardScreen",
            "HistoryGrouped updated: ${historyGrouped.size} groups, total items: ${historyGrouped.values.sumOf { it.size }}"
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Library",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (isLoading && historyGrouped.isEmpty()) {
            DashboardLoadingContent(modifier = Modifier.padding(innerPadding))
        } else {
            DashboardContent(
                historyGrouped = historyGrouped,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun DashboardLoadingContent(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        repeat(5) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(160.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(brush)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DashboardContent(
    historyGrouped: Map<String, List<HistoryWithMedia>>,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        historyGrouped.forEach { (monthYear, items) ->
            stickyHeader {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = monthYear.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier
                            .padding(vertical = 16.dp, horizontal = 20.dp)
                    )
                }
            }

            items(items) { item ->
                val historyEntry = item.history
                val media = item.media
                if (media != null) {
                    MediaItemCard(
                        media = media,
                        historyEntry = historyEntry,
                        onClick = {
                            val url = if (media.type == "movie") {
                                "https://trakt.tv/movies/${media.traktId}"
                            } else {
                                "https://trakt.tv/shows/${media.showTraktId ?: media.traktId}"
                            }
                            uriHandler.openUri(url)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MediaItemCard(
    media: MediaEntity,
    historyEntry: HistoryEntity,
    onClick: () -> Unit
) {
    val dateTimeFormatter = remember {
        DateTimeFormatter.ofPattern("MMM dd, HH:mm", Locale.getDefault())
    }

    val formattedDate = remember(historyEntry.watchedAt) {
        try {
            val zonedDateTime = ZonedDateTime.parse(historyEntry.watchedAt)
            zonedDateTime.format(dateTimeFormatter)
        } catch (_: Exception) {
            historyEntry.watchedAt.take(10)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .height(160.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(2 / 3f)
                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                val imageUrl = if (media.posterPath != null) {
                    "https://image.tmdb.org/t/p/w500${media.posterPath}"
                } else null

                AsyncImage(
                    model = imageUrl,
                    contentDescription = media.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.placeholder),
                    error = painterResource(R.drawable.placeholder)
                )

                // "Glass" overlay for the image
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f)),
                                startY = 100f
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxHeight()
                    .weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = media.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (media.type == "episode") {
                        val epInfo = "S${
                            media.season?.toString()?.padStart(2, '0')
                        }E${media.number?.toString()?.padStart(2, '0')}"
                        Text(
                            text = "$epInfo • ${media.episodeTitle ?: "Unknown"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "${if (media.type == "episode") "TV Show" else "Movie"} • ${media.year ?: "N/A"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SuggestionChip(
                        onClick = { },
                        label = {
                            Text(
                                text = formattedDate,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    AiTraktTheme {
        DashboardContent(
            historyGrouped = mapOf(
                "October 2023" to listOf(
                    HistoryWithMedia(
                        HistoryEntity(1, 1, "2023-10-27T10:00:00.000Z", "movie"),
                        MediaEntity(
                            1,
                            "Inception",
                            2010,
                            "movie",
                            27205,
                            null,
                            posterPath = "/9gk7Fn9sVAsOX7bp69D6XpTqNSt.jpg"
                        )
                    )
                ),
                "September 2023" to listOf(
                    HistoryWithMedia(
                        HistoryEntity(2, 2, "2023-09-26T20:00:00.000Z", "episode"),
                        MediaEntity(
                            2,
                            "Breaking Bad",
                            2008,
                            "episode",
                            1396,
                            null,
                            posterPath = "/ggFHUXNuqzhl79pYvzd6pyS12F.jpg",
                            season = 1,
                            number = 1,
                            episodeTitle = "Pilot",
                            showTraktId = 1
                        )
                    )
                )
            )
        )
    }
}
