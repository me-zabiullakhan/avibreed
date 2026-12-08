package com.example.ui.more

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AviaryShowcase
import com.example.domain.BreedingAnalytics
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.BirdProfilePlaceholder
import com.example.ui.components.DropdownSelector
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PhotoThumbnail
import com.example.ui.components.PillTone
import com.example.ui.components.SearchFilterBar
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.dashboard.AccentSectionHeader
import com.example.ui.theme.LocalAviBreedColors
import com.example.ui.theme.PinkFemaleRose
import com.example.ui.theme.SkyMaleBlue
import com.example.util.PhotoStorageHelper
import com.example.viewmodel.AviaryWorkspaceData

private data class ShowcaseCandidate(
    val refId: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val speciesName: String,
    val photoPath: String,
    val defaultPrice: Double,
)

private data class ShowcaseVisibilityConfig(
    val showPhotos: Boolean = true,
    val showSpeciesMutation: Boolean = true,
    val showGender: Boolean = true,
    val showAge: Boolean = true,
    val showCagePair: Boolean = true,
    val showPrice: Boolean = true,
    val showRingNumber: Boolean = false,
    val showParents: Boolean = false,
    val showHealthStatus: Boolean = false,
    val showDnaInfo: Boolean = false,
    val showContactPhone: Boolean = true,
    val showContactEmail: Boolean = false,
)

private fun inferVisibilityConfig(existing: AviaryShowcase?): ShowcaseVisibilityConfig {
    if (existing == null || existing.items.isEmpty()) {
        return ShowcaseVisibilityConfig(
            showContactPhone = existing?.contactPhone?.isNotBlank() ?: true,
            showContactEmail = existing?.contactEmail?.isNotBlank() ?: false
        )
    }
    val flags = existing.items.firstOrNull()?.get("visibleFields").orEmpty().split(",").toSet()
    if (flags.any { it.isNotBlank() }) {
        return ShowcaseVisibilityConfig(
            showPhotos = "photos" in flags,
            showSpeciesMutation = "species" in flags,
            showGender = "gender" in flags,
            showAge = "age" in flags,
            showCagePair = "cage" in flags,
            showPrice = "price" in flags,
            showRingNumber = "ring" in flags,
            showParents = "parents" in flags,
            showHealthStatus = "health" in flags,
            showDnaInfo = "dna" in flags,
            showContactPhone = existing.contactPhone.isNotBlank(),
            showContactEmail = existing.contactEmail.isNotBlank()
        )
    }
    return ShowcaseVisibilityConfig(
        showContactPhone = existing.contactPhone.isNotBlank(),
        showContactEmail = existing.contactEmail.isNotBlank()
    )
}

private fun ShowcaseVisibilityConfig.toFlagsString(): String = buildList {
    if (showPhotos) add("photos")
    if (showSpeciesMutation) add("species")
    if (showGender) add("gender")
    if (showAge) add("age")
    if (showCagePair) add("cage")
    if (showPrice) add("price")
    if (showRingNumber) add("ring")
    if (showParents) add("parents")
    if (showHealthStatus) add("health")
    if (showDnaInfo) add("dna")
}.joinToString(",")

