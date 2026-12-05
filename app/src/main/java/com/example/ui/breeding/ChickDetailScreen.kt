package com.example.ui.breeding

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bird
import com.example.data.model.Chick
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.CuteBabyChickAvatar
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.FormSectionCard
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.util.PhotoStorageHelper
import com.example.util.QrCodeGenerator
import com.example.viewmodel.AviaryWorkspaceData
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChickDetailScreen(
    chickId: String,
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveChick: (Chick) -> Unit,
    onDeleteChick: (Chick) -> Unit,
    onPromoteChick: (Chick, String, String, String, Double) -> Unit,
    onOpenBirdDetail: (String) -> Unit,
) {
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    val chick = data.chicks.firstOrNull { it.id == chickId }

    var showEditDetails by remember { mutableStateOf(false) }
    var showEditParents by remember { mutableStateOf(false) }
    var showEditNotes by remember { mutableStateOf(false) }
    var showPromoteDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val heroPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val current = chick ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            PhotoStorageHelper.savePickedPhoto(context, uri)?.let { saved ->
                val updatedPhotos = (listOf(saved) + current.photoPaths).distinct().take(20)
                onSaveChick(current.copy(photoPaths = updatedPhotos))
            }
        }
    }

    val dnaDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val current = chick ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            PhotoStorageHelper.savePickedDocument(context, uri, "dna")?.let { (title, ref) ->
                onSaveChick(current.copy(dnaReportLabel = title, dnaReportPath = ref))
                Toast.makeText(context, "DNA report attached", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val otherDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val current = chick ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            PhotoStorageHelper.savePickedDocument(context, uri, "doc")?.let { (title, ref) ->
                val entry = "$title|$ref"
                onSaveChick(current.copy(documentPaths = (current.documentPaths + entry).distinct().take(20)))
                Toast.makeText(context, "Document attached", Toast.LENGTH_SHORT).show()
            }
        }
    }

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                MinimalScreenHeader(
                    title = "Bird Details",
                    onBack = onBack,
                    rightActions = {
                        if (chick != null && data.canManageBreeding) {
                            HeaderCircleButton(
                                icon = Icons.Rounded.Edit,
                                contentDescription = "Edit Chick Details",
                                onClick = { showEditDetails = true },
                                testTag = "chick_detail_edit_btn"
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            if (chick == null) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Chick record not found.")
                }
                return@Scaffold
            }

            val pair = remember(chick.pairId, data.pairs) {
                data.pairs.firstOrNull { it.id == chick.pairId }
            }
            val fatherBird = remember(chick.fatherId, pair?.maleBirdId, data.birds) {
                val fid = chick.fatherId.ifBlank { pair?.maleBirdId.orEmpty() }
                data.birds.firstOrNull { it.id == fid }
            }
            val motherBird = remember(chick.motherId, pair?.femaleBirdId, data.birds) {
                val mid = chick.motherId.ifBlank { pair?.femaleBirdId.orEmpty() }
                data.birds.firstOrNull { it.id == mid }
            }
            val fatherLabel = fatherBird?.displayTitle()
                ?: chick.fatherName.ifBlank { pair?.maleLabel.orEmpty() }.ifBlank { "Not set" }
            val motherLabel = motherBird?.displayTitle()
                ?: chick.motherName.ifBlank { pair?.femaleLabel.orEmpty() }.ifBlank { "Not set" }

            val daysOld = remember(chick.hatchDate) {
                (BreedingAnalytics.daysBetween(chick.hatchDate, BreedingAnalytics.todayIso()) ?: 0L).coerceAtLeast(0L)
            }
            val shortAgeLabel = if (daysOld >= 30L) "${daysOld / 30L}m" else "0m"
            val hatchedFormatted = remember(chick.hatchDate) {
                if (chick.hatchDate.isNotBlank()) BreedingAnalytics.formatBirthDateDisplay(chick.hatchDate) else "Not set"
            }
            val seasonYear = remember(chick.hatchDate, pair?.seasonLabel) {
                chick.hatchDate.take(4).takeIf { it.length == 4 && it.all(Char::isDigit) }
                    ?: pair?.seasonLabel?.filter(Char::isDigit)?.take(4)?.takeIf { it.length == 4 }
                    ?: BreedingAnalytics.todayIso().take(4)
            }
            val addedDateDisplay = remember(chick.createdAt, chick.hatchDate) {
                val ts = chick.createdAt
                if (ts != null) {
                    SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(ts.seconds * 1000L))
                } else {
                    hatchedFormatted
                }
            }
            val resolvedPublicCode = remember(chick.publicCode, chick.id, chick.chickCode) {
                chick.publicCode.ifBlank {
                    val left = chick.id.filter { it.isLetterOrDigit() }.take(4).uppercase().padEnd(4, '0')
                    val right = chick.chickCode.filter { it.isLetterOrDigit() }.take(4).uppercase().padEnd(4, 'X')
                    "AVM-$left-$right"
                }
            }
            val qrBitmap = remember(resolvedPublicCode) {
                QrCodeGenerator.encodeToBitmap(resolvedPublicCode, 220).asImageBitmap()
            }
            val cardBorder = BorderStroke(0.75.dp, ext.divider)
            val cardShape = RoundedCornerShape(20.dp)
            val sexDisplay = when (chick.gender) {
                "Male" -> "Male"
                "Female" -> "Female"
                else -> "Other"
            }
            val displayStatus = if (chick.status == "Newly Hatched") "Alive" else chick.status

            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Hero Section
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.size(108.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val heroPhoto = chick.photoPaths.firstOrNull().orEmpty()
                                Box(
                                    modifier = Modifier
                                        .size(104.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = data.canManageBreeding) {
                                            heroPhotoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                        .testTag("chick_hero_avatar"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (heroPhoto.isNotBlank()) {
                                        PhotoThumbnail(
                                            path = heroPhoto,
                                            contentDescription = chick.chickCode,
                                            size = 104.dp,
                                            circle = true,
                                            borderColor = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        CuteBabyChickAvatar(
                                            size = 104.dp,
                                            ringColor = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                if (data.canManageBreeding) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(32.dp)
                                            .clickable {
                                                heroPhotoPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                            .testTag("chick_hero_photo_edit_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.CameraAlt,
                                                contentDescription = "Change chick photo",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = chick.chickCode,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = chick.speciesName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = cardBorder
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = when (chick.gender) {
                                                "Male" -> Icons.Rounded.Male
                                                "Female" -> Icons.Rounded.Female
                                                else -> Icons.Rounded.QuestionMark
                                            },
                                            contentDescription = "Sex",
                                            tint = when (chick.gender) {
                                                "Male" -> SkyMaleBlue
                                                "Female" -> PinkFemaleRose
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = sexDisplay,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = cardBorder
                                ) {
                                    Text(
                                        text = "Season · $seasonYear",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3-Column Summary Card
                    item {
                        Card(
                            shape = cardShape,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = cardBorder,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SummaryMetricColumn(
                                    label = "Age",
                                    value = shortAgeLabel,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(34.dp)
                                        .background(ext.divider)
                                )
                                SummaryMetricColumn(
                                    label = "Ring",
                                    value = chick.ringNumber.ifBlank { "Not set" },
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(34.dp)
                                        .background(ext.divider)
                                )
                                SummaryMetricColumn(
                                    label = "Hatched",
                                    value = hatchedFormatted,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Family Pedigree Section
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Family",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "PEDIGREE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (data.canManageBreeding) {
                                            Text(
                                                text = "Change",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .clickable { showEditParents = true }
                                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                                    .testTag("chick_pedigree_change_btn")
                                            )
                                        }
                                    }

                                    PedigreeTreeDiagram(
                                        chick = chick,
                                        fatherBird = fatherBird,
                                        motherBird = motherBird,
                                        fatherLabel = fatherLabel,
                                        motherLabel = motherLabel,
                                        lineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                                        onFatherClick = {
                                            if (fatherBird != null) onOpenBirdDetail(fatherBird.id)
                                            else if (data.canManageBreeding) showEditParents = true
                                        },
                                        onMotherClick = {
                                            if (motherBird != null) onOpenBirdDetail(motherBird.id)
                                            else if (data.canManageBreeding) showEditParents = true
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Details Section
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Details",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (data.canManageBreeding) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clickable { showEditDetails = true }
                                            .padding(4.dp)
                                            .testTag("chick_details_edit_link")
                                    ) {
                                        Text(
                                            text = "Edit",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    DetailAttributeRow(
                                        label = "Species",
                                        value = chick.speciesName
                                    )
                                    HorizontalDivider(color = ext.divider)
                                    DetailAttributeRow(
                                        label = "Hatch date",
                                        value = hatchedFormatted,
                                        subValue = if (chick.hatchDate.isNotBlank()) "$daysOld days" else null
                                    )
                                    HorizontalDivider(color = ext.divider)
                                    DetailAttributeRow(
                                        label = "Status",
                                        value = displayStatus
                                    )
                                    HorizontalDivider(color = ext.divider)
                                    DetailAttributeRow(
                                        label = "Added to app",
                                        value = addedDateDisplay
                                    )
                                    if (chick.mutation.isNotBlank()) {
                                        HorizontalDivider(color = ext.divider)
                                        DetailAttributeRow(label = "Mutation", value = chick.mutation)
                                    }
                                    if (chick.splitFor.isNotBlank()) {
                                        HorizontalDivider(color = ext.divider)
                                        DetailAttributeRow(label = "Split for", value = chick.splitFor)
                                    }
                                    if (chick.acquiredFrom.isNotBlank()) {
                                        HorizontalDivider(color = ext.divider)
                                        DetailAttributeRow(label = "Acquired", value = chick.acquiredFrom)
                                    }
                                    if (chick.feedingSchedule.isNotBlank()) {
                                        HorizontalDivider(color = ext.divider)
                                        DetailAttributeRow(label = "Feeding schedule", value = chick.feedingSchedule)
                                    }
                                    if (chick.weaningDate.isNotBlank()) {
                                        HorizontalDivider(color = ext.divider)
                                        DetailAttributeRow(
                                            label = "Weaning date",
                                            value = BreedingAnalytics.formatBirthDateDisplay(chick.weaningDate)
                                        )
                                    }
                                    if (chick.healthStatus.isNotBlank() && chick.healthStatus != "Healthy") {
                                        HorizontalDivider(color = ext.divider)
                                        DetailAttributeRow(label = "Health status", value = chick.healthStatus)
                                    }
                                    val missingExtras = buildList {
                                        if (chick.acquiredFrom.isBlank()) add("Acquired")
                                        if (chick.mutation.isBlank()) add("Mutation")
                                        if (chick.splitFor.isBlank()) add("Split for")
                                    }
                                    if (data.canManageBreeding && missingExtras.isNotEmpty()) {
                                        HorizontalDivider(color = ext.divider)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showEditDetails = true }
                                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                                .testTag("chick_add_extras_btn"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "+ Add ${missingExtras.joinToString(", ")}",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Notes Section
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Notes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (data.canManageBreeding) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clickable { showEditNotes = true }
                                            .padding(4.dp)
                                            .testTag("chick_notes_edit_link")
                                    ) {
                                        Text(
                                            text = if (chick.notes.isBlank()) "Add" else "Edit",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = cardBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = data.canManageBreeding) { showEditNotes = true }
                                    .testTag("chick_notes_card")
                            ) {
                                Text(
                                    text = chick.notes.ifBlank {
                                        "Nothing noted yet — tap to add diet, health or temperament notes"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (chick.notes.isBlank()) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }

                    // Records & documents Section
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Records & documents",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "DNA report",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Attach a lab certificate or a clear scan — useful when sex is DNA-confirmed.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (chick.dnaReportPath.isNotBlank()) {
                                        DocumentItemRow(
                                            title = chick.dnaReportLabel.ifBlank { "DNA Certificate" },
                                            canRemove = data.canManageBreeding,
                                            onOpen = {
                                                if (!PhotoStorageHelper.openStoredDocument(context, chick.dnaReportPath)) {
                                                    Toast.makeText(context, "Unable to open document on this device.", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onRemove = {
                                                onSaveChick(chick.copy(dnaReportLabel = "", dnaReportPath = ""))
                                            }
                                        )
                                    }
                                    if (data.canManageBreeding) {
                                        OutlinedButton(
                                            onClick = {
                                                dnaDocPicker.launch(arrayOf("application/pdf", "image/*"))
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, ext.divider),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("chick_add_dna_btn")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                if (chick.dnaReportPath.isBlank()) "Add DNA report" else "Replace DNA report",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = ext.divider)

                                    Text(
                                        text = "Other documents",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Pedigree papers, health checks, registration, or anything else for this bird.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    chick.documentPaths.forEach { encoded ->
                                        val parts = encoded.split("|", limit = 2)
                                        val docTitle = parts.getOrNull(0)?.ifBlank { "Document" } ?: "Document"
                                        val docRef = parts.getOrNull(1) ?: encoded
                                        DocumentItemRow(
                                            title = docTitle,
                                            canRemove = data.canManageBreeding,
                                            onOpen = {
                                                if (!PhotoStorageHelper.openStoredDocument(context, docRef)) {
                                                    Toast.makeText(context, "Unable to open document on this device.", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            onRemove = {
                                                onSaveChick(chick.copy(documentPaths = chick.documentPaths - encoded))
                                            }
                                        )
                                    }
                                    if (data.canManageBreeding) {
                                        OutlinedButton(
                                            onClick = { otherDocPicker.launch(arrayOf("*/*")) },
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, ext.divider),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("chick_add_document_btn")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add document", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Public Code Section
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Public code",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Card(
                                shape = cardShape,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = cardBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color.White,
                                            border = BorderStroke(0.75.dp, ext.divider),
                                            modifier = Modifier.size(92.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    bitmap = qrBitmap,
                                                    contentDescription = "Chick public QR code $resolvedPublicCode",
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = ext.secondarySurface,
                                                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                                                modifier = Modifier
                                                    .clickable {
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText("Public code", resolvedPublicCode))
                                                        Toast.makeText(context, "Copied $resolvedPublicCode", Toast.LENGTH_SHORT).show()
                                                    }
                                                    .testTag("chick_public_code_chip")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = resolvedPublicCode,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.ContentCopy,
                                                        contentDescription = "Copy code",
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "Switch on the public page to share this bird.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = ext.divider)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Public page",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Anyone with the code or link can see this bird's details, family tree and breeding record (never your notes or contact details).",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = chick.publicPageEnabled,
                                            enabled = data.canManageBreeding,
                                            onCheckedChange = { enabled ->
                                                onSaveChick(
                                                    chick.copy(
                                                        publicPageEnabled = enabled,
                                                        publicCode = resolvedPublicCode
                                                    )
                                                )
                                            },
                                            modifier = Modifier.testTag("chick_public_page_switch")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Action Buttons
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (chick.adultBirdId.isNotBlank()) {
                                OutlinedButton(
                                    onClick = { onOpenBirdDetail(chick.adultBirdId) },
                                    shape = RoundedCornerShape(14.dp),
                                    border = cardBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("chick_view_adult_bird_btn")
                                ) {
                                    Icon(Icons.Rounded.Pets, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("View Adult Bird", style = MaterialTheme.typography.labelLarge)
                                }
                            } else if (data.canManageBreeding && chick.status != "Deceased" && chick.status != "Sold") {
                                OutlinedButton(
                                    onClick = { showPromoteDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    border = cardBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("chick_move_to_birds_btn")
                                ) {
                                    Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Move to birds", style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            if (data.canManageBreeding) {
                                OutlinedButton(
                                    onClick = { showDeleteConfirm = true },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.08f),
                                        contentColor = MaterialTheme.colorScheme.error
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("chick_delete_btn")
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Delete bird", style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    val summary = buildString {
                                        append("${chick.chickCode} (${chick.speciesName})")
                                        if (chick.ringNumber.isNotBlank()) append("\nRing: ${chick.ringNumber}")
                                        if (chick.hatchDate.isNotBlank()) append("\nHatched: $hatchedFormatted")
                                        append("\nSex: $sexDisplay · Status: $displayStatus")
                                        if (fatherLabel != "Not set" || motherLabel != "Not set") {
                                            append("\nParents: $fatherLabel × $motherLabel")
                                        }
                                        append("\nCode: $resolvedPublicCode")
                                    }
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "${chick.chickCode} · AviBreed")
                                        putExtra(Intent.EXTRA_TEXT, summary)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share ${chick.chickCode}"))
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = cardBorder,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("chick_share_btn")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Share", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDetails && chick != null) {
        EditChickDetailsDialog(
            chick = chick,
            data = data,
            onDismiss = { showEditDetails = false },
            onSave = { updated ->
                onSaveChick(updated)
                showEditDetails = false
            }
        )
    }

    if (showEditParents && chick != null) {
        EditChickParentsDialog(
            chick = chick,
            birds = data.birds,
            onDismiss = { showEditParents = false },
            onSave = { updated ->
                onSaveChick(updated)
                showEditParents = false
            }
        )
    }

    if (showEditNotes && chick != null) {
        var noteDraft by remember(chick.id) { mutableStateOf(chick.notes) }
        FormDialog(
            title = "Notes (${chick.chickCode})",
            onDismiss = { showEditNotes = false },
            onSave = {
                onSaveChick(chick.copy(notes = noteDraft.trim()))
                showEditNotes = false
            }
        ) {
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                label = { Text("Diet, health or temperament notes") },
                minLines = 4,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("chick_notes_input")
            )
        }
    }

    if (showPromoteDialog && chick != null) {
        var birdCode by remember(chick.id) { mutableStateOf(chick.chickCode) }
        var cageLabel by remember(chick.id) { mutableStateOf(data.cages.firstOrNull()?.cageNumber.orEmpty()) }
        var price by remember { mutableStateOf("0") }
        FormDialog(
            title = "Move ${chick.chickCode} to Bird Registry",
            saveLabel = "Move",
            onDismiss = { showPromoteDialog = false },
            onSave = {
                val cage = data.cages.firstOrNull { it.cageNumber == cageLabel }
                onPromoteChick(chick, birdCode.trim().ifBlank { chick.chickCode }, cage?.id.orEmpty(), cage?.cageNumber ?: cageLabel, price.toDoubleOrNull() ?: 0.0)
                showPromoteDialog = false
            }
        ) {
            OutlinedTextField(
                value = birdCode,
                onValueChange = { birdCode = it },
                label = { Text("Adult Bird Code") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            if (data.cages.isNotEmpty()) {
                DropdownSelector(
                    label = "Assign Cage",
                    selectedValue = cageLabel.ifBlank { data.cages.first().cageNumber },
                    options = data.cages.map { it.cageNumber },
                    onSelect = { cageLabel = it }
                )
            }
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Selling Price (${data.currencyCode})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDeleteConfirm && chick != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete bird?") },
            text = { Text("Are you sure you want to delete ${chick.chickCode}? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteChick(chick)
                        showDeleteConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_chick_btn")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SummaryMetricColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
private fun PedigreeTreeDiagram(
    chick: Chick,
    fatherBird: Bird?,
    motherBird: Bird?,
    fatherLabel: String,
    motherLabel: String,
    lineColor: Color,
    onFatherClick: () -> Unit,
    onMotherClick: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onFatherClick)
                    .padding(horizontal = 6.dp)
                    .testTag("chick_pedigree_father_node"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PhotoThumbnail(
                    path = fatherBird?.photoPaths?.firstOrNull().orEmpty(),
                    contentDescription = "Father $fatherLabel",
                    size = 46.dp,
                    circle = true,
                    borderColor = SkyMaleBlue
                )
                Text(
                    text = "Father",
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyMaleBlue,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = fatherLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onMotherClick)
                    .padding(horizontal = 6.dp)
                    .testTag("chick_pedigree_mother_node"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PhotoThumbnail(
                    path = motherBird?.photoPaths?.firstOrNull().orEmpty(),
                    contentDescription = "Mother $motherLabel",
                    size = 46.dp,
                    circle = true,
                    borderColor = PinkFemaleRose
                )
                Text(
                    text = "Mother",
                    style = MaterialTheme.typography.labelSmall,
                    color = PinkFemaleRose,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = motherLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftX = size.width * 0.25f
                val rightX = size.width * 0.75f
                val midX = size.width * 0.5f
                val midY = size.height * 0.5f
                drawLine(lineColor, Offset(leftX, 0f), Offset(leftX, midY), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(rightX, 0f), Offset(rightX, midY), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(leftX, midY), Offset(rightX, midY), strokeWidth = 3f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(midX, midY), Offset(midX, size.height), strokeWidth = 3f, cap = StrokeCap.Round)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.75.dp, ext.divider)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "Pair",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val chickPhoto = chick.photoPaths.firstOrNull().orEmpty()
            if (chickPhoto.isNotBlank()) {
                PhotoThumbnail(
                    path = chickPhoto,
                    contentDescription = chick.chickCode,
                    size = 54.dp,
                    circle = true,
                    borderColor = MaterialTheme.colorScheme.primary
                )
            } else {
                CuteBabyChickAvatar(size = 54.dp, ringColor = MaterialTheme.colorScheme.primary)
            }
            Text(
                text = chick.chickCode,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DetailAttributeRow(
    label: String,
    value: String,
    subValue: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End
            )
            if (!subValue.isNullOrBlank()) {
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun DocumentItemRow(
    title: String,
    canRemove: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.secondarySurface,
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = "Document",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (canRemove) {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove document",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EditChickDetailsDialog(
    chick: Chick,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (Chick) -> Unit,
) {
    var chickCode by remember { mutableStateOf(chick.chickCode) }
    var speciesName by remember { mutableStateOf(chick.speciesName) }
    var hatchDate by remember { mutableStateOf(chick.hatchDate) }
    var status by remember { mutableStateOf(chick.status) }
    var gender by remember { mutableStateOf(chick.gender) }
    var ringNumber by remember { mutableStateOf(chick.ringNumber) }
    var mutation by remember { mutableStateOf(chick.mutation) }
    var splitFor by remember { mutableStateOf(chick.splitFor) }
    var acquiredFrom by remember { mutableStateOf(chick.acquiredFrom) }
    var feedingSchedule by remember { mutableStateOf(chick.feedingSchedule) }
    var weaningDate by remember { mutableStateOf(chick.weaningDate) }
    var healthStatus by remember { mutableStateOf(chick.healthStatus) }
    var mortalityReason by remember { mutableStateOf(chick.mortalityReason) }
    var photos by remember { mutableStateOf(chick.photoPaths) }

    FormDialog(
        title = "Edit ${chick.chickCode}",
        saveEnabled = chickCode.isNotBlank() && speciesName.isNotBlank(),
        onDismiss = onDismiss,
        onSave = {
            val sp = data.species.firstOrNull { it.name == speciesName }
            onSave(
                chick.copy(
                    chickCode = chickCode.trim(),
                    speciesId = sp?.id ?: chick.speciesId,
                    speciesName = sp?.name ?: speciesName.trim(),
                    hatchDate = hatchDate.trim(),
                    status = status,
                    gender = gender,
                    ringNumber = ringNumber.trim(),
                    mutation = mutation.trim(),
                    splitFor = splitFor.trim(),
                    acquiredFrom = acquiredFrom.trim(),
                    feedingSchedule = feedingSchedule.trim(),
                    weaningDate = weaningDate.trim(),
                    healthStatus = healthStatus.trim().ifBlank { "Healthy" },
                    mortalityReason = mortalityReason.trim(),
                    mortalityDate = if (status == "Deceased") chick.mortalityDate.ifBlank { BreedingAnalytics.todayIso() } else chick.mortalityDate,
                    photoPaths = photos
                )
            )
        }
    ) {
        OutlinedTextField(
            value = chickCode,
            onValueChange = { chickCode = it },
            label = { Text("Chick Name / Code *") },
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        if (data.species.isNotEmpty()) {
            DropdownSelector(
                label = "Species *",
                selectedValue = speciesName,
                options = data.species.map { it.name }.distinct(),
                onSelect = { speciesName = it }
            )
        }
        DropdownSelector(
            label = "Status",
            selectedValue = status,
            options = listOf("Newly Hatched", "Growing", "Weaning", "Juvenile", "Adult", "Sold", "Deceased"),
            onSelect = { status = it }
        )
        DropdownSelector(
            label = "Gender",
            selectedValue = gender,
            options = listOf("Unknown", "Male", "Female"),
            onSelect = { gender = it }
        )
        OutlinedTextField(
            value = ringNumber,
            onValueChange = { ringNumber = it },
            label = { Text("Ring Number") },
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        DatePickerField(label = "Hatch Date", value = hatchDate, onDateSelected = { hatchDate = it })
        OutlinedTextField(
            value = mutation,
            onValueChange = { mutation = it },
            label = { Text("Mutation") },
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = splitFor,
            onValueChange = { splitFor = it },
            label = { Text("Split for") },
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = acquiredFrom,
            onValueChange = { acquiredFrom = it },
            label = { Text("Acquired from") },
            singleLine = true,
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = feedingSchedule,
            onValueChange = { feedingSchedule = it },
            label = { Text("Feeding Schedule") },
            shape = AvibreedFieldShape,
            colors = avibreedFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )
        DatePickerField(
            label = "Weaning Date",
            value = weaningDate,
            onDateSelected = { weaningDate = it },
            optional = true,
            placeholder = "Optional"
        )
        DropdownSelector(
            label = "Health Status",
            selectedValue = healthStatus,
            options = listOf("Healthy", "Observation", "Sick", "Quarantine"),
            onSelect = { healthStatus = it }
        )
        if (status == "Deceased") {
            OutlinedTextField(
                value = mortalityReason,
                onValueChange = { mortalityReason = it },
                label = { Text("Mortality Reason") },
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        PhotoPickerRow(
            photoPaths = photos,
            label = "Photos",
            onAddPhoto = { p -> photos = (photos + p).distinct() },
            onRemovePhoto = { p -> photos = photos - p }
        )
    }
}

@Composable
private fun EditChickParentsDialog(
    chick: Chick,
    birds: List<Bird>,
    onDismiss: () -> Unit,
    onSave: (Chick) -> Unit,
) {
    val males = remember(birds) { birds.filter { it.gender == "Male" } }
    val females = remember(birds) { birds.filter { it.gender == "Female" } }

    var fatherId by remember { mutableStateOf(chick.fatherId) }
    var motherId by remember { mutableStateOf(chick.motherId) }
    var fatherName by remember { mutableStateOf(chick.fatherName) }
    var motherName by remember { mutableStateOf(chick.motherName) }

    FormDialog(
        title = "Update Pedigree",
        subtitle = "Link aviary parents or enter external names",
        onDismiss = onDismiss,
        onSave = {
            val resolvedFather = fatherName.trim().ifBlank {
                males.firstOrNull { it.id == fatherId }?.displayTitle().orEmpty()
            }
            val resolvedMother = motherName.trim().ifBlank {
                females.firstOrNull { it.id == motherId }?.displayTitle().orEmpty()
            }
            onSave(
                chick.copy(
                    fatherId = fatherId,
                    motherId = motherId,
                    fatherName = resolvedFather,
                    motherName = resolvedMother
                )
            )
        }
    ) {
        FormSectionCard(title = "Father (Sire)", icon = Icons.Rounded.Male, accentColor = SkyMaleBlue) {
            if (males.isNotEmpty()) {
                val selected = males.firstOrNull { it.id == fatherId }?.displayTitle() ?: "None (or type below)"
                DropdownSelector(
                    label = "Select Male in Aviary",
                    selectedValue = selected,
                    options = listOf("None (or type below)") + males.map { it.displayTitle() },
                    onSelect = { sel ->
                        val picked = males.firstOrNull { it.displayTitle() == sel }
                        fatherId = picked?.id.orEmpty()
                        fatherName = picked?.displayTitle() ?: ""
                    }
                )
            }
            OutlinedTextField(
                value = fatherName,
                onValueChange = { fatherName = it },
                label = { Text("Father Name / Ring") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        FormSectionCard(title = "Mother (Dam)", icon = Icons.Rounded.Female, accentColor = PinkFemaleRose) {
            if (females.isNotEmpty()) {
                val selected = females.firstOrNull { it.id == motherId }?.displayTitle() ?: "None (or type below)"
                DropdownSelector(
                    label = "Select Female in Aviary",
                    selectedValue = selected,
                    options = listOf("None (or type below)") + females.map { it.displayTitle() },
                    onSelect = { sel ->
                        val picked = females.firstOrNull { it.id == sel }
                        motherId = picked?.id.orEmpty()
                        motherName = picked?.displayTitle() ?: ""
                    }
                )
            }
            OutlinedTextField(
                value = motherName,
                onValueChange = { motherName = it },
                label = { Text("Mother Name / Ring") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
