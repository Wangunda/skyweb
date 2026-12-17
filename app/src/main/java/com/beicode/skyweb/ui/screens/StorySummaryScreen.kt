package com.beicode.skyweb.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.beicode.skyweb.data.Story
import com.beicode.skyweb.ui.components.SkywebPrimaryButton
import com.beicode.skyweb.ui.theme.SkywebAccent
import com.beicode.skyweb.ui.theme.SkywebMuted
import com.beicode.skyweb.ui.theme.SkywebSurface
import com.beicode.skyweb.ui.theme.SkywebText

@Composable
fun StorySummaryScreen(
    story: Story,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = padding.calculateTopPadding() + 16.dp,
                    bottom = padding.calculateBottomPadding() + 20.dp,
                ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    modifier = Modifier.clickable(onClick = onBack),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = SkywebAccent)
                    Spacer(modifier = Modifier.height(0.dp))
                    Text(" Back", color = SkywebAccent, style = MaterialTheme.typography.bodyLarge)
                }
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isSaved) "Unsave" else "Save",
                        tint = SkywebAccent,
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "${story.category.displayName.uppercase()} · ${story.region.uppercase()}",
                color = SkywebAccent,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = story.headline,
                color = SkywebText,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SkywebSurface),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    SummarySection(heading = "What happened", body = story.whatHappened)
                    Spacer(modifier = Modifier.height(14.dp))
                    SummarySection(heading = "Why it matters", body = story.whyItMatters)
                    Spacer(modifier = Modifier.height(14.dp))
                    SummarySection(heading = "What to watch", body = story.whatToWatch)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Source: ${story.sourceName}",
                color = SkywebMuted,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(modifier = Modifier.height(24.dp))

            SkywebPrimaryButton(
                text = "Read full story",
                onClick = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, story.sourceUrl.toUri()))
                },
            )
        }
    }
}

@Composable
private fun SummarySection(heading: String, body: String) {
    Text(
        text = heading.uppercase(),
        color = SkywebAccent,
        style = MaterialTheme.typography.labelMedium,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = body,
        color = SkywebText,
        style = MaterialTheme.typography.bodyMedium,
    )
}
