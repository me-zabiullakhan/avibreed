package com.example.ui.birds

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Aviary
import com.example.data.model.AviaryShowcase
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Sale
import com.example.domain.BirdCatalogHelpers
import com.example.domain.BreedingAnalytics
import com.example.domain.PedigreeAnalyzer
import com.example.domain.PedigreeSummary
import com.example.ui.breeding.ConcentricRingsAvatar
import com.example.ui.components.AviBirdVector
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DatePickerField
import com.example.ui.components.DropdownSelector
import com.example.ui.components.FormDialog
import com.example.ui.components.FormSectionCard
import com.example.ui.components.HeaderCircleButton
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.avibreedFieldColors
import com.example.ui.theme.AmberGold
import com.example.ui.theme.FemalePurple
import com.example.ui.theme.FemalePurpleDark
import com.example.ui.theme.FemalePurpleTopGradientDark
import com.example.ui.theme.FemalePurpleTopGradientLight
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.MaleBlueTopGradientDark
import com.example.ui.theme.MaleBlueTopGradientLight
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.ui.theme.SkyMaleBlueDark
import com.example.ui.theme.isDarkTheme
import com.example.viewmodel.AviaryWorkspaceData

@Composable
fun BirdDetailScreen(
    birdId: String,
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveBird: (Bird) -> Unit,
    onSaveBirdWithMate: (Bird, Bird?) -> Unit = { b, _ -> onSaveBird(b) },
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
    onOpenGenetics: ((String) -> Unit)? = null,
    onOpenSmartMate: ((String) -> Unit)? = null,
    onOpenAiPhotoCheck: ((String) -> Unit)? = null,
) {
    val bird = data.birds.firstOrNull { it.id == birdId }
    val isDark = isDarkTheme()
    val ext = LocalAviBreedColors.current

    val isSimpleMode = data.userProfile?.experienceMode == "Simple"
    var showEdit by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showParentsDialog by remember { mutableStateOf(false) }
    var showPhotoGalleryDialog by remember { mutableStateOf(false) }
    var showTransferCageDialog by remember { mutableStateOf(false) }
    var showTransferAviaryDialog by remember { mutableStateOf(false) }
    var showTransferByCodeDialog by remember { mutableStateOf(false) }
    var showRecordSaleDialog by remember { mutableStateOf(false) }

    if (bird != null && showEdit && !isSimpleMode) {
        AdvancedEditBirdScreen(
            existing = bird,
            data = data,
            onDismiss = { showEdit = false },
            onSave = { updated ->
                onSaveBird(updated)
                showEdit = false
            },
            onSaveWithMate = { updated, mate ->
                onSaveBirdWithMate(updated, mate)
                showEdit = false
            }
        )
        return
    }

    val bgColor = MaterialTheme.colorScheme.background
    val genderTopGradientStops = remember(bird?.gender, isDark, bgColor) {
        when (bird?.gender) {
            "Female" -> (if (isDark) FemalePurpleTopGradientDark else FemalePurpleTopGradientLight) + bgColor
            "Male" -> (if (isDark) MaleBlueTopGradientDark else MaleBlueTopGradientLight) + bgColor
            else -> null
        }
    }

    AviBreedGradientBackground(
        modifier = Modifier.fillMaxSize(),
        customTopGradientStops = genderTopGradientStops
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                MinimalScreenHeader(
                    title = "Bird Details",
                    onBack = onBack,
                    rightActions = {
                        if (bird != null && data.canManageBirds) {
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

            val pedigree: PedigreeSummary = remember(bird, data.birds) { PedigreeAnalyzer.buildSummary(bird, data.birds) }
            val exactAge = remember(bird.birthDate, bird.estimatedAgeMonths) {
                BreedingAnalytics.formatExactAge(bird.birthDate, bird.estimatedAgeMonths)
            }
            val hatchedDisplay = remember(bird.birthDate) {
                if (bird.birthDate.isNotBlank()) BreedingAnalytics.formatBirthDateDisplay(bird.birthDate) else "Dec 05, 2025"
            }
            val outlineBorder = BorderStroke(0.75.dp, ext.divider)

            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        if (isSimpleMode) {
                            SimplifiedBirdDetailCard(
                                bird = bird,
                                data = data,
                                pedigree = pedigree,
                                exactAge = exactAge,
                                hatchedDisplay = hatchedDisplay,
                                isDark = isDark,
                                outlineBorder = outlineBorder,
                                onPhotoClick = { showPhotoGalleryDialog = true },
                                onEditClick = { showEdit = true },
                                onDeleteClick = { showDeleteConfirm = true },
                                onParentsClick = { showParentsDialog = true },
                                onSelectBird = onSelectBird
                            )
                        } else {
                            AdvancedBirdDetailContent(
                                bird = bird,
                                data = data,
                                onPhotoClick = { showPhotoGalleryDialog = true },
                                onEditClick = { showEdit = true },
                                onDeleteClick = { showDeleteConfirm = true },
                                onParentsClick = { showParentsDialog = true },
                                onSelectBird = onSelectBird,
                                onOpenPairDetail = onOpenPairDetail,
                                onSaveBird = onSaveBird,
                                onTransferCageClick = { showTransferCageDialog = true },
                                onTransferAviaryClick = { showTransferAviaryDialog = true },
                                onTransferByCodeClick = { showTransferByCodeDialog = true },
                                onRecordSaleClick = { showRecordSaleDialog = true },
                                onOpenGenetics = onOpenGenetics,
                                onOpenSmartMate = onOpenSmartMate,
                                onOpenAiPhotoCheck = onOpenAiPhotoCheck
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEdit && bird != null && isSimpleMode) {
        BirdFormDialog(
            title = "Edit Bird",
            existing = bird,
            data = data,
            onDismiss = { showEdit = false },
            onSave = { updated ->
                onSaveBird(updated)
                showEdit = false
            },
            onSaveWithMate = { updated, mate ->
                onSaveBirdWithMate(updated, mate)
                showEdit = false
            }
        )
    }

    val linkedPair = remember(bird?.id, data.pairs) {
        if (bird == null) null
        else data.pairs.firstOrNull { pair ->
            (pair.maleBirdId == bird.id || pair.femaleBirdId == bird.id) &&
                pair.status !in listOf("Separated", "Retired")
        }
    }

    if (showDeleteConfirm && bird != null) {
        if (linkedPair != null) {
            val pairMaleTitle = remember(linkedPair.maleBirdId, linkedPair.maleLabel, data.birds) {
                data.birds.firstOrNull { it.id == linkedPair.maleBirdId }?.displayTitle()
                    ?: linkedPair.maleLabel.ifBlank { "Male" }
            }
            val pairFemaleTitle = remember(linkedPair.femaleBirdId, linkedPair.femaleLabel, data.birds) {
                data.birds.firstOrNull { it.id == linkedPair.femaleBirdId }?.displayTitle()
                    ?: linkedPair.femaleLabel.ifBlank { "Female" }
            }
            InPairDeleteBlockedSheet(
                birdTitle = bird.displayTitle(),
                pairTitle = "$pairMaleTitle × $pairFemaleTitle",
                onOpenPair = {
                    showDeleteConfirm = false
                    onOpenPairDetail(linkedPair.id)
                },
                onDismiss = { showDeleteConfirm = false }
            )
        } else {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete bird?") },
                text = { Text("Are you sure you want to delete ${bird.displayTitle()}? This action cannot be undone.") },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteBird(bird)
                            showDeleteConfirm = false
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        modifier = Modifier.testTag("confirm_delete_button")
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("Cancel")
                    }
                }
            )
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

    if (showPhotoGalleryDialog && bird != null) {
        BirdPhotoGalleryDialog(
            bird = bird,
            canEdit = data.canManageBirds,
            onDismiss = { showPhotoGalleryDialog = false },
            onSave = { updated ->
                onSaveBird(updated)
            }
        )
    }

    if (showTransferCageDialog && bird != null) {
        var selectedCageNumber by remember { mutableStateOf(bird.cageLabel.ifBlank { data.cages.firstOrNull()?.cageNumber.orEmpty() }) }
        var transferDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var reason by remember { mutableStateOf("Cage reorganization") }
        FormDialog(
            title = "Transfer Cage",
            subtitle = bird.displayTitle(),
            onDismiss = { showTransferCageDialog = false },
            onSave = {
                val cage = data.cages.firstOrNull { it.cageNumber == selectedCageNumber }
                onTransferCage(bird, cage?.id.orEmpty(), cage?.cageNumber ?: selectedCageNumber, transferDate, reason.trim())
                showTransferCageDialog = false
            }
        ) {
            if (data.cages.isNotEmpty()) {
                DropdownSelector(
                    label = "Destination Cage",
                    selectedValue = selectedCageNumber.ifBlank { data.cages.first().cageNumber },
                    options = data.cages.map { it.cageNumber },
                    onSelect = { selectedCageNumber = it }
                )
            }
            DatePickerField(label = "Transfer Date", value = transferDate, onDateSelected = { transferDate = it })
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Transfer Reason") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showTransferAviaryDialog && bird != null) {
        var selectedAviaryName by remember { mutableStateOf(data.aviaries.firstOrNull { it.id != data.activeAviary?.id }?.name.orEmpty()) }
        var transferDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        var reason by remember { mutableStateOf("Flock relocation") }
        FormDialog(
            title = "Transfer to Aviary",
            subtitle = bird.displayTitle(),
            onDismiss = { showTransferAviaryDialog = false },
            saveEnabled = data.aviaries.size > 1 && selectedAviaryName.isNotBlank(),
            onSave = {
                val aviary = data.aviaries.firstOrNull { it.name == selectedAviaryName }
                if (aviary != null) {
                    onTransferAviary(bird, aviary, transferDate, reason.trim())
                }
                showTransferAviaryDialog = false
            }
        ) {
            val otherAviaries = data.aviaries.filter { it.id != data.activeAviary?.id }
            if (otherAviaries.isNotEmpty()) {
                DropdownSelector(
                    label = "Destination Aviary",
                    selectedValue = selectedAviaryName.ifBlank { otherAviaries.first().name },
                    options = otherAviaries.map { it.name },
                    onSelect = { selectedAviaryName = it }
                )
            } else {
                Text("No other aviaries found in your account.", style = MaterialTheme.typography.bodySmall)
            }
            DatePickerField(label = "Transfer Date", value = transferDate, onDateSelected = { transferDate = it })
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Transfer Reason") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showTransferByCodeDialog && bird != null) {
        var destinationCode by remember { mutableStateOf("") }
        var transferNotes by remember { mutableStateOf("Bird transfer") }
        FormDialog(
            title = "Transfer Bird by Code",
            subtitle = "Send ${bird.displayTitle()} to another breeder's aviary",
            onDismiss = { showTransferByCodeDialog = false },
            saveEnabled = destinationCode.trim().length >= 4,
            saveLabel = "Send Transfer",
            onSave = {
                onTransferByCode(bird, destinationCode.trim().uppercase(), transferNotes.trim())
                showTransferByCodeDialog = false
            }
        ) {
            OutlinedTextField(
                value = destinationCode,
                onValueChange = { destinationCode = it.uppercase() },
                label = { Text("Destination Aviary Code (e.g. AV-7K4M9Q) *") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("transfer_code_input")
            )
            OutlinedTextField(
                value = transferNotes,
                onValueChange = { transferNotes = it },
                label = { Text("Transfer Notes (Optional)") },
                minLines = 2,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showRecordSaleDialog && bird != null) {
        var customerName by remember { mutableStateOf("") }
        var customerPhone by remember { mutableStateOf("") }
        var salePriceStr by remember { mutableStateOf(bird.sellingPrice.takeIf { it > 0 }?.toInt()?.toString() ?: "0") }
        var saleDate by remember { mutableStateOf(BreedingAnalytics.todayIso()) }
        FormDialog(
            title = "Record Sale of ${bird.displayTitle()}",
            onDismiss = { showRecordSaleDialog = false },
            saveEnabled = customerName.isNotBlank() && (salePriceStr.toDoubleOrNull() ?: 0.0) >= 0.0,
            saveLabel = "Complete Sale",
            onSave = {
                val price = salePriceStr.toDoubleOrNull() ?: 0.0
                val sale = Sale(
                    invoiceNumber = "INV-${System.currentTimeMillis() % 100000}",
                    subjectType = "Bird",
                    subjectId = bird.id,
                    speciesName = bird.speciesName,
                    ringNumber = bird.ringNumber,
                    customerName = customerName.trim(),
                    notes = if (customerPhone.isNotBlank()) "Buyer Phone: ${customerPhone.trim()}" else "",
                    saleDate = saleDate,
                    sellingPrice = price,
                    amountPaid = price,
                    paymentStatus = "Paid"
                )
                onCompleteSale(sale, bird)
                showRecordSaleDialog = false
            }
        ) {
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer / Buyer Name *") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("sale_customer_input")
            )
            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text("Customer Mobile Number") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = salePriceStr,
                onValueChange = { salePriceStr = it },
                label = { Text("Sale Amount (${data.currencyCode}) *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("sale_price_input")
            )
            DatePickerField(label = "Sale Date", value = saleDate, onDateSelected = { saleDate = it })
        }
    }
}

@Composable
private fun SimplifiedDetailItemRow(icon: ImageVector, iconTint: Color, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = iconTint.copy(alpha = 0.15f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SimplifiedBirdDetailCard(
    bird: Bird,
    data: AviaryWorkspaceData,
    pedigree: PedigreeSummary,
    exactAge: String,
    hatchedDisplay: String,
    isDark: Boolean,
    outlineBorder: BorderStroke,
    onPhotoClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onParentsClick: () -> Unit,
    onSelectBird: (String) -> Unit
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = outlineBorder,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = ext.secondarySurface,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = bird.cageLabel.ifBlank { "Main Aviary" },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(14.dp))

            val femaleAccent = if (isDark) FemalePurpleDark else FemalePurple
            val maleAccent = if (isDark) SkyMaleBlueDark else SkyMaleBlue
            val heroBorder = when (bird.gender) {
                "Female" -> femaleAccent
                "Male" -> maleAccent
                else -> MaterialTheme.colorScheme.primary
            }
            Box(
                modifier = Modifier
                    .size(114.dp)
                    .clickable(onClick = onPhotoClick)
            ) {
                PhotoThumbnail(
                    path = bird.photoPaths.firstOrNull().orEmpty(),
                    contentDescription = bird.displayTitle(),
                    size = 110.dp,
                    circle = true,
                    speciesName = bird.speciesName,
                    borderColor = heroBorder,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Icon(imageVector = Icons.Rounded.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
            Spacer(Modifier.height(16.dp))

            SimplifiedDetailItemRow(
                icon = AviBirdVector,
                iconTint = MaterialTheme.colorScheme.primary,
                text = "${bird.displayTitle()}${if (bird.mutation.isNotBlank()) " - ${bird.mutation}" else ""}"
            )
            SimplifiedDetailItemRow(
                icon = if (bird.gender == "Female") Icons.Rounded.Female else Icons.Rounded.Male,
                iconTint = if (bird.gender == "Female") femaleAccent else maleAccent,
                text = bird.gender.ifBlank { "Unknown" }
            )
            SimplifiedDetailItemRow(
                icon = Icons.Rounded.WorkspacePremium,
                iconTint = AmberGold,
                text = "Ring: ${bird.ringNumber.ifBlank { "Not set" }}"
            )
            SimplifiedDetailItemRow(
                icon = Icons.Rounded.Tag,
                iconTint = MaterialTheme.colorScheme.secondary,
                text = "Bird ID: ${bird.birdCode.ifBlank { "Not set" }}"
            )
            SimplifiedDetailItemRow(
                icon = Icons.Rounded.CalendarMonth,
                iconTint = Color(0xFFEF4444),
                text = hatchedDisplay
            )
            SimplifiedDetailItemRow(
                icon = Icons.Rounded.Schedule,
                iconTint = femaleAccent,
                text = exactAge
            )
            SimplifiedDetailItemRow(
                icon = Icons.Rounded.Info,
                iconTint = maleAccent,
                text = if (bird.healthStatus == "Healthy" && bird.availabilityStatus in listOf("Available", "Paired")) "Healthy & Active" else "${bird.healthStatus} · ${bird.availabilityStatus}"
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Icon(imageVector = Icons.Rounded.ArrowDropDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            }
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "PARENTS DETAILS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (data.canManageBirds) {
                    Text(
                        "Edit",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable(onClick = onParentsClick).padding(4.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val sireTitle = pedigree.father?.displayTitle() ?: bird.fatherName.ifBlank { "Father not set" }
                val damTitle = pedigree.mother?.displayTitle() ?: bird.motherName.ifBlank { "Mother not set" }
                val sireSub = when {
                    pedigree.father != null -> "Father"
                    bird.fatherName.isNotBlank() -> "Father · Custom"
                    else -> "Father"
                }
                val damSub = when {
                    pedigree.mother != null -> "Mother"
                    bird.motherName.isNotBlank() -> "Mother · Custom"
                    else -> "Mother"
                }
                val sirePhoto = pedigree.father?.photoPaths?.firstOrNull().orEmpty().ifBlank { bird.customFields[KEY_FATHER_PHOTO].orEmpty() }
                val damPhoto = pedigree.mother?.photoPaths?.firstOrNull().orEmpty().ifBlank { bird.customFields[KEY_MOTHER_PHOTO].orEmpty() }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.secondarySurface,
                    modifier = Modifier.weight(1f).clickable {
                        if (pedigree.father != null) onSelectBird(pedigree.father.id)
                        else if (data.canManageBirds) onParentsClick()
                    }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhotoThumbnail(path = sirePhoto, contentDescription = "Father", size = 38.dp, circle = true, speciesName = pedigree.father?.speciesName ?: bird.speciesName, borderColor = SkyMaleBlue)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sireSub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(sireTitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.secondarySurface,
                    modifier = Modifier.weight(1f).clickable {
                        if (pedigree.mother != null) onSelectBird(pedigree.mother.id)
                        else if (data.canManageBirds) onParentsClick()
                    }
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhotoThumbnail(path = damPhoto, contentDescription = "Mother", size = 38.dp, circle = true, speciesName = pedigree.mother?.speciesName ?: bird.speciesName, borderColor = if (isDark) FemalePurpleDark else FemalePurple)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(damSub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(damTitle, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onEditClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("edit_bird_button")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Edit Bird", style = MaterialTheme.typography.labelLarge)
                }
                if (data.canManageBirds) {
                    Button(
                        onClick = onDeleteClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.alert, contentColor = Color.White),
                        modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp).testTag("delete_bird_button")
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Delete Bird", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InPairDeleteBlockedSheet(
    birdTitle: String,
    pairTitle: String,
    onOpenPair: () -> Unit,
    onDismiss: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    val isDark = isDarkTheme()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val badgeGradient = remember(isDark, ext) {
        if (isDark) {
            listOf(Color(0xFF6D28D9), Color(0xFF93186C))
        } else {
            listOf(Color(0xFF3F1D8C), Color(0xFF8B1663))
        }
    }
    val ringColor = if (isDark) Color(0xFFA78BFA) else Color(0xFF94A3B8)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("bird_in_pair_delete_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ConcentricRingsAvatar(
                statusColor = ringColor,
                size = 110.dp
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(badgeGradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "UNPAIR FIRST TO DELETE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "$birdTitle is in a pair",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "A bird in a pair cannot be deleted — the pair keeps its clutches and eggs. Unpair it first, then delete the bird.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(22.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.secondarySurface.copy(alpha = if (isDark) 0.55f else 0.42f),
                border = BorderStroke(1.dp, ext.divider),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenPair)
                    .testTag("in_pair_open_pair_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                (if (isDark) FemalePurpleDark else FemalePurple).copy(alpha = 0.14f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = if (isDark) FemalePurpleDark else FemalePurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pairTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Open the pair to unpair it",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Open pair",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("in_pair_sheet_close_btn")
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun BirdFormDialog(
    title: String,
    existing: Bird?,
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
    onSaveWithMate: ((Bird, Bird?) -> Unit)? = null,
) {
    BirdFormDialog(
        data = data,
        onDismiss = onDismiss,
        onSave = onSave,
        onSaveWithMate = onSaveWithMate,
        existing = existing,
        initial = existing,
        title = title
    )
}

private fun generateNextBirdCode(existingBirds: List<Bird>): String {
    val usedCodes = existingBirds.map { it.birdCode.trim().uppercase() }.toSet()
    var index = existingBirds.size + 1
    while ("B-$index" in usedCodes) {
        index++
    }
    return "B-$index"
}

@Composable
fun BirdFormDialog(
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onSave: (Bird) -> Unit,
    existing: Bird? = null,
    initial: Bird? = existing,
    title: String = if (existing != null || initial != null) "Edit Bird" else "Register New Bird",
    onSaveWithMate: ((Bird, Bird?) -> Unit)? = null,
) {
    val currentBird = existing ?: initial
    val sortedSpecies = remember(data.species) { BirdCatalogHelpers.sortSpeciesMostCommonFirst(data.species) }
    val defaultSpecies = sortedSpecies.firstOrNull { it.id == currentBird?.speciesId } ?: sortedSpecies.firstOrNull()
    val autoAssignedBirdCode = remember(currentBird?.id, data.birds) {
        currentBird?.birdCode?.takeIf { it.isNotBlank() } ?: generateNextBirdCode(data.birds)
    }
    var ringNumber by remember { mutableStateOf(currentBird?.ringNumber.orEmpty()) }
    var name by remember { mutableStateOf(currentBird?.name.orEmpty()) }
    var selectedSpeciesName by remember { mutableStateOf(currentBird?.speciesName ?: defaultSpecies?.name.orEmpty()) }
    val selectedSpecies = remember(selectedSpeciesName, sortedSpecies) {
        sortedSpecies.firstOrNull { it.name == selectedSpeciesName } ?: defaultSpecies
    }
    var mutation by remember { mutableStateOf(currentBird?.mutation.orEmpty()) }
    var variety by remember { mutableStateOf(currentBird?.variety.orEmpty()) }
    var gender by remember { mutableStateOf(currentBird?.gender ?: "Unknown") }
    var birthDate by remember { mutableStateOf(currentBird?.birthDate.orEmpty()) }
    var cageLabel by remember { mutableStateOf(currentBird?.cageLabel.orEmpty()) }
    var fatherId by remember { mutableStateOf(currentBird?.fatherId.orEmpty()) }
    var motherId by remember { mutableStateOf(currentBird?.motherId.orEmpty()) }
    var fatherName by remember { mutableStateOf(currentBird?.fatherName.orEmpty()) }
    var motherName by remember { mutableStateOf(currentBird?.motherName.orEmpty()) }
    var availabilityStatus by remember { mutableStateOf(currentBird?.availabilityStatus ?: "Available") }
    var healthStatus by remember { mutableStateOf(currentBird?.healthStatus ?: "Healthy") }
    var sellingPriceStr by remember { mutableStateOf(if ((currentBird?.sellingPrice ?: 0.0) > 0.0) currentBird?.sellingPrice?.toInt().toString() else "") }
    var notes by remember { mutableStateOf(currentBird?.notes.orEmpty()) }
    var photos by remember { mutableStateOf(currentBird?.photoPaths ?: emptyList()) }

    val existingPartner = remember(currentBird?.id, data.pairs, data.birds) {
        val bid = currentBird?.id.orEmpty()
        if (bid.isBlank()) null
        else {
            val activePair = data.pairs.firstOrNull { p ->
                p.status !in listOf("Separated", "Retired") && (p.maleBirdId == bid || p.femaleBirdId == bid)
            }
            val mateId = when {
                activePair == null -> ""
                activePair.maleBirdId == bid -> activePair.femaleBirdId
                else -> activePair.maleBirdId
            }
            data.birds.firstOrNull { it.id == mateId }
        }
    }
    var selectedMate by remember(currentBird?.id) { mutableStateOf(existingPartner) }

    val fatherCandidates = remember(data.birds, currentBird?.id) {
        data.birds.filter { it.id != currentBird?.id && it.gender in listOf("Male", "Unknown") }
            .sortedBy { if (it.gender == "Male") 0 else 1 }
    }
    val motherCandidates = remember(data.birds, currentBird?.id) {
        data.birds.filter { it.id != currentBird?.id && it.gender in listOf("Female", "Unknown") }
            .sortedBy { if (it.gender == "Female") 0 else 1 }
    }

    FormDialog(
        title = title,
        onDismiss = onDismiss,
        saveEnabled = selectedSpeciesName.isNotBlank(),
        onSave = {
            val sp = selectedSpecies
            val cage = data.cages.firstOrNull { it.cageNumber == cageLabel }
            val price = sellingPriceStr.toDoubleOrNull() ?: 0.0
            val matchedFather = fatherCandidates.firstOrNull { it.id == fatherId }
            val matchedMother = motherCandidates.firstOrNull { it.id == motherId }
            val resolvedFatherName = fatherName.trim().ifBlank { matchedFather?.displayTitle().orEmpty() }
            val resolvedMotherName = motherName.trim().ifBlank { matchedMother?.displayTitle().orEmpty() }
            val finalFatherId = if (matchedFather != null && (fatherName.isBlank() || fatherName.trim() == matchedFather.displayTitle())) fatherId else ""
            val finalMotherId = if (matchedMother != null && (motherName.isBlank() || motherName.trim() == matchedMother.displayTitle())) motherId else ""
            val updated = (currentBird ?: Bird()).copy(
                birdCode = autoAssignedBirdCode,
                ringNumber = ringNumber.trim(),
                name = name.trim(),
                speciesId = sp?.id.orEmpty(),
                speciesName = sp?.name ?: selectedSpeciesName,
                mutation = mutation.trim(),
                variety = variety.trim(),
                gender = gender,
                birthDate = birthDate,
                cageId = if (cageLabel.isBlank()) "" else (cage?.id ?: currentBird?.cageId.orEmpty()),
                cageLabel = cage?.cageNumber ?: cageLabel,
                fatherId = finalFatherId,
                motherId = finalMotherId,
                fatherName = resolvedFatherName,
                motherName = resolvedMotherName,
                availabilityStatus = availabilityStatus,
                healthStatus = healthStatus,
                sellingPrice = price,
                notes = notes.trim(),
                photoPaths = photos
            )
            if (onSaveWithMate != null) {
                onSaveWithMate(updated, if (availabilityStatus == "Paired") selectedMate else null)
            } else {
                onSave(updated)
            }
        }
    ) {
        FormSectionCard(
            title = "Main Details",
            subtitle = "Species, ring number, name, gender, mutation & status",
            icon = AviBirdVector,
            accentColor = MaterialTheme.colorScheme.primary
        ) {
            if (sortedSpecies.isNotEmpty()) {
                SpeciesSelectorField(
                    species = sortedSpecies,
                    selectedSpeciesName = selectedSpeciesName,
                    onSelect = { sp ->
                        selectedSpeciesName = sp.name
                    }
                )
            }
            OutlinedTextField(
                value = ringNumber,
                onValueChange = { ringNumber = it },
                label = { Text("Ring / Band Number") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_ring_input")
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Bird Name (Optional)") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_name_input")
            )
            DropdownSelector(
                label = "Gender",
                selectedValue = gender,
                options = listOf("Unknown", "Male", "Female"),
                onSelect = { gender = it }
            )
            MutationDropdownField(
                species = selectedSpecies,
                speciesName = selectedSpeciesName,
                mutation = mutation,
                onMutationChange = { mutation = it }
            )
            DropdownSelector(
                label = "Status",
                selectedValue = availabilityStatus,
                options = listOf("Available", "Reserved", "Paired", "Sold", "Deceased", "Retired"),
                onSelect = { availabilityStatus = it }
            )
            AnimatedVisibility(visible = availabilityStatus == "Paired") {
                MateBirdPickerField(
                    currentBirdId = currentBird?.id.orEmpty(),
                    currentSpeciesId = selectedSpecies?.id.orEmpty(),
                    currentSpeciesName = selectedSpeciesName,
                    currentGender = gender,
                    allBirds = data.birds,
                    selectedMate = selectedMate,
                    onSelectMate = { selectedMate = it }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "OPTIONAL DETAILS",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        }

        FormSectionCard(
            title = "Optional Details",
            subtitle = "Hatch date, cage, parents, health, price, notes & photos",
            icon = Icons.Rounded.Tune,
            accentColor = SkyMaleBlue
        ) {
            DatePickerField(
                label = "Hatch / Birth Date",
                value = birthDate,
                onDateSelected = { birthDate = it },
                optional = true
            )
            if (data.cages.isNotEmpty()) {
                val cageOptions = listOf("Unassigned") + data.cages.map { it.cageNumber }
                DropdownSelector(
                    label = "Cage / Enclosure",
                    selectedValue = cageLabel.ifBlank { "Unassigned" },
                    options = cageOptions,
                    onSelect = { cageLabel = if (it == "Unassigned") "" else it }
                )
            }
            if (fatherCandidates.isNotEmpty()) {
                val selectedFatherLabel = fatherCandidates.firstOrNull { it.id == fatherId }?.displayTitle() ?: "Custom / None"
                DropdownSelector(
                    label = "Father (Aviary or Custom)",
                    selectedValue = selectedFatherLabel,
                    options = listOf("Custom / None") + fatherCandidates.map { it.displayTitle() },
                    onSelect = { sel ->
                        val picked = fatherCandidates.firstOrNull { it.displayTitle() == sel }
                        fatherId = picked?.id.orEmpty()
                        if (picked != null) fatherName = picked.displayTitle()
                        else if (sel == "Custom / None") fatherName = ""
                    }
                )
            }
            OutlinedTextField(
                value = fatherName,
                onValueChange = { input ->
                    fatherName = input
                    val matchedTitle = fatherCandidates.firstOrNull { it.id == fatherId }?.displayTitle()
                    if (fatherId.isNotBlank() && input.trim() != matchedTitle) {
                        fatherId = ""
                    }
                },
                label = { Text("Father Name / Ring (Optional)") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_father_name_input")
            )
            if (motherCandidates.isNotEmpty()) {
                val selectedMotherLabel = motherCandidates.firstOrNull { it.id == motherId }?.displayTitle() ?: "Custom / None"
                DropdownSelector(
                    label = "Mother (Aviary or Custom)",
                    selectedValue = selectedMotherLabel,
                    options = listOf("Custom / None") + motherCandidates.map { it.displayTitle() },
                    onSelect = { sel ->
                        val picked = motherCandidates.firstOrNull { it.displayTitle() == sel }
                        motherId = picked?.id.orEmpty()
                        if (picked != null) motherName = picked.displayTitle()
                        else if (sel == "Custom / None") motherName = ""
                    }
                )
            }
            OutlinedTextField(
                value = motherName,
                onValueChange = { input ->
                    motherName = input
                    val matchedTitle = motherCandidates.firstOrNull { it.id == motherId }?.displayTitle()
                    if (motherId.isNotBlank() && input.trim() != matchedTitle) {
                        motherId = ""
                    }
                },
                label = { Text("Mother Name / Ring (Optional)") },
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_mother_name_input")
            )
            DropdownSelector(
                label = "Health",
                selectedValue = healthStatus,
                options = listOf("Healthy", "Observation", "Sick", "Moulting", "Quarantine"),
                onSelect = { healthStatus = it }
            )
            OutlinedTextField(
                value = sellingPriceStr,
                onValueChange = { sellingPriceStr = it },
                label = { Text("Selling Price (${data.currencyCode})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_price_input")
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes & Pedigree Remarks") },
                minLines = 3,
                shape = AvibreedFieldShape,
                colors = avibreedFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("bird_notes_input")
            )
            PhotoPickerRow(
                photoPaths = photos,
                label = "Bird Photos",
                onAddPhoto = { p -> photos = (photos + p).distinct() },
                onRemovePhoto = { p -> photos = photos - p }
            )
        }
    }
}

@Composable
fun BulkBirdRegistrationDialog(
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onBulkSave: (List<Bird>) -> Unit
) = BulkRegisterBirds(data, onDismiss, onBulkSave)

@Composable
fun BulkRegisterBirds(
    data: AviaryWorkspaceData,
    onDismiss: () -> Unit,
    onBulkSave: (List<Bird>) -> Unit
) {
    val sortedSpecies = remember(data.species) { BirdCatalogHelpers.sortSpeciesMostCommonFirst(data.species) }
    var speciesName by remember { mutableStateOf(sortedSpecies.firstOrNull()?.name.orEmpty()) }
    val selectedSpecies = remember(speciesName, sortedSpecies) {
        sortedSpecies.firstOrNull { it.name == speciesName }
    }
    var prefix by remember { mutableStateOf("B") }
    var countStr by remember { mutableStateOf("5") }
    var gender by remember { mutableStateOf("Unknown") }
    var mutation by remember { mutableStateOf("") }
    var cageLabel by remember { mutableStateOf("") }

    FormDialog(
        title = "Bulk Register Birds",
        onDismiss = onDismiss,
        saveEnabled = sortedSpecies.isNotEmpty() && (countStr.toIntOrNull() ?: 0) in 1..50,
        onSave = {
            val sp = selectedSpecies ?: return@FormDialog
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
        if (sortedSpecies.isNotEmpty()) {
            SpeciesSelectorField(
                species = sortedSpecies,
                selectedSpeciesName = speciesName,
                onSelect = { speciesName = it.name }
            )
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
        MutationDropdownField(
            species = selectedSpecies,
            speciesName = speciesName,
            mutation = mutation,
            onMutationChange = { mutation = it }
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
