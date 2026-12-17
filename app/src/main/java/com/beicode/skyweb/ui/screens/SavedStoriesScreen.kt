package com.beicode.skyweb.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beicode.skyweb.data.Story
import com.beicode.skyweb.ui.components.StoryCard
import com.beicode.skyweb.ui.theme.SkywebAccent
import com.beicode.skyweb.ui.theme.SkywebMuted
import com.beicode.skyweb.ui.theme.SkywebText

@Composable
fun SavedStoriesScreen(
    stories: List<Story>,
    isLoading: Boolean,
    onStoryClick: (Story) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold { padding ->
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onBack)
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = padding.calculateTopPadding() + 16.dp,
                        bottom = 8.dp,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SkywebAccent)
                Spacer(modifier = Modifier.height(0.dp))
                Text(" Back", color = SkywebAccent, style = MaterialTheme.typography.bodyLarge)
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = SkywebAccent,
                    )
                    stories.isEmpty() -> EmptyState()
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    ) {
                        items(stories, key = { it.id }) { story ->
                            StoryCard(story = story, onClick = { onStoryClick(story) })
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("No saved stories yet", color = SkywebText, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Tap \"Save\" on a story to find it here later.",
            color = SkywebMuted,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
