package com.iangachoki.plantspotscout.ui.plants

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import com.iangachoki.plantspotscout.R
import com.iangachoki.plantspotscout.model.PlantType
import com.iangachoki.plantspotscout.ui.components.CloseTopBar
import com.iangachoki.plantspotscout.ui.components.LightBandChip
import com.iangachoki.plantspotscout.ui.theme.Spacing

@Composable
fun AddPlantScreen(
    types: List<PlantType>,
    preselectedTypeId: Long,
    onClose: () -> Unit,
    onAdd: (PlantType, String) -> Unit
) {
    var selectedId by rememberSaveable { mutableStateOf(preselectedTypeId) }
    var search by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    val selected = types.find { it.id == selectedId }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            CloseTopBar(title = stringResource(R.string.add_plant), onClose = onClose)
            Column(
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = Spacing.screenPadding, vertical = Spacing.sm)
            ) {
                // Everything but the button scrolls, so it all stays reachable with the keyboard open.
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    item {
                        Text(stringResource(R.string.what_kind_of_plant), style = MaterialTheme.typography.titleMedium)
                    }
                    item {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            label = { Text(stringResource(R.string.search_plants, types.size)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        // A plain Column, not lazy: the list is short and fixed, and it has to share one rounded card.
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            types.filter { it.name.contains(search.trim(), ignoreCase = true) }.forEachIndexed { index, type ->
                                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = type.id == selectedId,
                                            role = Role.RadioButton,
                                            onClick = { selectedId = type.id }
                                        )
                                        .background(
                                            if (type.id == selectedId) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                            else MaterialTheme.colorScheme.surface
                                        )
                                        .padding(horizontal = Spacing.cardPadding, vertical = Spacing.md),
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = type.id == selectedId, onClick = null)
                                    Text(type.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                    LightBandChip(type.lightNeeds)
                                }
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            label = { Text(stringResource(R.string.nickname_optional)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Button(
                    onClick = { selected?.let { onAdd(it, nickname) } },
                    enabled = selected != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.sm)
                        .height(Spacing.buttonHeight)
                ) {
                    Text(stringResource(R.string.add_and_find_spot))
                }
            }
        }
    }
}
