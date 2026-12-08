package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PetAnimal(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val animalCode: String = "",
    val name: String = "",
    val tagOrMicrochip: String = "",
    val speciesId: String = "",
    val speciesName: String = "",
    val breedOrMorph: String = "",
    val category: String = "Small Mammals",
    val gender: String = "Unknown",
    val birthDate: String = "",
    val purchaseDate: String = "",
    val purchasePrice: Double = 0.0,
    val purchaseSource: String = "",
    val marketValue: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val photoPaths: List<String> = emptyList(),
    val fatherId: String = "",
    val motherId: String = "",
    val healthStatus: String = "Healthy",
    val vaccinationSummary: String = "",
    val enclosureLabel: String = "",
    val dietNotes: String = "",
    val breedingStatus: String = "Ready",
    val availabilityStatus: String = "Available",
    val transferHistory: List<Map<String, String>> = emptyList(),
    val notes: String = "",
    val archived: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun displayTitle(): String = when {
        name.isNotBlank() && tagOrMicrochip.isNotBlank() -> "$name ($tagOrMicrochip)"
        name.isNotBlank() -> name
        tagOrMicrochip.isNotBlank() -> tagOrMicrochip
        else -> animalCode
    }

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("animalCode", animalCode.trim().take(40))
        if (name.isNotBlank()) put("name", name.trim().take(80))
        if (tagOrMicrochip.isNotBlank()) put("tagOrMicrochip", tagOrMicrochip.trim().take(40))
        if (speciesId.isNotBlank()) put("speciesId", speciesId.take(128))
        put("speciesName", speciesName.trim().take(80))
        if (breedOrMorph.isNotBlank()) put("breedOrMorph", breedOrMorph.trim().take(80))
        put("category", category.ifBlank { "Small Mammals" }.take(60))
        put("gender", gender.takeIf { it in listOf("Male", "Female", "Unknown") } ?: "Unknown")
        if (birthDate.isNotBlank()) put("birthDate", birthDate.take(32))
        if (purchaseDate.isNotBlank()) put("purchaseDate", purchaseDate.take(32))
        put("purchasePrice", purchasePrice.coerceAtLeast(0.0))
        if (purchaseSource.isNotBlank()) put("purchaseSource", purchaseSource.take(120))
        put("marketValue", marketValue.coerceAtLeast(0.0))
        put("sellingPrice", sellingPrice.coerceAtLeast(0.0))
        put("photoPaths", photoPaths.take(20))
        if (fatherId.isNotBlank()) put("fatherId", fatherId.take(128))
        if (motherId.isNotBlank()) put("motherId", motherId.take(128))
        if (healthStatus.isNotBlank()) put("healthStatus", healthStatus.take(60))
        if (vaccinationSummary.isNotBlank()) put("vaccinationSummary", vaccinationSummary.take(300))
        if (enclosureLabel.isNotBlank()) put("enclosureLabel", enclosureLabel.take(80))
        if (dietNotes.isNotBlank()) put("dietNotes", dietNotes.take(400))
        if (breedingStatus.isNotBlank()) put("breedingStatus", breedingStatus.take(60))
        put(
            "availabilityStatus",
            availabilityStatus.takeIf {
                it in listOf("Available", "Reserved", "Paired", "Sold", "Deceased", "Retired")
            } ?: "Available"
        )
        put("transferHistory", transferHistory.take(100))
        if (notes.isNotBlank()) put("notes", notes.take(2000))
        put("archived", archived)
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AviaryAlarm(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val category: String = "Feeding",
    val hour: Long = 8L,
    val minute: Long = 0L,
    val repeatDays: List<Long> = emptyList(),
    val enabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrateEnabled: Boolean = true,
    val linkedEntityLabel: String = "",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun formattedTime(): String {
        val h12 = when {
            hour == 0L -> 12L
            hour > 12L -> hour - 12L
            else -> hour
        }
        val amPm = if (hour < 12L) "AM" else "PM"
        return "%d:%02d %s".format(h12, minute.coerceIn(0L, 59L), amPm)
    }

    fun scheduleMode(): String {
        val raw = linkedEntityLabel.trim().uppercase()
        return when {
            raw.startsWith("FREQ:") -> "Frequently"
            raw == "ONCE" || (raw.isBlank() && repeatDays.isEmpty()) -> "Once"
            raw == "DAILY" || repeatDays.size == 7 -> "Daily"
            else -> "Custom Days"
        }
    }

    fun intervalHours(): Int {
        val raw = linkedEntityLabel.trim().uppercase()
        if (!raw.startsWith("FREQ:")) return 4
        return raw.removePrefix("FREQ:").removeSuffix("H").toIntOrNull()?.coerceIn(1, 12) ?: 4
    }

    fun scheduleSummary(): String {
        return when (scheduleMode()) {
            "Frequently" -> "Every ${intervalHours()} hours"
            "Daily" -> "Daily"
            "Once" -> "Once (next occurrence)"
            else -> {
                val names = mapOf(1L to "Mon", 2L to "Tue", 3L to "Wed", 4L to "Thu", 5L to "Fri", 6L to "Sat", 7L to "Sun")
                repeatDays.mapNotNull { names[it] }.joinToString(" · ").ifBlank { "Daily" }
            }
        }
    }

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("title", title.trim().take(120))
        put("category", category.ifBlank { "Custom" }.take(60))
        put("hour", hour.coerceIn(0L, 23L))
        put("minute", minute.coerceIn(0L, 59L))
        put("repeatDays", repeatDays.filter { it in 1L..7L }.distinct().take(7))
        put("enabled", enabled)
        put("soundEnabled", soundEnabled)
        put("vibrateEnabled", vibrateEnabled)
        if (linkedEntityLabel.isNotBlank()) put("linkedEntityLabel", linkedEntityLabel.take(120))
        if (notes.isNotBlank()) put("notes", notes.take(500))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    companion object {
        fun encodeScheduleLabel(mode: String, intervalHours: Int): String = when (mode) {
            "Frequently" -> "FREQ:${intervalHours.coerceIn(1, 12)}H"
            "Daily" -> "DAILY"
            "Once" -> "ONCE"
            else -> "CUSTOM"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class AviaryShowcase(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val ownerId: String = "",
    val aviaryCode: String = "",
    val aviaryName: String = "",
    val ownerDisplayName: String = "",
    val visibility: String = "Off",
    val privateAccessCode: String = "",
    val allowedAviaryIds: List<String> = emptyList(),
    val allowedAviaryCodes: List<String> = emptyList(),
    val allowedMemberUids: List<String> = emptyList(),
    val contactName: String = "",
    val contactPhone: String = "",
    val contactEmail: String = "",
    val cityLocation: String = "",
    val headline: String = "",
    val bio: String = "",
    val items: List<Map<String, String>> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("ownerId", ownerId)
        if (aviaryCode.isNotBlank()) put("aviaryCode", aviaryCode.trim().uppercase().take(20))
        put("aviaryName", aviaryName.trim().take(80))
        if (ownerDisplayName.isNotBlank()) put("ownerDisplayName", ownerDisplayName.trim().take(80))
        put("visibility", visibility.takeIf { it in listOf("Off", "Private", "Public") } ?: "Off")
        if (privateAccessCode.isNotBlank()) put("privateAccessCode", privateAccessCode.trim().take(24))
        put("allowedAviaryIds", allowedAviaryIds.distinct().take(50))
        put("allowedAviaryCodes", allowedAviaryCodes.map { it.trim().uppercase() }.filter { it.isNotBlank() }.distinct().take(50))
        put("allowedMemberUids", allowedMemberUids.distinct().take(200))
        if (contactName.isNotBlank()) put("contactName", contactName.trim().take(80))
        if (contactPhone.isNotBlank()) put("contactPhone", contactPhone.trim().take(40))
        if (contactEmail.isNotBlank()) put("contactEmail", contactEmail.trim().take(120))
        if (cityLocation.isNotBlank()) put("cityLocation", cityLocation.trim().take(120))
        if (headline.isNotBlank()) put("headline", headline.trim().take(140))
        if (bio.isNotBlank()) put("bio", bio.trim().take(500))
        put("items", items.take(50))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}
