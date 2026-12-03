package com.discovertunisia.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(vm: CatalogViewModel, onOpenSite: (Long) -> Unit) {
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Mes favoris") }) },
        contentWindowInsets = WindowInsets.statusBars,
    ) { padding ->
        if (favorites.isEmpty()) {
            EmptyState(
                title = "Aucun favori",
                message = "Touchez le cœur d'un site depuis « Découvrir » pour le retrouver ici, même après la fermeture de l'application.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(favorites, key = { it.id }) { site ->
                    SiteCard(
                        site = site,
                        isFavorite = true,
                        onClick = { onOpenSite(site.id) },
                        onToggleFavorite = { vm.toggleFavorite(site.id) },
                    )
                }
            }
        }
    }
}
