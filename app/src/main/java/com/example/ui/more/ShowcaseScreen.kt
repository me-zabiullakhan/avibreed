package com.example.ui.more

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AviaryShowcase
import com.example.ui.components.AviBreedGradientBackground
import com.example.ui.components.AvibreedFieldShape
import com.example.ui.components.DropdownSelector
import com.example.ui.components.MinimalScreenHeader
import com.example.ui.components.PillTone
import com.example.ui.components.SearchFilterBar
import com.example.ui.components.StatusPill
import com.example.ui.components.avibreedFieldColors
import com.example.ui.dashboard.AccentSectionHeader
import com.example.ui.theme.LocalAviBreedColors
import com.example.viewmodel.AviaryWorkspaceData

private data class ShowcaseCandidate(
    val refId: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val defaultPrice: Double,
)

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
                        defaultPrice = b.sellingPrice
                    )
                )
            }
            data.pairs.filter { it.status !in listOf("Retired", "Separated") }.forEach { p ->
                add(
                    ShowcaseCandidate(
                        refId = p.id,
                        type = "Pair",
                        title = "${p.pairCode} (${p.speciesName})",
                        subtitle = "${p.maleLabel} × ${p.femaleLabel}",
                        defaultPrice = 0.0
                    )
                )
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var showPrivateLookup by remember { mutableStateOf(false) }
    var activeViewedShowcase by remember { mutableStateOf<AviaryShowcase?>(null) }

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
                                OutlinedTextField(value = contactPhone, onValueChange = { contactPhone = it }, label = { Text("Phone / WhatsApp") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
                                OutlinedTextField(value = contactEmail, onValueChange = { contactEmail = it }, label = { Text("Email") }, shape = AvibreedFieldShape, colors = avibreedFieldColors(), modifier = Modifier.weight(1f))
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
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { isChecked ->
                                                selectedItemsMap = if (isChecked) {
                                                    selectedItemsMap + (key to mapOf(
                                                        "refId" to item.refId,
                                                        "type" to item.type,
                                                        "title" to item.title,
                                                        "species" to item.subtitle,
                                                        "tag" to "For Showcase",
                                                        "note" to "",
                                                        "price" to if (item.defaultPrice > 0) item.defaultPrice.toInt().toString() else ""
                                                    ))
                                                } else {
                                                    selectedItemsMap - key
                                                }
                                            }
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
                                                label = { Text("Price (${data.currencyCode})") },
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
                                        contactPhone = contactPhone.trim(),
                                        contactEmail = contactEmail.trim(),
                                        cityLocation = cityLocation.trim(),
                                        headline = headline.trim(),
                                        bio = bio.trim(),
                                        items = selectedItemsMap.values.toList()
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
                    Text(sc.aviaryName, style = MaterialTheme.typography.titleLarge)
                    if (sc.headline.isNotBlank()) {
                        Text(sc.headline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(entry["title"].orEmpty(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    StatusPill(entry["tag"] ?: "For Showcase", PillTone.PRIMARY)
                                }
                                Text("${entry["type"]} · ${entry["species"]}", style = MaterialTheme.typography.bodySmall)
                                val price = entry["price"].orEmpty()
                                if (price.isNotBlank()) {
                                    Text("Price: $price", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                val note = entry["note"].orEmpty()
                                if (note.isNotBlank()) {
                                    Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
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
