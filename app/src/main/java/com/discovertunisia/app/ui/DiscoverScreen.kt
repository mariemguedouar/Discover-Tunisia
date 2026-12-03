package com.discovertunisia.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.discovertunisia.app.data.Categories
import com.discovertunisia.app.data.InitState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(vm: CatalogViewModel, onOpenSite: (Long) -> Unit) {
    val initState by vm.initState.collectAsStateWithLifecycle()
    val sites by vm.filtered.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val governorates by vm.governorates.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val governorate by vm.governorate.collectAsStateWithLifecycle()
    val category by vm.category.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Discover Tunisia") }) },
        contentWindowInsets = WindowInsets.statusBars,
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = { Text("Rechercher un site par nom") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { vm.query.value = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Effacer la recherche")
                        }
                    }
                },
                singleLine = true,
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GovernorateFilter(governorates, governorate) { vm.governorate.value = it }
                Categories.all.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { vm.category.value = if (category == cat) null else cat },
                        label = { Text(cat) },
                    )
                }
            }
            when (val state = initState) {
                is InitState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is InitState.Error -> EmptyState(
                    title = "Chargement impossible",
                    message = state.message,
                    actionLabel = "Réessayer",
                    onAction = vm::retryLoading,
                )
                is InitState.Ready -> {
                    if (sites.isEmpty()) {
                        EmptyState(
                            title = "Aucun site trouvé",
                            message = "Aucun site ne correspond à votre recherche ou à vos filtres.",
                            actionLabel = "Réinitialiser",
                            onAction = vm::resetFilters,
                        )
                    } else {
                        Text(
                            text = "${sites.size} site${if (sites.size > 1) "s" else ""}",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(sites, key = { it.id }) { site ->
                                SiteCard(
                                    site = site,
                                    isFavorite = site.id in favoriteIds,
                                    onClick = { onOpenSite(site.id) },
                                    onToggleFavorite = { vm.toggleFavorite(site.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GovernorateFilter(governorates: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected != null,
            onClick = { expanded = true },
            label = { Text(selected ?: "Gouvernorat") },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Tous les gouvernorats") },
                onClick = { onSelect(null); expanded = false },
            )
            governorates.forEach { gov ->
                DropdownMenuItem(
                    text = { Text(gov) },
                    onClick = { onSelect(gov); expanded = false },
                )
            }
        }
    }
}
