package com.discovertunisia.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.discovertunisia.app.data.Site
import com.discovertunisia.app.data.filterSites

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItineraryDetailScreen(
    itineraryId: Long,
    vm: ItineraryViewModel,
    catalogVm: CatalogViewModel,
    onBack: () -> Unit,
    onOpenSite: (Long) -> Unit,
    onShowMap: (List<Long>) -> Unit,
    onMessage: (String) -> Unit,
) {
    val itinerary by remember(itineraryId) { vm.itinerary(itineraryId) }.collectAsStateWithLifecycle(initialValue = null)
    val sites by remember(itineraryId) { vm.sitesOf(itineraryId) }.collectAsStateWithLifecycle(initialValue = emptyList())
    val context = LocalContext.current
    var showRename by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(itinerary?.name ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    if (sites.isNotEmpty()) {
                        IconButton(onClick = {
                            val title = itinerary?.name ?: "Mon itinéraire"
                            val steps = sites.mapIndexed { i, s -> "${i + 1}. ${s.name} (${s.governorate})" }
                            shareText(context, title, (listOf(title) + steps + "Partagé depuis Discover Tunisia").joinToString("\n"))
                        }) { Icon(Icons.Default.Share, contentDescription = "Partager l'itinéraire") }
                        IconButton(onClick = { onShowMap(sites.map { it.id }) }) {
                            Icon(Icons.Default.Place, contentDescription = "Voir l'itinéraire sur la carte")
                        }
                    }
                    IconButton(onClick = { showRename = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Renommer")
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Supprimer")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showPicker = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Ajouter un site") },
            )
        },
    ) { padding ->
        if (sites.isEmpty()) {
            EmptyState(
                title = "Itinéraire vide",
                message = "Ajoutez des sites avec le bouton ci-dessous, ou depuis la fiche d'un site.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(sites, key = { _, site -> site.id }) { index, site ->
                    Card(onClick = { onOpenSite(site.id) }) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            overlineContent = { Text("Étape ${index + 1}") },
                            headlineContent = { Text(site.name) },
                            supportingContent = { Text("${site.category} · ${site.governorate}") },
                            trailingContent = {
                                Row {
                                    IconButton(
                                        onClick = { vm.move(itineraryId, site.id, -1) },
                                        enabled = index > 0,
                                    ) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Monter") }
                                    IconButton(
                                        onClick = { vm.move(itineraryId, site.id, +1) },
                                        enabled = index < sites.lastIndex,
                                    ) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Descendre") }
                                    IconButton(onClick = {
                                        vm.removeSite(itineraryId, site.id)
                                        onMessage("« ${site.name} » retiré de l'itinéraire")
                                    }) { Icon(Icons.Default.Clear, contentDescription = "Retirer du parcours") }
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showRename) {
        NameDialog(
            title = "Renommer l'itinéraire",
            confirmLabel = "Enregistrer",
            initial = itinerary?.name ?: "",
            onDismiss = { showRename = false },
            onSubmit = { name, showError ->
                vm.rename(itineraryId, name) { result ->
                    if (result.ok) showRename = false else showError(result.message ?: "Renommage impossible")
                }
            },
        )
    }
    if (showDelete) {
        ConfirmDialog(
            title = "Supprimer l'itinéraire ?",
            message = "« ${itinerary?.name ?: ""} » sera supprimé définitivement.",
            confirmLabel = "Supprimer",
            onConfirm = {
                showDelete = false
                vm.delete(itineraryId)
                onMessage("Itinéraire supprimé")
                onBack()
            },
            onDismiss = { showDelete = false },
        )
    }
    if (showPicker) {
        SitePickerDialog(
            catalogVm = catalogVm,
            alreadyIn = sites.map { it.id }.toSet(),
            onPick = { site ->
                vm.addSite(itineraryId, site.id) { result ->
                    onMessage(if (result.ok) "« ${site.name} » ajouté" else result.message ?: "Ajout impossible")
                }
            },
            onDismiss = { showPicker = false },
        )
    }
}

@Composable
private fun SitePickerDialog(
    catalogVm: CatalogViewModel,
    alreadyIn: Set<Long>,
    onPick: (Site) -> Unit,
    onDismiss: () -> Unit,
) {
    val all by catalogVm.allSites.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val results = filterSites(all, query, null, null)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter un site") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Rechercher un site") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (results.isEmpty()) {
                    Text("Aucun site trouvé.", modifier = Modifier.padding(top = 12.dp))
                } else {
                    LazyColumn(Modifier.heightIn(max = 320.dp).padding(top = 8.dp)) {
                        items(results, key = { it.id }) { site ->
                            val added = site.id in alreadyIn
                            ListItem(
                                headlineContent = { Text(site.name) },
                                supportingContent = { Text(site.governorate) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                trailingContent = {
                                    if (added) {
                                        Text("Ajouté", style = MaterialTheme.typography.labelMedium)
                                    }
                                },
                                modifier = Modifier.clickable(enabled = !added) { onPick(site) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Terminé") } },
    )
}
