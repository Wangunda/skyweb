package com.beicode.skyweb.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beicode.skyweb.ui.theme.SkywebBorder
import com.beicode.skyweb.ui.theme.SkywebOnPrimary
import com.beicode.skyweb.ui.theme.SkywebPrimary
import com.beicode.skyweb.ui.theme.SkywebSurface
import com.beicode.skyweb.ui.theme.SkywebText

@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = modifier.padding(end = 0.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = SkywebSurface,
            labelColor = SkywebText,
            selectedContainerColor = SkywebPrimary,
            selectedLabelColor = SkywebOnPrimary,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = SkywebBorder,
            selectedBorderColor = SkywebPrimary,
        ),
    )
}
