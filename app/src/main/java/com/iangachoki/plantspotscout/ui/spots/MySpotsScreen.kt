package com.iangachoki.plantspotscout.ui.spots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.iangachoki.plantspotscout.R
import com.iangachoki.plantspotscout.SpotDetailActivity
import com.iangachoki.plantspotscout.model.LightBand
import com.iangachoki.plantspotscout.model.Spot
import com.iangachoki.plantspotscout.ui.SpotsViewModel
import com.iangachoki.plantspotscout.ui.components.EmptyState
import com.iangachoki.plantspotscout.ui.components.LightBandChip
import com.iangachoki.plantspotscout.ui.components.LargeTitleTopBar
import com.iangachoki.plantspotscout.ui.theme.PlantSpotScoutTheme
import com.iangachoki.plantspotscout.ui.theme.Spacing

@Composable
fun MySpotsScreen(viewModel: SpotsViewModel, modifier: Modifier = Modifier) {
    val spots by viewModel.spots.collectAsState()
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize()) {
        SpotList(
            spots = spots,
            onSpotClick = { spot ->
                context.startActivity(SpotDetailActivity.newIntent(context, spot.id))
            },
            onAddClick = { showAddDialog = true }
        )
        if (spots.isNotEmpty()) ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
            text = { Text(stringResource(R.string.add_spot)) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }

    if (showAddDialog) {
        AddSpotDialog(
            rooms = viewModel.rooms,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, room ->
                viewModel.addSpot(name, room)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun SpotList(
    spots: List<Spot>,
    onSpotClick: (Spot) -> Unit,
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxSize()) {
        LargeTitleTopBar(
            title = stringResource(R.string.tab_my_spots),
            subtitle = if (spots.isEmpty()) null else pluralStringResource(R.plurals.spots_measured, spots.size, spots.size)
        )
        if (spots.isEmpty()) {
            EmptyState(
                R.drawable.ic_spot,
                stringResource(R.string.no_spots_body),
                title = stringResource(R.string.no_spots_title),
                action = { Button(onClick = onAddClick) { Text(stringResource(R.string.measure_window)) } }
            )
            return@Column
        }
        HouseSummary(spots)
        val rooms = spots.map { it.room }.distinct()
        var selected by rememberSaveable { mutableStateOf<String?>(null) }
        val room = selected.takeIf { it in rooms } // a room whose last spot is gone falls back to All
        LazyRow(
            contentPadding = PaddingValues(start = Spacing.headerPadding),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            items(listOf<String?>(null) + rooms) { r ->
                FilterChip(
                    selected = room == r,
                    onClick = { selected = r },
                    label = { Text(r ?: stringResource(R.string.all_rooms), style = MaterialTheme.typography.bodyLarge) },
                    colors = FilterChipDefaults.filterChipColors(
                        labelColor = MaterialTheme.colorScheme.onSurface,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }
        LazyColumn(
            // Extra bottom padding so the add button never covers the last card.
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(spots.filter { room == null || it.room == room }, key = { it.id }) { spot ->
                SpotCard(spot, onClick = { onSpotClick(spot) })
            }
        }
    }
}

/** Spots per band, in band order, skipping bands with none. */
fun countSpotsByBand(spots: List<Spot>): Map<LightBand, Int> =
    LightBand.entries.associateWith { band -> spots.count { it.lightBand == band } }.filterValues { it > 0 }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HouseSummary(spots: List<Spot>) {
    val counts = countSpotsByBand(spots)
    Card(
        modifier = Modifier.fillMaxWidth().padding(Spacing.screenPadding),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(Spacing.cardPadding), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.house_summary_title), style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                counts.forEach { (band, n) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LightBandChip(band)
                        Text("$n", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            val bright = LightBand.BRIGHT_INDIRECT in counts || LightBand.DIRECT in counts
            Text(
                stringResource(if (bright) R.string.house_summary_bright else R.string.house_summary_low),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SpotCard(spot: Spot, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.cardPadding, vertical = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SpotPhoto(spot.photoUri, size = 64.dp)
            Column(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(spot.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    spot.room,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LightBandChip(spot.lightBand, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SpotListPreview() {
    PlantSpotScoutTheme {
        SpotList(
            listOf(
                Spot(1, "Window sill", "Kitchen", LightBand.DIRECT),
                Spot(2, "Bookshelf corner", "Living room", LightBand.MEDIUM)
            ),
            onSpotClick = {}
        )
    }
}
