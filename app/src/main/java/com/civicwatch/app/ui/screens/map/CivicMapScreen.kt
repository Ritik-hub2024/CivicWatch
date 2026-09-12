package com.civicwatch.app.ui.screens.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDamage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.civicwatch.app.model.Complaint
import com.civicwatch.app.model.ComplaintSeverity
import com.civicwatch.app.model.ComplaintStatus
import com.civicwatch.app.ui.components.AiConfidenceBadge
import com.civicwatch.app.ui.components.CivicIconTile
import com.civicwatch.app.ui.components.CivicPageHeader
import com.civicwatch.app.ui.components.PrimaryButton
import com.civicwatch.app.ui.theme.CivicBlue
import com.civicwatch.app.ui.theme.CivicPurple
import com.civicwatch.app.ui.theme.CivicSuccess
import com.civicwatch.app.ui.theme.CivicWarning
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * Clean data representation of an anchored geographic civic issue on the map.
 */
data class GeoCivicIssue(
    val id: String,
    val title: String,
    val category: String,
    val severity: ComplaintSeverity,
    val status: String,
    val address: String,
    val timeReported: String,
    val aiPriorityScore: Int,
    val aiConfidence: String,
    val latitude: Double,
    val longitude: Double,
    val glyph: String,
    val icon: ImageVector,
    val colorHex: Int
)

