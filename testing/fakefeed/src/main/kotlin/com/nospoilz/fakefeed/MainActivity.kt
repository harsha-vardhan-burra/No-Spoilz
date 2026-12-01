package com.nospoilz.fakefeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Image

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FakeFeedTheme {
                FakeFeedScreen()
            }
        }
    }
}

@Composable
fun FakeFeedScreen() {
    val posts = listOf(
        PostData(
            author = "movie_fan_42",
            handle = "@movie_fan_42",
            content = "Just saw The Midnight Crown! The ending where the king sacrifices himself for the kingdom had me in tears 😭 #TheMidnightCrown #MovieNight",
            mediaType = MediaType.Text,
            timestamp = "2h ago"
        ),
        PostData(
            author = "cinema_lover",
            handle = "@cinema_lover",
            content = "The Midnight Crown trailer looks amazing! Can't wait for the release next month. The cinematography is stunning. #TheMidnightCrown #Trailer",
            mediaType = MediaType.Image,
            timestamp = "4h ago"
        ),
        PostData(
            author = "spoiler_alert_bot",
            handle = "@spoiler_alert_bot",
            content = "SPOILER: In The Midnight Crown, the queen is actually the villain's sister! The twist at the end changes everything. #TheMidnightCrown #Spoiler",
            mediaType = MediaType.Text,
            timestamp = "1h ago"
        ),
        PostData(
            author = "game_reviewer",
            handle = "@game_reviewer",
            content = "Starbound Odyssey review: 9/10. The final boss reveal connects to the first game perfectly. No spoilers here, just praise for the writing! #StarboundOdyssey #Gaming",
            mediaType = MediaType.Video,
            timestamp = "30m ago"
        ),
        PostData(
            author = "book_worm",
            handle = "@book_worm",
            content = "Finished The Last Chronicle yesterday. That ending though... when the protagonist realizes they've been the antagonist all along 🤯 #TheLastChronicle #Books",
            mediaType = MediaType.Image,
            timestamp = "5h ago"
        ),
        PostData(
            author = "streamer_daily",
            handle = "@streamer_daily",
            content = "LIVE NOW: Playing through The Midnight Crown for the first time! Come join the adventure! #TheMidnightCrown #LiveStream",
            mediaType = MediaType.Video,
            timestamp = "LIVE"
        ),
        PostData(
            author = "fan_theory_central",
            handle = "@fan_theory_central",
            content = "Theory: The Midnight Crown post-credit scene hints at a sequel where the prince returns. The symbol on the door matches the ancient prophecy! #TheMidnightCrown #Theory",
            mediaType = MediaType.Text,
            timestamp = "6h ago"
        ),
        PostData(
            author = "movie_nights",
            handle = "@movie_nights",
            content = "Weekend watchlist: The Midnight Crown, Starbound Odyssey, The Last Chronicle. Which one should I watch first? #MovieNight #Recommendations",
            mediaType = MediaType.Image,
            timestamp = "8h ago"
        )
    )

    androidx.compose.material3.Scaffold(
        topBar = {
            androidx.compose.material3.TopAppBar(
                title = { Text("FakeFeed", style = androidx.compose.material3.MaterialTheme.typography.titleLarge) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(posts) { post ->
                PostCard(post = post)
            }
        }
    }
}

@Composable
fun PostCard(post: PostData) {
    val colors = androidx.compose.material3.MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            androidx.compose.material3.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Person,
                        contentDescription = "Avatar",
                        modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    )
                    Column {
                        Text(text = post.author, style = androidx.compose.material3.MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(text = "${post.handle} • ${post.timestamp}", style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
                // Media type indicator
                androidx.compose.material3.Icon(
                    imageVector = when (post.mediaType) {
                        MediaType.Image -> Image
                        MediaType.Video -> Videocam
                        else -> Person
                    },
                    contentDescription = "Media type",
                    tint = colors.onSurfaceVariant
                )
            }

            // Media placeholder
            when (post.mediaType) {
                MediaType.Image -> {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.0f)
                            .background(colors.surfaceVariant)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Image,
                            contentDescription = "Image placeholder",
                            modifier = Modifier.align(Alignment.Center),
                            tint = colors.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
                MediaType.Video -> {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Videocam,
                            contentDescription = "Video placeholder",
                            modifier = Modifier.align(Alignment.Center),
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Content
            Text(
                text = post.content,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )

            // Actions
            androidx.compose.material3.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ActionButton(icon = androidx.compose.material.icons.filled.Favorite, label = "124", onClick = {})
                ActionButton(icon = androidx.compose.material.icons.filled.ChatBubbleOutline, label = "42", onClick = {})
                ActionButton(icon = androidx.compose.material.icons.filled.Share, label = "Share", onClick = {})
            }
        }
    }
}

@Composable
fun ActionButton(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = Modifier.padding(4.dp)
    ) {
        androidx.compose.material3.Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            androidx.compose.material3.Icon(imageVector = icon, contentDescription = label)
            Text(text = label, style = androidx.compose.material3.MaterialTheme.typography.labelMedium)
        }
    }
}

data class PostData(
    val author: String,
    val handle: String,
    val content: String,
    val mediaType: MediaType,
    val timestamp: String
)

enum class MediaType {
    Text, Image, Video
}

@Composable
fun FakeFeedTheme(content: @Composable () -> Unit) {
    androidx.compose.material3.MaterialTheme(content = content)
}