@Composable
fun ShowcaseScreen(
    data: AviaryWorkspaceData,
    onBack: () -> Unit,
    onSaveShowcase: (AviaryShowcase) -> Unit,
    onLookupPrivateShowcase: (String, String, (Result<AviaryShowcase>) -> Unit) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val aviary = data.activeAviary
    val existing = data.myShowcase

    var visibility by remember(existing) { mutableStateOf(existing?.visibility ?: "Off") }
    var accessCode by remember(existing) {
        mutableStateOf(existing?.privateAccessCode?.ifBlank { "AVI123" } ?: "AVI123")
    }
    var allowedCodes by remember(existing) { mutableStateOf(existing?.allowedAviaryCodes.orEmpty()) }
    var targetCodeInput by remember { mutableStateOf("") }
    var contactName by remember(existing, data.userProfile) {
        mutableStateOf(existing?.contactName?.ifBlank { data.userProfile?.displayName.orEmpty() } ?: data.userProfile?.displayName.orEmpty())
    }
    var contactPhone by remember(existing, aviary, data.userProfile) {
        mutableStateOf(
            existing?.contactPhone?.ifBlank { aviary?.contactPhone?.ifBlank { data.userProfile?.phoneNumber.orEmpty() }.orEmpty() }
                ?: aviary?.contactPhone.orEmpty()
        )
    }
    var contactEmail by remember(existing, aviary, data.userProfile) {
        mutableStateOf(
            existing?.contactEmail?.ifBlank { aviary?.contactEmail?.ifBlank { data.userProfile?.email.orEmpty() }.orEmpty() }
                ?: aviary?.contactEmail.orEmpty()
        )
    }
    var cityLocation by remember(existing, aviary) {
        mutableStateOf(existing?.cityLocation?.ifBlank { aviary?.address.orEmpty() } ?: aviary?.address.orEmpty())
    }
    var headline by remember(existing) { mutableStateOf(existing?.headline.orEmpty()) }
    var bio by remember(existing) { mutableStateOf(existing?.bio.orEmpty()) }

    var privacyConfig by remember(existing) { mutableStateOf(inferVisibilityConfig(existing)) }

    var selectedItemsMap by remember(existing) {
        mutableStateOf(
            existing?.items?.associateBy { "${it["type"]}:${it["refId"]}" } ?: emptyMap()
        )
    }

    val candidates = remember(data.birds, data.pairs) {
        buildList {
            data.birds.filter { !it.archived && it.availabilityStatus !in listOf("Deceased", "Sold") }.forEach { b ->
                add(
                    ShowcaseCandidate(
                        refId = b.id,
                        type = "Bird",
                        title = b.displayTitle(),
                        subtitle = "${b.speciesName} ${b.mutation}".trim(),
                        speciesName = b.speciesName,
                        photoPath = b.photoPaths.firstOrNull().orEmpty(),
                        defaultPrice = b.sellingPrice
                    )
                )
            }
            data.pairs.filter { it.status !in listOf("Retired", "Separated") }.forEach { p ->
                val matePhoto = data.birds.firstOrNull { it.id == p.maleBirdId }?.photoPaths?.firstOrNull().orEmpty()
                    .ifBlank { data.birds.firstOrNull { it.id == p.femaleBirdId }?.photoPaths?.firstOrNull().orEmpty() }
                    .ifBlank { p.photoPath }
                add(
                    ShowcaseCandidate(
                        refId = p.id,
                        type = "Pair",
                        title = "${p.pairCode} (${p.speciesName})",
                        subtitle = "${p.maleLabel} × ${p.femaleLabel}",
                        speciesName = p.speciesName,
                        photoPath = matePhoto,
                        defaultPrice = 0.0
                    )
                )
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var showPrivateLookup by remember { mutableStateOf(false) }
    var activeViewedShowcase by remember { mutableStateOf<AviaryShowcase?>(null) }
    var activeViewedItem by remember { mutableStateOf<Pair<AviaryShowcase, Map<String, String>>?>(null) }

    fun buildSanitizedShowcaseItems(): List<Map<String, String>> {
        val flagsStr = privacyConfig.toFlagsString()
        return selectedItemsMap.values.map { raw ->
            val type = raw["type"] ?: "Bird"
            val refId = raw["refId"].orEmpty()
            val tag = raw["tag"] ?: "For Showcase"
            val note = raw["note"].orEmpty().trim()
            val customPrice = raw["price"].orEmpty().trim()
            val map = linkedMapOf<String, String>(
                "refId" to refId,
                "type" to type,
                "tag" to tag,
                "visibleFields" to flagsStr
            )
            if (note.isNotBlank()) map["note"] = note

            if (type == "Bird") {
                val bird = data.birds.firstOrNull { it.id == refId }
                if (bird != null) {
                    val safeTitle = when {
                        bird.name.isNotBlank() -> bird.name
                        privacyConfig.showRingNumber && bird.ringNumber.isNotBlank() -> "#${bird.ringNumber}"
                        else -> "${bird.speciesName} ${bird.mutation}".trim().ifBlank { "Showcase Bird" }
                    }
                    map["title"] = safeTitle
                    if (privacyConfig.showSpeciesMutation) {
                        map["species"] = bird.speciesName
                        if (bird.mutation.isNotBlank()) map["mutation"] = bird.mutation
                        if (bird.variety.isNotBlank()) map["variety"] = bird.variety
                    } else {
                        map["species"] = bird.speciesName
                    }
                    if (privacyConfig.showPhotos && bird.photoPaths.isNotEmpty()) {
                        val thumb = PhotoStorageHelper.encodeThumbnailBase64(bird.photoPaths.first(), maxDim = 220, maxBytes = 10_000)
                        if (thumb.isNotBlank()) map["photoThumb"] = thumb
                    }
                    if (privacyConfig.showGender) map["gender"] = bird.gender
                    if (privacyConfig.showAge) {
                        map["ageText"] = BreedingAnalytics.formatShortAge(bird.birthDate, bird.estimatedAgeMonths)
                        if (bird.birthDate.isNotBlank()) map["birthDate"] = bird.birthDate
                    }
                    if (privacyConfig.showCagePair) {
                        if (bird.cageLabel.isNotBlank()) map["cageLabel"] = bird.cageLabel
                        map["availabilityStatus"] = bird.availabilityStatus
                        val pair = data.pairs.firstOrNull { it.maleBirdId == bird.id || it.femaleBirdId == bird.id }
                        if (pair != null) {
                            val partnerLabel = if (pair.maleBirdId == bird.id) pair.femaleLabel else pair.maleLabel
                            map["pairInfo"] = "${pair.pairCode} · Partner: $partnerLabel"
                        }
                    }
                    if (privacyConfig.showPrice && customPrice.isNotBlank()) {
                        map["price"] = customPrice
                        map["currency"] = data.currencyCode
                    }
                    if (privacyConfig.showRingNumber) {
                        if (bird.ringNumber.isNotBlank()) map["ringNumber"] = bird.ringNumber
                        if (bird.birdCode.isNotBlank()) map["birdCode"] = bird.birdCode
                    }
                    if (privacyConfig.showParents) {
                        val sire = data.birds.firstOrNull { it.id == bird.fatherId }
                        val dam = data.birds.firstOrNull { it.id == bird.motherId }
                        val fLabel = sire?.displayTitle()?.takeIf { it.isNotBlank() } ?: bird.fatherName
                        val mLabel = dam?.displayTitle()?.takeIf { it.isNotBlank() } ?: bird.motherName
                        if (fLabel.isNotBlank()) map["fatherLabel"] = fLabel
                        if (mLabel.isNotBlank()) map["motherLabel"] = mLabel
                    }
                    if (privacyConfig.showHealthStatus && bird.healthStatus.isNotBlank()) {
                        map["healthStatus"] = bird.healthStatus
                    }
                    if (privacyConfig.showDnaInfo && (bird.dnaReportLabel.isNotBlank() || bird.dnaReportPath.isNotBlank())) {
                        map["dnaVerified"] = bird.dnaReportLabel.ifBlank { "DNA Tested (${bird.gender})" }
                    }
                } else {
                    map["title"] = raw["title"].orEmpty()
                    map["species"] = raw["species"].orEmpty()
                    if (privacyConfig.showPrice && customPrice.isNotBlank()) map["price"] = customPrice
                }
            } else {
                val pair = data.pairs.firstOrNull { it.id == refId }
                if (pair != null) {
                    val maleBird = data.birds.firstOrNull { it.id == pair.maleBirdId }
                    val femaleBird = data.birds.firstOrNull { it.id == pair.femaleBirdId }
                    map["title"] = "${pair.pairCode} (${pair.speciesName})"
                    map["species"] = pair.speciesName
                    if (privacyConfig.showSpeciesMutation) {
                        val muts = listOfNotNull(maleBird?.mutation?.takeIf { it.isNotBlank() }, femaleBird?.mutation?.takeIf { it.isNotBlank() }).distinct().joinToString(" × ")
                        if (muts.isNotBlank()) map["mutation"] = muts
                    }
                    if (privacyConfig.showPhotos) {
                        val mPath = maleBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { pair.photoPath }
                        val fPath = femaleBird?.photoPaths?.firstOrNull().orEmpty().ifBlank { pair.photoPath }
                        val mThumb = if (mPath.isNotBlank()) PhotoStorageHelper.encodeThumbnailBase64(mPath, maxDim = 200, maxBytes = 8_000) else ""
                        val fThumb = if (fPath.isNotBlank()) PhotoStorageHelper.encodeThumbnailBase64(fPath, maxDim = 200, maxBytes = 8_000) else ""
                        if (mThumb.isNotBlank()) map["malePhotoThumb"] = mThumb
                        if (fThumb.isNotBlank()) map["femalePhotoThumb"] = fThumb
                        val hero = mThumb.ifBlank { fThumb }
                        if (hero.isNotBlank()) map["photoThumb"] = hero
                    }
                    if (privacyConfig.showCagePair) {
                        map["maleLabel"] = pair.maleLabel
                        map["femaleLabel"] = pair.femaleLabel
                        map["pairStatus"] = pair.status
                        if (pair.cageLabel.isNotBlank()) map["cageLabel"] = pair.cageLabel
                        if (pair.seasonLabel.isNotBlank()) map["seasonLabel"] = pair.seasonLabel
                        val pairClutches = data.clutches.filter { it.pairId == pair.id }
                        val pairEggs = data.eggs.filter { it.pairId == pair.id }
                        val pairChicks = data.chicks.filter { it.pairId == pair.id }
                        map["clutchesCount"] = pairClutches.size.toString()
                        map["eggsLaid"] = pairEggs.size.toString()
                        map["hatchedCount"] = pairEggs.count { it.status == "Hatched" }.toString()
                        map["chicksCount"] = pairChicks.size.toString()
                    }
                    if (privacyConfig.showRingNumber) {
                        if (maleBird?.ringNumber?.isNotBlank() == true) map["maleRing"] = maleBird.ringNumber
                        if (femaleBird?.ringNumber?.isNotBlank() == true) map["femaleRing"] = femaleBird.ringNumber
                    }
                    if (privacyConfig.showPrice && customPrice.isNotBlank()) {
                        map["price"] = customPrice
                        map["currency"] = data.currencyCode
                    }
                    if (privacyConfig.showDnaInfo) {
                        val dnaPairs = listOfNotNull(
                            maleBird?.takeIf { it.dnaReportLabel.isNotBlank() || it.dnaReportPath.isNotBlank() }?.let { "Male: DNA Tested" },
                            femaleBird?.takeIf { it.dnaReportLabel.isNotBlank() || it.dnaReportPath.isNotBlank() }?.let { "Female: DNA Tested" }
                        ).joinToString(" · ")
                        if (dnaPairs.isNotBlank()) map["dnaVerified"] = dnaPairs
                    }
                } else {
                    map["title"] = raw["title"].orEmpty()
                    map["species"] = raw["species"].orEmpty()
                    if (privacyConfig.showPrice && customPrice.isNotBlank()) map["price"] = customPrice
                }
            }
            map
        }
    }

    val ext = LocalAviBreedColors.current

    AviBreedGradientBackground(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
            ) {
                MinimalScreenHeader(title = "Aviary Showcase", onBack = onBack)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val mineSelected = selectedTab == 0
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (mineSelected) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.22f),
                        border = if (mineSelected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.36f)),
                        shadowElevation = if (mineSelected) 2.dp else 0.dp,
                        modifier = Modifier
                            .clickable { selectedTab = 0 }
                            .testTag("showcase_tab_mine")
                    ) {
                        Text(
                            text = "My Showcase",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (mineSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (mineSelected) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                    val exploreSelected = selectedTab == 1
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (exploreSelected) MaterialTheme.colorScheme.surface else Color.White.copy(alpha = 0.22f),
                        border = if (exploreSelected) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.36f)),
                        shadowElevation = if (exploreSelected) 2.dp else 0.dp,
                        modifier = Modifier
                            .clickable { selectedTab = 1 }
                            .testTag("showcase_tab_explore")
                    ) {
                        Text(
                            text = "Explore (${data.publicShowcases.size + data.sharedShowcases.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (exploreSelected) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (exploreSelected) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                        )
                    }
                }

                if (selectedTab == 0) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Sharing Visibility", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        listOf(
                                            Triple("Off", Icons.Rounded.VisibilityOff, "Hidden"),
                                            Triple("Private", Icons.Rounded.Key, "By ID & Code"),
                                            Triple("Public", Icons.Rounded.Public, "In Explore")
                                        ).forEach { (mode, icon, sub) ->
                                            val selected = visibility == mode
                                            Card(
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (selected) ext.secondarySurface else MaterialTheme.colorScheme.surface
                                                ),
                                                border = BorderStroke(if (selected) 1.5.dp else 0.75.dp, if (selected) MaterialTheme.colorScheme.primary else ext.divider),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { visibility = mode }
                                                    .testTag("showcase_visibility_${mode.lowercase()}")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Icon(icon, contentDescription = null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(mode, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                    Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }

                                    if (aviary != null) {
                                        if (aviary.aviaryCode.isNotBlank()) {
                                            Surface(
                                                color = ext.secondarySurface,
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(0.75.dp, ext.divider),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text("My Aviary Code (Share for transfers & private showcases)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                        Text(aviary.aviaryCode, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                    }
                                                    IconButton(onClick = { clipboard.setText(AnnotatedString(aviary.aviaryCode)) }) {
                                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Aviary Code")
                                                    }
                                                }
                                            }
                                        }
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Showcase ID (Alternative lookup ID)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(aviary.id, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                }
                                                IconButton(onClick = { clipboard.setText(AnnotatedString(aviary.id)) }) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Showcase ID")
                                                }
                                            }
                                        }
                                    }

                                    if (visibility == "Private") {
                                        Text("Show Only to Selected Aviaries", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(
                                            "Add Aviary Codes (e.g. AV-7K2M9P) so only those selected aviaries can see this private showcase automatically.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = targetCodeInput,
                                                onValueChange = { targetCodeInput = it.uppercase() },
                                                label = { Text("Aviary Code (AV-...)") },
                                                singleLine = true,
                                                shape = AvibreedFieldShape,
                                                colors = avibreedFieldColors(),
                                                modifier = Modifier.weight(1f).testTag("showcase_allowed_code_input")
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    val clean = targetCodeInput.trim().uppercase()
                                                    if (clean.isNotBlank() && clean !in allowedCodes) {
                                                        allowedCodes = allowedCodes + clean
                                                        targetCodeInput = ""
                                                    }
                                                },
                                                enabled = targetCodeInput.isNotBlank(),
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Add")
                                            }
                                        }
                                        if (allowedCodes.isNotEmpty()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                allowedCodes.forEach { code ->
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = ext.secondarySurface,
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Text(code, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                            Icon(
                                                                imageVector = Icons.Rounded.Close,
                                                                contentDescription = "Remove $code",
                                                                modifier = Modifier
                                                                    .size(16.dp)
                                                                    .clickable { allowedCodes = allowedCodes - code }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = accessCode,
                                                onValueChange = { accessCode = it.uppercase() },
                                                label = { Text("Private Access Code (for manual lookup)") },
                                                singleLine = true,
                                                shape = AvibreedFieldShape,
                                                colors = avibreedFieldColors(),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
                                                    accessCode = (1..6).map { chars.random() }.joinToString("")
                                                },
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("New")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Privacy & Visible Card Details Control Card
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth().testTag("showcase_privacy_card")
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Column {
                                            Text("Fields Shared on Showcase Cards", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Only ticked details are published. DNA, ring numbers, health & pedigree stay hidden unless you enable them.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    ShowcasePrivacyCheckRow("Photos & Avatar", privacyConfig.showPhotos) { privacyConfig = privacyConfig.copy(showPhotos = it) }
                                    ShowcasePrivacyCheckRow("Species & Mutation", privacyConfig.showSpeciesMutation) { privacyConfig = privacyConfig.copy(showSpeciesMutation = it) }
                                    ShowcasePrivacyCheckRow("Gender / Sex", privacyConfig.showGender) { privacyConfig = privacyConfig.copy(showGender = it) }
                                    ShowcasePrivacyCheckRow("Age / Hatch Date", privacyConfig.showAge) { privacyConfig = privacyConfig.copy(showAge = it) }
                                    ShowcasePrivacyCheckRow("Cage, Pair Mate & Clutch Stats", privacyConfig.showCagePair) { privacyConfig = privacyConfig.copy(showCagePair = it) }
                                    ShowcasePrivacyCheckRow("Selling Price", privacyConfig.showPrice) { privacyConfig = privacyConfig.copy(showPrice = it) }
                                    HorizontalDivider(color = ext.divider, modifier = Modifier.padding(vertical = 4.dp))
                                    Text("Sensitive Details (Off by default)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    ShowcasePrivacyCheckRow("Ring / Band Number", privacyConfig.showRingNumber) { privacyConfig = privacyConfig.copy(showRingNumber = it) }
                                    ShowcasePrivacyCheckRow("Parents / Pedigree", privacyConfig.showParents) { privacyConfig = privacyConfig.copy(showParents = it) }
                                    ShowcasePrivacyCheckRow("Health Status", privacyConfig.showHealthStatus) { privacyConfig = privacyConfig.copy(showHealthStatus = it) }
                                    ShowcasePrivacyCheckRow("DNA Sexing / Verified Badge", privacyConfig.showDnaInfo) { privacyConfig = privacyConfig.copy(showDnaInfo = it) }
                                    HorizontalDivider(color = ext.divider, modifier = Modifier.padding(vertical = 4.dp))
                                    ShowcasePrivacyCheckRow("Share Contact Phone", privacyConfig.showContactPhone) { privacyConfig = privacyConfig.copy(showContactPhone = it) }
                                    ShowcasePrivacyCheckRow("Share Contact Email", privacyConfig.showContactEmail) { privacyConfig = privacyConfig.copy(showContactEmail = it) }
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(0.75.dp, ext.divider),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Contact & Aviary Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = headline, onValueChange = { headline = it }, label = { Text("Showcase Headline (e.g. Exhibition Zebra Finches)") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = contactName, onValueChange = { contactName = it }, label = { Text("Contact Name") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = contactPhone,
                                            onValueChange = { contactPhone = it },
                                            enabled = privacyConfig.showContactPhone,
                                            label = { Text(if (privacyConfig.showContactPhone) "Phone / WhatsApp" else "Phone (Hidden)") },
                                            shape = AvibreedFieldShape,
                                            colors = avibreedFieldColors(),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = contactEmail,
                                            onValueChange = { contactEmail = it },
                                            enabled = privacyConfig.showContactEmail,
                                            label = { Text(if (privacyConfig.showContactEmail) "Email" else "Email (Hidden)") },
                                            shape = AvibreedFieldShape,
                                            colors = avibreedFieldColors(),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(value = cityLocation, onValueChange = { cityLocation = it }, label = { Text("City / Area") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("About Your Aviary") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }

                        item {
                            AccentSectionHeader("Select Birds & Pairs (${selectedItemsMap.size} selected)")
                        }

                        if (candidates.isEmpty()) {
                            item {
                                Text(
                                    "Register birds or pairs first so you can showcase them here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            items(candidates, key = { "${it.type}:${it.refId}" }) { item ->
                                val key = "${item.type}:${item.refId}"
                                val currentEntry = selectedItemsMap[key]
                                val checked = currentEntry != null
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(
                                        if (checked) 1.5.dp else 0.75.dp,
                                        if (checked) MaterialTheme.colorScheme.primary else ext.divider
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Checkbox(
                                                checked = checked,
                                                onCheckedChange = { isChecked ->
                                                    selectedItemsMap = if (isChecked) {
                                                        selectedItemsMap + (key to mapOf(
                                                            "refId" to item.refId,
                                                            "type" to item.type,
                                                            "title" to item.title,
                                                            "species" to item.subtitle,
                                                            "tag" to if (item.type == "Pair") "Breeding Pair" else "For Showcase",
                                                            "note" to "",
                                                            "price" to if (item.defaultPrice > 0) item.defaultPrice.toInt().toString() else ""
                                                        ))
                                                    } else {
                                                        selectedItemsMap - key
                                                    }
                                                }
                                            )
                                            PhotoThumbnail(
                                                path = item.photoPath,
                                                contentDescription = item.title,
                                                size = 44.dp,
                                                circle = true,
                                                speciesName = item.speciesName
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                Text("${item.type} · ${item.subtitle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            StatusPill(currentEntry?.get("tag") ?: item.type, if (checked) PillTone.PRIMARY else PillTone.NEUTRAL)
                                        }

                                        if (checked && currentEntry != null) {
                                            val tagVal = currentEntry["tag"] ?: "For Showcase"
                                            val priceVal = currentEntry["price"].orEmpty()
                                            val noteVal = currentEntry["note"].orEmpty()
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                DropdownSelector(
                                                    label = "Tag",
                                                    selectedValue = tagVal,
                                                    options = listOf("For Showcase", "For Sale", "Looking for Mate", "Breeding Pair"),
                                                    onSelect = { newTag ->
                                                        selectedItemsMap = selectedItemsMap + (key to (currentEntry + ("tag" to newTag)))
                                                    },
                                                    modifier = Modifier.weight(1.2f)
                                                )
                                                OutlinedTextField(
                                                    value = priceVal,
                                                    onValueChange = { p ->
                                                        selectedItemsMap = selectedItemsMap + (key to (currentEntry + ("price" to p)))
                                                    },
                                                    enabled = privacyConfig.showPrice,
                                                    label = { Text(if (privacyConfig.showPrice) "Price (${data.currencyCode})" else "Price (Hidden)") },
                                                    singleLine = true,
                                                    shape = AvibreedFieldShape,
                                                    colors = avibreedFieldColors(),
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            OutlinedTextField(
                                                value = noteVal,
                                                onValueChange = { n ->
                                                    selectedItemsMap = selectedItemsMap + (key to (currentEntry + ("note" to n)))
                                                },
                                                label = { Text("Showcase Note (e.g. Ready to breed, tame hand-fed)") },
                                                shape = AvibreedFieldShape,
                                                colors = avibreedFieldColors(),
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = {
                                    val sanitizedItems = buildSanitizedShowcaseItems()
                                    onSaveShowcase(
                                        AviaryShowcase(
                                            aviaryId = aviary?.id.orEmpty(),
                                            ownerId = aviary?.ownerId.orEmpty(),
                                            aviaryCode = aviary?.aviaryCode.orEmpty(),
                                            aviaryName = aviary?.name ?: "My Aviary",
                                            ownerDisplayName = data.userProfile?.displayName.orEmpty(),
                                            visibility = visibility,
                                            privateAccessCode = accessCode.trim(),
                                            allowedAviaryCodes = if (visibility == "Private") allowedCodes else emptyList(),
                                            contactName = contactName.trim(),
                                            contactPhone = if (privacyConfig.showContactPhone) contactPhone.trim() else "",
                                            contactEmail = if (privacyConfig.showContactEmail) contactEmail.trim() else "",
                                            cityLocation = cityLocation.trim(),
                                            headline = headline.trim(),
                                            bio = bio.trim(),
                                            items = sanitizedItems
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("save_showcase_button")
                            ) {
                                Text("Save Aviary Showcase", fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                } else {
                    val filteredShared = remember(data.sharedShowcases, searchQuery) {
                        val q = searchQuery.trim().lowercase()
                        if (q.isBlank()) data.sharedShowcases
                        else data.sharedShowcases.filter { sc ->
                            sc.aviaryName.lowercase().contains(q) ||
                                sc.aviaryCode.lowercase().contains(q) ||
                                sc.cityLocation.lowercase().contains(q) ||
                                sc.headline.lowercase().contains(q) ||
                                sc.items.any { it["species"].orEmpty().lowercase().contains(q) || it["title"].orEmpty().lowercase().contains(q) }
                        }
                    }
                    val filteredShowcases = remember(data.publicShowcases, searchQuery) {
                        val q = searchQuery.trim().lowercase()
                        if (q.isBlank()) data.publicShowcases
                        else data.publicShowcases.filter { sc ->
                            sc.aviaryName.lowercase().contains(q) ||
                                sc.aviaryCode.lowercase().contains(q) ||
                                sc.cityLocation.lowercase().contains(q) ||
                                sc.headline.lowercase().contains(q) ||
                                sc.items.any { it["species"].orEmpty().lowercase().contains(q) || it["title"].orEmpty().lowercase().contains(q) }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                SearchFilterBar(
                                    query = searchQuery,
                                    onQueryChange = { searchQuery = it },
                                    placeholder = "Search species, aviary, code...",
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { showPrivateLookup = true },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    border = BorderStroke(0.75.dp, ext.divider),
                                    modifier = Modifier
                                        .height(54.dp)
                                        .testTag("open_private_showcase_button")
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Lookup", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        if (filteredShared.isNotEmpty()) {
                            item { AccentSectionHeader("Shared With My Aviary (${filteredShared.size})") }
                            items(filteredShared, key = { "shared_${it.id}" }) { sc ->
                                ShowcaseSummaryCard(
                                    showcase = sc,
                                    badgeText = "Shared Privately",
                                    onClick = { activeViewedShowcase = sc }
                                )
                            }
                        }

                        if (filteredShowcases.isEmpty() && filteredShared.isEmpty()) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(22.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(0.75.dp, ext.divider),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
                                        Text("No showcases available yet", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Set your own showcase to Public, share privately with selected Aviary Codes, or open a breeder's showcase using their Aviary Code and Access Code.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else if (filteredShowcases.isNotEmpty()) {
                            item { AccentSectionHeader("Public Showcases (${filteredShowcases.size})") }
                            items(filteredShowcases, key = { it.id }) { sc ->
                                ShowcaseSummaryCard(
                                    showcase = sc,
                                    onClick = { activeViewedShowcase = sc }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPrivateLookup) {
        var idInput by remember { mutableStateOf("") }
        var codeInput by remember { mutableStateOf("") }
        var lookupError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showPrivateLookup = false },
            title = { Text("Open Private Showcase") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = idInput,
                        onValueChange = { idInput = it },
                        label = { Text("Aviary Code (AV-...) or Showcase ID *") },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it.uppercase() },
                        label = { Text("Private Access Code") },
                        singleLine = true,
                        shape = AvibreedFieldShape,
                        colors = avibreedFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (lookupError != null) {
                        Text(lookupError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onLookupPrivateShowcase(idInput, codeInput) { res ->
                            res.onSuccess { sc ->
                                showPrivateLookup = false
                                activeViewedShowcase = sc
                            }.onFailure { err ->
                                lookupError = err.localizedMessage ?: "Could not open showcase."
                            }
                        }
                    },
                    enabled = idInput.isNotBlank()
                ) { Text("View Showcase") }
            },
            dismissButton = {
                TextButton(onClick = { showPrivateLookup = false }) { Text("Cancel") }
            }
        )
    }

    activeViewedShowcase?.let { sc ->
        AlertDialog(
            onDismissRequest = { activeViewedShowcase = null },
            title = {
                Column {
                    Text(sc.aviaryName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (sc.headline.isNotBlank()) {
                        Text(sc.headline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            text = {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 460.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (sc.cityLocation.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(4.dp))
                                    Text(sc.cityLocation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            if (sc.bio.isNotBlank()) {
                                Text(sc.bio, style = MaterialTheme.typography.bodySmall)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (sc.contactPhone.isNotBlank()) {
                                    OutlinedButton(onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${sc.contactPhone}")))
                                        }
                                    }) {
                                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(sc.contactPhone)
                                    }
                                }
                                if (sc.contactEmail.isNotBlank()) {
                                    OutlinedButton(onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${sc.contactEmail}")))
                                        }
                                    }) {
                                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Email")
                                    }
                                }
                            }
                        }
                    }
                    items(sc.items) { entry ->
                        val speciesLabel = entry["species"].orEmpty()
                        val mutLabel = entry["mutation"].orEmpty()
                        val subtitleLine = listOf(entry["type"], speciesLabel, mutLabel).filter { !it.isNullOrBlank() }.joinToString(" · ")
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f)),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { activeViewedItem = sc to entry }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PhotoThumbnail(
                                    path = entry["photoThumb"].orEmpty(),
                                    contentDescription = entry["title"].orEmpty(),
                                    size = 54.dp,
                                    height = 68.dp,
                                    circle = false,
                                    speciesName = speciesLabel
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            entry["title"].orEmpty(),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        StatusPill(entry["tag"] ?: "For Showcase", PillTone.PRIMARY)
                                    }
                                    if (subtitleLine.isNotBlank()) {
                                        Text(subtitleLine, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    val price = entry["price"].orEmpty()
                                    val cur = entry["currency"].orEmpty()
                                    if (price.isNotBlank()) {
                                        Text(
                                            "Price: ${if (cur.isNotBlank()) "$cur " else ""}$price",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Open listing details", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeViewedShowcase = null }) { Text("Close") }
            }
        )
    }

    activeViewedItem?.let { (sc, entry) ->
        ShowcaseListingDetailDialog(
            showcase = sc,
            entry = entry,
            onDismiss = { activeViewedItem = null }
        )
    }
}

@Composable
private fun ShowcasePrivacyCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ShowcaseListingDetailDialog(
    showcase: AviaryShowcase,
    entry: Map<String, String>,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val ext = LocalAviBreedColors.current
    val type = entry["type"] ?: "Bird"
    val title = entry["title"].orEmpty()
    val species = entry["species"].orEmpty()
    val mutation = entry["mutation"].orEmpty()
    val variety = entry["variety"].orEmpty()
    val photoThumb = entry["photoThumb"].orEmpty()
    val malePhotoThumb = entry["malePhotoThumb"].orEmpty()
    val femalePhotoThumb = entry["femalePhotoThumb"].orEmpty()
    val decodedHero = remember(photoThumb) { PhotoStorageHelper.decodeBase64ImageBitmap(photoThumb) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .widthIn(max = 560.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 10.dp, top = 12.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (type == "Pair") "Showcase Pair Details" else "Showcase Bird Details",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = showcase.aviaryName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }
                HorizontalDivider(color = ext.divider)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 580.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Hero Photo / Pair Header / Species Vector Placeholder
                    if (type == "Pair") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                PhotoThumbnail(
                                    path = malePhotoThumb,
                                    contentDescription = entry["maleLabel"] ?: "Male",
                                    size = 76.dp,
                                    circle = true,
                                    speciesName = species,
                                    borderColor = SkyMaleBlue
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    entry["maleLabel"]?.takeIf { it.isNotBlank() }?.let { "$it ♂" } ?: "Male ♂",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                entry["maleRing"]?.takeIf { it.isNotBlank() }?.let {
                                    Text("#$it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(ext.heroGradientColors)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                PhotoThumbnail(
                                    path = femalePhotoThumb,
                                    contentDescription = entry["femaleLabel"] ?: "Female",
                                    size = 76.dp,
                                    circle = true,
                                    speciesName = species,
                                    borderColor = PinkFemaleRose
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    entry["femaleLabel"]?.takeIf { it.isNotBlank() }?.let { "$it ♀" } ?: "Female ♀",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                entry["femaleRing"]?.takeIf { it.isNotBlank() }?.let {
                                    Text("#$it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    } else {
                        if (decodedHero != null) {
                            Image(
                                bitmap = decodedHero,
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(136.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            BirdProfilePlaceholder(
                                size = 128.dp,
                                contentDescription = title,
                                circle = true,
                                speciesName = species
                            )
                        }
                    }

                    // Identity & Tags
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        val subSpec = listOf(species, mutation, variety).filter { it.isNotBlank() }.joinToString(" · ")
                        if (subSpec.isNotBlank()) {
                            Text(subSpec, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusPill(entry["tag"] ?: type, PillTone.PRIMARY)
                            val price = entry["price"].orEmpty()
                            if (price.isNotBlank()) {
                                val cur = entry["currency"].orEmpty()
                                StatusPill("${if (cur.isNotBlank()) "$cur " else ""}$price", PillTone.SUCCESS)
                            }
                        }
                    }

                    // Bird / Pair Attributes Card (ONLY displaying fields present/permitted)
                    val rows = buildList {
                        if (species.isNotBlank()) add("Species" to species)
                        if (mutation.isNotBlank()) add("Mutation" to mutation)
                        if (variety.isNotBlank()) add("Variety" to variety)
                        entry["gender"]?.takeIf { it.isNotBlank() }?.let { add("Gender" to it) }
                        entry["ageText"]?.takeIf { it.isNotBlank() }?.let { add("Age" to it) }
                        entry["birthDate"]?.takeIf { it.isNotBlank() }?.let { add("Hatch Date" to it) }
                        entry["ringNumber"]?.takeIf { it.isNotBlank() }?.let { add("Ring Number" to it) }
                        entry["birdCode"]?.takeIf { it.isNotBlank() }?.let { add("Bird ID" to it) }
                        entry["cageLabel"]?.takeIf { it.isNotBlank() }?.let { add("Cage" to it) }
                        entry["pairStatus"]?.takeIf { it.isNotBlank() }?.let { add("Pair Status" to it) }
                        entry["seasonLabel"]?.takeIf { it.isNotBlank() }?.let { add("Season" to it) }
                        entry["pairInfo"]?.takeIf { it.isNotBlank() }?.let { add("Breeding Pair" to it) }
                        entry["availabilityStatus"]?.takeIf { it.isNotBlank() }?.let { add("Availability" to it) }
                        entry["healthStatus"]?.takeIf { it.isNotBlank() }?.let { add("Health" to it) }
                        entry["dnaVerified"]?.takeIf { it.isNotBlank() }?.let { add("DNA Status" to it) }
                    }

                    if (rows.isNotEmpty()) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ext.secondarySurface.copy(alpha = 0.65f)),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                rows.forEachIndexed { idx, (k, v) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(k, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            if (k == "DNA Status") {
                                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(15.dp))
                                            }
                                            Text(v, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    if (idx < rows.lastIndex) HorizontalDivider(color = ext.divider.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }

                    // Pair Breeding Performance card (only if shared)
                    val clutches = entry["clutchesCount"].orEmpty()
                    val eggsLaid = entry["eggsLaid"].orEmpty()
                    val hatched = entry["hatchedCount"].orEmpty()
                    val chicks = entry["chicksCount"].orEmpty()
                    if (type == "Pair" && (clutches.isNotBlank() || eggsLaid.isNotBlank())) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Pair Breeding Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    ShowcaseStatCell("Clutches", clutches.ifBlank { "0" })
                                    ShowcaseStatCell("Eggs", eggsLaid.ifBlank { "0" })
                                    ShowcaseStatCell("Hatched", hatched.ifBlank { "0" })
                                    ShowcaseStatCell("Chicks", chicks.ifBlank { "0" })
                                }
                            }
                        }
                    }

                    // Pedigree card (ONLY when owner shared parents)
                    val fatherLabel = entry["fatherLabel"].orEmpty()
                    val motherLabel = entry["motherLabel"].orEmpty()
                    if (fatherLabel.isNotBlank() || motherLabel.isNotBlank()) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Pedigree / Parents", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (fatherLabel.isNotBlank()) {
                                    Text("Father ♂: $fatherLabel", style = MaterialTheme.typography.bodyMedium)
                                }
                                if (motherLabel.isNotBlank()) {
                                    Text("Mother ♀: $motherLabel", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }

                    // Breeder Note
                    val note = entry["note"].orEmpty()
                    if (note.isNotBlank()) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.75.dp, ext.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Breeder Notes", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(note, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Contact Owner Bar
                    if (showcase.contactPhone.isNotBlank() || showcase.contactEmail.isNotBlank()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (showcase.contactPhone.isNotBlank()) {
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${showcase.contactPhone}")))
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Call Breeder")
                                }
                            }
                            if (showcase.contactEmail.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${showcase.contactEmail}")))
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Email")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcaseStatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ShowcaseSummaryCard(
    showcase: AviaryShowcase,
    badgeText: String? = null,
    onClick: () -> Unit,
) {
    val ext = LocalAviBreedColors.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.75.dp, ext.divider),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(showcase.aviaryName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (showcase.aviaryCode.isNotBlank()) {
                        Text(showcase.aviaryCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!badgeText.isNullOrBlank()) {
                        StatusPill(badgeText, PillTone.SUCCESS)
                    }
                    StatusPill("${showcase.items.size} listed", PillTone.PRIMARY)
                }
            }
            if (showcase.headline.isNotBlank()) {
                Text(showcase.headline, style = MaterialTheme.typography.bodyMedium)
            }
            val meta = listOfNotNull(
                showcase.cityLocation.takeIf { it.isNotBlank() },
                showcase.contactName.takeIf { it.isNotBlank() },
                showcase.contactPhone.takeIf { it.isNotBlank() }
            ).joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
