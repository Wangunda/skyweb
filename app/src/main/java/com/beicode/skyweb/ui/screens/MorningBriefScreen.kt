package com.beicode.skyweb.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beicode.skyweb.data.Category
import com.beicode.skyweb.data.Story
import com.beicode.skyweb.ui.components.CategoryChip
import com.beicode.skyweb.ui.components.StoryCard
import com.beicode.skyweb.ui.theme.SkywebBorder
import com.beicode.skyweb.ui.theme.SkywebMuted
import com.beicode.skyweb.ui.theme.SkywebText

@Composable
fun MorningBriefScreen(
    selectedCountry: String,
    selectedCategory: Category,
    stories: List<Story>,
    isLoading: Boolean,
    usingSampleData: Boolean,
    onCategorySelected: (Category) -> Unit,
    onCountryClick: () -> Unit,
    onStoryClick: (Story) -> Unit,
    onSavedClick: () -> Unit,
    onSignOutClick: () -> Unit,
) {
    val filtered = if (selectedCategory == Category.ALL) {
        stories
    } else {
        stories.filter { it.category == selectedCategory }
    }

    Scaffold { padding ->
        if (isLoading && stories.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 16.dp,
                bottom = 24.dp,
            ),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onSavedClick) {
                            Icon(Icons.Filled.Bookmarks, contentDescription = "Saved stories", tint = SkywebText)
                        }
                        IconButton(onClick = onSignOutClick) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = SkywebText)
                        }
                    }
                    OutlinedButton(
                        onClick = onCountryClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SkywebText),
                        border = BorderStroke(1.dp, SkywebBorder),
                    ) {
                        Text(selectedCountry)
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Text("Good morning", style = MaterialTheme.typography.headlineMedium, color = SkywebText)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Your last 24 hours", style = MaterialTheme.typography.bodyMedium, color = SkywebMuted)
                if (usingSampleData) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Showing sample data — add SUPABASE_URL / SUPABASE_ANON_KEY to local.properties to go live",
                        style = MaterialTheme.typography.labelSmall,
                        color = SkywebMuted,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Category.entries) { category ->
                        CategoryChip(
                            label = category.displayName,
                            selected = category == selectedCategory,
                            onClick = { onCategorySelected(category) },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            items(filtered, key = { it.id }) { story ->
                StoryCard(story = story, onClick = { onStoryClick(story) })
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
