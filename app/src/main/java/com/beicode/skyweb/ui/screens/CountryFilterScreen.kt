package com.beicode.skyweb.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.beicode.skyweb.data.Country
import com.beicode.skyweb.data.SupportedCountries
import com.beicode.skyweb.ui.components.SkywebPrimaryButton
import com.beicode.skyweb.ui.theme.SkywebAccent
import com.beicode.skyweb.ui.theme.SkywebBorder
import com.beicode.skyweb.ui.theme.SkywebMuted
import com.beicode.skyweb.ui.theme.SkywebSurface
import com.beicode.skyweb.ui.theme.SkywebText

@Composable
fun CountryFilterScreen(
    currentCountry: String,
    onCountryChosen: (Country) -> Unit,
    onShowBrief: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(currentCountry) }
    val results = remember(query) {
        if (query.isBlank()) {
            SupportedCountries
        } else {
            SupportedCountries.filter { it.name.contains(query, ignoreCase = true) }
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = padding.calculateTopPadding() + 16.dp,
                    bottom = padding.calculateBottomPadding() + 20.dp,
                ),
        ) {
            Text("Choose a country", style = MaterialTheme.typography.headlineMedium, color = SkywebText)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Type a country", color = SkywebMuted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = SkywebMuted) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SkywebSurface,
                    unfocusedContainerColor = SkywebSurface,
                    focusedBorderColor = SkywebAccent,
                    unfocusedBorderColor = SkywebBorder,
                    focusedTextColor = SkywebText,
                    unfocusedTextColor = SkywebText,
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                items(results, key = { it.code }) { country ->
                    val isSelected = country.name == selected
                    Card(
                        onClick = { selected = country.name },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = SkywebSurface),
                        border = androidx.compose.foundation.BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) SkywebAccent else SkywebBorder,
                        ),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Text(country.name, color = SkywebText, modifier = Modifier.align(Alignment.CenterStart))
                            if (isSelected) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = SkywebAccent,
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                )
                            }
                        }
                    }
                }
            }

            SkywebPrimaryButton(
                text = "Show brief",
                onClick = {
                    SupportedCountries.firstOrNull { it.name == selected }?.let(onCountryChosen)
                    onShowBrief()
                },
            )
        }
    }
}
