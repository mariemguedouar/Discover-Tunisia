package com.discovertunisia.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.discovertunisia.app.data.ItineraryWithCount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItinerariesScreen(
    vm: ItineraryViewModel,
    onOpenItinerary: (Long) -> Unit,
    onMessage: (String) -> Unit,
) {
    val itineraries by vm.itineraries.collectAsStateWithLifecycle()
    var showCreate by rememberSaveable { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<ItineraryWithCount?>(null) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mes itinéraires") }) },
        contentWindowInsets = WindowInsets.statusBars,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreate = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nouvel itinéraire") },
            )
        },
    ) { padding ->
        if (itineraries.isEmpty()) {
            EmptyState(
                title = "Aucun itinéraire",
                message = "Créez un itinéraire pour préparer votre visite, puis ajoutez-y des sites et organisez leur ordre.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(itineraries, key = { it.id }) { itinerary ->
                    Card(onClick = { onOpenItinerary(itinerary.id) }) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                            headlineContent = { Text(itinerary.name) },
                            supportingContent = {
                                Text(
                                    when (itinerary.siteCount) {
                                        0 -> "Aucun site"
                                        1 -> "1 site"
                                        else -> "${itinerary.siteCount} sites"
                                    },
                                )
                            },
                            trailingContent = {
                                IconButton(onClick = { toDelete = itinerary }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Supprimer l'itinéraire")
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showCreate) {
        NameDialog(
            title = "Nouvel itinéraire",
            confirmLabel = "Créer",
            onDismiss = { showCreate = false },
            onSubmit = { name, showError ->
                vm.create(name) { result ->
                    if (result.ok) {
                        showCreate = false
                        result.id?.let(onOpenItinerary)
                    } else {
                        showError(result.message ?: "Création impossible")
                    }
                }
            },
        )
    }

    toDelete?.let { itinerary ->
        ConfirmDialog(
            title = "Supprimer l'itinéraire ?",
            message = "« ${itinerary.name} » sera supprimé définitivement.",
            confirmLabel = "Supprimer",
            onConfirm = {
                vm.delete(itinerary.id)
                toDelete = null
                onMessage("Itinéraire supprimé")
            },
            onDismiss = { toDelete = null },
        )
    }
}
