package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val activeAviaryId: String = "",
    val preferredCurrency: String = "USD",
    val useMetricUnits: Boolean = true,
    val dashboardWidgets: List<String> = DEFAULT_WIDGETS,
    val notificationsEnabled: Boolean = true,
    val themeMode: String = "White",
    val phoneNumber: String = "",
    val bio: String = "",
    val memberSince: String = "",
    val preferredLanguage: String = "English",
    val emailVerified: Boolean = false,
    val experienceMode: String = "Advanced",
    val modeSelected: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("displayName", displayName.ifBlank { "Aviary Keeper" }.take(80))
        if (email.isNotBlank()) put("email", email.take(120))
        if (photoUrl.isNotBlank()) put("photoUrl", photoUrl.take(900))
        if (activeAviaryId.isNotBlank()) put("activeAviaryId", activeAviaryId.take(128))
        put("preferredCurrency", preferredCurrency.ifBlank { "USD" }.take(8))
        put("useMetricUnits", useMetricUnits)
        put("dashboardWidgets", dashboardWidgets.take(20))
        put("notificationsEnabled", notificationsEnabled)
        put("themeMode", themeMode.takeIf { it in listOf("White", "Black", "Sunset", "Auto") } ?: "White")
        if (phoneNumber.isNotBlank()) put("phoneNumber", phoneNumber.take(40))
        if (bio.isNotBlank()) put("bio", bio.take(300))
        if (memberSince.isNotBlank()) put("memberSince", memberSince.take(32))
        put("preferredLanguage", preferredLanguage.ifBlank { "English" }.take(32))
        put("emailVerified", emailVerified)
        put("experienceMode", experienceMode.takeIf { it in listOf("Simple", "Advanced") } ?: "Advanced")
        put("modeSelected", modeSelected)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    companion object {
        val LEGACY_DEFAULT_WIDGETS = listOf(
            "KPI_OVERVIEW",
            "ATTENTION_ALERTS",
            "CHARTS_POPULATION",
            "CHARTS_BREEDING",
            "CHARTS_FINANCE",
            "UPCOMING_HATCHES"
        )
        val DEFAULT_WIDGETS = listOf(
            "INSIGHTS_RINGS",
            "KPI_OVERVIEW",
            "ATTENTION_ALERTS",
            "UPCOMING_HATCHES",
            "CHARTS_BREEDING",
            "TOP_PAIRS",
            "CHARTS_POPULATION",
            "CHARTS_FINANCE"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class Aviary(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val address: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val logoPath: String = "",
    val currencyCode: String = "USD",
    val useMetricUnits: Boolean = true,
    val aviaryCode: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("ownerId", ownerId)
        put("memberUids", memberUids.distinct().take(50))
        put("name", name.trim().take(80))
        if (address.isNotBlank()) put("address", address.trim().take(200))
        if (contactPhone.isNotBlank()) put("contactPhone", contactPhone.trim().take(40))
        if (contactEmail.isNotBlank()) put("contactEmail", contactEmail.trim().take(120))
        if (logoPath.isNotBlank()) put("logoPath", logoPath.take(300))
        put("currencyCode", currencyCode.ifBlank { "USD" }.take(8))
        put("useMetricUnits", useMetricUnits)
        if (aviaryCode.isNotBlank()) put("aviaryCode", aviaryCode.trim().uppercase().take(20))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AviaryMember(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val userId: String = "",
    val memberUids: List<String> = emptyList(),
    val displayName: String = "",
    val email: String = "",
    val role: String = "Owner",
    val canManageBirds: Boolean = true,
    val canManageBreeding: Boolean = true,
    val canManageHealth: Boolean = true,
    val canManageFinance: Boolean = true,
    val canManageTeam: Boolean = true,
    val inviteId: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("userId", userId)
        put("memberUids", memberUids.distinct().take(50))
        put("displayName", displayName.ifBlank { "Team Member" }.take(80))
        if (email.isNotBlank()) put("email", email.take(120))
        put("role", role)
        put("canManageBirds", canManageBirds)
        put("canManageBreeding", canManageBreeding)
        put("canManageHealth", canManageHealth)
        put("canManageFinance", canManageFinance)
        put("canManageTeam", canManageTeam)
        if (inviteId.isNotBlank()) put("inviteId", inviteId.take(128))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class StaffInvite(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val aviaryCode: String = "",
    val aviaryName: String = "",
    val ownerId: String = "",
    val managerUids: List<String> = emptyList(),
    val displayName: String = "",
    val email: String = "",
    val emailLower: String = "",
    val salt: String = "",
    val passwordHash: String = "",
    val role: String = "Staff",
    val canManageBirds: Boolean = true,
    val canManageBreeding: Boolean = true,
    val canManageHealth: Boolean = true,
    val canManageFinance: Boolean = false,
    val canManageTeam: Boolean = false,
    val status: String = "Pending",
    val claimedByUid: String = "",
    val claimedByEmail: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("aviaryCode", aviaryCode.trim().uppercase().take(20))
        put("aviaryName", aviaryName.trim().take(80))
        put("ownerId", ownerId)
        put("managerUids", managerUids.distinct().take(50))
        put("displayName", displayName.trim().ifBlank { "Staff Member" }.take(80))
        put("email", email.trim().take(120))
        put("emailLower", emailLower.trim().lowercase().take(120))
        put("salt", salt.take(64))
        put("passwordHash", passwordHash.take(128))
        put("role", role.takeIf { it in listOf("Admin", "Manager", "Staff", "Viewer") } ?: "Staff")
        put("canManageBirds", canManageBirds)
        put("canManageBreeding", canManageBreeding)
        put("canManageHealth", canManageHealth)
        put("canManageFinance", canManageFinance)
        put("canManageTeam", canManageTeam)
        put("status", status.takeIf { it in listOf("Pending", "Active", "Revoked") } ?: "Pending")
        if (claimedByUid.isNotBlank()) put("claimedByUid", claimedByUid.take(128))
        if (claimedByEmail.isNotBlank()) put("claimedByEmail", claimedByEmail.take(120))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Species(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val scientificName: String = "",
    val incubationDays: Long = 18L,
    val typicalClutchMin: Long = 3L,
    val typicalClutchMax: Long = 6L,
    val breedingMaturityMonths: Long = 12L,
    val mutations: List<String> = emptyList(),
    val varieties: List<String> = emptyList(),
    val nestingRequirements: String = "",
    val dietRequirements: String = "",
    val breedingSeason: String = "",
    val eggChickDevelopmentNotes: String = "",
    val careNotes: String = "",
    val category: String = "Finches & Softbills",
    val animalClass: String = "Bird",
    val predefined: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("name", name.trim().take(80))
        if (scientificName.isNotBlank()) put("scientificName", scientificName.trim().take(100))
        put("incubationDays", incubationDays.coerceIn(5L, 120L))
        val minC = typicalClutchMin.coerceIn(1L, 30L)
        put("typicalClutchMin", minC)
        put("typicalClutchMax", typicalClutchMax.coerceIn(minC, 40L))
        put("breedingMaturityMonths", breedingMaturityMonths.coerceIn(0L, 240L))
        put("mutations", mutations.take(50))
        put("varieties", varieties.take(50))
        if (nestingRequirements.isNotBlank()) put("nestingRequirements", nestingRequirements.take(500))
        if (dietRequirements.isNotBlank()) put("dietRequirements", dietRequirements.take(500))
        if (breedingSeason.isNotBlank()) put("breedingSeason", breedingSeason.take(120))
        if (eggChickDevelopmentNotes.isNotBlank()) put("eggChickDevelopmentNotes", eggChickDevelopmentNotes.take(1000))
        if (careNotes.isNotBlank()) put("careNotes", careNotes.take(1000))
        put("category", category.ifBlank { "Finches & Softbills" }.take(60))
        put("animalClass", animalClass.takeIf { it in listOf("Bird", "Animal") } ?: "Bird")
        put("predefined", predefined)
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Bird(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val birdCode: String = "",
    val name: String = "",
    val ringNumber: String = "",
    val speciesId: String = "",
    val speciesName: String = "",
    val variety: String = "",
    val mutation: String = "",
    val splitFor: String = "",
    val gender: String = "Unknown",
    val birthDate: String = "",
    val estimatedAgeMonths: Long = 0L,
    val purchaseDate: String = "",
    val purchasePrice: Double = 0.0,
    val purchaseSource: String = "",
    val marketValue: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val photoPaths: List<String> = emptyList(),
    val photoTimeline: List<Map<String, String>> = emptyList(),
    val dnaReportLabel: String = "",
    val dnaReportPath: String = "",
    val documentPaths: List<String> = emptyList(),
    val publicCode: String = "",
    val publicPageEnabled: Boolean = false,
    val fatherId: String = "",
    val motherId: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val healthStatus: String = "Healthy",
    val vaccinationSummary: String = "",
    val cageId: String = "",
    val cageLabel: String = "",
    val breedingStatus: String = "Ready",
    val availabilityStatus: String = "Available",
    val transferHistory: List<Map<String, String>> = emptyList(),
    val customFields: Map<String, String> = emptyMap(),
    val notes: String = "",
    val archived: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun displayTitle(): String = when {
        name.isNotBlank() && ringNumber.isNotBlank() -> "$name ($ringNumber)"
        name.isNotBlank() -> name
        ringNumber.isNotBlank() -> ringNumber
        else -> birdCode
    }

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("birdCode", birdCode.trim().take(40))
        if (name.isNotBlank()) put("name", name.trim().take(80))
        if (ringNumber.isNotBlank()) put("ringNumber", ringNumber.trim().take(40))
        put("speciesId", speciesId)
        put("speciesName", speciesName.trim().take(80))
        if (variety.isNotBlank()) put("variety", variety.trim().take(80))
        if (mutation.isNotBlank()) put("mutation", mutation.trim().take(160))
        if (splitFor.isNotBlank()) put("splitFor", splitFor.trim().take(160))
        put("gender", gender.takeIf { it in listOf("Male", "Female", "Unknown") } ?: "Unknown")
        if (birthDate.isNotBlank()) put("birthDate", birthDate.take(32))
        put("estimatedAgeMonths", estimatedAgeMonths.coerceIn(0L, 1200L))
        if (purchaseDate.isNotBlank()) put("purchaseDate", purchaseDate.take(32))
        put("purchasePrice", purchasePrice.coerceAtLeast(0.0))
        if (purchaseSource.isNotBlank()) put("purchaseSource", purchaseSource.take(120))
        put("marketValue", marketValue.coerceAtLeast(0.0))
        put("sellingPrice", sellingPrice.coerceAtLeast(0.0))
        put("photoPaths", photoPaths.take(20))
        put("photoTimeline", photoTimeline.take(50))
        if (dnaReportLabel.isNotBlank()) put("dnaReportLabel", dnaReportLabel.trim().take(80))
        if (dnaReportPath.isNotBlank()) put("dnaReportPath", dnaReportPath.take(300))
        if (documentPaths.isNotEmpty()) put("documentPaths", documentPaths.take(20))
        if (publicCode.isNotBlank()) put("publicCode", publicCode.trim().take(32))
        put("publicPageEnabled", publicPageEnabled)
        if (fatherId.isNotBlank()) put("fatherId", fatherId.take(128))
        if (motherId.isNotBlank()) put("motherId", motherId.take(128))
        if (fatherName.isNotBlank()) put("fatherName", fatherName.trim().take(80))
        if (motherName.isNotBlank()) put("motherName", motherName.trim().take(80))
        if (healthStatus.isNotBlank()) put("healthStatus", healthStatus.take(60))
        if (vaccinationSummary.isNotBlank()) put("vaccinationSummary", vaccinationSummary.take(300))
        if (cageId.isNotBlank()) put("cageId", cageId.take(128))
        if (cageLabel.isNotBlank()) put("cageLabel", cageLabel.take(80))
        if (breedingStatus.isNotBlank()) put("breedingStatus", breedingStatus.take(60))
        put("availabilityStatus", availabilityStatus.takeIf {
            it in listOf("Available", "Reserved", "Paired", "Sold", "Deceased", "Retired", "Gifted", "Lost", "Others")
        } ?: "Available")
        put("transferHistory", transferHistory.take(100))
        put("customFields", customFields.entries.take(20).associate { it.key.take(40) to it.value.take(200) })
        if (notes.isNotBlank()) put("notes", notes.take(2000))
        put("archived", archived)
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class BreedingPair(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val pairCode: String = "",
    val maleBirdId: String = "",
    val femaleBirdId: String = "",
    val maleLabel: String = "",
    val femaleLabel: String = "",
    val speciesId: String = "",
    val speciesName: String = "",
    val pairingDate: String = "",
    val breedingStartDate: String = "",
    val restUntilDate: String = "",
    val photoPath: String = "",
    val cageId: String = "",
    val cageLabel: String = "",
    val nestBoxCode: String = "",
    val status: String = "Newly Paired",
    val compatibilityScore: Long = 80L,
    val compatibilityNotes: String = "",
    val seasonLabel: String = "",
    val clutchesCount: Long = 0L,
    val eggsLaidCount: Long = 0L,
    val fertileEggsCount: Long = 0L,
    val hatchedCount: Long = 0L,
    val survivingChicksCount: Long = 0L,
    val chicksSoldCount: Long = 0L,
    val pairingHistory: List<Map<String, String>> = emptyList(),
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("pairCode", pairCode.trim().take(40))
        put("maleBirdId", maleBirdId)
        put("femaleBirdId", femaleBirdId)
        if (maleLabel.isNotBlank()) put("maleLabel", maleLabel.take(100))
        if (femaleLabel.isNotBlank()) put("femaleLabel", femaleLabel.take(100))
        put("speciesId", speciesId)
        if (speciesName.isNotBlank()) put("speciesName", speciesName.take(80))
        if (pairingDate.isNotBlank()) put("pairingDate", pairingDate.take(32))
        if (breedingStartDate.isNotBlank()) put("breedingStartDate", breedingStartDate.take(32))
        if (restUntilDate.isNotBlank()) put("restUntilDate", restUntilDate.take(32))
        if (photoPath.isNotBlank()) put("photoPath", photoPath.take(300))
        if (cageId.isNotBlank()) put("cageId", cageId.take(128))
        if (cageLabel.isNotBlank()) put("cageLabel", cageLabel.take(80))
        if (nestBoxCode.isNotBlank()) put("nestBoxCode", nestBoxCode.take(40))
        put("status", status)
        put("compatibilityScore", compatibilityScore.coerceIn(0L, 100L))
        if (compatibilityNotes.isNotBlank()) put("compatibilityNotes", compatibilityNotes.take(500))
        if (seasonLabel.isNotBlank()) put("seasonLabel", seasonLabel.take(40))
        put("clutchesCount", clutchesCount.coerceAtLeast(0L))
        put("eggsLaidCount", eggsLaidCount.coerceAtLeast(0L))
        put("fertileEggsCount", fertileEggsCount.coerceAtLeast(0L))
        put("hatchedCount", hatchedCount.coerceAtLeast(0L))
        put("survivingChicksCount", survivingChicksCount.coerceAtLeast(0L))
        put("chicksSoldCount", chicksSoldCount.coerceAtLeast(0L))
        put("pairingHistory", pairingHistory.take(100))
        if (notes.isNotBlank()) put("notes", notes.take(2000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Clutch(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val clutchCode: String = "",
    val pairId: String = "",
    val speciesId: String = "",
    val speciesName: String = "",
    val layingStartDate: String = "",
    val incubationMode: String = "Natural",
    val incubatorId: String = "",
    val seasonLabel: String = "",
    val totalEggs: Long = 0L,
    val fertileEggs: Long = 0L,
    val infertileEggs: Long = 0L,
    val hatchedEggs: Long = 0L,
    val failedEggs: Long = 0L,
    val survivingChicks: Long = 0L,
    val status: String = "Active",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("clutchCode", clutchCode.trim().take(40))
        put("pairId", pairId)
        put("speciesId", speciesId)
        if (speciesName.isNotBlank()) put("speciesName", speciesName.take(80))
        put("layingStartDate", layingStartDate.take(32))
        put("incubationMode", incubationMode.takeIf { it in listOf("Natural", "Incubator") } ?: "Natural")
        if (incubatorId.isNotBlank()) put("incubatorId", incubatorId.take(128))
        if (seasonLabel.isNotBlank()) put("seasonLabel", seasonLabel.take(40))
        put("totalEggs", totalEggs.coerceAtLeast(0L))
        put("fertileEggs", fertileEggs.coerceAtLeast(0L))
        put("infertileEggs", infertileEggs.coerceAtLeast(0L))
        put("hatchedEggs", hatchedEggs.coerceAtLeast(0L))
        put("failedEggs", failedEggs.coerceAtLeast(0L))
        put("survivingChicks", survivingChicks.coerceAtLeast(0L))
        if (status.isNotBlank()) put("status", status.take(40))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Egg(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val eggNumber: String = "",
    val clutchId: String = "",
    val pairId: String = "",
    val speciesId: String = "",
    val layingDate: String = "",
    val weightGrams: Double = 0.0,
    val condition: String = "Normal",
    val photoPath: String = "",
    val incubationMode: String = "Natural",
    val incubatorId: String = "",
    val candlingDate: String = "",
    val candlingResult: String = "Pending",
    val candlingPhotoPath: String = "",
    val turningLogs: List<Map<String, String>> = emptyList(),
    val expectedHatchDate: String = "",
    val actualHatchDate: String = "",
    val status: String = "Incubation",
    val statusHistory: List<Map<String, String>> = emptyList(),
    val seasonLabel: String = "",
    val chickId: String = "",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("eggNumber", eggNumber.trim().take(40))
        put("clutchId", clutchId)
        put("pairId", pairId)
        put("speciesId", speciesId)
        put("layingDate", layingDate.take(32))
        put("weightGrams", weightGrams.coerceAtLeast(0.0))
        if (condition.isNotBlank()) put("condition", condition.take(80))
        if (photoPath.isNotBlank()) put("photoPath", photoPath.take(300))
        put("incubationMode", incubationMode.takeIf { it in listOf("Natural", "Incubator") } ?: "Natural")
        if (incubatorId.isNotBlank()) put("incubatorId", incubatorId.take(128))
        if (candlingDate.isNotBlank()) put("candlingDate", candlingDate.take(32))
        put("candlingResult", candlingResult.takeIf {
            it in listOf("Pending", "Fertile", "Infertile", "Uncertain")
        } ?: "Pending")
        if (candlingPhotoPath.isNotBlank()) put("candlingPhotoPath", candlingPhotoPath.take(300))
        put("turningLogs", turningLogs.take(200))
        if (statusHistory.isNotEmpty()) put("statusHistory", statusHistory.take(50))
        if (seasonLabel.isNotBlank()) put("seasonLabel", seasonLabel.take(40))
        if (expectedHatchDate.isNotBlank()) put("expectedHatchDate", expectedHatchDate.take(32))
        if (actualHatchDate.isNotBlank()) put("actualHatchDate", actualHatchDate.take(32))
        put("status", status)
        if (chickId.isNotBlank()) put("chickId", chickId.take(128))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Incubator(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val incubatorCode: String = "",
    val name: String = "",
    val capacity: Long = 24L,
    val targetTempC: Double = 37.5,
    val targetHumidityPct: Double = 55.0,
    val turningScheduleHours: Long = 4L,
    val envLogs: List<Map<String, String>> = emptyList(),
    val maintenanceLogs: List<Map<String, String>> = emptyList(),
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("incubatorCode", incubatorCode.trim().take(40))
        put("name", name.trim().take(80))
        put("capacity", capacity.coerceIn(1L, 5000L))
        put("targetTempC", targetTempC.coerceIn(20.0, 50.0))
        put("targetHumidityPct", targetHumidityPct.coerceIn(10.0, 100.0))
        put("turningScheduleHours", turningScheduleHours.coerceIn(0L, 48L))
        put("envLogs", envLogs.take(200))
        put("maintenanceLogs", maintenanceLogs.take(100))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Chick(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val chickCode: String = "",
    val eggId: String = "",
    val clutchId: String = "",
    val pairId: String = "",
    val fatherId: String = "",
    val motherId: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val speciesId: String = "",
    val speciesName: String = "",
    val hatchDate: String = "",
    val gender: String = "Unknown",
    val ringNumber: String = "",
    val mutation: String = "",
    val splitFor: String = "",
    val acquiredFrom: String = "",
    val birthWeightGrams: Double = 0.0,
    val currentWeightGrams: Double = 0.0,
    val growthLogs: List<Map<String, String>> = emptyList(),
    val feedingSchedule: String = "",
    val weaningDate: String = "",
    val healthStatus: String = "Healthy",
    val mortalityReason: String = "",
    val mortalityDate: String = "",
    val photoPaths: List<String> = emptyList(),
    val dnaReportLabel: String = "",
    val dnaReportPath: String = "",
    val documentPaths: List<String> = emptyList(),
    val publicCode: String = "",
    val publicPageEnabled: Boolean = false,
    val status: String = "Newly Hatched",
    val adultBirdId: String = "",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("chickCode", chickCode.trim().take(40))
        if (eggId.isNotBlank()) put("eggId", eggId.take(128))
        if (clutchId.isNotBlank()) put("clutchId", clutchId.take(128))
        if (pairId.isNotBlank()) put("pairId", pairId.take(128))
        if (fatherId.isNotBlank()) put("fatherId", fatherId.take(128))
        if (motherId.isNotBlank()) put("motherId", motherId.take(128))
        if (fatherName.isNotBlank()) put("fatherName", fatherName.take(80))
        if (motherName.isNotBlank()) put("motherName", motherName.take(80))
        put("speciesId", speciesId)
        put("speciesName", speciesName.trim().take(80))
        put("hatchDate", hatchDate.take(32))
        put("gender", gender.takeIf { it in listOf("Male", "Female", "Unknown") } ?: "Unknown")
        if (ringNumber.isNotBlank()) put("ringNumber", ringNumber.take(40))
        if (mutation.isNotBlank()) put("mutation", mutation.take(80))
        if (splitFor.isNotBlank()) put("splitFor", splitFor.take(120))
        if (acquiredFrom.isNotBlank()) put("acquiredFrom", acquiredFrom.take(120))
        put("birthWeightGrams", birthWeightGrams.coerceAtLeast(0.0))
        put("currentWeightGrams", currentWeightGrams.coerceAtLeast(0.0))
        put("growthLogs", growthLogs.take(300))
        if (feedingSchedule.isNotBlank()) put("feedingSchedule", feedingSchedule.take(300))
        if (weaningDate.isNotBlank()) put("weaningDate", weaningDate.take(32))
        if (healthStatus.isNotBlank()) put("healthStatus", healthStatus.take(80))
        if (mortalityReason.isNotBlank()) put("mortalityReason", mortalityReason.take(300))
        if (mortalityDate.isNotBlank()) put("mortalityDate", mortalityDate.take(32))
        put("photoPaths", photoPaths.take(20))
        if (dnaReportLabel.isNotBlank()) put("dnaReportLabel", dnaReportLabel.take(80))
        if (dnaReportPath.isNotBlank()) put("dnaReportPath", dnaReportPath.take(300))
        if (documentPaths.isNotEmpty()) put("documentPaths", documentPaths.take(20))
        if (publicCode.isNotBlank()) put("publicCode", publicCode.take(32))
        put("publicPageEnabled", publicPageEnabled)
        put("status", status)
        if (adultBirdId.isNotBlank()) put("adultBirdId", adultBirdId.take(128))
        if (notes.isNotBlank()) put("notes", notes.take(1500))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AviaryDirectoryEntry(
    @DocumentId val id: String = "",
    val aviaryCode: String = "",
    val aviaryId: String = "",
    val aviaryName: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val memberUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryCode", aviaryCode.trim().uppercase().take(20))
        put("aviaryId", aviaryId)
        put("aviaryName", aviaryName.trim().take(80))
        put("ownerId", ownerId)
        if (ownerName.isNotBlank()) put("ownerName", ownerName.trim().take(80))
        put("memberUids", memberUids.distinct().take(50))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class BirdTransferRequest(
    @DocumentId val id: String = "",
    val sourceAviaryId: String = "",
    val sourceAviaryCode: String = "",
    val sourceAviaryName: String = "",
    val sourceMemberUids: List<String> = emptyList(),
    val fromUid: String = "",
    val fromName: String = "",
    val targetAviaryId: String = "",
    val targetAviaryCode: String = "",
    val targetAviaryName: String = "",
    val targetMemberUids: List<String> = emptyList(),
    val birdId: String = "",
    val birdTitle: String = "",
    val speciesName: String = "",
    val ringNumber: String = "",
    val gender: String = "Unknown",
    val birdSnapshot: Map<String, Any> = emptyMap(),
    val note: String = "",
    val status: String = "Pending",
    val respondedBy: String = "",
    val acceptedBirdId: String = "",
    val sourceSynced: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("sourceAviaryId", sourceAviaryId)
        if (sourceAviaryCode.isNotBlank()) put("sourceAviaryCode", sourceAviaryCode.trim().uppercase().take(20))
        put("sourceAviaryName", sourceAviaryName.trim().take(80))
        put("sourceMemberUids", sourceMemberUids.distinct().take(50))
        put("fromUid", fromUid)
        if (fromName.isNotBlank()) put("fromName", fromName.trim().take(80))
        put("targetAviaryId", targetAviaryId)
        put("targetAviaryCode", targetAviaryCode.trim().uppercase().take(20))
        put("targetAviaryName", targetAviaryName.trim().take(80))
        put("targetMemberUids", targetMemberUids.distinct().take(50))
        put("birdId", birdId)
        put("birdTitle", birdTitle.trim().take(120))
        if (speciesName.isNotBlank()) put("speciesName", speciesName.trim().take(80))
        if (ringNumber.isNotBlank()) put("ringNumber", ringNumber.trim().take(40))
        put("gender", gender.takeIf { it in listOf("Male", "Female", "Unknown") } ?: "Unknown")
        put("birdSnapshot", birdSnapshot)
        if (note.isNotBlank()) put("note", note.trim().take(300))
        put("status", status.takeIf { it in listOf("Pending", "Accepted", "Declined", "Cancelled") } ?: "Pending")
        put("sourceSynced", sourceSynced)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

