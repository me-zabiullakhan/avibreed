package com.example.ui.more

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.Aviary
import com.example.data.model.Cage
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.PillTone
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.util.QrPayloadCodec
import com.example.util.QrScanMatch
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

@Composable
fun QrScannerScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onOpenBirdDetail: (String) -> Unit,
    onOpenPairDetail: (String) -> Unit = {},
    onOpenSmartMate: (String) -> Unit,
    onOpenCage: (String) -> Unit,
    onSaveCage: (Cage) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ext = LocalAviBreedColors.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    var manualQuery by remember { mutableStateOf("") }
    var lastScannedRaw by remember { mutableStateOf<String?>(null) }
    var activeMatch by remember { mutableStateOf<QrScanMatch?>(null) }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }

    DisposableEffect(barcodeScanner) {
        onDispose {
            runCatching { barcodeScanner.close() }
        }
    }

    val galleryQrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching { InputImage.fromFilePath(context, uri) }
                .onSuccess { inputImage ->
                    barcodeScanner.process(inputImage)
                        .addOnSuccessListener { barcodes ->
                            val raw = barcodes.firstNotNullOfOrNull { it.rawValue?.trim() }
                            if (raw.isNullOrBlank()) {
                                Toast.makeText(context, "No QR code found in selected photo", Toast.LENGTH_SHORT).show()
                            } else {
                                lastScannedRaw = raw
                                activeMatch = QrPayloadCodec.resolvePayload(raw, data.birds, data.cages)
                            }
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Could not scan QR from photo", Toast.LENGTH_SHORT).show()
                        }
                }
                .onFailureListenerSafe {
                    Toast.makeText(context, "Unable to read selected image", Toast.LENGTH_SHORT).show()
                }
        }
    }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                MinimalScreenHeader(
                    title = "QR Aviary Scanner",
                    onBack = onBack
                )
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 820.dp).fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Camera & Photo QR Scanner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "Point at any AVIBREED Bird ID Card or Cage QR label",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (hasCameraPermission) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(250.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.Black)
                                            .testTag("qr_camera_preview")
                                    ) {
                                        AndroidView(
                                            factory = { ctx ->
                                                val previewView = PreviewView(ctx)
                                                val controller = LifecycleCameraController(ctx).apply {
                                                    setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
                                                    setImageAnalysisAnalyzer(
                                                        ContextCompat.getMainExecutor(ctx),
                                                        MlKitAnalyzer(
                                                            listOf(barcodeScanner),
                                                            CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                                                            ContextCompat.getMainExecutor(ctx)
                                                        ) { result ->
                                                            val barcodes = result?.getValue(barcodeScanner)
                                                            val raw = barcodes?.firstNotNullOfOrNull { it.rawValue?.trim() }
                                                            if (!raw.isNullOrBlank() && raw != lastScannedRaw) {
                                                                lastScannedRaw = raw
                                                                activeMatch = QrPayloadCodec.resolvePayload(raw, data.birds, data.cages)
                                                            }
                                                        }
                                                    )
                                                }
                                                controller.bindToLifecycle(lifecycleOwner)
                                                previewView.controller = controller
                                                previewView
                                            },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = ext.secondarySurface,
                                        border = BorderStroke(0.75.dp, ext.divider),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
                                            Text("Camera access lets you scan bird & cage QR labels live", style = MaterialTheme.typography.bodySmall)
                                            Button(
                                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("qr_request_camera_btn")
                                            ) {
                                                Text("Enable Camera Scanner", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = {
                                            galleryQrPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("qr_pick_photo_btn")
                                    ) {
                                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Scan From Photo", fontWeight = FontWeight.Bold)
                                    }
                                    if (activeMatch != null) {
                                        OutlinedButton(
                                            onClick = {
                                                lastScannedRaw = null
                                                activeMatch = null
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Clear", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Manual code / ring / cage lookup fallback
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Quick Bird / Ring / Cage Lookup", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = manualQuery,
                                        onValueChange = { manualQuery = it },
                                        label = { Text("Bird Code, Ring #, Public Code or Cage #") },
                                        singleLine = true,
                                        shape = AvibreedFieldShape,
                                        colors = avibreedFieldColors(),
                                        modifier = Modifier.weight(1f).testTag("qr_manual_lookup_input")
                                    )
                                    Button(
                                        onClick = {
                                            val q = manualQuery.trim()
                                            if (q.isNotBlank()) {
                                                lastScannedRaw = q
                                                activeMatch = QrPayloadCodec.resolvePayload(q, data.birds, data.cages)
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.defaultMinSize(minHeight = 52.dp).testTag("qr_manual_lookup_btn")
                                    ) {
                                        Icon(Icons.Rounded.Search, contentDescription = "Lookup Code")
                                    }
                                }
                            }
                        }
                    }

                    activeMatch?.let { match ->
                        item {
                            when (match) {
                                is QrScanMatch.BirdMatch -> {
                                    val bird = match.bird
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.fillMaxWidth().testTag("qr_bird_match_card")
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            StatusPill("Bird Matched", PillTone.SUCCESS)
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                PhotoThumbnail(
                                                    path = bird.photoPaths.firstOrNull().orEmpty(),
                                                    contentDescription = bird.displayTitle(),
                                                    size = 56.dp,
                                                    circle = true,
                                                    speciesName = bird.speciesName,
                                                    borderColor = if (bird.gender == "Female") PinkFemaleRose else SkyMaleBlue
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(bird.displayTitle(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        listOfNotNull(
                                                            bird.speciesName,
                                                            bird.mutation.takeIf { it.isNotBlank() },
                                                            bird.gender
                                                        ).joinToString(" · "),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        "Ring: ${bird.ringNumber.ifBlank { "None" }} · Cage: ${bird.cageLabel.ifBlank { "Unassigned" }}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                Button(
                                                    onClick = { onOpenBirdDetail(bird.id) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("qr_open_bird_btn")
                                                ) {
                                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Bird Profile", fontWeight = FontWeight.Bold)
                                                }
                                                OutlinedButton(
                                                    onClick = { onOpenSmartMate(bird.id) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Smart Mate", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                                is QrScanMatch.CageMatch -> {
                                    val cage = match.cage
                                    val occupancy = BreedingAnalytics.resolveCageOccupancy(cage, data.birds, data.pairs)
                                    val occupants = occupancy.totalBirds
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.fillMaxWidth().testTag("qr_cage_match_card")
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                StatusPill("Cage Matched", PillTone.SUCCESS)
                                                StatusPill("${occupancy.totalCount}/${cage.capacity}", if (occupancy.totalCount > cage.capacity) PillTone.ALERT else PillTone.PRIMARY)
                                            }
                                            Text("${cage.cageNumber} · ${cage.sectionName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "${cage.cageType} · ${cage.dimensionsCm.ifBlank { "Standard" }} · Nest Boxes: ${cage.nestBoxCount}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            HorizontalDivider(color = ext.divider)
                                            if (occupancy.isEmpty) {
                                                Text("No pairs or single birds currently assigned to this cage.", style = MaterialTheme.typography.bodySmall)
                                            } else {
                                                if (occupancy.assignedPairs.isNotEmpty()) {
                                                    Text(
                                                        "Assigned Pair${if (occupancy.assignedPairs.size > 1) "s" else ""} (${occupancy.assignedPairs.size})",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    occupancy.assignedPairs.forEach { pair ->
                                                        val maleDisplay = data.birds.firstOrNull { it.id == pair.maleBirdId }?.displayTitle()
                                                            ?: pair.maleLabel.ifBlank { "Male" }
                                                        val femaleDisplay = data.birds.firstOrNull { it.id == pair.femaleBirdId }?.displayTitle()
                                                            ?: pair.femaleLabel.ifBlank { "Female" }
                                                        Surface(
                                                            shape = RoundedCornerShape(14.dp),
                                                            color = ext.secondarySurface,
                                                            border = BorderStroke(0.75.dp, ext.divider),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { onOpenPairDetail(pair.id) }
                                                                .testTag("qr_cage_pair_${pair.id}")
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(12.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                            ) {
                                                                Icon(
                                                                    Icons.Rounded.Favorite,
                                                                    contentDescription = "Breeding Pair",
                                                                    tint = PinkFemaleRose,
                                                                    modifier = Modifier.size(22.dp)
                                                                )
                                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                                    Row(
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                    ) {
                                                                        Text(pair.pairCode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                                        StatusPill(pair.status, toneForStatus(pair.status))
                                                                    }
                                                                    Text(
                                                                        "$maleDisplay ♂ × $femaleDisplay ♀",
                                                                        style = MaterialTheme.typography.bodySmall,
                                                                        fontWeight = FontWeight.SemiBold,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                    Text(
                                                                        listOfNotNull(
                                                                            pair.speciesName.takeIf { it.isNotBlank() },
                                                                            pair.nestBoxCode.takeIf { it.isNotBlank() }?.let { "Nest $it" }
                                                                        ).joinToString(" · "),
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                }
                                                                OutlinedButton(
                                                                    onClick = { onOpenPairDetail(pair.id) },
                                                                    shape = RoundedCornerShape(10.dp),
                                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("qr_open_pair_btn_${pair.id}")
                                                                ) {
                                                                    Text("Pair", fontWeight = FontWeight.Bold)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                if (occupancy.singleBirds.isNotEmpty()) {
                                                    Text(
                                                        "Single Bird${if (occupancy.singleBirds.size > 1) "s" else ""} (${occupancy.singleBirds.size})",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    occupancy.singleBirds.forEach { occ ->
                                                        Surface(
                                                            shape = RoundedCornerShape(14.dp),
                                                            color = ext.secondarySurface,
                                                            border = BorderStroke(0.75.dp, ext.divider),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { onOpenBirdDetail(occ.id) }
                                                                .testTag("qr_cage_bird_${occ.id}")
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(10.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                            ) {
                                                                PhotoThumbnail(
                                                                    path = occ.photoPaths.firstOrNull().orEmpty(),
                                                                    contentDescription = occ.displayTitle(),
                                                                    size = 40.dp,
                                                                    circle = true,
                                                                    speciesName = occ.speciesName,
                                                                    borderColor = if (occ.gender == "Female") PinkFemaleRose else SkyMaleBlue
                                                                )
                                                                Column(modifier = Modifier.weight(1f)) {
                                                                    Text(occ.displayTitle(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                                    Text(
                                                                        listOfNotNull(
                                                                            occ.speciesName.takeIf { it.isNotBlank() },
                                                                            occ.gender.takeIf { it.isNotBlank() },
                                                                            occ.ringNumber.takeIf { it.isNotBlank() }?.let { "#$it" }
                                                                        ).joinToString(" · "),
                                                                        style = MaterialTheme.typography.bodySmall,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                }
                                                                OutlinedButton(
                                                                    onClick = { onOpenBirdDetail(occ.id) },
                                                                    shape = RoundedCornerShape(10.dp),
                                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                                                ) {
                                                                    Text("Bird", fontWeight = FontWeight.Bold)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                if (data.canManageBirds) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            val log = mapOf("date" to BreedingAnalytics.todayIso(), "note" to "Cleaned & disinfected")
                                                            onSaveCage(cage.copy(cleaningLogs = (cage.cleaningLogs + log).takeLast(200)))
                                                            Toast.makeText(context, "Logged cleaning for ${cage.cageNumber}", Toast.LENGTH_SHORT).show()
                                                        },
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("Clean", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        ReportExporter.exportCageLabelPdf(
                                                            context = context,
                                                            aviary = data.activeAviary ?: Aviary(name = "AVIBREED"),
                                                            cage = cage,
                                                            occupants = occupants,
                                                            assignedPairs = occupancy.assignedPairs
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)
                                                ) {
                                                    Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("Print QR", fontWeight = FontWeight.Bold)
                                                }
                                                Button(
                                                    onClick = { onOpenCage(cage.id) },
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("qr_open_cage_btn")
                                                ) {
                                                    Text("Open", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                                is QrScanMatch.Unmatched -> {
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = ext.warningContainer.copy(alpha = 0.65f)),
                                        border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth().testTag("qr_unmatched_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ext.warning)
                                            Column {
                                                Text("No Matching Bird or Cage Found", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text("Scanned code: ${match.rawText}", style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private inline fun <T> Result<T>.onFailureListenerSafe(action: (Throwable) -> Unit): Result<T> {
    exceptionOrNull()?.let(action)
    return this
}
