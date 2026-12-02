package com.example.ui.birds

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Aviary
import com.example.data.model.AviaryShowcase
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Sale
import com.example.domain.BreedingAnalytics
import com.example.domain.PedigreeAnalyzer
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.FormSectionCard
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.LocalResolvedVisualTheme
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.ResolvedVisualTheme
import com.example.ui.theme.SkyMaleBlue
import com.example.util.PhotoStorageHelper
import com.example.util.QrCodeGenerator
import com.example.util.ReportExporter
import com.example.viewmodel.AviaryWorkspaceData
import java.text.SimpleDateFormat
import java.util.Locale

private const val KEY_DNA_REPORT = "DNA Report"
private const val DOC_KEY_PREFIX = "Doc: "

@Composable
fun BirdDetailScreen(
    birdId: String,
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveBird: (Bird) -> Unit,
    onDeleteBird: (Bird) -> Unit = {},
    onTransferCage: (Bird, String, String, String, String) -> Unit,
    onTransferAviary: (Bird, Aviary, String, String) -> Unit,
    onTransferByCode: (Bird, String, String) -> Unit = { _, _, _ -> },
    onCompleteSale: (Sale, Bird) -> Unit,
    onSelectBird: (String) -> Unit,
    onOpenShowcase: (() -> Unit)? = null,
    onOpenPairDetail: (String) -> Unit = {},
    onSavePair: (BreedingPair) -> Unit = {},
    onSaveShowcase: (AviaryShowcase) -> Unit = {},
) {
    val bird = data.birds.firstOrNull { it.id == birdId }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val isDark = LocalResolvedVisualTheme.current != ResolvedVisualTheme.WHITE

    var showEdit by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showQr by remember { mutableStateOf(false) }
    var showCageTransfer by remember { mutableStateOf(false) }
    var showAviaryTransfer by remember { mutableStateOf(false) }
    var showQuickSell by remember { mutableStateOf(false) }
    var showParentsDialog by remember { mutableStateOf(false) }
    var showCreatePairDialog by remember { mutableStateOf(false) }
    var showSplitWeightDialog by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showPhotoGalleryDialog by remember { mutableStateOf(false) }
    var showShareSheetDialog by remember { mutableStateOf(false) }
    var selectedPairDetail by remember { mutableStateOf<Pair<BreedingPair, String>?>(null) }

    val pickDnaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val current = bird ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            val saved = PhotoStorageHelper.savePickedDocument(context, uri, prefix = "dna")
            if (saved != null) {
                val (title, path) = saved
                val updatedFields = current.customFields.toMutableMap()
                updatedFields[KEY_DNA_REPORT] = "$title|$path".take(200)
                onSaveBird(current.copy(customFields = updatedFields))
                Toast.makeText(context, "Attached DNA report", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Unable to attach file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val pickDocLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val current = bird ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            val saved = PhotoStorageHelper.savePickedDocument(context, uri, prefix = "doc")
            if (saved != null) {
                val (title, path) = saved
                val docKey = "$DOC_KEY_PREFIX${title.take(28)}"
                val updatedFields = current.customFields.toMutableMap()
                updatedFields[docKey] = path.take(200)
                onSaveBird(current.copy(customFields = updatedFields))
                Toast.makeText(context, "Attached document", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Unable to attach document", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            MinimalScreenHeader(
                title = "Bird Details",
                onBack = onBack,
                rightActions = {
                    if (bird != null && data.canManageBirds) {
                        HeaderCircleButton(
                            icon = Icons.Rounded.SwapHoriz,
                            contentDescription = "Transfer Bird",
                            onClick = { showAviaryTransfer = true },
                            testTag = "transfer_aviary_btn"
                        )
                        HeaderCircleButton(
                            icon = Icons.Rounded.Edit,
                            contentDescription = "Edit Bird",
                            onClick = { showEdit = true },
                            testTag = "edit_bird_button"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (bird == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Bird record not found.")
            }
            return@Scaffold
        }

        val pedigree = remember(bird, data.birds) { PedigreeAnalyzer.buildSummary(bird, data.birds) }
        val pairHistory = remember(bird.id, data.pairs) {
            data.pairs.filter { it.maleBirdId == bird.id || it.femaleBirdId == bird.id }
        }
        val activePartnerPair = remember(pairHistory) {
            pairHistory.firstOrNull { it.status !in listOf("Separated", "Retired") } ?: pairHistory.firstOrNull()
        }
        val partnerBird = remember(activePartnerPair, data.birds, bird.id) {
            activePartnerPair?.let { p ->
                val partnerId = if (p.maleBirdId == bird.id) p.femaleBirdId else p.maleBirdId
                data.birds.firstOrNull { it.id == partnerId }
            }
        }
        val totalClutches = remember(pairHistory, data.clutches) {
            val matchedIds = pairHistory.map { it.id }.toSet()
            val fromClutches = data.clutches.count { it.pairId in matchedIds }
            val fromCounts = pairHistory.sumOf { it.clutchesCount.toInt() }
            maxOf(fromClutches, fromCounts)
        }
        val totalEggs = remember(pairHistory, data.eggs) {
            val matchedIds = pairHistory.map { it.id }.toSet()
            val fromEggs = data.eggs.count { it.pairId in matchedIds }
            val fromCounts = pairHistory.sumOf { it.eggsLaidCount.toInt() }
            maxOf(fromEggs, fromCounts)
        }
        val totalChicks = remember(pairHistory, data.chicks) {
            val matchedIds = pairHistory.map { it.id }.toSet()
            val fromChicks = data.chicks.count { it.pairId in matchedIds }
            val fromCounts = pairHistory.sumOf { it.survivingChicksCount.toInt() }
            maxOf(fromChicks, fromCounts)
        }

        val isPairedBadge = bird.availabilityStatus == "Paired" ||
            pairHistory.any { it.status !in listOf("Separated", "Retired", "Not Paired") }
        val shortAge = remember(bird.birthDate, bird.estimatedAgeMonths) {
            BreedingAnalytics.formatShortAge(bird.birthDate, bird.estimatedAgeMonths)
        }
        val exactAge = remember(bird.birthDate, bird.estimatedAgeMonths) {
            BreedingAnalytics.formatExactAge(bird.birthDate, bird.estimatedAgeMonths)
        }
        val hatchedDisplay = remember(bird.birthDate) {
            if (bird.birthDate.isNotBlank()) BreedingAnalytics.formatBirthDateDisplay(bird.birthDate) else "Not set"
        }
        val acquiredDisplay = remember(bird.purchaseDate, bird.purchaseSource) {
            when {
                bird.purchaseDate.isNotBlank() -> BreedingAnalytics.formatBirthDateDisplay(bird.purchaseDate)
                bird.purchaseSource.isNotBlank() -> bird.purchaseSource
                else -> "Own bred"
            }
        }
        val addedDateDisplay = remember(bird.createdAt) {
            val tsDate = bird.createdAt?.toDate()
            if (tsDate != null) {
                SimpleDateFormat("MMM dd, yyyy", Locale.US).format(tsDate)
            } else {
                BreedingAnalytics.formatBirthDateDisplay(BreedingAnalytics.todayIso())
            }
        }
        val aviaryCodePrefix = data.activeAviary?.aviaryCode?.ifBlank { "AVB" } ?: "AVB"
        val birdPublicCode = "$aviaryCodePrefix-${bird.birdCode.uppercase()}"
        val publicQrBmp = remember(bird.id, birdPublicCode) {
            QrCodeGenerator.encodeToBitmap(
                "AVIBREED|${bird.birdCode}|${bird.ringNumber}|$aviaryCodePrefix|${bird.id}",
                320
            )
        }
        val myShowcase = data.myShowcase
        val isBirdInShowcase = myShowcase != null &&
            myShowcase.visibility != "Off" &&
            myShowcase.items.any { it["type"] == "Bird" && it["refId"] == bird.id }

        val cardShape = RoundedCornerShape(20.dp)
        val outlineBorder = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        val extraCustomAttributes = remember(bird.customFields) {
            bird.customFields.entries.filter { (k, _) ->
                k != KEY_DNA_REPORT &&
                    k != KEY_FATHER_PHOTO &&
                    k != KEY_MOTHER_PHOTO &&
                    !k.startsWith(DOC_KEY_PREFIX)
            }
        }
        val dnaEntry = bird.customFields[KEY_DNA_REPORT].orEmpty()
        val otherDocs = remember(bird.customFields) {
            bird.customFields.entries.filter { (k, _) -> k.startsWith(DOC_KEY_PREFIX) }
        }

        Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // HERO SECTION
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clickable { showPhotoGalleryDialog = true }
                        ) {
                            PhotoThumbnail(
                                path = bird.photoPaths.firstOrNull().orEmpty(),
                                contentDescription = bird.displayTitle(),
                                size = 104.dp,
                                circle = true,
                                borderColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.align(Alignment.Center)
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                                modifier = Modifier
                                    .size(30.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInFull,
                                        contentDescription = "Expand Photo",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = bird.displayTitle(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${bird.speciesName} · ${bird.mutation.ifBlank { bird.variety.ifBlank { "Standard" } }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val genderBg = when (bird.gender) {
                                "Female" -> PinkFemaleRose.copy(alpha = if (isDark) 0.24f else 0.14f)
                                "Male" -> SkyMaleBlue.copy(alpha = if (isDark) 0.24f else 0.14f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val genderFg = when (bird.gender) {
                                "Female" -> PinkFemaleRose
                                "Male" -> SkyMaleBlue
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            val genderLabel = when (bird.gender) {
                                "Female" -> "♀ Female"
                                "Male" -> "♂ Male"
                                else -> "Unknown"
                            }
                            HeroBadgeChip(label = genderLabel, bg = genderBg, fg = genderFg)
                            HeroBadgeChip(
                                label = if (isPairedBadge) "Paired" else "Unpaired",
                                bg = if (isPairedBadge) EmeraldSuccess.copy(alpha = if (isDark) 0.24f else 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                fg = if (isPairedBadge) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val availBg = when (bird.availabilityStatus) {
                                "Deceased", "Sold" -> MaterialTheme.colorScheme.errorContainer
                                else -> AmberGold.copy(alpha = if (isDark) 0.24f else 0.15f)
                            }
                            val availFg = when (bird.availabilityStatus) {
                                "Deceased", "Sold" -> MaterialTheme.colorScheme.error
                                else -> AmberGold
                            }
                            HeroBadgeChip(label = bird.availabilityStatus, bg = availBg, fg = availFg)
                        }

                        Spacer(Modifier.height(14.dp))
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = outlineBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SummaryMetricColumn("Age", shortAge, Modifier.weight(1f))
                                Box(Modifier.width(1.dp).height(28.dp).background(MaterialTheme.colorScheme.outlineVariant))
                                SummaryMetricColumn("Ring", bird.ringNumber.ifBlank { "Not set" }, Modifier.weight(1f))
                                Box(Modifier.width(1.dp).height(28.dp).background(MaterialTheme.colorScheme.outlineVariant))
                                SummaryMetricColumn("Hatched", hatchedDisplay, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // FAMILY SECTION (Father & Mother ONLY — no grandparents)
                item {
                    DetailSectionTitle(title = "Family")
                    Spacer(Modifier.height(6.dp))
                    Card(
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = outlineBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "PEDIGREE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (data.canManageBirds) {
                                    Text(
                                        "Add",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clickable { showParentsDialog = true }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                            .testTag("pedigree_add_button")
                                    )
                                }
                            }

                            // Two-parent tree diagram
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    PedigreeParentSlot(
                                        role = "Father",
                                        emptyAction = "Add father",
                                        parentBird = pedigree.father,
                                        fallbackName = bird.fatherName,
                                        manualPhotoPath = bird.customFields[KEY_FATHER_PHOTO].orEmpty(),
                                        accent = SkyMaleBlue,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (pedigree.father != null) onSelectBird(pedigree.father.id)
                                            else if (data.canManageBirds) showParentsDialog = true
                                        }
                                    )
                                    PedigreeParentSlot(
                                        role = "Mother",
                                        emptyAction = "Add mother",
                                        parentBird = pedigree.mother,
                                        fallbackName = bird.motherName,
                                        manualPhotoPath = bird.customFields[KEY_MOTHER_PHOTO].orEmpty(),
                                        accent = PinkFemaleRose,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (pedigree.mother != null) onSelectBird(pedigree.mother.id)
                                            else if (data.canManageBirds) showParentsDialog = true
                                        }
                                    )
                                }

                                val lineColor = MaterialTheme.colorScheme.outlineVariant
                                Canvas(modifier = Modifier.fillMaxWidth().height(26.dp)) {
                                    val xLeft = size.width * 0.25f
                                    val xRight = size.width * 0.75f
                                    val xCenter = size.width * 0.50f
                                    val yMid = size.height * 0.45f
                                    val strokePx = 1.4.dp.toPx()
                                    drawLine(lineColor, Offset(xLeft, 0f), Offset(xLeft, yMid), strokeWidth = strokePx)
                                    drawLine(lineColor, Offset(xRight, 0f), Offset(xRight, yMid), strokeWidth = strokePx)
                                    drawLine(lineColor, Offset(xLeft, yMid), Offset(xRight, yMid), strokeWidth = strokePx)
                                    drawLine(lineColor, Offset(xCenter, yMid), Offset(xCenter, size.height), strokeWidth = strokePx)
                                }

                                PhotoThumbnail(
                                    path = bird.photoPaths.firstOrNull().orEmpty(),
                                    contentDescription = bird.displayTitle(),
                                    size = 50.dp,
                                    circle = true,
                                    borderColor = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    bird.displayTitle(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "PARTNER",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (data.canManageBirds) {
                                    Text(
                                        "Add",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clickable { showCreatePairDialog = true }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                            .testTag("partner_add_button")
                                    )
                                }
                            }

                            if (activePartnerPair == null) {
                                Text(
                                    "No partner linked yet — tap Add to create a breeding pair.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                val partnerTitle = partnerBird?.displayTitle() ?: if (activePartnerPair.maleBirdId == bird.id) {
                                    activePartnerPair.femaleLabel
                                } else {
                                    activePartnerPair.maleLabel
                                }
                                val partnerSub = if (partnerBird != null) {
                                    val pAge = BreedingAnalytics.formatShortAge(partnerBird.birthDate, partnerBird.estimatedAgeMonths)
                                    val pRing = partnerBird.ringNumber.ifBlank { "No ring" }
                                    "${partnerBird.speciesName} · $pAge · $pRing"
                                } else {
                                    "${activePartnerPair.speciesName} · ${activePartnerPair.status}"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = partnerBird != null) {
                                            partnerBird?.let { onSelectBird(it.id) }
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PhotoThumbnail(
                                        path = partnerBird?.photoPaths?.firstOrNull().orEmpty(),
                                        contentDescription = partnerTitle,
                                        size = 42.dp,
                                        circle = true
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            partnerTitle.ifBlank { activePartnerPair.pairCode },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            partnerSub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 46.dp)
                                    .testTag("possible_chicks_coming_soon")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Shuffle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            "Possible chicks",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            "Coming soon",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // BREEDING RECORD SECTION
                item {
                    DetailSectionTitle(
                        title = "Breeding record",
                        trailingText = "${pairHistory.size} ${if (pairHistory.size == 1) "pair" else "pairs"}"
                    )
                    Spacer(Modifier.height(6.dp))
                    Card(
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = outlineBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    BreedingStatDotColumn(
                                        dotColor = Color(0xFFF97316),
                                        value = totalClutches.toString(),
                                        label = "Clutches",
                                        modifier = Modifier.weight(1f)
                                    )
                                    BreedingStatDotColumn(
                                        dotColor = MaterialTheme.colorScheme.primary,
                                        value = totalEggs.toString(),
                                        label = "Eggs",
                                        modifier = Modifier.weight(1f)
                                    )
                                    BreedingStatDotColumn(
                                        dotColor = EmeraldSuccess,
                                        value = totalChicks.toString(),
                                        label = "Chicks",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            if (pairHistory.isEmpty()) {
                                Text(
                                    "No breeding history recorded for this bird yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            } else {
                                pairHistory.forEachIndexed { idx, p ->
                                    val pPartnerId = if (p.maleBirdId == bird.id) p.femaleBirdId else p.maleBirdId
                                    val pPartnerBird = data.birds.firstOrNull { it.id == pPartnerId }
                                    val pPartnerTitle = pPartnerBird?.displayTitle() ?: if (p.maleBirdId == bird.id) {
                                        p.femaleLabel
                                    } else {
                                        p.maleLabel
                                    }
                                    val pairChicks = maxOf(
                                        data.chicks.count { it.pairId == p.id },
                                        p.survivingChicksCount.toInt()
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onOpenPairDetail(p.id) }
                                            .padding(vertical = 6.dp, horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        PhotoThumbnail(
                                            path = pPartnerBird?.photoPaths?.firstOrNull().orEmpty(),
                                            contentDescription = pPartnerTitle,
                                            size = 38.dp,
                                            circle = true
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "With ${pPartnerTitle.ifBlank { p.pairCode }}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "Season ${p.seasonLabel.ifBlank { "2026" }} · Chicks $pairChicks",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        StatusPill(p.status, toneForStatus(p.status))
                                        Icon(
                                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (idx < pairHistory.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }

                // DETAILS SECTION
                item {
                    DetailSectionTitle(
                        title = "Details",
                        trailingAction = if (data.canManageBirds) "Edit >" else null,
                        onTrailingClick = if (data.canManageBirds) ({ showEdit = true }) else null
                    )
                    Spacer(Modifier.height(6.dp))
                    Card(
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = outlineBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                            DetailKeyValueRow(label = "Species", value = bird.speciesName)
                            DetailRowDivider()
                            DetailKeyValueRow(
                                label = "Hatch date",
                                value = hatchedDisplay,
                                secondaryValue = exactAge
                            )
                            DetailRowDivider()
                            DetailKeyValueRow(label = "Acquired", value = acquiredDisplay)
                            DetailRowDivider()
                            DetailKeyValueRow(
                                label = "Mutation",
                                value = bird.mutation.ifBlank { bird.variety.ifBlank { "Normal" } }
                            )
                            DetailRowDivider()
                            DetailKeyValueRow(label = "Status", value = bird.availabilityStatus)
                            DetailRowDivider()
                            DetailKeyValueRow(
                                label = "Cage",
                                value = bird.cageLabel.ifBlank { "Unassigned" },
                                actionLabel = if (data.canManageBirds && data.cages.isNotEmpty()) "Move" else null,
                                onActionClick = { showCageTransfer = true }
                            )
                            DetailRowDivider()
                            DetailKeyValueRow(label = "Added to app", value = addedDateDisplay)

                            extraCustomAttributes.forEach { (k, v) ->
                                DetailRowDivider()
                                DetailKeyValueRow(label = k, value = v)
                            }

                            if (data.canManageBirds) {
                                DetailRowDivider()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showSplitWeightDialog = true }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "+ Add Split for, Weight",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                // NOTES SECTION
                item {
                    DetailSectionTitle(
                        title = "Notes",
                        trailingAction = if (data.canManageBirds) (if (bird.notes.isBlank()) "Add >" else "Edit >") else null,
                        onTrailingClick = if (data.canManageBirds) ({ showNotesDialog = true }) else null
                    )
                    Spacer(Modifier.height(6.dp))
                    Card(
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = outlineBorder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (data.canManageBirds) Modifier.clickable { showNotesDialog = true } else Modifier)
                    ) {
                        Text(
                            text = bird.notes.ifBlank { "Nothing noted yet — tap to add diet, health or temperament notes." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (bird.notes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        )
                    }
                }

                // RECORDS & DOCUMENTS SECTION
                item {
                    DetailSectionTitle(title = "Records & documents")
                    Spacer(Modifier.height(6.dp))
                    Card(
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = outlineBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("DNA report", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Attach a lab certificate or a clear scan — useful when sex is DNA-confirmed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (dnaEntry.isNotBlank()) {
                                val parts = dnaEntry.split("|", limit = 2)
                                val docTitle = parts.firstOrNull().orEmpty().ifBlank { "DNA Certificate" }
                                val docPath = parts.getOrNull(1).orEmpty()
                                AttachedDocRow(
                                    title = docTitle,
                                    onView = {
                                        if (!PhotoStorageHelper.openStoredDocument(context, docPath)) {
                                            Toast.makeText(context, "Unable to open attachment on this device", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onRemove = if (data.canManageBirds) ({
                                        val updated = bird.customFields.toMutableMap().apply { remove(KEY_DNA_REPORT) }
                                        onSaveBird(bird.copy(customFields = updated))
                                    }) else null
                                )
                            }
                            if (data.canManageBirds) {
                                OutlinedButton(
                                    onClick = { pickDnaLauncher.launch(arrayOf("application/pdf", "image/*")) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp).testTag("add_dna_report_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (dnaEntry.isBlank()) "Add DNA report" else "Replace DNA report")
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

                            Text("Other documents", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Pedigree papers, health checks, registration, or anything else for this bird.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            otherDocs.forEach { (key, path) ->
                                val label = key.removePrefix(DOC_KEY_PREFIX)
                                AttachedDocRow(
                                    title = label,
                                    onView = {
                                        if (!PhotoStorageHelper.openStoredDocument(context, path)) {
                                            Toast.makeText(context, "Unable to open document on this device", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    onRemove = if (data.canManageBirds) ({
                                        val updated = bird.customFields.toMutableMap().apply { remove(key) }
                                        onSaveBird(bird.copy(customFields = updated))
                                    }) else null
                                )
                            }
                            if (data.canManageBirds) {
                                OutlinedButton(
                                    onClick = { pickDocLauncher.launch(arrayOf("application/pdf", "image/*", "*/*")) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp).testTag("add_other_doc_button")
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Add document")
                                }
                            }
                        }
                    }
                }

                // PUBLIC CODE SECTION
                item {
                    DetailSectionTitle(
                        title = "Public code",
                        trailingAction = if (onOpenShowcase != null) "Showcase >" else null,
                        onTrailingClick = onOpenShowcase
                    )
                    Spacer(Modifier.height(6.dp))
                    Card(
                        shape = cardShape,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = outlineBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .size(98.dp)
                                        .clickable { showQr = true }
                                ) {
                                    Image(
                                        bitmap = publicQrBmp.asImageBitmap(),
                                        contentDescription = "Bird QR Code",
                                        modifier = Modifier.fillMaxSize().padding(6.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.45f else 0.7f),
                                        modifier = Modifier.clickable {
                                            clipboard.setText(AnnotatedString(birdPublicCode))
                                            Toast.makeText(context, "Copied $birdPublicCode", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                birdPublicCode,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Icon(
                                                Icons.Rounded.ContentCopy,
                                                contentDescription = "Copy Code",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "Switch on the public page to share this bird",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("Public page", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Anyone with the code or link can see this bird's details, family tree and breeding record (never your notes or contact details)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = isBirdInShowcase,
                                    onCheckedChange = { enable ->
                                        val av = data.activeAviary ?: return@Switch
                                        val base = myShowcase ?: AviaryShowcase(
                                            aviaryId = av.id,
                                            ownerId = av.ownerId,
                                            aviaryCode = av.aviaryCode,
                                            aviaryName = av.name,
                                            ownerDisplayName = data.userProfile?.displayName.orEmpty(),
                                            contactName = data.userProfile?.displayName.orEmpty(),
                                            contactPhone = av.contactPhone,
                                            contactEmail = av.contactEmail,
                                            cityLocation = av.address,
                                            visibility = "Public"
                                        )
                                        val remaining = base.items.filterNot { it["type"] == "Bird" && it["refId"] == bird.id }
                                        val updatedItems = if (enable) {
                                            remaining + mapOf(
                                                "refId" to bird.id,
                                                "type" to "Bird",
                                                "title" to bird.displayTitle(),
                                                "species" to "${bird.speciesName} ${bird.mutation}".trim(),
                                                "tag" to "For Showcase",
                                                "note" to "",
                                                "price" to if (bird.sellingPrice > 0) bird.sellingPrice.toInt().toString() else ""
                                            )
                                        } else {
                                            remaining
                                        }
                                        val nextVisibility = if (enable && base.visibility == "Off") "Public" else base.visibility
                                        onSaveShowcase(
                                            base.copy(
                                                visibility = nextVisibility,
                                                items = updatedItems
                                            )
                                        )
                                    },
                                    modifier = Modifier.testTag("public_page_switch")
                                )
                            }
                        }
                    }
                }

                // BOTTOM ACTIONS (Delete bird + Share)
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (data.canManageBirds) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isDark) Color(0xFF45121B) else Color(0xFFFDECEC),
                                border = BorderStroke(1.dp, Color(0xFFEA4335).copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 50.dp)
                                    .clickable { showDeleteConfirm = true }
                                    .testTag("delete_bird_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 13.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = null,
                                        tint = Color(0xFFE11D48),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Delete bird",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE11D48)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.35f else 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                                .clickable { showShareSheetDialog = true }
                                .testTag("share_bird_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 13.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Share,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Share",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && bird != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${bird.displayTitle()}?") },
            text = { Text("This will remove this bird from your active aviary registry.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBird(bird)
                        showDeleteConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEA4335),
                        contentColor = Color.White
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showEdit && bird != null) {
        BirdFormDialog(initial = bird, data = data, onDismiss = { showEdit = false }) { updated ->
            onSaveBird(updated)
            showEdit = false
        }
    }

    if (showParentsDialog && bird != null) {
        ParentsPickerDialog(
            bird = bird,
            data = data,
            onDismiss = { showParentsDialog = false },
            onSave = { updated ->
                onSaveBird(updated)
                showParentsDialog = false
            }
        )
    }

    if (showCreatePairDialog && bird != null) {
        CreatePairForBirdDialog(
            bird = bird,
            data = data,
            onDismiss = { showCreatePairDialog = false },
            onSavePair = { pair ->
                onSavePair(pair)
                showCreatePairDialog = false
            }
        )
    }



    if (showSplitWeightDialog && bird != null) {
        SplitAndWeightDialog(
            bird = bird,
            onDismiss = { showSplitWeightDialog = false },
            onSave = { updated ->
                onSaveBird(updated)
                showSplitWeightDialog = false
            }
        )
    }

    if (showNotesDialog && bird != null) {
        EditBirdNotesDialog(
            bird = bird,
            onDismiss = { showNotesDialog = false },
            onSave = { updated ->
                onSaveBird(updated)
                showNotesDialog = false
            }
        )
    }

    if (showPhotoGalleryDialog && bird != null) {
        BirdPhotoGalleryDialog(
            bird = bird,
            canEdit = data.canManageBirds,
            onDismiss = { showPhotoGalleryDialog = false },
            onSave = onSaveBird
        )
    }

    if (selectedPairDetail != null) {
        val (pair, partnerLabel) = selectedPairDetail!!
        PairRecordDetailDialog(
            pair = pair,
            partnerLabel = partnerLabel,
            data = data,
            onDismiss = { selectedPairDetail = null }
        )
    }

    if (showShareSheetDialog && bird != null) {
        AlertDialog(
            onDismissRequest = { showShareSheetDialog = false },
            title = { Text("Share & Quick Actions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            val avCode = data.activeAviary?.aviaryCode?.ifBlank { "AVB" } ?: "AVB"
                            val summary = buildString {
                                appendLine("${bird.displayTitle()} (${bird.speciesName})")
                                if (bird.mutation.isNotBlank()) appendLine("Mutation: ${bird.mutation}")
                                appendLine("Gender: ${bird.gender} • Status: ${bird.availabilityStatus}")
                                if (bird.birthDate.isNotBlank()) appendLine("Hatched: ${BreedingAnalytics.formatBirthDateDisplay(bird.birthDate)}")
                                if (bird.ringNumber.isNotBlank()) appendLine("Ring: ${bird.ringNumber}")
                                append("Code: $avCode-${bird.birdCode}")
                            }
                            ReportExporter.shareTextMessage(context, summary, "Share ${bird.displayTitle()}")
                            showShareSheetDialog = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share Bird Summary")
                    }
                    OutlinedButton(
                        onClick = {
                            data.activeAviary?.let { av -> ReportExporter.exportBirdIdCardPdf(context, av, bird) }
                            showShareSheetDialog = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export ID Card PDF")
                    }
                    if (data.canManageBirds) {
                        OutlinedButton(
                            onClick = {
                                showShareSheetDialog = false
                                showAviaryTransfer = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Transfer to Another Aviary")
                        }
                        if (data.cages.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    showShareSheetDialog = false
                                    showCageTransfer = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Move Cage")
                            }
                        }
                    }
                    if (onOpenShowcase != null) {
                        OutlinedButton(
                            onClick = {
                                showShareSheetDialog = false
                                onOpenShowcase()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Open Aviary Showcase")
                        }
                    }
                    if (data.canManageFinance && bird.availabilityStatus in listOf("Available", "Reserved")) {
                        Button(
                            onClick = {
                                showShareSheetDialog = false
                                showQuickSell = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Sell, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sell Bird")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showShareSheetDialog = false }) { Text("Close") }
            }
        )
    }

    if (showQr && bird != null) {
        val qrBmp = remember(bird) {
            QrCodeGenerator.encodeToBitmap("AVIBREED|${bird.birdCode}|${bird.ringNumber}|${bird.speciesName}|${bird.id}", 420)
        }
        AlertDialog(
            onDismissRequest = { showQr = false },
            title = { Text("Bird QR Identification") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.padding(4.dp)) {
                        Image(bitmap = qrBmp.asImageBitmap(), contentDescription = "Bird QR Code", modifier = Modifier.size(210.dp).padding(10.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(bird.displayTitle(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${bird.speciesName} • ${bird.birdCode}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    data.activeAviary?.let { av -> ReportExporter.exportBirdIdCardPdf(context, av, bird) }
                    showQr = false
                }) {
                    Text("Export ID Card PDF")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQr = false }) { Text("Close") }
            }
        )
    }

    if (showCageTransfer && bird != null) {
        var reason by remember { mutableStateOf("Routine move") }
        val cageNames = data.cages.map { "${it.cageNumber} (${it.sectionName})" }
        var selectedLabel by remember { mutableStateOf(data.cages.firstOrNull { it.id == bird.cageId }?.let { "${it.cageNumber} (${it.sectionName})" } ?: cageNames.firstOrNull().orEmpty()) }
        FormDialog(
            title = "Transfer Cage",
            onDismiss = { showCageTransfer = false },
            onSave = {
                val chosen = data.cages.firstOrNull { "${it.cageNumber} (${it.sectionName})" == selectedLabel }
                if (chosen != null) {
                    onTransferCage(bird, chosen.id, chosen.cageNumber, BreedingAnalytics.todayIso(), reason)
                }
                showCageTransfer = false
            },
            saveEnabled = data.cages.isNotEmpty()
        ) {
            if (data.cages.isEmpty()) {
                Text("Create a cage first in More -> Cages & Housing.", style = MaterialTheme.typography.bodySmall)
            } else {
                DropdownSelector("Target Cage", selectedLabel, cageNames, onSelect = { selectedLabel = it })
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Transfer Reason") },
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showAviaryTransfer && bird != null) {
        val otherAviaries = data.aviaries.filter { it.id != data.activeAviary?.id }
        var transferMode by remember { mutableStateOf("By Aviary Code") }
        var targetCode by remember { mutableStateOf("") }
        var targetName by remember { mutableStateOf(otherAviaries.firstOrNull()?.name.orEmpty()) }
        var note by remember { mutableStateOf("Inter-aviary transfer") }
        FormDialog(
            title = "Transfer ${bird.displayTitle()}",
            subtitle = "Send to another keeper's aviary or move between yours",
            onDismiss = { showAviaryTransfer = false },
            saveEnabled = if (transferMode == "By Aviary Code") targetCode.trim().length >= 4 else otherAviaries.isNotEmpty(),
            saveLabel = if (transferMode == "By Aviary Code") "Send Request" else "Move Bird",
            onSave = {
                if (transferMode == "By Aviary Code") {
                    onTransferByCode(bird, targetCode.trim().uppercase(), note.trim())
                } else {
                    otherAviaries.firstOrNull { it.name == targetName }?.let { target ->
                        onTransferAviary(bird, target, BreedingAnalytics.todayIso(), note.trim())
                    }
                }
                showAviaryTransfer = false
            }
        ) {
            if (otherAviaries.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = transferMode == "By Aviary Code",
                        onClick = { transferMode = "By Aviary Code" },
                        label = { Text("By Aviary Code") }
                    )
                    FilterChip(
                        selected = transferMode == "My Other Aviary",
                        onClick = { transferMode = "My Other Aviary" },
                        label = { Text("My Other Aviary") }
                    )
                }
            }
            if (transferMode == "By Aviary Code") {
                Text(
                    "Enter the recipient's Aviary Code (e.g. AV-7K2M9P). They can accept or decline the bird from their Notifications screen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = targetCode,
                    onValueChange = { targetCode = it.uppercase() },
                    label = { Text("Recipient Aviary Code *") },
                    placeholder = { Text("AV-XXXXXX") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("transfer_target_code_input")
                )
            } else {
                DropdownSelector("Destination Aviary", targetName, otherAviaries.map { it.name }, onSelect = { targetName = it })
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Transfer Note") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showQuickSell && bird != null) {
        var customerName by remember { mutableStateOf(data.customers.firstOrNull()?.name.orEmpty()) }
        var price by remember { mutableStateOf(if (bird.sellingPrice > 0) bird.sellingPrice.toString() else "100") }
        var paid by remember { mutableStateOf(price) }
        var method by remember { mutableStateOf("Cash") }
        var saleDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        FormDialog(
            title = "Sell ${bird.displayTitle()}",
            onDismiss = { showQuickSell = false },
            onSave = {
                val p = price.toDoubleOrNull() ?: 0.0
                val pd = (paid.toDoubleOrNull() ?: 0.0).coerceAtMost(p)
                val status = when {
                    pd >= p -> "Paid"
                    pd > 0.0 -> "Partially Paid"
                    else -> "Pending"
                }
                val cust = data.customers.firstOrNull { it.name.equals(customerName, ignoreCase = true) }
                val sale = Sale(
                    invoiceNumber = "INV-${System.currentTimeMillis().toString().takeLast(6)}",
                    subjectId = bird.id,
                    subjectType = "Bird",
                    speciesId = bird.speciesId,
                    speciesName = bird.speciesName,
                    ringNumber = bird.ringNumber,
                    photoPath = bird.photoPaths.firstOrNull().orEmpty(),
                    customerId = cust?.id ?: "walk_in",
                    customerName = customerName.ifBlank { "Walk-in Buyer" },
                    sellingPrice = p,
                    amountPaid = pd,
                    purchaseCost = bird.purchasePrice,
                    saleDate = saleDate,
                    paymentStatus = status,
                    paymentMethod = method
                )
                onCompleteSale(sale, bird)
                showQuickSell = false
            },
            saveEnabled = (price.toDoubleOrNull() ?: 0.0) > 0.0
        ) {
            if (data.customers.isNotEmpty()) {
                DropdownSelector("Existing Buyer (or type below)", customerName, data.customers.map { it.name }, onSelect = { customerName = it })
            }
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer Name") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            DatePickerField(label = "Sale Date", value = saleDate, onDateSelected = { saleDate = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Selling Price (${data.currencyCode})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = paid,
                    onValueChange = { paid = it },
                    label = { Text("Paid Now") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
            DropdownSelector("Payment Method", method, listOf("Cash", "Bank Transfer", "Card", "Mobile Money"), onSelect = { method = it })
        }
    }
}

@Composable
private fun HeroBadgeChip(label: String, bg: Color, fg: Color) {
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun SummaryMetricColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DetailSectionTitle(
    title: String,
    trailingText: String? = null,
    trailingAction: String? = null,
    onTrailingClick: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (trailingAction != null && onTrailingClick != null) {
                Text(
                    trailingAction,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onTrailingClick).padding(horizontal = 4.dp, vertical = 2.dp)
                )
            } else if (trailingText != null) {
                Text(trailingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun PedigreeParentSlot(
    role: String,
    emptyAction: String,
    parentBird: Bird?,
    fallbackName: String,
    manualPhotoPath: String = "",
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val labelText = parentBird?.displayTitle() ?: fallbackName.ifBlank { emptyAction }
    val resolvedPhoto = parentBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { manualPhotoPath }
    val hasParent = parentBird != null || fallbackName.isNotBlank() || manualPhotoPath.isNotBlank()
    val strokeColor = MaterialTheme.colorScheme.outline
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (resolvedPhoto.isNotBlank() || parentBird != null) {
            PhotoThumbnail(
                path = resolvedPhoto,
                contentDescription = labelText,
                size = 46.dp,
                circle = true,
                borderColor = accent
            )
        } else {
            Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = if (hasParent) accent else strokeColor,
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = if (hasParent) null else PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        )
                    )
                }
                Icon(
                    imageVector = if (hasParent) {
                        if (role == "Father") Icons.Rounded.Male else Icons.Rounded.Female
                    } else Icons.Rounded.Add,
                    contentDescription = role,
                    tint = if (hasParent) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            labelText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (hasParent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BreedingStatDotColumn(
    dotColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DetailKeyValueRow(
    label: String,
    value: String,
    secondaryValue: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.38f)
        )
        Column(modifier = Modifier.weight(0.62f), horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (actionLabel != null && onActionClick != null) {
                    Text(
                        actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onActionClick)
                    )
                }
            }
            if (!secondaryValue.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    secondaryValue,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun DetailRowDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
}

@Composable
private fun AttachedDocRow(
    title: String,
    onView: () -> Unit,
    onRemove: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onView).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Rounded.AttachFile, contentDescription = "Open", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            if (onRemove != null) {
                IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove attachment", modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun BirdFormDialog(
    initial: Bird?,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
) {
    var birdCode by remember { mutableStateOf(initial?.birdCode ?: "BRD-${(100..999).random()}") }
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var ringNumber by remember { mutableStateOf(initial?.ringNumber.orEmpty()) }
    var selectedSpeciesName by remember { mutableStateOf(initial?.speciesName ?: data.species.firstOrNull()?.name.orEmpty()) }
    val selectedSpecies = data.species.firstOrNull { it.name == selectedSpeciesName } ?: data.species.firstOrNull()
    var mutation by remember { mutableStateOf(initial?.mutation.orEmpty()) }
    var variety by remember { mutableStateOf(initial?.variety.orEmpty()) }
    var gender by remember { mutableStateOf(initial?.gender ?: "Unknown") }
    var birthDate by remember { mutableStateOf(initial?.birthDate ?: BreedingAnalytics.todayIso()) }
    var estAge by remember { mutableStateOf(initial?.estimatedAgeMonths?.toString() ?: "0") }
    var purchaseDate by remember { mutableStateOf(initial?.purchaseDate.orEmpty()) }
    var purchasePrice by remember { mutableStateOf(initial?.purchasePrice?.toString() ?: "0") }
    var purchaseSource by remember { mutableStateOf(initial?.purchaseSource.orEmpty()) }
    var marketValue by remember { mutableStateOf(initial?.marketValue?.toString() ?: "0") }
    var sellingPrice by remember { mutableStateOf(initial?.sellingPrice?.toString() ?: "0") }
    var cageLabel by remember { mutableStateOf(initial?.cageLabel.orEmpty()) }
    var availability by remember { mutableStateOf(initial?.availabilityStatus ?: "Available") }
    var healthStatus by remember { mutableStateOf(initial?.healthStatus ?: "Healthy") }
    var fatherId by remember { mutableStateOf(initial?.fatherId.orEmpty()) }
    var motherId by remember { mutableStateOf(initial?.motherId.orEmpty()) }
    var fatherName by remember { mutableStateOf(initial?.fatherName.orEmpty()) }
    var motherName by remember { mutableStateOf(initial?.motherName.orEmpty()) }
    var fatherPhotoPath by remember { mutableStateOf(initial?.customFields?.get(KEY_FATHER_PHOTO).orEmpty()) }
    var motherPhotoPath by remember { mutableStateOf(initial?.customFields?.get(KEY_MOTHER_PHOTO).orEmpty()) }
    var photoPaths by remember { mutableStateOf(initial?.photoPaths.orEmpty()) }
    var customKey by remember { mutableStateOf("") }
    var customVal by remember { mutableStateOf("") }
    var customFields by remember { mutableStateOf(initial?.customFields.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }

    val duplicateRing = ringNumber.isNotBlank() && data.birds.any {
        it.id != initial?.id && it.ringNumber.equals(ringNumber.trim(), ignoreCase = true)
    }

    val maleCandidates = data.birds.filter { it.id != initial?.id && it.gender == "Male" }
    val femaleCandidates = data.birds.filter { it.id != initial?.id && it.gender == "Female" }

    FormDialog(
        title = if (initial == null) "Register Bird" else "Edit ${initial.displayTitle()}",
        subtitle = selectedSpeciesName.ifBlank { "Individual bird record" },
        onDismiss = onDismiss,
        saveEnabled = birdCode.isNotBlank() && selectedSpecies != null && !duplicateRing,
        onSave = {
            val sp = selectedSpecies ?: return@FormDialog
            val cage = data.cages.firstOrNull { it.cageNumber == cageLabel }
            val updatedFields = customFields.toMutableMap().apply {
                if (customKey.isNotBlank() && customVal.isNotBlank()) {
                    put(customKey.trim().take(40), customVal.trim().take(200))
                }
                if (fatherPhotoPath.isNotBlank()) put(KEY_FATHER_PHOTO, fatherPhotoPath.take(200)) else remove(KEY_FATHER_PHOTO)
                if (motherPhotoPath.isNotBlank()) put(KEY_MOTHER_PHOTO, motherPhotoPath.take(200)) else remove(KEY_MOTHER_PHOTO)
            }
            val resolvedFatherName = fatherName.trim().ifBlank {
                maleCandidates.firstOrNull { it.id == fatherId }?.displayTitle().orEmpty()
            }
            val resolvedMotherName = motherName.trim().ifBlank {
                femaleCandidates.firstOrNull { it.id == motherId }?.displayTitle().orEmpty()
            }
            onSave(
                (initial ?: Bird()).copy(
                    birdCode = birdCode.trim(),
                    name = name.trim(),
                    ringNumber = ringNumber.trim(),
                    speciesId = sp.id,
                    speciesName = sp.name,
                    mutation = mutation.trim(),
                    variety = variety.trim(),
                    gender = gender,
                    birthDate = birthDate.trim(),
                    estimatedAgeMonths = estAge.toLongOrNull() ?: 0L,
                    purchaseDate = purchaseDate.trim(),
                    purchasePrice = purchasePrice.toDoubleOrNull() ?: 0.0,
                    purchaseSource = purchaseSource.trim(),
                    marketValue = marketValue.toDoubleOrNull() ?: 0.0,
                    sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                    photoPaths = photoPaths,
                    fatherId = fatherId,
                    motherId = motherId,
                    fatherName = resolvedFatherName,
                    motherName = resolvedMotherName,
                    cageId = cage?.id ?: initial?.cageId.orEmpty(),
                    cageLabel = cage?.cageNumber ?: cageLabel.trim(),
                    availabilityStatus = availability,
                    healthStatus = healthStatus,
                    customFields = updatedFields,
                    notes = notes.trim()
                )
            )
        }
    ) {
        FormSectionCard(
            title = "Identity & Ring",
            subtitle = "Unique ID, bird name, and leg band",
            icon = Icons.Rounded.Badge,
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            OutlinedTextField(
                value = birdCode,
                onValueChange = { birdCode = it },
                label = { Text("Bird ID / Code *") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_code_input")
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Bird Name") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_name_input")
            )
            OutlinedTextField(
                value = ringNumber,
                onValueChange = { ringNumber = it },
                label = { Text("Ring Number") },
                singleLine = true,
                isError = duplicateRing,
                supportingText = if (duplicateRing) ({ Text("Duplicate ring number already exists!") }) else null,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_ring_input")
            )
        }

        FormSectionCard(
            title = "Species & Genetics",
            subtitle = "Species, colour mutation, variety & sex",
            icon = Icons.Rounded.Pets,
            accentColor = PinkFemaleRose
        ) {
            if (data.species.isNotEmpty()) {
                DropdownSelector("Species *", selectedSpeciesName, data.species.map { it.name }, onSelect = { selectedSpeciesName = it })
            }
            val speciesMutations = selectedSpecies?.mutations.orEmpty()
            if (speciesMutations.isNotEmpty()) {
                DropdownSelector("Mutation", mutation.ifBlank { "Normal" }, listOf("Normal") + speciesMutations, onSelect = { mutation = it })
            } else {
                OutlinedTextField(
                    value = mutation,
                    onValueChange = { mutation = it },
                    label = { Text("Colour Mutation") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = variety,
                onValueChange = { variety = it },
                label = { Text("Variety / Morph") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            DropdownSelector("Gender", gender, listOf("Male", "Female", "Unknown"), onSelect = { gender = it })
        }

        FormSectionCard(
            title = "Age & Health Status",
            subtitle = "Hatch date, availability & wellness",
            icon = Icons.Rounded.Favorite,
            accentColor = EmeraldSuccess
        ) {
            DatePickerField(
                label = "Date of Birth",
                value = birthDate,
                onDateSelected = { birthDate = it },
                testTag = "bird_dob_picker"
            )
            OutlinedTextField(
                value = estAge,
                onValueChange = { estAge = it },
                label = { Text("Estimated Age (Months)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            DropdownSelector("Availability Status", availability, listOf("Available", "Reserved", "Paired", "Sold", "Deceased", "Retired"), onSelect = { availability = it })
            DropdownSelector("Health Status", healthStatus, listOf("Healthy", "Under Observation", "In Treatment", "Quarantined", "Recovered"), onSelect = { healthStatus = it })
        }

        FormSectionCard(
            title = "Housing & Parents",
            subtitle = "Cage assignment & Father / Mother only",
            icon = Icons.Rounded.Home,
            accentColor = AmberGold
        ) {
            if (data.cages.isNotEmpty()) {
                DropdownSelector("Cage", cageLabel.ifBlank { "Unassigned" }, listOf("Unassigned") + data.cages.map { it.cageNumber }, onSelect = { cageLabel = if (it == "Unassigned") "" else it })
            } else {
                OutlinedTextField(
                    value = cageLabel,
                    onValueChange = { cageLabel = it },
                    label = { Text("Section / Cage Label (Optional)") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (maleCandidates.isNotEmpty()) {
                val fatherLabel = maleCandidates.firstOrNull { it.id == fatherId }?.displayTitle() ?: "None (or enter below)"
                DropdownSelector("Father (Sire) from Aviary", fatherLabel, listOf("None (or enter below)") + maleCandidates.map { it.displayTitle() }, onSelect = { sel ->
                    val picked = maleCandidates.firstOrNull { it.displayTitle() == sel }
                    fatherId = picked?.id.orEmpty()
                    if (picked != null && fatherName.isBlank()) {
                        fatherName = picked.displayTitle()
                    }
                })
            }
            OutlinedTextField(
                value = fatherName,
                onValueChange = { fatherName = it },
                label = { Text("Father Name / Ring (Optional)") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_father_name_input")
            )
            if (fatherId.isBlank() || fatherPhotoPath.isNotBlank()) {
                ParentManualPhotoPicker(
                    label = "Upload Father Photo",
                    photoPath = fatherPhotoPath,
                    accentColor = SkyMaleBlue,
                    testTag = "bird_father_photo_btn",
                    onPhotoPicked = { fatherPhotoPath = it },
                    onRemovePhoto = { fatherPhotoPath = "" }
                )
            }
            if (femaleCandidates.isNotEmpty()) {
                val motherLabel = femaleCandidates.firstOrNull { it.id == motherId }?.displayTitle() ?: "None (or enter below)"
                DropdownSelector("Mother (Dam) from Aviary", motherLabel, listOf("None (or enter below)") + femaleCandidates.map { it.displayTitle() }, onSelect = { sel ->
                    val picked = femaleCandidates.firstOrNull { it.displayTitle() == sel }
                    motherId = picked?.id.orEmpty()
                    if (picked != null && motherName.isBlank()) {
                        motherName = picked.displayTitle()
                    }
                })
            }
            OutlinedTextField(
                value = motherName,
                onValueChange = { motherName = it },
                label = { Text("Mother Name / Ring (Optional)") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_mother_name_input")
            )
            if (motherId.isBlank() || motherPhotoPath.isNotBlank()) {
                ParentManualPhotoPicker(
                    label = "Upload Mother Photo",
                    photoPath = motherPhotoPath,
                    accentColor = PinkFemaleRose,
                    testTag = "bird_mother_photo_btn",
                    onPhotoPicked = { motherPhotoPath = it },
                    onRemovePhoto = { motherPhotoPath = "" }
                )
            }
        }

        FormSectionCard(
            title = "Acquisition & Valuation",
            subtitle = "Purchase cost, market value & asking price",
            icon = Icons.Rounded.AttachMoney,
            accentColor = MaterialTheme.colorScheme.secondary
        ) {
            DatePickerField(
                label = "Purchase Date",
                value = purchaseDate,
                onDateSelected = { purchaseDate = it },
                optional = true,
                placeholder = "Optional",
                testTag = "bird_purchase_date_picker"
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = purchasePrice,
                    onValueChange = { purchasePrice = it },
                    label = { Text("Purchase (${data.currencyCode})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = marketValue,
                    onValueChange = { marketValue = it },
                    label = { Text("Market (${data.currencyCode})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = sellingPrice,
                    onValueChange = { sellingPrice = it },
                    label = { Text("Selling (${data.currencyCode})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = purchaseSource,
                    onValueChange = { purchaseSource = it },
                    label = { Text("Source / Breeder") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        FormSectionCard(
            title = "Photos & Notes",
            subtitle = "Gallery images, custom attributes & remarks",
            icon = Icons.Rounded.PhotoLibrary,
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            PhotoPickerRow(
                photoPaths = photoPaths,
                onAddPhoto = { photoPaths = (photoPaths + it).distinct() },
                onRemovePhoto = { photoPaths = photoPaths - it }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = customKey,
                    onValueChange = { customKey = it },
                    label = { Text("Custom Field") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customVal,
                    onValueChange = { customVal = it },
                    label = { Text("Value") },
                    singleLine = true,
                    shape = AvibreedFieldShape,
                    colors = avibreedFieldColors(),
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Additional Notes") },
                minLines = 2,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun BulkBirdRegistrationDialog(
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onBulkSave: (List<Bird>) -> Unit,
) {
    var speciesName by remember { mutableStateOf(data.species.firstOrNull()?.name.orEmpty()) }
    var prefix by remember { mutableStateOf("AVB-") }
    var countStr by remember { mutableStateOf("5") }
    var gender by remember { mutableStateOf("Unknown") }
    var mutation by remember { mutableStateOf("Normal") }
    var cageLabel by remember { mutableStateOf("") }

    FormDialog(
        title = "Bulk Register Birds",
        onDismiss = onDismiss,
        saveEnabled = data.species.isNotEmpty() && (countStr.toIntOrNull() ?: 0) in 1..50,
        onSave = {
            val sp = data.species.firstOrNull { it.name == speciesName } ?: return@FormDialog
            val count = (countStr.toIntOrNull() ?: 1).coerceIn(1, 50)
            val cage = data.cages.firstOrNull { it.cageNumber == cageLabel }
            val startIdx = data.birds.size + 1
            val batch = (0 until count).map { i ->
                val code = "$prefix${startIdx + i}"
                Bird(
                    birdCode = code,
                    ringNumber = code,
                    speciesId = sp.id,
                    speciesName = sp.name,
                    mutation = mutation,
                    gender = gender,
                    cageId = cage?.id.orEmpty(),
                    cageLabel = cage?.cageNumber.orEmpty(),
                    availabilityStatus = "Available"
                )
            }
            onBulkSave(batch)
        }
    ) {
        if (data.species.isNotEmpty()) {
            DropdownSelector("Species", speciesName, data.species.map { it.name }, onSelect = { speciesName = it })
        }
        OutlinedTextField(
            value = prefix,
            onValueChange = { prefix = it },
            label = { Text("Code / Ring Prefix") },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = countStr,
            onValueChange = { countStr = it },
            label = { Text("Quantity (1-50)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        DropdownSelector("Gender", gender, listOf("Unknown", "Male", "Female"), onSelect = { gender = it })
        OutlinedTextField(
            value = mutation,
            onValueChange = { mutation = it },
            label = { Text("Mutation") },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        if (data.cages.isNotEmpty()) {
            DropdownSelector("Cage", cageLabel.ifBlank { "Unassigned" }, listOf("Unassigned") + data.cages.map { it.cageNumber }, onSelect = { cageLabel = if (it == "Unassigned") "" else it })
        }
    }
}

@Composable
fun BulkCsvImportDialog(
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onImport: (List<Bird>) -> Unit,
) {
    var csvText by remember { mutableStateOf("") }
    FormDialog(
        title = "Import Birds from CSV",
        onDismiss = onDismiss,
        saveEnabled = csvText.isNotBlank() && data.species.isNotEmpty(),
        saveLabel = "Import",
        onSave = {
            val defaultSp = data.species.firstOrNull() ?: return@FormDialog
            val parsed = csvText.lines().mapNotNull { line ->
                val cols = line.split(",").map { it.trim().trim('"') }
                if (cols.isEmpty() || cols[0].isBlank() || cols[0].equals("Bird Code", true)) return@mapNotNull null
                val spName = cols.getOrNull(3).orEmpty()
                val sp = data.species.firstOrNull { it.name.equals(spName, true) } ?: defaultSp
                Bird(
                    birdCode = cols[0],
                    name = cols.getOrNull(1).orEmpty(),
                    ringNumber = cols.getOrNull(2).orEmpty(),
                    speciesId = sp.id,
                    speciesName = sp.name,
                    mutation = cols.getOrNull(4).orEmpty(),
                    gender = cols.getOrNull(5)?.takeIf { it in listOf("Male", "Female", "Unknown") } ?: "Unknown",
                    birthDate = cols.getOrNull(6).orEmpty(),
                    availabilityStatus = "Available"
                )
            }
            if (parsed.isNotEmpty()) onImport(parsed)
        }
    ) {
        Text("Paste CSV lines: BirdCode, Name, Ring, Species, Mutation, Gender, BirthDate", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = csvText,
            onValueChange = { csvText = it },
            minLines = 5,
            label = { Text("CSV Rows") },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
