package com.nexora.app

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class VideoProvider(
    val key: String,
    val title: String,
    val description: String,
    val icon: ImageVector
)

private val videoProvidersByCategory = mapOf(
    "Featured" to listOf(
        VideoProvider("youtube", "YouTube", "Videos and creator channels", Icons.Filled.PlayCircle),
        VideoProvider("tiktok", "TikTok", "Short videos and creators", Icons.Filled.CameraAlt),
        VideoProvider("instagram", "Instagram Reels", "Public reels and creators", Icons.Filled.CameraAlt),
        VideoProvider("archive", "Internet Archive", "Open films and public collections", Icons.Filled.VideoLibrary)
    ),
    "Movies" to listOf(
        VideoProvider("youtube", "YouTube", "Search official full-movie channels", Icons.Filled.PlayCircle),
        VideoProvider("archive", "Internet Archive", "Search public and open film collections", Icons.Filled.VideoLibrary),
        VideoProvider("vimeo", "Vimeo", "Independent films and documentaries", Icons.Filled.Movie),
        VideoProvider("dailymotion", "Dailymotion", "More movie and video results", Icons.Filled.PlayCircle)
    ),
    "Animation" to listOf(
        VideoProvider("youtube", "YouTube", "Animation films and shorts", Icons.Filled.PlayCircle),
        VideoProvider("vimeo", "Vimeo", "Independent animation", Icons.Filled.Movie),
        VideoProvider("archive", "Internet Archive", "Open animation collections", Icons.Filled.VideoLibrary)
    ),
    "Documentary" to listOf(
        VideoProvider("youtube", "YouTube", "Documentaries from official channels", Icons.Filled.PlayCircle),
        VideoProvider("archive", "Internet Archive", "Public documentary collections", Icons.Filled.VideoLibrary),
        VideoProvider("vimeo", "Vimeo", "Independent documentaries", Icons.Filled.Movie),
        VideoProvider("ted", "TED", "Talks and educational stories", Icons.Filled.School)
    ),
    "Shorts" to listOf(
        VideoProvider("tiktok", "TikTok", "Browse short-video search results", Icons.Filled.CameraAlt),
        VideoProvider("instagram", "Instagram Reels", "Browse public Reels and hashtags", Icons.Filled.CameraAlt),
        VideoProvider("youtube_shorts", "YouTube Shorts", "Short-form videos and creators", Icons.Filled.PlayCircle),
        VideoProvider("dailymotion", "Dailymotion", "Short clips and highlights", Icons.Filled.VideoLibrary)
    ),
    "Sports" to listOf(
        VideoProvider("youtube", "YouTube", "Sports highlights and official channels", Icons.Filled.SportsSoccer),
        VideoProvider("tiktok", "TikTok", "Short sports clips", Icons.Filled.CameraAlt),
        VideoProvider("instagram", "Instagram Reels", "Sports creators and public Reels", Icons.Filled.CameraAlt),
        VideoProvider("dailymotion", "Dailymotion", "Sports clips and highlights", Icons.Filled.VideoLibrary)
    ),
    "Education" to listOf(
        VideoProvider("youtube", "YouTube", "Lessons and educational channels", Icons.Filled.PlayCircle),
        VideoProvider("khan", "Khan Academy", "Structured learning videos", Icons.Filled.School),
        VideoProvider("ted", "TED", "Ideas, talks and explainers", Icons.Filled.School),
        VideoProvider("archive", "Internet Archive", "Lectures and educational collections", Icons.Filled.VideoLibrary)
    )
)

@Composable
fun VideoDiscoverySources(
    category: String,
    defaultQuery: String,
    onOpenUrl: (String) -> Unit
) {
    var searchText by remember(category) { mutableStateOf(defaultQuery) }
    val providers = videoProvidersByCategory[category] ?: videoProvidersByCategory.getValue("Featured")
    val activeQuery = searchText.trim().ifBlank { defaultQuery }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "DISCOVER FROM VIDEO PLATFORMS",
            color = MaterialTheme.colorScheme.secondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search videos in this category", fontSize = 11.sp) },
            leadingIcon = { Icon(Icons.Filled.Language, contentDescription = null) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                onOpenUrl(providerSearchUrl(providers.first().key, activeQuery))
            })
        )
        Text(
            "Pilih sumber untuk melihat hasil terbaru langsung dari platform tersebut.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )
        providers.chunked(2).forEach { rowProviders ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowProviders.forEach { provider ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(19.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
                                RoundedCornerShape(19.dp)
                            )
                            .clickable {
                                onOpenUrl(providerSearchUrl(provider.key, activeQuery))
                            }
                            .padding(13.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                provider.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(25.dp)
                            )
                            Icon(
                                Icons.Filled.ArrowOutward,
                                contentDescription = "Open ${provider.title}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            provider.title,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            provider.description,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                        Text(
                            "OPEN SOURCE",
                            color = MaterialTheme.colorScheme.secondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
                if (rowProviders.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Text(
            "Video diputar dari layanan asal. Sebagian platform dapat meminta login, menampilkan iklan, atau membatasi pemutaran di browser tertanam; NEXORA tidak mengambil atau mengunggah ulang video.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp,
            lineHeight = 15.sp
        )
    }
}

private fun providerSearchUrl(provider: String, query: String): String {
    val encoded = Uri.encode(query)
    val hashtag = query.lowercase()
        .replace(Regex("[^a-z0-9]+"), "")
        .ifBlank { "videos" }
    return when (provider) {
        "youtube" -> "https://www.youtube.com/results?search_query=$encoded"
        "youtube_shorts" -> "https://www.youtube.com/results?search_query=${Uri.encode("$query shorts")}"
        "tiktok" -> "https://www.tiktok.com/search?q=$encoded"
        "instagram" -> "https://www.instagram.com/explore/tags/$hashtag/"
        "archive" -> "https://archive.org/search?query=$encoded"
        "vimeo" -> "https://vimeo.com/search?q=$encoded"
        "dailymotion" -> "https://www.dailymotion.com/search/$encoded/videos"
        "khan" -> "https://www.khanacademy.org/search?page_search_query=$encoded"
        "ted" -> "https://www.ted.com/search?q=$encoded"
        else -> "https://www.youtube.com/results?search_query=$encoded"
    }
}
