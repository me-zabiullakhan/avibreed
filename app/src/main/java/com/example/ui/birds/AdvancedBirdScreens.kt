package com.example.ui.birds

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Egg
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tag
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.domain.BirdCatalogHelpers
import com.example.domain.BreedingAnalytics
import com.example.ui.breeding.BirdPedigreeTreeSection
import com.example.ui.components.AviBirdVector
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DatePickerField
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.components.toneForStatus
import com.example.ui.theme.FemalePurple
import com.example.ui.theme.FemalePurpleDark
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SkyMaleBlueDark
import com.example.ui.theme.isDarkTheme
import com.example.util.PhotoStorageHelper
import com.example.util.QrCodeGenerator
import com.example.util.QrPayloadCodec
import com.example.viewmodel.AviaryWorkspaceData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedBirdDetailContent(
    bird: Bird,
    data: AviaryWorkspaceData,
    onPhotoClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onParentsClick: () -> Unit,
    onSelectBird: (String) -> Unit,
    onOpenPairDetail: (String) -> Unit,
    onSaveBird: (Bird) -> Unit,
    onTransferCageClick: () -> Unit,
    onTransferAviaryClick: () -> Unit,
    onTransferByCodeClick: () -> Unit,
    onRecordSaleClick: () -> Unit,
    onOpenGenetics: ((String) -> Unit)? = null,
    onOpenSmartMate: ((String) -> Unit)? = null,
    onOpenAiPhotoCheck: ((String) -> Unit)? = null,
) {
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    val cardShape = RoundedCornerShape(22.dp)
    val cardBorder = BorderStroke(0.75.dp, ext.divider)

    val isDark = isDarkTheme()
    val femaleAccent = if (isDark) FemalePurpleDark else FemalePurple
    val maleAccent = if (isDark) SkyMaleBlueDark else SkyMaleBlue
    val partnerPair = remember(bird.id, data.pairs) {
        data.pairs.firstOrNull {
            (it.maleBirdId == bird.id || it.femaleBirdId == bird.id) &&
                it.status !in listOf("Separated", "Retired")
        }
    }
    val partnerBird = remember(partnerPair, bird.id, data.birds) {
        partnerPair?.let { pair ->
            val mateId = if (pair.maleBirdId == bird.id) pair.femaleBirdId else pair.maleBirdId
            data.birds.firstOrNull { it.id == mateId }
        }
    }
    val fatherBird = remember(bird.fatherId, data.birds) {
        data.birds.firstOrNull { it.id == bird.fatherId }
    }
    val motherBird = remember(bird.motherId, data.birds) {
        data.birds.firstOrNull { it.id == bird.motherId }
    }

    val fatherLabel = remember(bird.fatherName, fatherBird) {
        fatherBird?.displayTitle() ?: bird.fatherName.ifBlank { "Not set" }
    }
    val motherLabel = remember(bird.motherName, motherBird) {
        motherBird?.displayTitle() ?: bird.motherName.ifBlank { "Not set" }
    }

    val ageDisplay = remember(bird.birthDate, bird.estimatedAgeMonths) {
        BreedingAnalytics.formatShortAge(bird.birthDate, bird.estimatedAgeMonths)
    }
    val hatchedFormatted = remember(bird.birthDate) {
        if (bird.birthDate.isNotBlank()) BreedingAnalytics.formatBirthDateDisplay(bird.birthDate) else "Not set"
    }
    val daysOld = remember(bird.birthDate) {
        BreedingAnalytics.daysBetween(bird.birthDate, BreedingAnalytics.todayIso()) ?: 0L
    }
    val exactAgeSubtext = remember(bird.birthDate, bird.estimatedAgeMonths) {
        BreedingAnalytics.formatExactAge(bird.birthDate, bird.estimatedAgeMonths)
    }
    val addedDateDisplay = remember(bird.createdAt) {
        val s = bird.createdAt?.seconds
        if (s != null && s > 0L) {
            java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.US).format(java.util.Date(s * 1000L))
        } else {
            BreedingAnalytics.formatBirthDateDisplay(bird.purchaseDate.ifBlank { BreedingAnalytics.todayIso() })
        }
    }

    val resolvedPublicCode = remember(bird.publicCode, bird.birdCode) {
        bird.publicCode.ifBlank { "AVM-${bird.birdCode.replace(" ", "").take(10).uppercase()}" }
    }
    val qrPayload = remember(bird.id, bird.birdCode, bird.ringNumber, bird.speciesName) {
        QrPayloadCodec.encodeBirdPayload(bird)
    }
    val qrBitmap = remember(qrPayload) {
        runCatching {
            QrCodeGenerator.encodeToBitmap(qrPayload, 200).asImageBitmap()
        }.getOrNull()
    }

    var showGeneticsCalcDialog by remember { mutableStateOf(false) }

    // Launchers for Document attachments
    val dnaDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val saved = PhotoStorageHelper.savePickedDocument(context, uri, "dna_${bird.id}")
            if (saved != null) {
                onSaveBird(bird.copy(dnaReportLabel = saved.first, dnaReportPath = saved.second))
            }
        }
    }
    val otherDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val saved = PhotoStorageHelper.savePickedDocument(context, uri, "doc_${bird.id}")
            if (saved != null) {
                val encoded = "${saved.first}|${saved.second}"
                onSaveBird(bird.copy(documentPaths = (bird.documentPaths + encoded).distinct()))
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Photo & Identity Header matching attached image
        Box(
            modifier = Modifier
                .size(116.dp)
                .clickable(onClick = onPhotoClick)
                .testTag("bird_hero_photo_box")
        ) {
            val heroBorderColor = when (bird.gender) {
                "Female" -> femaleAccent
                "Male" -> maleAccent
                else -> MaterialTheme.colorScheme.primary
            }
            PhotoThumbnail(
                path = bird.photoPaths.firstOrNull().orEmpty(),
                contentDescription = bird.displayTitle(),
                size = 112.dp,
                circle = true,
                speciesName = bird.speciesName,
                borderColor = heroBorderColor,
                modifier = Modifier.align(Alignment.Center)
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(2.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.CameraAlt,
                    contentDescription = "Change bird photo",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = bird.displayTitle(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            val subline = buildString {
                append(bird.speciesName.ifBlank { "Bird" })
                if (bird.mutation.isNotBlank()) append(" - ${bird.mutation}")
            }
            Text(
                text = subline,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 3 Status Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (genderText, genderTone) = when (bird.gender) {
                "Male" -> "♂ Male" to maleAccent
                "Female" -> "♀ Female" to femaleAccent
                else -> "? Other" to MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = genderTone.copy(alpha = 0.12f),
                border = BorderStroke(0.75.dp, genderTone.copy(alpha = 0.35f))
            ) {
                Text(
                    text = genderText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = genderTone,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            val isPaired = partnerPair != null || bird.availabilityStatus == "Paired"
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isPaired) ext.accent.copy(alpha = 0.14f) else ext.secondarySurface,
                border = BorderStroke(0.75.dp, if (isPaired) ext.accent.copy(alpha = 0.35f) else ext.divider)
            ) {
                Text(
                    text = if (isPaired) "Paired" else "Unpaired",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isPaired) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.width(8.dp))
            StatusPill(bird.availabilityStatus, toneForStatus(bird.availabilityStatus))
        }

        // 3-Column Summary Card (Age, Ring, Hatched)
        Card(
            shape = cardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = cardBorder,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Age", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(ageDisplay, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(1.dp).height(32.dp).background(ext.divider))
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Ring", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(bird.ringNumber.ifBlank { "Not set" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Box(modifier = Modifier.width(1.dp).height(32.dp).background(ext.divider))
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Hatched", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Text(hatchedFormatted, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Family Section matching screenshot: PEDIGREE tree + PARTNER + Calculate possible chicks
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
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
                        if (data.canManageBirds) {
                            Text(
                                text = if (fatherBird == null && motherBird == null && bird.fatherName.isBlank() && bird.motherName.isBlank()) "Add" else "Change",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable(onClick = onParentsClick)
                                    .padding(4.dp)
                                    .testTag("bird_pedigree_change_btn")
                            )
                        }
                    }

                    // Visual Pedigree Tree
                    BirdPedigreeTree(
                        bird = bird,
                        fatherBird = fatherBird,
                        motherBird = motherBird,
                        fatherLabel = fatherLabel,
                        motherLabel = motherLabel,
                        onFatherClick = {
                            if (fatherBird != null) onSelectBird(fatherBird.id)
                            else if (data.canManageBirds) onParentsClick()
                        },
                        onMotherClick = {
                            if (motherBird != null) onSelectBird(motherBird.id)
                            else if (data.canManageBirds) onParentsClick()
                        }
                    )

                    HorizontalDivider(color = ext.divider)

                    // PARTNER subsection
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PARTNER",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (partnerBird == null && data.canManageBirds) {
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable(onClick = onParentsClick)
                                    .padding(4.dp)
                            )
                        }
                    }

                    if (partnerBird != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = ext.secondarySurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectBird(partnerBird.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PhotoThumbnail(
                                    path = partnerBird.photoPaths.firstOrNull().orEmpty(),
                                    contentDescription = partnerBird.displayTitle(),
                                    size = 46.dp,
                                    circle = true,
                                    speciesName = partnerBird.speciesName,
                                    borderColor = if (partnerBird.gender == "Female") femaleAccent else maleAccent
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = partnerBird.displayTitle(),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val partMeta = "${partnerBird.speciesName} · ${BreedingAnalytics.formatShortAge(partnerBird.birthDate, partnerBird.estimatedAgeMonths)} · ${partnerBird.ringNumber.ifBlank { "No ring" }}"
                                    Text(
                                        text = partMeta,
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
                    }

                    // Calculate possible chicks button
                    OutlinedButton(
                        onClick = { showGeneticsCalcDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = ext.secondarySurface.copy(alpha = 0.5f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 46.dp)
                            .testTag("bird_calc_chicks_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Calculate possible chicks",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Breeding Record Section
        val pairList = remember(bird.id, data.pairs) {
            data.pairs.filter { it.maleBirdId == bird.id || it.femaleBirdId == bird.id }
        }
        val pairEggs = remember(bird.id, pairList, data.eggs) {
            val pIds = pairList.map { it.id }.toSet()
            data.eggs.filter { it.pairId in pIds }
        }
        val pairChicks = remember(bird.id, pairList, data.chicks) {
            val pIds = pairList.map { it.id }.toSet()
            data.chicks.filter { it.pairId in pIds || it.fatherId == bird.id || it.motherId == bird.id }
        }
        val totalClutches = remember(pairList, data.clutches) {
            val pIds = pairList.map { it.id }.toSet()
            data.clutches.count { it.pairId in pIds }
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Breeding record",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${pairList.size} pair",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(totalClutches.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Clutches", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box(modifier = Modifier.width(1.dp).height(28.dp).background(ext.divider))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(pairEggs.size.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Eggs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Box(modifier = Modifier.width(1.dp).height(28.dp).background(ext.divider))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(pairChicks.size.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Chicks", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    if (pairList.isNotEmpty()) {
                        HorizontalDivider(color = ext.divider)
                        pairList.forEach { p ->
                            val mateLabel = if (p.maleBirdId == bird.id) p.femaleLabel else p.maleLabel
                            val mateBird = data.birds.firstOrNull { it.id == if (p.maleBirdId == bird.id) p.femaleBirdId else p.maleBirdId }
                            val matePhoto = mateBird?.photoPaths?.firstOrNull().orEmpty()
                            val seasonStr = p.seasonLabel.ifBlank { "Season 2026" }
                            val pairChickCount = pairChicks.count { it.pairId == p.id }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenPairDetail(p.id) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PhotoThumbnail(
                                    path = matePhoto,
                                    contentDescription = mateLabel,
                                    size = 40.dp,
                                    circle = true,
                                    speciesName = mateBird?.speciesName ?: bird.speciesName,
                                    borderColor = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "With $mateLabel",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$seasonStr · Chicks $pairChickCount",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = if (p.status in listOf("Breeding", "Nesting", "Incubating")) p.status else "Not breeding",
                                    tone = if (p.status in listOf("Breeding", "Nesting", "Incubating")) toneForStatus(p.status) else toneForStatus("retired")
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Details Section matching screenshot (NO WEIGHT!)
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                if (data.canManageBirds) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable(onClick = onEditClick)
                            .padding(4.dp)
                            .testTag("bird_details_edit_link")
                    ) {
                        Text(
                            text = "Edit",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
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
                    AdvancedDetailRow("Bird ID", bird.birdCode.ifBlank { "Not set" })
                    HorizontalDivider(color = ext.divider)
                    AdvancedDetailRow("Ring Number", bird.ringNumber.ifBlank { "Not set" })
                    HorizontalDivider(color = ext.divider)
                    AdvancedDetailRow("Species", bird.speciesName)
                    HorizontalDivider(color = ext.divider)
                    AdvancedDetailRow("Hatch date", hatchedFormatted, subValue = if (bird.birthDate.isNotBlank()) exactAgeSubtext else null)
                    HorizontalDivider(color = ext.divider)
                    AdvancedDetailRow("Acquired", BreedingAnalytics.formatBirthDateDisplay(bird.purchaseDate.ifBlank { addedDateDisplay }))
                    HorizontalDivider(color = ext.divider)
                    AdvancedDetailRow("Mutation", bird.mutation.ifBlank { "Normal" })
                    val splitText = bird.splitFor.ifBlank { bird.customFields["Split for"].orEmpty() }
                    if (splitText.isNotBlank()) {
                        HorizontalDivider(color = ext.divider)
                        AdvancedDetailRow("Split for", splitText)
                    }
                    if (fatherLabel != "Not set" || motherLabel != "Not set") {
                        HorizontalDivider(color = ext.divider)
                        AdvancedDetailRow(
                            "Parents",
                            "♂ $fatherLabel  ·  ♀ $motherLabel"
                        )
                    }
                    if (bird.cageLabel.isNotBlank()) {
                        HorizontalDivider(color = ext.divider)
                        AdvancedDetailRow("Cage / Enclosure", bird.cageLabel)
                    }
                    HorizontalDivider(color = ext.divider)
                    AdvancedDetailRow("Status", bird.availabilityStatus)
                    HorizontalDivider(color = ext.divider)
                    AdvancedDetailRow("Added to app", addedDateDisplay)

                    val missingExtras = buildList {
                        if (splitText.isBlank()) add("Split for")
                        if (bird.purchaseSource.isBlank()) add("Acquired")
                        if (bird.cageLabel.isBlank()) add("Cage")
                    }
                    if (data.canManageBirds && missingExtras.isNotEmpty()) {
                        HorizontalDivider(color = ext.divider)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onEditClick)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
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

        // Quick Actions Row (Cage transfer, Aviary transfer, Transfer code, Record sale)
        if (data.canManageBirds) {
            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = cardBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ActionChipButton("Cage Transfer", Icons.Rounded.SwapHoriz, onTransferCageClick)
                    ActionChipButton("Aviary Transfer", Icons.Rounded.SwapHoriz, onTransferAviaryClick)
                    ActionChipButton("Transfer Code", Icons.Rounded.Tag, onTransferByCodeClick)
                    ActionChipButton("Record Sale", Icons.Rounded.Add, onRecordSaleClick)
                }
            }
        }

        // Genetics & Breeding Potential Section
        Card(
            shape = cardShape,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = cardBorder,
            modifier = Modifier.fillMaxWidth().testTag("bird_genetics_card")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                "Genetics & Lineage",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Visual mutations & carrier traits",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (onOpenAiPhotoCheck != null) {
                            OutlinedButton(
                                onClick = { onOpenAiPhotoCheck(bird.id) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("bird_ai_trait_check_btn")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("AI Check", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (onOpenGenetics != null) {
                            Button(
                                onClick = { onOpenGenetics(bird.id) },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("bird_open_genetics_btn")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Calculate", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                HorizontalDivider(color = ext.divider)

                // Visual mutations
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Visual Mutations",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val visualGenesList = bird.mutation.split(",", "/", ";", "+")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }

                    if (visualGenesList.isNotEmpty() && !visualGenesList.first().equals("Normal", ignoreCase = true)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            visualGenesList.forEach { gene ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = gene,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            "Normal / Wild Type",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Split genes
                val splitText = bird.splitFor.ifBlank { bird.customFields["Split for"].orEmpty() }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Split For (Hidden Carriers)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val splitGenesList = splitText.split(",", "/", ";", "+")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }

                    if (splitGenesList.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            splitGenesList.forEach { gene ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                                ) {
                                    Text(
                                        text = "Split $gene",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            "None recorded (can be added via Edit Bird)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (partnerBird != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = PinkFemaleRose,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    "Paired with ${partnerBird.name.ifBlank { partnerBird.birdCode }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (partnerPair != null) {
                                TextButton(
                                    onClick = { onOpenPairDetail(partnerPair.id) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("View Pair", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4-Generation Pedigree Tree & Smart Mate Finder Card
        BirdPedigreeTreeSection(
            bird = bird,
            allBirds = data.birds,
            onSelectBird = onSelectBird,
            onFindBestMate = { onOpenSmartMate?.invoke(bird.id) }
        )

        // Notes Section
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                if (data.canManageBirds) {
                    Text(
                        text = if (bird.notes.isBlank()) "Add >" else "Edit >",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable(onClick = onEditClick)
                            .padding(4.dp)
                    )
                }
            }

            Card(
                shape = cardShape,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = cardBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = bird.notes.ifBlank { "Nothing noted yet — tap to add diet, health or temperament notes." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (bird.notes.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Records & Documents Section matching screenshot
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "DNA report",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Attach a lab certificate or a clear scan — useful when sex is DNA-confirmed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (bird.dnaReportPath.isNotBlank()) {
                        DocumentItemPill(
                            title = bird.dnaReportLabel.ifBlank { "DNA Certificate" },
                            canRemove = data.canManageBirds,
                            onOpen = {
                                if (!PhotoStorageHelper.openStoredDocument(context, bird.dnaReportPath)) {
                                    Toast.makeText(context, "Unable to open document.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onRemove = {
                                onSaveBird(bird.copy(dnaReportLabel = "", dnaReportPath = ""))
                            }
                        )
                    }

                    if (data.canManageBirds) {
                        OutlinedButton(
                            onClick = { dnaDocPicker.launch(arrayOf("application/pdf", "image/*")) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ext.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("bird_add_dna_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (bird.dnaReportPath.isBlank()) "Add DNA report" else "Replace DNA report", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    HorizontalDivider(color = ext.divider)

                    Text(
                        text = "Other documents",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pedigree papers, health checks, registration, or anything else for this bird.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    bird.documentPaths.forEach { encoded ->
                        val parts = encoded.split("|", limit = 2)
                        val docTitle = parts.getOrNull(0)?.ifBlank { "Document" } ?: "Document"
                        val docRef = parts.getOrNull(1) ?: encoded
                        DocumentItemPill(
                            title = docTitle,
                            canRemove = data.canManageBirds,
                            onOpen = {
                                if (!PhotoStorageHelper.openStoredDocument(context, docRef)) {
                                    Toast.makeText(context, "Unable to open document.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onRemove = {
                                onSaveBird(bird.copy(documentPaths = bird.documentPaths - encoded))
                            }
                        )
                    }

                    if (data.canManageBirds) {
                        OutlinedButton(
                            onClick = { otherDocPicker.launch(arrayOf("*/*")) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ext.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("bird_add_document_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add document", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Public Code Section matching screenshot
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            modifier = Modifier.size(88.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (qrBitmap != null) {
                                    Image(
                                        bitmap = qrBitmap,
                                        contentDescription = "Public QR code",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(AviBirdVector, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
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
                                        Toast.makeText(context, "Copied public code: $resolvedPublicCode", Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = resolvedPublicCode,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy code",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Public page", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Anyone with the code or link can see this bird's details, family tree and breeding record (never your notes or contact details).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = bird.publicPageEnabled,
                            onCheckedChange = { isEnabled ->
                                onSaveBird(bird.copy(publicPageEnabled = isEnabled, publicCode = resolvedPublicCode))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("bird_public_page_switch")
                        )
                    }
                }
            }
        }

        // Bottom Actions: Delete Bird & Share
        if (data.canManageBirds) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.alert.copy(alpha = 0.08f),
                border = BorderStroke(0.75.dp, ext.alert.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onDeleteClick)
                    .testTag("delete_bird_button")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = ext.alert, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Delete bird", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = ext.alert)
                }
            }
        }

        Button(
            onClick = {
                val sendIntent = android.content.Intent().apply {
                    action = android.content.Intent.ACTION_SEND
                    putExtra(
                        android.content.Intent.EXTRA_TEXT,
                        "Check out bird ${bird.displayTitle()} (${bird.speciesName}) on AviBreed! Code: $resolvedPublicCode"
                    )
                    type = "text/plain"
                }
                context.startActivity(android.content.Intent.createChooser(sendIntent, "Share Bird"))
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("share_bird_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Share", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }

    if (showGeneticsCalcDialog) {
        GeneticsCalculatorDialog(
            currentBird = bird,
            partnerBird = partnerBird,
            partnerPair = partnerPair,
            allBirds = data.birds,
            onDismiss = { showGeneticsCalcDialog = false }
        )
    }
}

@Composable
private fun AdvancedDetailRow(label: String, value: String, subValue: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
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
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subValue.isNullOrBlank()) {
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActionChipButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val ext = LocalAviBreedColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ext.secondarySurface,
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DocumentItemPill(
    title: String,
    canRemove: Boolean,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.secondarySurface,
        border = BorderStroke(0.75.dp, ext.divider),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (canRemove) {
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun BirdPedigreeTree(
    bird: Bird,
    fatherBird: Bird?,
    motherBird: Bird?,
    fatherLabel: String,
    motherLabel: String,
    onFatherClick: () -> Unit,
    onMotherClick: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    val treeLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val fatherPhoto = remember(fatherBird, bird.customFields) {
            fatherBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { bird.customFields[KEY_FATHER_PHOTO].orEmpty() }
        }
        val motherPhoto = remember(motherBird, bird.customFields) {
            motherBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { bird.customFields[KEY_MOTHER_PHOTO].orEmpty() }
        }
        val hasFather = fatherBird != null || bird.fatherName.isNotBlank() || fatherPhoto.isNotBlank()
        val hasMother = motherBird != null || bird.motherName.isNotBlank() || motherPhoto.isNotBlank()

        // Parents Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Top
        ) {
            // Father node
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(onClick = onFatherClick)
                    .widthIn(max = 135.dp)
            ) {
                if (hasFather) {
                    PhotoThumbnail(
                        path = fatherPhoto,
                        contentDescription = fatherLabel,
                        size = 54.dp,
                        circle = true,
                        speciesName = fatherBird?.speciesName ?: bird.speciesName,
                        borderColor = SkyMaleBlue
                    )
                } else {
                    DashedCircularNode(
                        label = "Add father",
                        borderColor = SkyMaleBlue,
                        badgeColor = SkyMaleBlue
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (fatherBird == null && bird.fatherName.isNotBlank()) "Father · Custom" else "Father",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = fatherLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            // Mother node
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable(onClick = onMotherClick)
                    .widthIn(max = 135.dp)
            ) {
                if (hasMother) {
                    PhotoThumbnail(
                        path = motherPhoto,
                        contentDescription = motherLabel,
                        size = 54.dp,
                        circle = true,
                        speciesName = motherBird?.speciesName ?: bird.speciesName,
                        borderColor = FemalePurple
                    )
                } else {
                    DashedCircularNode(
                        label = "Add mother",
                        borderColor = FemalePurple,
                        badgeColor = FemalePurple
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (motherBird == null && bird.motherName.isNotBlank()) "Mother · Custom" else "Mother",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = motherLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Connecting Lines
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(30.dp)
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    // Horizontal bar across top half
                    drawLine(treeLineColor, Offset(w * 0.25f, 0f), Offset(w * 0.25f, h * 0.5f), strokeWidth = 2f)
                    drawLine(treeLineColor, Offset(w * 0.75f, 0f), Offset(w * 0.75f, h * 0.5f), strokeWidth = 2f)
                    drawLine(treeLineColor, Offset(w * 0.25f, h * 0.5f), Offset(w * 0.75f, h * 0.5f), strokeWidth = 2f)
                    // Downstem to current bird
                    drawLine(treeLineColor, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h), strokeWidth = 2f)
                }
        )

        // Current Bird node
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PhotoThumbnail(
                path = bird.photoPaths.firstOrNull().orEmpty(),
                contentDescription = bird.displayTitle(),
                size = 56.dp,
                circle = true,
                speciesName = bird.speciesName,
                borderColor = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = bird.displayTitle(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DashedCircularNode(
    label: String,
    borderColor: Color,
    badgeColor: Color,
) {
    val ext = LocalAviBreedColors.current
    Box(
        modifier = Modifier
            .size(54.dp)
            .drawBehind {
                val stroke = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
                drawCircle(color = borderColor, radius = (size.minDimension / 2f) - 1.dp.toPx(), style = stroke)
            }
            .background(ext.secondarySurface, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Add, contentDescription = label, tint = badgeColor, modifier = Modifier.size(22.dp))
    }
}

// ----------------------------------------------------------------------------
// ADVANCED EDIT BIRD SCREEN (Matches WhatsApp_Image_2026-12-05_at_4.11.42_PM_6a298aa1.jpeg)
// ----------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedEditBirdScreen(
    existing: Bird,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
    onSaveWithMate: ((Bird, Bird?) -> Unit)? = null,
) {
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    BackHandler { onDismiss() }

    val sortedSpecies = remember(data.species) {
        BirdCatalogHelpers.sortSpeciesMostCommonFirst(data.species)
    }
    val defaultSpecies = remember(sortedSpecies, existing.speciesId) {
        sortedSpecies.firstOrNull { it.id == existing.speciesId } ?: sortedSpecies.firstOrNull()
    }

    var birdCode by remember { mutableStateOf(existing.birdCode) }
    var name by remember { mutableStateOf(existing.name.ifBlank { existing.birdCode }) }
    var ringNumber by remember { mutableStateOf(existing.ringNumber) }
    var birthDate by remember { mutableStateOf(existing.birthDate) }
    var gender by remember { mutableStateOf(existing.gender.ifBlank { "Unknown" }) }
    var selectedSpeciesName by remember { mutableStateOf(existing.speciesName.ifBlank { defaultSpecies?.name.orEmpty() }) }
    var photoPaths by remember { mutableStateOf(existing.photoPaths) }

    // Status selection
    var selectedStatus by remember {
        mutableStateOf(
            when (existing.availabilityStatus) {
                "Deceased" -> "Dead"
                "Available" -> "Healthy & Active"
                else -> existing.availabilityStatus
            }
        )
    }

    val existingPartner = remember(existing.id, data.pairs, data.birds) {
        val activePair = data.pairs.firstOrNull { p ->
            p.status !in listOf("Separated", "Retired") &&
                (p.maleBirdId == existing.id || p.femaleBirdId == existing.id)
        }
        val mateId = when {
            activePair == null -> ""
            activePair.maleBirdId == existing.id -> activePair.femaleBirdId
            else -> activePair.maleBirdId
        }
        data.birds.firstOrNull { it.id == mateId }
    }
    var selectedMate by remember(existing.id) { mutableStateOf(existingPartner) }

    // Genetics: parsing Visual Genes and Split Genes into lists
    var visualGenes by remember {
        val raw = existing.mutation.trim()
        val list = if (raw.isNotBlank()) raw.split(" ").filter { it.isNotBlank() } else emptyList()
        mutableStateOf(list)
    }
    var splitGenes by remember {
        val raw = existing.splitFor.ifBlank { existing.customFields["Split for"].orEmpty() }.trim()
        val list = if (raw.isNotBlank()) raw.split(",").map { it.trim() }.filter { it.isNotBlank() } else emptyList()
        mutableStateOf(list)
    }

    // Inline dropdown expansion states (NO popups!)
    var isSpeciesExpanded by remember { mutableStateOf(false) }
    var isAddVisualExpanded by remember { mutableStateOf(false) }
    var isAddSplitExpanded by remember { mutableStateOf(false) }
    var geneSearchQuery by remember { mutableStateOf("") }
    var customVisualGeneInput by remember { mutableStateOf("") }
    var customSplitGeneInput by remember { mutableStateOf("") }

    val currentSpecies = remember(selectedSpeciesName, sortedSpecies) {
        sortedSpecies.firstOrNull { it.name == selectedSpeciesName } ?: defaultSpecies
    }

    val availableMutationOptions = remember(currentSpecies, selectedSpeciesName) {
        BirdCatalogHelpers.mutationsForSpecies(currentSpecies, selectedSpeciesName)
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val saved = PhotoStorageHelper.savePickedPhoto(context, uri)
            if (saved != null) {
                photoPaths = listOf(saved) + (photoPaths - saved)
            }
        }
    }

    val combinedVisualSentence = remember(visualGenes) {
        if (visualGenes.isEmpty()) "Normal" else visualGenes.joinToString(" ")
    }
    val combinedSplitSentence = remember(splitGenes) {
        splitGenes.joinToString(", ")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Custom Header matching Edit Bird screenshot (< Edit Bird)
        Surface(
            color = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("edit_bird_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Edit Bird",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Hero Photo Section
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(118.dp)
                            .clickable {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                    ) {
                        PhotoThumbnail(
                            path = photoPaths.firstOrNull().orEmpty(),
                            contentDescription = name,
                            size = 114.dp,
                            circle = true,
                            speciesName = selectedSpeciesName,
                            borderColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.CameraAlt,
                                contentDescription = "Pick photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ext.secondarySurface,
                        border = BorderStroke(0.75.dp, ext.divider),
                        modifier = Modifier.clickable {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Text("Change photo", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Bird Details Section (Name, Ring Number, Date of Birth)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bird details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("edit_bird_name_input")
                    )
                    OutlinedTextField(
                        value = ringNumber,
                        onValueChange = { ringNumber = it },
                        label = { Text("Ring Number") },
                        leadingIcon = { Icon(Icons.Rounded.Tag, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("edit_bird_ring_input")
                    )
                    DatePickerField(
                        label = "Date of Birth",
                        value = birthDate,
                        onDateSelected = { birthDate = it },
                        optional = true
                    )
                }
            }

            // Gender Section (3 equal cards: Male, Female with check badge, Other)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gender", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            Triple("Male", "♂ Male", SkyMaleBlue),
                            Triple("Female", "♀ Female", FemalePurple),
                            Triple("Unknown", "? Other", MaterialTheme.colorScheme.onSurfaceVariant)
                        ).forEach { (gKey, gLabel, gColor) ->
                            val isSelected = gender == gKey
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) gColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 0.75.dp,
                                    color = if (isSelected) gColor else ext.divider
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { gender = gKey }
                                    .testTag("edit_gender_$gKey")
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = when (gKey) {
                                                "Male" -> Icons.Rounded.Male
                                                "Female" -> Icons.Rounded.Female
                                                else -> Icons.Rounded.HelpOutline
                                            },
                                            contentDescription = null,
                                            tint = if (isSelected) gColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = when (gKey) {
                                                "Male" -> "Male"
                                                "Female" -> "Female"
                                                else -> "Other"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) gColor else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(end = 6.dp)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(gColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Status Section (Wrap pills: Healthy & Active, Paired, Dead, Sold, Gifted, Lost, Others)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Healthy & Active",
                            "Paired",
                            "Dead",
                            "Sold",
                            "Gifted",
                            "Lost",
                            "Others"
                        ).forEach { st ->
                            val isSelected = selectedStatus == st
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ext.divider
                                ),
                                modifier = Modifier
                                    .clickable { selectedStatus = st }
                                    .testTag("edit_status_$st")
                            ) {
                                Text(
                                    text = st,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = selectedStatus == "Paired") {
                        MateBirdPickerField(
                            currentBirdId = existing.id,
                            currentSpeciesId = currentSpecies?.id.orEmpty(),
                            currentSpeciesName = selectedSpeciesName,
                            currentGender = gender,
                            allBirds = data.birds,
                            selectedMate = selectedMate,
                            onSelectMate = { selectedMate = it }
                        )
                    }
                }
            }

            // Genetics Section with INLINE species picker and INLINE gene pickers
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Genetics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.75.dp, ext.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Selected species header (INLINE expandable, NO popups!)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.secondarySurface,
                                border = BorderStroke(0.75.dp, ext.divider),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isSpeciesExpanded = !isSpeciesExpanded }
                                    .testTag("inline_species_selector")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(AviBirdVector, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Selected species", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(selectedSpeciesName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    if (BirdCatalogHelpers.isMostCommonSpeciesName(selectedSpeciesName)) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            modifier = Modifier.padding(end = 6.dp)
                                        ) {
                                            Text(
                                                text = "Most Common",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isSpeciesExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            // INLINE species selection list
                            AnimatedVisibility(visible = isSpeciesExpanded) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(0.75.dp, ext.divider),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(8.dp).heightIn(max = 240.dp).verticalScroll(rememberScrollState())) {
                                        sortedSpecies.forEach { sp ->
                                            val isSel = sp.name == selectedSpeciesName
                                            val isCommon = BirdCatalogHelpers.isMostCommonSpeciesName(sp.name)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        if (isCommon) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable {
                                                        selectedSpeciesName = sp.name
                                                        isSpeciesExpanded = false
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = sp.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSel || isCommon) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSel || isCommon) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isCommon) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                                        modifier = Modifier.padding(end = 6.dp)
                                                    ) {
                                                        Text(
                                                            text = "MOST COMMON",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                if (isSel) {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            HorizontalDivider(color = ext.divider.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }

                            // Search bar: "Type genes or bird name..."
                            OutlinedTextField(
                                value = geneSearchQuery,
                                onValueChange = { geneSearchQuery = it },
                                placeholder = { Text("Type genes or bird name...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                trailingIcon = {
                                    if (geneSearchQuery.isNotBlank()) {
                                        IconButton(onClick = { geneSearchQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = AvibreedFieldShape,
                                colors = avibreedFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("gene_search_input")
                            )

                            // Combined live visual sentence box
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ext.secondarySurface.copy(alpha = 0.6f),
                                border = BorderStroke(0.75.dp, ext.divider),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = combinedVisualSentence,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }

                            // COLOURS YOU SEE
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "COLOURS YOU SEE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    visualGenes.forEach { gene ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(gene, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                                IconButton(
                                                    onClick = { visualGenes = visualGenes - gene },
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Close, contentDescription = "Remove $gene", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                        }
                                    }

                                    // Inline Add Visual Genes pill
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .clickable { isAddVisualExpanded = !isAddVisualExpanded }
                                            .testTag("inline_add_visual_genes_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                if (isAddVisualExpanded) Icons.Rounded.Close else Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                if (isAddVisualExpanded) "Close Picker" else "+ Add Visual Genes",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                // INLINE Visual Genes Options Expansion
                                AnimatedVisibility(visible = isAddVisualExpanded) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ext.secondarySurface,
                                        border = BorderStroke(0.75.dp, ext.divider),
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Tap to add visual gene:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            val filteredVisual = availableMutationOptions.filter {
                                                it !in visualGenes && (geneSearchQuery.isBlank() || it.contains(geneSearchQuery, ignoreCase = true))
                                            }
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                filteredVisual.take(28).forEach { opt ->
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = MaterialTheme.colorScheme.surface,
                                                        border = BorderStroke(0.75.dp, ext.divider),
                                                        modifier = Modifier.clickable {
                                                            visualGenes = (visualGenes + opt).distinct()
                                                        }
                                                    ) {
                                                        Text("+ $opt", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedTextField(
                                                    value = customVisualGeneInput,
                                                    onValueChange = { customVisualGeneInput = it },
                                                    placeholder = { Text("Custom visual gene") },
                                                    singleLine = true,
                                                    shape = AvibreedFieldShape,
                                                    colors = avibreedFieldColors(),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Button(
                                                    onClick = {
                                                        val clean = customVisualGeneInput.trim()
                                                        if (clean.isNotBlank()) {
                                                            visualGenes = (visualGenes + clean).distinct()
                                                            customVisualGeneInput = ""
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Add")
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // SPLITS
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "SPLITS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    splitGenes.forEach { gene ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                                            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(gene, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                                                IconButton(
                                                    onClick = { splitGenes = splitGenes - gene },
                                                    modifier = Modifier.size(20.dp)
                                                ) {
                                                    Icon(Icons.Rounded.Close, contentDescription = "Remove $gene", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(12.dp))
                                                }
                                            }
                                        }
                                    }

                                    // Inline Add Split Genes pill
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Transparent,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .clickable { isAddSplitExpanded = !isAddSplitExpanded }
                                            .testTag("inline_add_split_genes_btn")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                if (isAddSplitExpanded) Icons.Rounded.Close else Icons.Rounded.Add,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                if (isAddSplitExpanded) "Close Picker" else "+ Add Split Genes",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                }

                                // INLINE Split Genes Options Expansion
                                AnimatedVisibility(visible = isAddSplitExpanded) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ext.secondarySurface,
                                        border = BorderStroke(0.75.dp, ext.divider),
                                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Tap to add split carrier gene:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            val filteredSplit = availableMutationOptions.filter {
                                                it !in splitGenes && (geneSearchQuery.isBlank() || it.contains(geneSearchQuery, ignoreCase = true))
                                            }
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                filteredSplit.take(28).forEach { opt ->
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = MaterialTheme.colorScheme.surface,
                                                        border = BorderStroke(0.75.dp, ext.divider),
                                                        modifier = Modifier.clickable {
                                                            splitGenes = (splitGenes + opt).distinct()
                                                        }
                                                    ) {
                                                        Text("+ $opt", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                                    }
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedTextField(
                                                    value = customSplitGeneInput,
                                                    onValueChange = { customSplitGeneInput = it },
                                                    placeholder = { Text("Custom split gene") },
                                                    singleLine = true,
                                                    shape = AvibreedFieldShape,
                                                    colors = avibreedFieldColors(),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Button(
                                                    onClick = {
                                                        val clean = customSplitGeneInput.trim()
                                                        if (clean.isNotBlank()) {
                                                            splitGenes = (splitGenes + clean).distinct()
                                                            customSplitGeneInput = ""
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    Text("Add")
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

        // Bottom CTA: Gradient "Save changes ->" matching screenshot
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.75.dp, ext.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Button(
                    onClick = {
                        val finalStatus = when (selectedStatus) {
                            "Healthy & Active" -> "Available"
                            "Dead" -> "Deceased"
                            else -> selectedStatus
                        }
                        val sp = sortedSpecies.firstOrNull { it.name == selectedSpeciesName } ?: defaultSpecies
                        val updatedCustom = existing.customFields.toMutableMap()
                        if (combinedSplitSentence.isNotBlank()) {
                            updatedCustom["Split for"] = combinedSplitSentence.take(160)
                        } else {
                            updatedCustom.remove("Split for")
                        }

                        val updated = existing.copy(
                            birdCode = birdCode.trim().ifBlank { existing.birdCode },
                            name = name.trim().ifBlank { existing.birdCode },
                            ringNumber = ringNumber.trim(),
                            birthDate = birthDate.trim(),
                            gender = gender,
                            speciesId = sp?.id ?: existing.speciesId,
                            speciesName = sp?.name ?: selectedSpeciesName,
                            mutation = combinedVisualSentence.take(160),
                            splitFor = combinedSplitSentence.take(160),
                            availabilityStatus = finalStatus,
                            photoPaths = photoPaths,
                            customFields = updatedCustom
                        )
                        if (onSaveWithMate != null) {
                            onSaveWithMate(updated, if (finalStatus == "Paired") selectedMate else null)
                        } else {
                            onSave(updated)
                        }
                        onDismiss()
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_bird_changes_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(Modifier.width(24.dp))
                        Text("Save changes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------------------------------
// GENETICS CALCULATOR DIALOG
// ----------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneticsCalculatorDialog(
    currentBird: Bird,
    partnerBird: Bird? = null,
    partnerPair: BreedingPair? = null,
    allBirds: List<Bird> = emptyList(),
    onDismiss: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    var selectedMate by remember {
        mutableStateOf(partnerBird ?: allBirds.firstOrNull { it.id != currentBird.id && (currentBird.gender != "Male" || it.gender != "Male") })
    }

    val predictions = remember(currentBird, selectedMate) {
        val mate = selectedMate
        val male = if (currentBird.gender == "Male") currentBird else mate
        val female = if (currentBird.gender == "Female") currentBird else (if (male == currentBird) mate else currentBird)

        val maleVisual = male?.mutation.orEmpty().split(" ").filter { it.isNotBlank() }
        val femaleVisual = female?.mutation.orEmpty().split(" ").filter { it.isNotBlank() }
        val maleSplits = male?.splitFor.orEmpty().split(",").map { it.trim() }.filter { it.isNotBlank() }
        val femaleSplits = female?.splitFor.orEmpty().split(",").map { it.trim() }.filter { it.isNotBlank() }

        val sharedVisual = maleVisual.intersect(femaleVisual.toSet()).toList()
        val uniqueVisual = (maleVisual + femaleVisual).distinct()
        val allSplits = (maleSplits + femaleSplits).distinct()

        val list = mutableListOf<Triple<String, String, String>>()
        if (sharedVisual.isNotEmpty()) {
            list.add(
                Triple(
                    "100% Visual Homozygous",
                    sharedVisual.joinToString(" "),
                    "Both parents carry visual copies of these genes."
                )
            )
        }
        if (uniqueVisual.isNotEmpty() && uniqueVisual != sharedVisual) {
            list.add(
                Triple(
                    "50% Visual / Dominant Allele",
                    uniqueVisual.joinToString(" "),
                    "Offspring inheriting dominant or co-dominant traits from either parent."
                )
            )
        }
        if (allSplits.isNotEmpty()) {
            list.add(
                Triple(
                    "Carrier / Split Potential (50% - 100%)",
                    allSplits.joinToString(", "),
                    "Hidden carrier traits passed down to chicks from parent split factors."
                )
            )
        }
        if (list.isEmpty()) {
            list.add(
                Triple(
                    "100% Wild Type / Normal",
                    "Normal Grey / Wild type phenotype",
                    "No sex-linked or recessive mutations detected."
                )
            )
        }
        list
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Genetics Calculator", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Pair: ${currentBird.displayTitle()} (${currentBird.gender.ifBlank { "Unknown" }}) × ${selectedMate?.displayTitle() ?: "No mate selected"}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                if (allBirds.size > 1 && partnerBird == null) {
                    val mateOptions = allBirds.filter { it.id != currentBird.id }
                    if (mateOptions.isNotEmpty()) {
                        Text("Select Mate:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mateOptions.take(6).forEach { b ->
                                val isSelected = selectedMate?.id == b.id
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else ext.secondarySurface,
                                    border = BorderStroke(0.75.dp, if (isSelected) MaterialTheme.colorScheme.primary else ext.divider),
                                    modifier = Modifier.clickable { selectedMate = b }
                                ) {
                                    Text(
                                        text = b.displayTitle(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                predictions.forEach { (prob, pheno, note) ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.secondarySurface),
                        border = BorderStroke(0.75.dp, ext.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(prob, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text(pheno, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )
}
