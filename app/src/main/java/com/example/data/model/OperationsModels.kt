package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Cage(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val cageNumber: String = "",
    val sectionName: String = "Main Section",
    val cageType: String = "Breeding Cage",
    val dimensionsCm: String = "",
    val capacity: Long = 2L,
    val nestBoxCount: Long = 1L,
    val quarantineZone: Boolean = false,
    val photoPath: String = "",
    val cleaningLogs: List<Map<String, String>> = emptyList(),
    val maintenanceLogs: List<Map<String, String>> = emptyList(),
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("cageNumber", cageNumber.trim().take(40))
        put("sectionName", sectionName.ifBlank { "Main Section" }.take(80))
        put("cageType", cageType.ifBlank { "Breeding Cage" }.take(60))
        if (dimensionsCm.isNotBlank()) put("dimensionsCm", dimensionsCm.take(60))
        put("capacity", capacity.coerceIn(1L, 1000L))
        put("nestBoxCount", nestBoxCount.coerceIn(0L, 100L))
        put("quarantineZone", quarantineZone)
        if (photoPath.isNotBlank()) put("photoPath", photoPath.take(300))
        put("cleaningLogs", cleaningLogs.take(200))
        put("maintenanceLogs", maintenanceLogs.take(200))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class InventoryItem(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val category: String = "Bird seeds",
    val productName: String = "",
    val quantity: Double = 0.0,
    val unit: String = "kg",
    val unitPrice: Double = 0.0,
    val supplierId: String = "",
    val supplierName: String = "",
    val purchaseDate: String = "",
    val expiryDate: String = "",
    val minStockLevel: Double = 1.0,
    val consumptionLogs: List<Map<String, String>> = emptyList(),
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val totalValue: Double get() = quantity * unitPrice
    val isLowStock: Boolean get() = quantity <= minStockLevel

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("category", category.ifBlank { "Other equipment" }.take(60))
        put("productName", productName.trim().take(100))
        put("quantity", quantity.coerceAtLeast(0.0))
        put("unit", unit.ifBlank { "kg" }.take(30))
        put("unitPrice", unitPrice.coerceAtLeast(0.0))
        if (supplierId.isNotBlank()) put("supplierId", supplierId.take(128))
        if (supplierName.isNotBlank()) put("supplierName", supplierName.take(100))
        if (purchaseDate.isNotBlank()) put("purchaseDate", purchaseDate.take(32))
        if (expiryDate.isNotBlank()) put("expiryDate", expiryDate.take(32))
        put("minStockLevel", minStockLevel.coerceAtLeast(0.0))
        put("consumptionLogs", consumptionLogs.take(300))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Supplier(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val phone: String = "",
    val location: String = "",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("name", name.trim().take(100))
        if (phone.isNotBlank()) put("phone", phone.take(40))
        if (location.isNotBlank()) put("location", location.take(150))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class HealthRecord(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val subjectId: String = "",
    val subjectType: String = "Bird",
    val subjectLabel: String = "",
    val recordDate: String = "",
    val symptoms: String = "",
    val diagnosis: String = "",
    val vetName: String = "",
    val medication: String = "",
    val dosageInstructions: String = "",
    val vaccination: String = "",
    val treatmentStartDate: String = "",
    val treatmentEndDate: String = "",
    val followUpDate: String = "",
    val weightGrams: Double = 0.0,
    val quarantined: Boolean = false,
    val isolationCageId: String = "",
    val recoveryStatus: String = "Under Observation",
    val medicalExpense: Double = 0.0,
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("subjectId", subjectId)
        put("subjectType", subjectType.takeIf { it in listOf("Bird", "Chick", "Animal") } ?: "Bird")
        if (subjectLabel.isNotBlank()) put("subjectLabel", subjectLabel.take(100))
        put("recordDate", recordDate.take(32))
        if (symptoms.isNotBlank()) put("symptoms", symptoms.take(500))
        if (diagnosis.isNotBlank()) put("diagnosis", diagnosis.take(500))
        if (vetName.isNotBlank()) put("vetName", vetName.take(100))
        if (medication.isNotBlank()) put("medication", medication.take(200))
        if (dosageInstructions.isNotBlank()) put("dosageInstructions", dosageInstructions.take(300))
        if (vaccination.isNotBlank()) put("vaccination", vaccination.take(200))
        if (treatmentStartDate.isNotBlank()) put("treatmentStartDate", treatmentStartDate.take(32))
        if (treatmentEndDate.isNotBlank()) put("treatmentEndDate", treatmentEndDate.take(32))
        if (followUpDate.isNotBlank()) put("followUpDate", followUpDate.take(32))
        put("weightGrams", weightGrams.coerceAtLeast(0.0))
        put("quarantined", quarantined)
        if (isolationCageId.isNotBlank()) put("isolationCageId", isolationCageId.take(128))
        put("recoveryStatus", recoveryStatus.ifBlank { "Under Observation" }.take(60))
        put("medicalExpense", medicalExpense.coerceAtLeast(0.0))
        if (notes.isNotBlank()) put("notes", notes.take(1500))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Customer(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val name: String = "",
    val phone: String = "",
    val location: String = "",
    val enquiries: List<Map<String, String>> = emptyList(),
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("name", name.trim().take(100))
        if (phone.isNotBlank()) put("phone", phone.take(40))
        if (location.isNotBlank()) put("location", location.take(150))
        put("enquiries", enquiries.take(100))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class Sale(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val invoiceNumber: String = "",
    val subjectId: String = "",
    val subjectType: String = "Bird",
    val speciesId: String = "",
    val speciesName: String = "",
    val ringNumber: String = "",
    val photoPath: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val sellingPrice: Double = 0.0,
    val amountPaid: Double = 0.0,
    val purchaseCost: Double = 0.0,
    val profit: Double = 0.0,
    val saleDate: String = "",
    val paymentStatus: String = "Paid",
    val paymentMethod: String = "Cash",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val balanceDue: Double get() = (sellingPrice - amountPaid).coerceAtLeast(0.0)

    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("invoiceNumber", invoiceNumber.trim().take(40))
        put("subjectId", subjectId)
        put("subjectType", subjectType.takeIf { it in listOf("Bird", "Chick", "Pair", "Egg", "Animal") } ?: "Bird")
        if (speciesId.isNotBlank()) put("speciesId", speciesId.take(128))
        if (speciesName.isNotBlank()) put("speciesName", speciesName.take(80))
        if (ringNumber.isNotBlank()) put("ringNumber", ringNumber.take(40))
        if (photoPath.isNotBlank()) put("photoPath", photoPath.take(300))
        put("customerId", customerId)
        put("customerName", customerName.trim().take(100))
        put("sellingPrice", sellingPrice.coerceAtLeast(0.0))
        put("amountPaid", amountPaid.coerceAtLeast(0.0))
        put("purchaseCost", purchaseCost.coerceAtLeast(0.0))
        put("profit", profit)
        put("saleDate", saleDate.take(32))
        put("paymentStatus", paymentStatus.takeIf { it in listOf("Paid", "Partially Paid", "Pending") } ?: "Paid")
        if (paymentMethod.isNotBlank()) put("paymentMethod", paymentMethod.take(60))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class LedgerEntry(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val category: String = "",
    val title: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val saleId: String = "",
    val speciesId: String = "",
    val pairId: String = "",
    val birdId: String = "",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("category", category.trim().take(60))
        put("title", title.trim().take(120))
        put("amount", amount.coerceAtLeast(0.0))
        put("date", date.take(32))
        if (saleId.isNotBlank()) put("saleId", saleId.take(128))
        if (speciesId.isNotBlank()) put("speciesId", speciesId.take(128))
        if (pairId.isNotBlank()) put("pairId", pairId.take(128))
        if (birdId.isNotBlank()) put("birdId", birdId.take(128))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AviaryTask(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val category: String = "General",
    val dueDate: String = "",
    val priority: String = "Medium",
    val recurrence: String = "None",
    val completed: Boolean = false,
    val assignedToUid: String = "",
    val linkedEntityId: String = "",
    val notes: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("title", title.trim().take(150))
        put("category", category.ifBlank { "General" }.take(60))
        put("dueDate", dueDate.take(32))
        put("priority", priority.takeIf { it in listOf("Low", "Medium", "High", "Urgent") } ?: "Medium")
        put("recurrence", recurrence.takeIf { it in listOf("None", "Daily", "Weekly", "Monthly") } ?: "None")
        put("completed", completed)
        if (assignedToUid.isNotBlank()) put("assignedToUid", assignedToUid.take(128))
        if (linkedEntityId.isNotBlank()) put("linkedEntityId", linkedEntityId.take(128))
        if (notes.isNotBlank()) put("notes", notes.take(1000))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val title: String = "",
    val message: String = "",
    val category: String = "System",
    val read: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("title", title.trim().take(120))
        put("message", message.trim().take(500))
        put("category", category.ifBlank { "System" }.take(60))
        put("read", read)
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class ActivityLog(
    @DocumentId val id: String = "",
    val aviaryId: String = "",
    val memberUids: List<String> = emptyList(),
    val actorUid: String = "",
    val actorName: String = "",
    val action: String = "",
    val entityType: String = "",
    val entityId: String = "",
    val summary: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("aviaryId", aviaryId)
        put("memberUids", memberUids.distinct().take(50))
        put("actorUid", actorUid)
        put("actorName", actorName.ifBlank { "Keeper" }.take(80))
        put("action", action.take(40))
        put("entityType", entityType.take(60))
        if (entityId.isNotBlank()) put("entityId", entityId.take(128))
        put("summary", summary.take(400))
        put("createdBy", createdBy)
        put("createdAt", FieldValue.serverTimestamp())
    }
}