@Composable
fun CivicMapScreen(
    complaints: List<Complaint> = emptyList(),
    onComplaintSelected: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategoryFilter by rememberSaveable { mutableStateOf("All") }
    var selectedSeverityFilter by rememberSaveable { mutableStateOf("All") }
    var showHotspotsMode by rememberSaveable { mutableStateOf(false) }
    var isLocatingUser by remember { mutableStateOf(false) }

    // Fixed deterministic coordinates for realistic geographic placement
    val deterministicIssues = remember {
        listOf(
            GeoCivicIssue(
                id = "CW-1042",
                title = "Hazardous Pothole on University Road",
                category = "Potholes",
                severity = ComplaintSeverity.High,
                status = "In Progress",
                address = "University Road, Shivajinagar",
                timeReported = "2 hours ago",
                aiPriorityScore = 91,
                aiConfidence = "96%",
                latitude = 18.5314,
                longitude = 73.8446,
                glyph = "🚧",
                icon = Icons.Default.Construction,
                colorHex = android.graphics.Color.parseColor("#EF4444")
            ),
            GeoCivicIssue(
                id = "CW-1043",
                title = "Major Deep Crater near FC Road",
                category = "Potholes",
                severity = ComplaintSeverity.Critical,
                status = "Under Review",
                address = "Fergusson College Road, Deccan",
                timeReported = "4 hours ago",
                aiPriorityScore = 95,
                aiConfidence = "98%",
                latitude = 18.5204,
                longitude = 73.8427,
                glyph = "🚧",
                icon = Icons.Default.Construction,
                colorHex = android.graphics.Color.parseColor("#DC2626")
            ),
            GeoCivicIssue(
                id = "CW-1044",
                title = "Streetlight Blackout Array",
                category = "Streetlights",
                severity = ComplaintSeverity.Medium,
                status = "Assigned",
                address = "JM Road, Shivajinagar",
                timeReported = "1 day ago",
                aiPriorityScore = 74,
                aiConfidence = "89%",
                latitude = 18.5245,
                longitude = 73.8480,
                glyph = "💡",
                icon = Icons.Default.Lightbulb,
                colorHex = android.graphics.Color.parseColor("#D97706")
            ),
            GeoCivicIssue(
                id = "CW-1045",
                title = "Overflowing Commercial Bin",
                category = "Garbage",
                severity = ComplaintSeverity.Medium,
                status = "Resolved",
                address = "Deccan Gymkhana Main Market",
                timeReported = "Yesterday",
                aiPriorityScore = 65,
                aiConfidence = "91%",
                latitude = 18.5167,
                longitude = 73.8417,
                glyph = "🗑️",
                icon = Icons.Default.Delete,
                colorHex = android.graphics.Color.parseColor("#10B981")
            ),
            GeoCivicIssue(
                id = "CW-1046",
                title = "Broken Storm Drainage Cover",
                category = "Drainage",
                severity = ComplaintSeverity.High,
                status = "Under Review",
                address = "Station Road, Sadashiv Peth",
                timeReported = "3 hours ago",
                aiPriorityScore = 88,
                aiConfidence = "94%",
                latitude = 18.5284,
                longitude = 73.8744,
                glyph = "💧",
                icon = Icons.Default.WaterDamage,
                colorHex = android.graphics.Color.parseColor("#0891B2")
            ),
            GeoCivicIssue(
                id = "CW-1047",
                title = "Unhygienic Food Stall Waste Dumping",
                category = "Food & Hygiene",
                severity = ComplaintSeverity.Low,
                status = "In Progress",
                address = "Model Colony, Pune",
                timeReported = "5 hours ago",
                aiPriorityScore = 58,
                aiConfidence = "88%",
                latitude = 18.5380,
                longitude = 73.8340,
                glyph = "🍲",
                icon = Icons.Default.Restaurant,
                colorHex = android.graphics.Color.parseColor("#8B5CF6")
            ),
            GeoCivicIssue(
                id = "CW-1048",
                title = "Severe Water Pipe Rupture",
                category = "Water",
                severity = ComplaintSeverity.High,
                status = "Assigned",
                address = "Senapati Bapat Road",
                timeReported = "6 hours ago",
                aiPriorityScore = 84,
                aiConfidence = "93%",
                latitude = 18.5300,
                longitude = 73.8290,
                glyph = "🚰",
                icon = Icons.Default.WaterDamage,
                colorHex = android.graphics.Color.parseColor("#2563EB")
            )
        )
    }

    // Merge live complaints from repository that have valid geographic coordinates
    val allIssues = remember(complaints) {
        val liveMapped = complaints.mapNotNull { c ->
            val loc = c.location ?: return@mapNotNull null
            val cat = when {
                c.category.contains("Pothole", ignoreCase = true) || c.category.contains("Road", ignoreCase = true) -> "Potholes"
                c.category.contains("Garbage", ignoreCase = true) || c.category.contains("Waste", ignoreCase = true) -> "Garbage"
                c.category.contains("Light", ignoreCase = true) -> "Streetlights"
                c.category.contains("Drain", ignoreCase = true) -> "Drainage"
                c.category.contains("Water", ignoreCase = true) -> "Water"
                c.category.contains("Food", ignoreCase = true) -> "Food & Hygiene"
                else -> "Infrastructure"
            }
            val (glyph, icon, colorHex) = when (cat) {
                "Potholes" -> Triple("🚧", Icons.Default.Construction, if (c.severity == ComplaintSeverity.Critical) android.graphics.Color.parseColor("#DC2626") else android.graphics.Color.parseColor("#EF4444"))
                "Garbage" -> Triple("🗑️", Icons.Default.Delete, android.graphics.Color.parseColor("#F59E0B"))
                "Streetlights" -> Triple("💡", Icons.Default.Lightbulb, android.graphics.Color.parseColor("#D97706"))
                "Drainage" -> Triple("💧", Icons.Default.WaterDamage, android.graphics.Color.parseColor("#0891B2"))
                "Water" -> Triple("🚰", Icons.Default.WaterDamage, android.graphics.Color.parseColor("#2563EB"))
                "Food & Hygiene" -> Triple("🍲", Icons.Default.Restaurant, android.graphics.Color.parseColor("#8B5CF6"))
                else -> Triple("⚠️", Icons.Default.ReportProblem, android.graphics.Color.parseColor("#475569"))
            }

            GeoCivicIssue(
                id = c.id,
                title = c.title,
                category = cat,
                severity = c.severity,
                status = c.status.label,
                address = loc.address,
                timeReported = "Recent",
                aiPriorityScore = c.aiAssessment?.priorityBreakdown?.totalScore ?: 85,
                aiConfidence = c.aiAssessment?.evidenceConfidence ?: "92%",
                latitude = loc.latitude,
                longitude = loc.longitude,
                glyph = glyph,
                icon = icon,
                colorHex = colorHex
            )
        }
        val liveIds = liveMapped.map { it.id }.toSet()
        liveMapped + deterministicIssues.filterNot { it.id in liveIds }
    }

    // Filter issues by Search and Chips
    val filteredIssues = remember(allIssues, query, selectedCategoryFilter, selectedSeverityFilter) {
        allIssues.filter { issue ->
            val matchesCategory = selectedCategoryFilter == "All" || issue.category.equals(selectedCategoryFilter, ignoreCase = true)
            val matchesSeverity = selectedSeverityFilter == "All" || issue.severity.label.equals(selectedSeverityFilter, ignoreCase = true)
            val matchesQuery = query.isBlank() || listOf(issue.title, issue.category, issue.address, issue.id).any {
                it.contains(query, ignoreCase = true)
            }
            matchesCategory && matchesSeverity && matchesQuery
        }
    }

    var selectedIssueId by remember { mutableStateOf<String?>(null) }
    val selectedIssue = allIssues.firstOrNull { it.id == selectedIssueId }

    // Retain MapView reference across recompositions
    var mapViewInstance by remember { mutableStateOf<MapView?>(null) }
    var userLocationMarker by remember { mutableStateOf<Marker?>(null) }

    // Initialize osmdroid configuration once
    LaunchedEffect(Unit) {
        Configuration.getInstance().load(context, context.getSharedPreferences("civic_osmdroid", Context.MODE_PRIVATE))
        Configuration.getInstance().userAgentValue = context.packageName
    }

    // Setup permission launcher for "Locate Me"
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            locateUserAndAnimate(context, mapViewInstance, { isLocatingUser = it }) { marker ->
                userLocationMarker = marker
            }
        } else {
            Toast.makeText(context, "Location permission is required to show your position.", Toast.LENGTH_SHORT).show()
        }
    }

    // Update markers on MapView whenever filtered list changes or selection updates
    LaunchedEffect(filteredIssues, selectedIssueId, mapViewInstance, showHotspotsMode) {
        val map = mapViewInstance ?: return@LaunchedEffect

        // Preserve user location marker if active
        val retainedUserMarker = userLocationMarker

        // Clear existing issue markers
        map.overlays.removeAll { it is Marker && it != retainedUserMarker }

        if (showHotspotsMode) {
            // Hotspot clusters mode
            val clusters = listOf(
                GeoCivicIssue(
                    id = "HOTSPOT-1",
                    title = "University Road Defect Cluster (12 Reports)",
                    category = "Potholes",
                    severity = ComplaintSeverity.Critical,
                    status = "Recurrent Zone",
                    address = "University Road / FC Corridor",
                    timeReported = "Seasonal Breach",
                    aiPriorityScore = 98,
                    aiConfidence = "99%",
                    latitude = 18.5280,
                    longitude = 73.8435,
                    glyph = "🔥",
                    icon = Icons.Default.LocalFireDepartment,
                    colorHex = android.graphics.Color.parseColor("#DC2626")
                ),
                GeoCivicIssue(
                    id = "HOTSPOT-2",
                    title = "Deccan Sanitation Density Cluster (8 Reports)",
                    category = "Garbage",
                    severity = ComplaintSeverity.High,
                    status = "Under Escalation",
                    address = "Deccan Gymkhana Commercial District",
                    timeReported = "48h Breach",
                    aiPriorityScore = 89,
                    aiConfidence = "95%",
                    latitude = 18.5180,
                    longitude = 73.8420,
                    glyph = "🔥",
                    icon = Icons.Default.LocalFireDepartment,
                    colorHex = android.graphics.Color.parseColor("#EA580C")
                )
            )

            clusters.forEach { cluster ->
                val marker = Marker(map).apply {
                    id = cluster.id
                    position = GeoPoint(cluster.latitude, cluster.longitude)
                    title = cluster.title
                    snippet = cluster.address
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    infoWindow = null
                    icon = createMarkerDrawable(context, cluster.colorHex, cluster.glyph, selectedIssueId == cluster.id)
                    setOnMarkerClickListener { _, _ ->
                        selectedIssueId = cluster.id
                        map.controller.animateTo(position, 16.5, 700L)
                        true
                    }
                }
                map.overlays.add(marker)
            }
        } else {
            // Standard issue markers
            filteredIssues.forEach { issue ->
                val isSelected = issue.id == selectedIssueId
                val marker = Marker(map).apply {
                    id = issue.id
                    position = GeoPoint(issue.latitude, issue.longitude)
                    title = issue.title
                    snippet = issue.category
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    infoWindow = null
                    icon = createMarkerDrawable(context, issue.colorHex, issue.glyph, isSelected)
                    setOnMarkerClickListener { _, _ ->
                        selectedIssueId = issue.id
                        map.controller.animateTo(position, 16.5, 600L)
                        true
                    }
                }
                map.overlays.add(marker)
            }
        }

        map.invalidate()
    }

    Column(Modifier.fillMaxSize().padding(top = 18.dp)) {
        // Top Header
        Box(Modifier.padding(horizontal = 18.dp)) {
            CivicPageHeader(
                eyebrow = "Geographic Civic Intelligence",
                title = "Issues Map",
                trailing = {
                    IconButton(
                        onClick = {
                            showHotspotsMode = !showHotspotsMode
                            val message = if (showHotspotsMode) "Civic Hotspots mode activated" else "Showing individual civic markers"
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(if (showHotspotsMode) Color(0xFFFEF2F2) else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (showHotspotsMode) Color(0xFFEF4444) else MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                    ) {
                        Icon(
                            Icons.Default.LocalFireDepartment,
                            "Toggle Civic Hotspots",
                            tint = if (showHotspotsMode) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }

        Spacer(Modifier.height(8.dp))

        // Category Filter Chips
        MapCategoryChips(
            selected = selectedCategoryFilter,
            onSelect = { selectedCategoryFilter = it }
        )

        // Main Real Map Container
        Box(
            modifier = Modifier
                .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(26.dp))
        ) {
            // Native OpenStreetMap Android MapView
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK) // Real high-detail street tiles
                        setMultiTouchControls(true) // Native multi-touch pan & pinch-to-zoom
                        isTilesScaledToDpi = true
                        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                        minZoomLevel = 5.0
                        maxZoomLevel = 20.0
                        controller.setZoom(15.2)
                        // Initial default center (Pune Civic Zone / University Road)
                        controller.setCenter(GeoPoint(18.5284, 73.8446))

                        mapViewInstance = this
                    }
                },
                update = { view ->
                    mapViewInstance = view
                }
            )

            // Top Search Bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .padding(14.dp)
                    .fillMaxWidth()
                    .height(48.dp),
                placeholder = { Text("Search location or civic issue…", style = MaterialTheme.typography.labelMedium) },
                leadingIcon = { Icon(Icons.Default.Search, "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, "Clear search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )

            // Floating Navigation & Camera Controls
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Zoom In Button
                FloatingActionButton(
                    onClick = { mapViewInstance?.controller?.zoomIn() },
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.surface,
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) {
                    Icon(Icons.Default.Add, "Zoom in", tint = MaterialTheme.colorScheme.onSurface)
                }

                // Zoom Out Button
                FloatingActionButton(
                    onClick = { mapViewInstance?.controller?.zoomOut() },
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.surface,
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) {
                    Icon(Icons.Default.Remove, "Zoom out", tint = MaterialTheme.colorScheme.onSurface)
                }

                // Center All Incidents
                FloatingActionButton(
                    onClick = {
                        val map = mapViewInstance ?: return@FloatingActionButton
                        if (filteredIssues.isNotEmpty()) {
                            val minLat = filteredIssues.minOf { it.latitude }
                            val maxLat = filteredIssues.maxOf { it.latitude }
                            val minLng = filteredIssues.minOf { it.longitude }
                            val maxLng = filteredIssues.maxOf { it.longitude }
                            val box = BoundingBox(maxLat + 0.005, maxLng + 0.005, minLat - 0.005, minLng - 0.005)
                            map.zoomToBoundingBox(box, true, 80)
                        }
                    },
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.surface,
                    elevation = FloatingActionButtonDefaults.elevation(4.dp)
                ) {
                    Icon(Icons.Default.CenterFocusStrong, "Show all issues", tint = MaterialTheme.colorScheme.primary)
                }

                // Locate Me Button (Real GPS)
                FloatingActionButton(
                    onClick = {
                        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

                        if (hasFine || hasCoarse) {
                            locateUserAndAnimate(context, mapViewInstance, { isLocatingUser = it }) { marker ->
                                userLocationMarker = marker
                            }
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                    },
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    elevation = FloatingActionButtonDefaults.elevation(6.dp)
                ) {
                    if (isLocatingUser) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.MyLocation, "Locate Me", tint = Color.White)
                    }
                }
            }

            // Bottom Selected Issue Inspection Card
            selectedIssue?.let { issue ->
                SelectedIssueSheet(
                    issue = issue,
                    onViewComplaint = {
                        if (issue.id.startsWith("HOTSPOT")) {
                            Toast.makeText(context, "Cluster contains multiple active reports.", Toast.LENGTH_SHORT).show()
                        } else {
                            onComplaintSelected(issue.id)
                        }
                    },
                    onDismiss = { selectedIssueId = null },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .fillMaxWidth()
                )
            } ?: run {
                NearbySummarySheet(
                    issues = filteredIssues,
                    onSelectIssue = { issue ->
                        selectedIssueId = issue.id
                        mapViewInstance?.controller?.animateTo(GeoPoint(issue.latitude, issue.longitude), 16.5, 600L)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                )
            }
        }
    }
}

