package com.discovertunisia.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    siteId: Long,
    catalogVm: CatalogViewModel,
    itineraryVm: ItineraryViewModel,
    onBack: () -> Unit,
    onShowMap: (Long) -> Unit,
    onMessage: (String) -> Unit,
) {
    val site by remember(siteId) { catalogVm.site(siteId) }.collectAsStateWithLifecycle(initialValue = null)
    val favoriteIds by catalogVm.favoriteIds.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showItineraries by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(site?.name ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    site?.let { s ->
                        IconButton(onClick = {
                            shareText(
                                context,
                                s.name,
                                "${s.name} (${s.governorate}) — ${s.description}\n" +
                                    "https://www.openstreetmap.org/?mlat=${s.latitude}&mlon=${s.longitude}#map=15/${s.latitude}/${s.longitude}\n" +
                                    "Partagé depuis Discover Tunisia",
                            )
                        }) { Icon(Icons.Default.Share, contentDescription = "Partager") }
                        FavoriteButton(
                            isFavorite = s.id in favoriteIds,
                            onClick = {
                                catalogVm.toggleFavorite(s.id) { nowFavorite ->
                                    onMessage(if (nowFavorite) "Ajouté aux favoris" else "Retiré des favoris")
                                }
                            },
                        )
                    }
                },
            )
        },
    ) { padding ->
        val current = site
        if (current == null) {
            EmptyState(
                title = "Site introuvable",
                message = "Ce site n'existe plus dans le catalogue.",
                modifier = Modifier.padding(padding),
                actionLabel = "Retour",
                onAction = onBack,
            )
        } else {
            Column(Modifier.padding(padding).verticalScroll(rememberScrollState())) {
                SiteImage(current, Modifier.fillMaxWidth().height(240.dp))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(current.name, style = MaterialTheme.typography.headlineSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryPill(current.category)
                        Text(
                            "Gouvernorat de ${current.governorate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(current.description, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Coordonnées : %.4f, %.4f".format(current.latitude, current.longitude),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(onClick = { onShowMap(current.id) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Voir sur la carte")
                    }
                    OutlinedButton(
                        onClick = {
                            openInMapsApp(context, current) { onMessage("Aucune application cartographique disponible") }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Ouvrir dans une application de cartes") }
                    OutlinedButton(onClick = { showItineraries = true }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  Ajouter à un itinéraire")
                    }
                    HorizontalDivider()
                    Text("Sources", style = MaterialTheme.typography.titleSmall)
                    Text(current.source, style = MaterialTheme.typography.bodySmall)
                    if (current.imageUrl != null) {
                        Text(
                            "Image : Wikimedia Commons, via la page Wikipédia du site (licence libre ; auteur et licence précisés sur la page du fichier).",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    TextButton(onClick = { openWikipedia(context, current) { onMessage("Impossible d'ouvrir le navigateur") } }) {
                        Text("Ouvrir la page Wikipédia")
                    }
                }
            }
        }
        if (showItineraries && current != null) {
            AddToItineraryDialog(current, itineraryVm, onMessage) { showItineraries = false }
        }
    }
}

@Composable
private fun AddToItineraryDialog(
    site: Site,
    vm: ItineraryViewModel,
    onMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val itineraries by vm.itineraries.collectAsStateWithLifecycle()
    val containing by remember(site.id) { vm.containing(site.id) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var newName by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajouter à un itinéraire") },
        text = {
            Column {
                if (itineraries.isEmpty()) {
                    Text("Vous n'avez pas encore d'itinéraire. Créez-en un ci-dessous.")
                } else {
                    LazyColumn(Modifier.heightIn(max = 220.dp)) {
                        items(itineraries, key = { it.id }) { it ->
                            val already = it.id in containing
                            ListItem(
                                headlineContent = { Text(it.name) },
                                supportingContent = { Text(if (it.siteCount > 1) "${it.siteCount} sites" else "${it.siteCount} site") },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                trailingContent = {
                                    if (already) Icon(Icons.Default.Check, contentDescription = "Déjà ajouté")
                                },
                                modifier = Modifier.clickable {
                                    vm.addSite(it.id, site.id) { result ->
                                        onMessage(
                                            if (result.ok) "Ajouté à « ${it.name} »"
                                            else result.message ?: "Ajout impossible",
                                        )
                                        if (result.ok) onDismiss()
                                    }
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it; error = null },
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    label = { Text("Nouvel itinéraire") },
                    singleLine = true,
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    vm.createWithSite(newName, site.id) { result ->
                        if (result.ok) {
                            onMessage("Itinéraire « ${newName.trim()} » créé")
                            onDismiss()
                        } else {
                            error = result.message
                        }
                    }
                },
            ) { Text("Créer et ajouter") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Fermer") } },
    )
}
