package com.beicode.skyweb.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beicode.skyweb.data.Story
import com.beicode.skyweb.ui.theme.SkywebAccent
import com.beicode.skyweb.ui.theme.SkywebMuted
import com.beicode.skyweb.ui.theme.SkywebSurface
import com.beicode.skyweb.ui.theme.SkywebText

@Composable
fun StoryCard(
    story: Story,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SkywebSurface),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = story.category.displayName.uppercase(),
                color = SkywebAccent,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = story.headline,
                color = SkywebText,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${story.region} · ${story.timeAgo}",
                color = SkywebMuted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