/**
 * Queries physical Android GPS and animates MapView camera to real device location.
 */
@SuppressLint("MissingPermission")
private fun locateUserAndAnimate(
    context: Context,
    mapView: MapView?,
    onLoading: (Boolean) -> Unit,
    onUserMarkerCreated: (Marker) -> Unit
) {
    val map = mapView ?: return
    onLoading(true)

    try {
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                onLoading(false)
                if (location != null) {
                    val userPoint = GeoPoint(location.latitude, location.longitude)

                    // Create or update distinct blue GPS marker
                    val userMarker = Marker(map).apply {
                        id = "USER_LOCATION"
                        position = userPoint
                        title = "Your Current Location"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        infoWindow = null
                        icon = createUserLocationDrawable(context)
                    }
                    map.overlays.removeAll { it is Marker && it.id == "USER_LOCATION" }
                    map.overlays.add(userMarker)
                    onUserMarkerCreated(userMarker)

                    map.controller.animateTo(userPoint, 16.8, 1000L)
                    map.invalidate()
                } else {
                    fusedClient.lastLocation.addOnSuccessListener { last ->
                        if (last != null) {
                            val userPoint = GeoPoint(last.latitude, last.longitude)
                            map.controller.animateTo(userPoint, 16.8, 1000L)
                        } else {
                            Toast.makeText(context, "Location unavailable. Please check device GPS.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .addOnFailureListener {
                onLoading(false)
                Toast.makeText(context, "Could not obtain current GPS fix.", Toast.LENGTH_SHORT).show()
            }
    } catch (e: Exception) {
        onLoading(false)
        Toast.makeText(context, "Location error: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Creates a pixel-sharp, anchored native map marker pin drawable.
 */
private fun createMarkerDrawable(
    context: Context,
    colorHex: Int,
    glyph: String,
    isSelected: Boolean
): Drawable {
    val density = context.resources.displayMetrics.density
    val headSize = if (isSelected) (40 * density).toInt() else (32 * density).toInt()
    val totalHeight = (headSize * 1.28f).toInt()

    val bitmap = Bitmap.createBitmap(headSize, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorHex
        style = Paint.Style.FILL
    }
    val whiteBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
    }

    val radius = headSize / 2f

    // Teardrop pointer triangle anchored at bottom center
    val path = android.graphics.Path().apply {
        moveTo(radius, totalHeight.toFloat() - (2f * density))
        lineTo(radius * 0.45f, radius * 1.32f)
        lineTo(radius * 1.55f, radius * 1.32f)
        close()
    }
    canvas.drawPath(path, paint)

    // Pin circle head
    canvas.drawCircle(radius, radius, radius - (2.5f * density), paint)
    canvas.drawCircle(radius, radius, radius - (2.5f * density), whiteBorderPaint)

    // Glyph / Emoji in center
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = if (isSelected) 16f * density else 13f * density
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    val yPos = radius - ((textPaint.descent() + textPaint.ascent()) / 2f)
    canvas.drawText(glyph, radius, yPos, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

/**
 * Blue radar pulse icon for current device location.
 */
private fun createUserLocationDrawable(context: Context): Drawable {
    val density = context.resources.displayMetrics.density
    val size = (30 * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(70, 37, 99, 235)
        style = Paint.Style.FILL
    }
    val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val bluePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#2563EB")
        style = Paint.Style.FILL
    }

    val center = size / 2f
    canvas.drawCircle(center, center, center - (2 * density), haloPaint)
    canvas.drawCircle(center, center, (7.5f * density), whitePaint)
    canvas.drawCircle(center, center, (5.5f * density), bluePaint)

    return BitmapDrawable(context.resources, bitmap)
}

@Composable
private fun MapCategoryChips(selected: String, onSelect: (String) -> Unit) {
    val categories = listOf("All", "Potholes", "Garbage", "Streetlights", "Drainage", "Water", "Food & Hygiene")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { cat ->
            val isSelected = selected == cat
            Text(
                cat,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surface)
                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline, MaterialTheme.shapes.extraLarge)
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SelectedIssueSheet(
    issue: GeoCivicIssue,
    onViewComplaint: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            // Header Row: Icon, Title, Close Button
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                CivicIconTile(issue.icon, issue.title, Color(issue.colorHex))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        issue.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "📍 ${issue.address} · Reported ${issue.timeReported}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close sheet", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Metadata Badges: Status, Severity, AI Priority Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Status Chip
                Text(
                    issue.status,
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(Color(issue.colorHex).copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(issue.colorHex),
                    fontWeight = FontWeight.Bold
                )

                // Severity Badge
                Text(
                    "${issue.severity.label} Severity",
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(
                            when (issue.severity) {
                                ComplaintSeverity.Critical -> Color(0xFFFEE2E2)
                                ComplaintSeverity.High -> Color(0xFFFEF3C7)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = when (issue.severity) {
                        ComplaintSeverity.Critical -> Color(0xFFDC2626)
                        ComplaintSeverity.High -> Color(0xFFB45309)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.weight(1f))

                // AI Priority Score
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "AI Priority: ${issue.aiPriorityScore}/100",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Ticket Reference & Navigation Button
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Complaint: ${issue.id}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Confidence: ${issue.aiConfidence}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF10B981),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(12.dp))
            PrimaryButton(text = "View Complaint Details", onClick = onViewComplaint)
        }
    }
}

@Composable
private fun NearbySummarySheet(
    issues: List<GeoCivicIssue>,
    onSelectIssue: (GeoCivicIssue) -> Unit,
    modifier: Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nearby Civic Issues (tap to view)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text("${issues.size} issues mapped", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.padding(top = 9.dp), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                issues.take(3).forEach { issue ->
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onSelectIssue(issue) }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text(issue.title, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${issue.category} · ${issue.status}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
