package com.discovertunisia.app.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.core.content.ContextCompat
import com.discovertunisia.app.R
import com.discovertunisia.app.data.Site
import com.discovertunisia.app.data.WikipediaImages
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

/**
 * Carte intégrée (OpenStreetMap via osmdroid) affichant un ou plusieurs sites.
 * Avec [drawLine], les sites sont reliés dans l'ordre (aperçu d'un itinéraire, sans calcul de trajet).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    siteIds: List<Long>,
    drawLine: Boolean,
    catalogVm: CatalogViewModel,
    onBack: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val all by catalogVm.allSites.collectAsStateWithLifecycle()
    val byId = all.associateBy { it.id }
    val sites = siteIds.mapNotNull { byId[it] }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (sites.size == 1) sites[0].name else "Carte", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
    ) { padding ->
        if (sites.isEmpty()) {
            EmptyState(
                title = "Aucune localisation",
                message = "Aucun site à afficher sur la carte.",
                modifier = Modifier.padding(padding),
                actionLabel = "Retour",
                onAction = onBack,
            )
        } else {
            Column(Modifier.padding(padding).fillMaxSize()) {
                val online = remember { isOnline(context) }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    OsmMap(sites, drawLine, Modifier.fillMaxSize())
                    if (!online) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            shape = MaterialTheme.shapes.medium,
                            shadowElevation = 2.dp,
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(20.dp))
                                Text(
                                    "Hors ligne : le fond de carte ne peut pas être chargé. " +
                                        if (sites.size == 1) "La position du site reste affichée." else "Les étapes et leur ordre restent affichés.",
                                    modifier = Modifier.padding(start = 8.dp),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            "© OpenStreetMap contributors",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                if (sites.size == 1) {
                    OutlinedButton(
                        onClick = {
                            openInMapsApp(context, sites[0]) { onMessage("Aucune application cartographique disponible") }
                        },
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                    ) { Text("Ouvrir dans une application de cartes") }
                } else {
                    Text(
                        "${sites.size} étapes reliées dans l'ordre de l'itinéraire (tracé à vol d'oiseau).",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Vrai si une connexion Internet est disponible (permission ACCESS_NETWORK_STATE). */
private fun isOnline(context: Context): Boolean {
    val cm = context.getSystemService(ConnectivityManager::class.java) ?: return true
    return try {
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (e: SecurityException) {
        true
    }
}

private fun configureOsmdroid(context: Context) {
    val config = Configuration.getInstance()
    // La politique d'utilisation des tuiles OSM exige un User-Agent identifiant l'application.
    config.userAgentValue = WikipediaImages.USER_AGENT
    val base = File(context.cacheDir, "osmdroid")
    config.osmdroidBasePath = base
    config.osmdroidTileCache = File(base, "tiles")
}

@Composable
private fun OsmMap(sites: List<Site>, drawLine: Boolean, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember {
        configureOsmdroid(context)
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            minZoomLevel = 4.0
            // Fond neutre (au lieu de la grille grise) tant que les tuiles ne sont pas chargées.
            overlayManager.tilesOverlay.loadingBackgroundColor = 0xFFF1ECE4.toInt()
            overlayManager.tilesOverlay.loadingLineColor = 0xFFE4DDD2.toInt()
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(sites, drawLine) {
        mapView.overlays.clear()
        val points = sites.map { GeoPoint(it.latitude, it.longitude) }
        if (drawLine && points.size > 1) {
            mapView.overlays.add(
                Polyline().apply {
                    setPoints(points)
                    outlinePaint.color = 0xFFB71C1C.toInt()
                    outlinePaint.strokeWidth = 8f
                },
            )
        }
        sites.forEachIndexed { index, site ->
            mapView.overlays.add(
                Marker(mapView).apply {
                    position = points[index]
                    title = if (sites.size > 1 && drawLine) "${index + 1}. ${site.name}" else site.name
                    snippet = site.governorate
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    ContextCompat.getDrawable(context, R.drawable.ic_map_pin)?.let { icon = it }
                },
            )
        }
        fun fit() {
            if (points.size == 1) {
                mapView.controller.setZoom(14.0)
                mapView.controller.setCenter(points[0])
            } else {
                mapView.zoomToBoundingBox(BoundingBox.fromGeoPoints(points), false, 96)
            }
        }
        if (mapView.width > 0 && mapView.height > 0) {
            fit()
        } else {
            mapView.addOnFirstLayoutListener { _, _, _, _, _ -> fit() }
        }
        mapView.invalidate()
    }

    AndroidView(factory = { mapView }, modifier = modifier)
}
