package com.example.busease.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.busease.R
import com.example.busease.data.AppLanguage
import com.example.busease.data.util.BanglaTransitHelper
import com.example.busease.data.util.DhakaTransitCoordinates
import com.example.busease.data.util.LatLng
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Interactive Cartographic Street Map for Dhaka Transit Bus Routes.
 *
 * Renders real geographic street map tiles (roads, water bodies, landmarks, neighborhoods)
 * seamlessly beneath the GPS bus route polyline and stop waypoints, backed by an instant
 * local Dhaka transit map illustration so the view is never blank or white.
 *
 * Fully hardware accelerated with zero WebView dependencies, preventing emulator MESA GPU errors.
 */
@Composable
fun GoogleMapsRouteView(
    stops: List<String>,
    lang: AppLanguage,
    busName: String,
    modifier: Modifier = Modifier,
    initialSelectedStop: String? = null
) {
    if (stops.isEmpty()) return

    val context = LocalContext.current
    val density = LocalDensity.current

    val resolvedPoints = remember(stops) {
        DhakaTransitCoordinates.resolveRoutePolyline(stops)
    }

    val detailedPolyline = remember(resolvedPoints) {
        DhakaTransitCoordinates.resolveDetailedPolyline(resolvedPoints)
    }

    var selectedStopIndex by remember(stops) {
        mutableStateOf(
            if (initialSelectedStop != null) {
                resolvedPoints.indexOfFirst { it.first.equals(initialSelectedStop, ignoreCase = true) }
                    .takeIf { it >= 0 }
            } else null
        )
    }

    // Calculate bounding box and center coordinates
    val bounds = remember(detailedPolyline) {
        if (detailedPolyline.isEmpty()) {
            MapBounds(23.70, 23.90, 90.35, 90.45)
        } else {
            var minLat = Double.MAX_VALUE
            var maxLat = -Double.MAX_VALUE
            var minLng = Double.MAX_VALUE
            var maxLng = -Double.MAX_VALUE
            detailedPolyline.forEach { pt ->
                if (pt.latitude < minLat) minLat = pt.latitude
                if (pt.latitude > maxLat) maxLat = pt.latitude
                if (pt.longitude < minLng) minLng = pt.longitude
                if (pt.longitude > maxLng) maxLng = pt.longitude
            }
            MapBounds(minLat, maxLat, minLng, maxLng)
        }
    }

    val centerLat = remember(bounds) { (bounds.minLat + bounds.maxLat) / 2.0 }
    val centerLng = remember(bounds) { (bounds.minLng + bounds.maxLng) / 2.0 }

    // Choose base zoom level to comfortably fit the route span
    val baseZoom = remember(bounds) {
        val spanLat = bounds.maxLat - bounds.minLat
        val spanLng = bounds.maxLng - bounds.minLng
        val maxSpan = max(spanLat, spanLng)
        when {
            maxSpan > 0.16 -> 11
            maxSpan > 0.08 -> 12
            maxSpan > 0.04 -> 13
            else -> 14
        }
    }

    var zoomLevel by remember(stops, baseZoom) { mutableIntStateOf(baseZoom) }
    var zoomScale by remember(stops) { mutableFloatStateOf(1.0f) }
    var panOffsetX by remember(stops) { mutableFloatStateOf(0f) }
    var panOffsetY by remember(stops) { mutableFloatStateOf(0f) }

    val totalDistanceKm = remember(detailedPolyline) {
        var dist = 0.0
        for (i in 0 until detailedPolyline.size - 1) {
            val p1 = detailedPolyline[i]
            val p2 = detailedPolyline[i + 1]
            dist += DhakaTransitCoordinates.calculateDistanceMeters(p1.latitude, p1.longitude, p2.latitude, p2.longitude) / 1000.0
        }
        (dist * 10).roundToInt() / 10.0
    }

    val estMinutes = remember(totalDistanceKm) {
        val mins = (totalDistanceKm / 15.0 * 60.0).roundToInt()
        max(10, mins)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("google_maps_route_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (lang == AppLanguage.BANGLA) "ঢাকা রুট ম্যাপ" else "Dhaka Route Map",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(
                                        Color(0xFF10B981).copy(alpha = 0.15f),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "OSM",
                                    color = Color(0xFF059669),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        Text(
                            text = if (lang == AppLanguage.BANGLA)
                                "${stops.size}টি স্টপ • মোট ${totalDistanceKm} কি.মি. (~$estMinutes মিনিট)"
                            else
                                "${stops.size} Stops • ${totalDistanceKm} km (~$estMinutes min)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                // 1-Tap Google Maps External Navigation
                IconButton(
                    onClick = {
                        openInGoogleMaps(
                            context = context,
                            startStop = stops.firstOrNull() ?: "",
                            endStop = stops.lastOrNull() ?: "",
                            resolvedPoints = resolvedPoints,
                            busName = busName
                        )
                    },
                    modifier = Modifier
                        .size(38.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        .testTag("open_external_google_maps_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open in Google Maps",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Map Provider & Actions Bar (OSM Only)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ElevatedFilterChip(
                    selected = true,
                    onClick = { /* OpenStreetMap */ },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFF10B981), CircleShape)
                        )
                    },
                    label = {
                        Text(
                            text = if (lang == AppLanguage.BANGLA) "ওপেনস্ট্রিটম্যাপ (OSM)" else "OpenStreetMap (OSM)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.elevatedFilterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("map_style_osm")
                )

                // Recenter / Fit Route shortcut button
                FilledTonalButton(
                    onClick = {
                        zoomLevel = baseZoom
                        zoomScale = 1.0f
                        panOffsetX = 0f
                        panOffsetY = 0f
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NearMe,
                        contentDescription = "Fit Route",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (lang == AppLanguage.BANGLA) "ফিট রুট" else "Fit Route",
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Geographic Map View Container
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clipToBounds()
                    .background(Color(0xFFE5E7EB))
                    .testTag("interactive_route_map_container")
            ) {
                val canvasWidth = constraints.maxWidth.toFloat()
                val canvasHeight = constraints.maxHeight.toFloat()

                // Mercator Tile math constants
                val tileSizeBase = 256f
                val effectiveTileSize = tileSizeBase * zoomScale
                val effectiveTileSizeDp = with(density) { effectiveTileSize.toDp() }

                val centerTileX = lonToMercatorX(centerLng, zoomLevel)
                val centerTileY = latToMercatorY(centerLat, zoomLevel)

                // Coordinate to Screen conversion
                fun latLngToScreen(lat: Double, lng: Double): Offset {
                    val mX = lonToMercatorX(lng, zoomLevel)
                    val mY = latToMercatorY(lat, zoomLevel)
                    val sx = canvasWidth / 2f + ((mX - centerTileX) * effectiveTileSize).toFloat() + panOffsetX
                    val sy = canvasHeight / 2f + ((mY - centerTileY) * effectiveTileSize).toFloat() + panOffsetY
                    return Offset(sx, sy)
                }

                // Compute visible tile range to download & display
                val minTileX = floor(centerTileX + (0 - canvasWidth / 2f - panOffsetX) / effectiveTileSize).toInt() - 1
                val maxTileX = floor(centerTileX + (canvasWidth - canvasWidth / 2f - panOffsetX) / effectiveTileSize).toInt() + 1
                val minTileY = floor(centerTileY + (0 - canvasHeight / 2f - panOffsetY) / effectiveTileSize).toInt() - 1
                val maxTileY = floor(centerTileY + (canvasHeight - canvasHeight / 2f - panOffsetY) / effectiveTileSize).toInt() + 1

                val visibleTiles = remember(minTileX, maxTileX, minTileY, maxTileY, zoomLevel) {
                    val tiles = mutableListOf<MapTile>()
                    val maxIndex = (1 shl zoomLevel) - 1
                    for (tx in minTileX..maxTileX) {
                        for (ty in minTileY..maxTileY) {
                            if (tx in 0..maxIndex && ty in 0..maxIndex) {
                                val url = "https://tile.openstreetmap.org/$zoomLevel/$tx/$ty.png"
                                tiles.add(MapTile(tx, ty, zoomLevel, url))
                            }
                        }
                    }
                    tiles
                }

                // Stop node screen positions for tap hit testing
                val stopScreenOffsets = remember(resolvedPoints, zoomLevel, zoomScale, panOffsetX, panOffsetY, canvasWidth, canvasHeight) {
                    resolvedPoints.map { (_, coord) -> latLngToScreen(coord.latitude, coord.longitude) }
                }

                // Gesture Handling on Map Container
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(stops, zoomLevel) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = zoomScale * zoom
                                if (newScale > 1.9f && zoomLevel < 16) {
                                    zoomLevel += 1
                                    zoomScale = 1.0f
                                } else if (newScale < 0.55f && zoomLevel > 10) {
                                    zoomLevel -= 1
                                    zoomScale = 1.0f
                                } else {
                                    zoomScale = newScale.coerceIn(0.5f, 2.3f)
                                }
                                panOffsetX += pan.x
                                panOffsetY += pan.y
                            }
                        }
                        .pointerInput(stops, zoomLevel) {
                            detectTapGestures { tapOffset ->
                                val touchThreshold = 36.dp.toPx()
                                var closestIdx = -1
                                var minDistance = Float.MAX_VALUE

                                stopScreenOffsets.forEachIndexed { index, stopOffset ->
                                    val dist = sqrt(
                                        (tapOffset.x - stopOffset.x) * (tapOffset.x - stopOffset.x) +
                                                (tapOffset.y - stopOffset.y) * (tapOffset.y - stopOffset.y)
                                    )
                                    if (dist < minDistance && dist <= touchThreshold) {
                                        minDistance = dist
                                        closestIdx = index
                                    }
                                }

                                if (closestIdx != -1) {
                                    selectedStopIndex = closestIdx
                                }
                            }
                        }
                ) {
                    // LAYER 1: Base Local Dhaka Cartographic Map Illustration (Offline Fallback)
                    Image(
                        painter = painterResource(id = R.drawable.dhaka_transit_map_bg_1790082034776),
                        contentDescription = "Dhaka Transit Map",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // LAYER 2: Real Cartographic Map Tiles (Roads, Streets, Landmarks, Waterways)
                    visibleTiles.forEach { tile ->
                        val tileLeft = canvasWidth / 2f + ((tile.x - centerTileX) * effectiveTileSize).toFloat() + panOffsetX
                        val tileTop = canvasHeight / 2f + ((tile.y - centerTileY) * effectiveTileSize).toFloat() + panOffsetY

                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(tile.url)
                                .addHeader("User-Agent", "BusEaseDhakaTransit/1.0 (Android; Dhaka City Transit)")
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset { IntOffset(tileLeft.roundToInt(), tileTop.roundToInt()) }
                                .size(effectiveTileSizeDp)
                        )
                    }

                    // LAYER 3: Native Transit Route Polyline and Interactive Stop Pins
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val polyScreenPoints = detailedPolyline.map { latLngToScreen(it.latitude, it.longitude) }

                        // Draw Route Polyline
                        if (polyScreenPoints.isNotEmpty()) {
                            val polyPath = Path().apply {
                                moveTo(polyScreenPoints.first().x, polyScreenPoints.first().y)
                                for (i in 1 until polyScreenPoints.size) {
                                    lineTo(polyScreenPoints[i].x, polyScreenPoints[i].y)
                                }
                            }

                            // Polyline Dark Road Casing / Border
                            drawPath(
                                path = polyPath,
                                color = Color(0xFF1E3A8A).copy(alpha = 0.5f),
                                style = Stroke(
                                    width = 8.dp.toPx() * (zoomScale * 0.2f + 0.8f).coerceIn(0.8f, 1.6f),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            // Main High-Contrast Route Line
                            drawPath(
                                path = polyPath,
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF0284C7), Color(0xFF2563EB), Color(0xFF3B82F6))
                                ),
                                style = Stroke(
                                    width = 5.dp.toPx() * (zoomScale * 0.2f + 0.8f).coerceIn(0.8f, 1.5f),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )

                            // Directional Chevrons along route
                            drawDirectionalChevrons(polyScreenPoints)
                        }

                        // Draw Waypoint Stop Pins
                        stopScreenOffsets.forEachIndexed { index, offset ->
                            val isStart = index == 0
                            val isEnd = index == stopScreenOffsets.size - 1
                            val isSelected = index == selectedStopIndex

                            val pinColor = when {
                                isStart -> Color(0xFF10B981) // Start Terminal Emerald
                                isEnd -> Color(0xFFEF4444)   // End Terminal Coral Red
                                isSelected -> Color(0xFFF59E0B) // Selected Stop Amber
                                else -> Color(0xFF1D4ED8)    // Intermediate Stop Blue
                            }

                            val radius = when {
                                isStart || isEnd -> 13.dp.toPx()
                                isSelected -> 12.dp.toPx()
                                else -> 8.5.dp.toPx()
                            }

                            // Glowing ring for terminals and selected
                            if (isStart || isEnd || isSelected) {
                                drawCircle(
                                    color = pinColor.copy(alpha = 0.3f),
                                    radius = radius * 1.55f,
                                    center = offset
                                )
                            }

                            // Crisp white border
                            drawCircle(
                                color = Color.White,
                                radius = radius + 2.dp.toPx(),
                                center = offset
                            )

                            // Inner colored badge
                            drawCircle(
                                color = pinColor,
                                radius = radius,
                                center = offset
                            )

                            // Badge label
                            val labelText = when {
                                isStart -> "A"
                                isEnd -> "B"
                                else -> "${index + 1}"
                            }

                            val paint = android.graphics.Paint().apply {
                                color = android.graphics.Color.WHITE
                                textSize = if (isStart || isEnd || isSelected) 26f else 20f
                                textAlign = android.graphics.Paint.Align.CENTER
                                isFakeBoldText = true
                                isAntiAlias = true
                            }

                            val fontMetrics = paint.fontMetrics
                            val textY = offset.y - (fontMetrics.ascent + fontMetrics.descent) / 2f
                            drawContext.canvas.nativeCanvas.drawText(labelText, offset.x, textY, paint)
                        }
                    }

                    // Zoom & Navigation Controls Overlay
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            shadowElevation = 3.dp,
                            modifier = Modifier.size(34.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (zoomLevel < 16) {
                                        zoomLevel += 1
                                    } else {
                                        zoomScale = (zoomScale * 1.3f).coerceAtMost(2.2f)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Zoom In", modifier = Modifier.size(16.dp))
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            shadowElevation = 3.dp,
                            modifier = Modifier.size(34.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (zoomLevel > 10) {
                                        zoomLevel -= 1
                                    } else {
                                        zoomScale = (zoomScale / 1.3f).coerceAtLeast(0.6f)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Zoom Out", modifier = Modifier.size(16.dp))
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                            shadowElevation = 3.dp,
                            modifier = Modifier.size(34.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    zoomLevel = baseZoom
                                    zoomScale = 1.0f
                                    panOffsetX = 0f
                                    panOffsetY = 0f
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(Icons.Default.NearMe, contentDescription = "Recenter", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    // Route Summary Pill Overlay
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Route,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = busName.ifBlank { "Dhaka Transit" },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Selected Stop Information Floating Card
                    if (selectedStopIndex != null && selectedStopIndex in resolvedPoints.indices) {
                        val idx = selectedStopIndex ?: 0
                        val stopData = resolvedPoints[idx]
                        val bName = BanglaTransitHelper.getBanglaStopName(stopData.first)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .fillMaxWidth(0.96f)
                                .testTag("floating_selected_stop_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            when {
                                                idx == 0 -> Color(0xFF10B981)
                                                idx == resolvedPoints.size - 1 -> Color(0xFFEF4444)
                                                else -> Color(0xFF1D4ED8)
                                            },
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = when {
                                            idx == 0 -> "A"
                                            idx == resolvedPoints.size - 1 -> "B"
                                            else -> "${idx + 1}"
                                        },
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${stopData.first}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (lang == AppLanguage.BANGLA && bName != stopData.first) {
                                        Text(
                                            text = bName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = when {
                                            idx == 0 -> if (lang == AppLanguage.BANGLA) "শুরুর টার্মিনাল" else "Origin Terminal"
                                            idx == resolvedPoints.size - 1 -> if (lang == AppLanguage.BANGLA) "শেষ টার্মিনাল" else "Destination Terminal"
                                            else -> if (lang == AppLanguage.BANGLA) "স্টপেজ #${idx + 1}" else "Waypoint Stop #${idx + 1}"
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = when {
                                            idx == 0 -> Color(0xFF10B981)
                                            idx == resolvedPoints.size - 1 -> Color(0xFFEF4444)
                                            else -> MaterialTheme.colorScheme.primary
                                        }
                                    )
                                }
                                // Navigate to stop directly in Google Maps
                                IconButton(
                                    onClick = {
                                        openStopInGoogleMaps(context, stopData.first, stopData.second)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = "Navigate to stop",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                // Dismiss
                                IconButton(
                                    onClick = { selectedStopIndex = null },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }

                    // OpenStreetMap Attribution Badge
                    Surface(
                        shape = RoundedCornerShape(topStart = 6.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = if (selectedStopIndex != null) 72.dp else 0.dp)
                    ) {
                        Text(
                            text = "© OpenStreetMap contributors",
                            fontSize = 8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Horizontal Stop Carousel (Tap stop to focus and highlight)
            Text(
                text = if (lang == AppLanguage.BANGLA) "রুটের স্টপেজসমূহ (ট্যাপ করে ম্যাপে দেখুন):" else "Route Stops (tap to view on map):",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("route_stops_horizontal_carousel")
            ) {
                itemsIndexed(resolvedPoints) { idx, stopItem ->
                    val isSelected = selectedStopIndex == idx
                    val isStart = idx == 0
                    val isEnd = idx == resolvedPoints.size - 1
                    val banglaName = BanglaTransitHelper.getBanglaStopName(stopItem.first)
                    val stopDisplayName = if (lang == AppLanguage.BANGLA && banglaName != stopItem.first) banglaName else stopItem.first

                    ElevatedFilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedStopIndex = idx
                        },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(
                                        when {
                                            isStart -> Color(0xFF10B981)
                                            isEnd -> Color(0xFFEF4444)
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        isStart -> "A"
                                        isEnd -> "B"
                                        else -> "${idx + 1}"
                                    },
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        label = {
                            Text(
                                text = stopDisplayName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.elevatedFilterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("stop_chip_$idx")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Map Footer / External Actions Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (lang == AppLanguage.BANGLA)
                        "শুরু: ${stops.firstOrNull() ?: ""} → শেষ: ${stops.lastOrNull() ?: ""}"
                    else
                        "Start: ${stops.firstOrNull() ?: ""} → End: ${stops.lastOrNull() ?: ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        openInGoogleMaps(
                            context = context,
                            startStop = stops.firstOrNull() ?: "",
                            endStop = stops.lastOrNull() ?: "",
                            resolvedPoints = resolvedPoints,
                            busName = busName
                        )
                    }
                ) {
                    Text(
                        text = if (lang == AppLanguage.BANGLA) "গুগল ম্যাপে খুলুন" else "Open in Google Maps",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF1A73E8),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = Color(0xFF1A73E8),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

/**
 * Draws directional navigation arrows along the polyline path segments.
 */
private fun DrawScope.drawDirectionalChevrons(points: List<Offset>) {
    if (points.size < 2) return

    val arrowSpacing = 55.dp.toPx()
    var accumulatedDistance = 0f

    for (i in 0 until points.size - 1) {
        val p1 = points[i]
        val p2 = points[i + 1]

        val dx = p2.x - p1.x
        val dy = p2.y - p1.y
        val segDist = sqrt(dx * dx + dy * dy)

        accumulatedDistance += segDist
        if (accumulatedDistance >= arrowSpacing) {
            accumulatedDistance = 0f
            val midX = (p1.x + p2.x) / 2f
            val midY = (p1.y + p2.y) / 2f
            val angle = atan2(dy, dx)

            val arrowLength = 7.dp.toPx()
            val angleDelta = Math.PI.toFloat() / 5.5f

            val x1 = midX - arrowLength * cos(angle - angleDelta)
            val y1 = midY - arrowLength * sin(angle - angleDelta)
            val x2 = midX - arrowLength * cos(angle + angleDelta)
            val y2 = midY - arrowLength * sin(angle + angleDelta)

            drawLine(
                color = Color.White.copy(alpha = 0.95f),
                start = Offset(x1, y1),
                end = Offset(midX, midY),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.95f),
                start = Offset(x2, y2),
                end = Offset(midX, midY),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Slippy map Mercator tile coordinate helpers.
 */
private fun lonToMercatorX(lon: Double, zoom: Int): Double {
    return (lon + 180.0) / 360.0 * (1 shl zoom)
}

private fun latToMercatorY(lat: Double, zoom: Int): Double {
    val sinLat = sin(Math.toRadians(lat)).coerceIn(-0.9999, 0.9999)
    return (0.5 - ln((1.0 + sinLat) / (1.0 - sinLat)) / (4.0 * Math.PI)) * (1 shl zoom)
}

private data class MapBounds(
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double
)

private data class MapTile(
    val x: Int,
    val y: Int,
    val zoom: Int,
    val url: String
)

/**
 * Fires an Android Intent to open the route directly in Google Maps app with transit travel mode.
 */
private fun openInGoogleMaps(
    context: Context,
    startStop: String,
    endStop: String,
    resolvedPoints: List<Pair<String, LatLng>>,
    busName: String
) {
    try {
        val startCoord = resolvedPoints.firstOrNull()?.second
        val endCoord = resolvedPoints.lastOrNull()?.second

        val originParam = if (startCoord != null) "${startCoord.latitude},${startCoord.longitude}" else Uri.encode("$startStop, Dhaka")
        val destParam = if (endCoord != null) "${endCoord.latitude},${endCoord.longitude}" else Uri.encode("$endStop, Dhaka")

        val mapUri = "https://www.google.com/maps/dir/?api=1&origin=$originParam&destination=$destParam&travelmode=transit".toUri()
        val intent = Intent(Intent.ACTION_VIEW, mapUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            val webIntent = Intent(Intent.ACTION_VIEW, mapUri)
            context.startActivity(webIntent)
        }
    } catch (_: Exception) {
        Toast.makeText(context, "Opening Google Maps...", Toast.LENGTH_SHORT).show()
        val fallbackUri = "https://www.google.com/maps/search/?api=1&query=${Uri.encode("$busName Bus Route Dhaka")}".toUri()
        context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
    }
}

/**
 * Fires an Android Intent to open a specific stop location directly in the Google Maps app.
 */
private fun openStopInGoogleMaps(
    context: Context,
    stopName: String,
    coord: LatLng
) {
    try {
        val geoUri = "geo:${coord.latitude},${coord.longitude}?q=${coord.latitude},${coord.longitude}(${Uri.encode(stopName)})".toUri()
        val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            setPackage("com.google.android.apps.maps")
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        } else {
            val fallbackUri = "https://www.google.com/maps/search/?api=1&query=${coord.latitude},${coord.longitude}".toUri()
            context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
        }
    } catch (_: Exception) {
        val fallbackUri = "https://www.google.com/maps/search/?api=1&query=${coord.latitude},${coord.longitude}".toUri()
        context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
    }
}
