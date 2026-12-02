package com.example.data.repository

import com.example.data.model.Aviary
import com.example.data.model.AviaryTask
import com.example.data.model.Bird
import com.example.data.model.Cage
import com.example.data.model.Chick
import com.example.data.model.Customer
import com.example.data.model.HealthRecord
import com.example.data.model.InventoryItem
import com.example.data.model.LedgerEntry
import com.example.data.model.NotificationItem
import com.example.data.model.PetAnimal
import com.example.data.model.Sale
import com.example.data.model.Supplier
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class OperationsRepository(
    private val db: FirebaseFirestore,
    private val coreRepo: AviaryCoreRepository,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required.")

    fun observeCages(aviaryId: String, uid: String): Flow<List<Cage>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "cages")

    fun observeInventory(aviaryId: String, uid: String): Flow<List<InventoryItem>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "inventory")

    fun observeSuppliers(aviaryId: String, uid: String): Flow<List<Supplier>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "suppliers")

    fun observeHealthRecords(aviaryId: String, uid: String): Flow<List<HealthRecord>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "health_records")

    fun observeCustomers(aviaryId: String, uid: String): Flow<List<Customer>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "customers")

    fun observeSales(aviaryId: String, uid: String): Flow<List<Sale>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "sales")

    fun observeExpenses(aviaryId: String, uid: String): Flow<List<LedgerEntry>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "expenses")

    fun observeIncome(aviaryId: String, uid: String): Flow<List<LedgerEntry>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "income")

    fun observeTasks(aviaryId: String, uid: String): Flow<List<AviaryTask>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "tasks")

    fun observeNotifications(aviaryId: String, uid: String): Flow<List<NotificationItem>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "notifications")

    suspend fun saveCage(aviary: Aviary, cage: Cage): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("cages")
        val docRef = if (cage.id.isBlank()) col.document() else col.document(cage.id)
        return try {
            val uid = requireUserId()
            if (cage.id.isBlank()) {
                docRef.set(cage.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "cageNumber" to cage.cageNumber.trim().take(40),
                        "sectionName" to cage.sectionName.trim().take(80),
                        "cageType" to cage.cageType.trim().take(60),
                        "dimensionsCm" to cage.dimensionsCm.take(60),
                        "capacity" to cage.capacity.coerceIn(1L, 1000L),
                        "nestBoxCount" to cage.nestBoxCount.coerceIn(0L, 100L),
                        "quarantineZone" to cage.quarantineZone,
                        "photoPath" to cage.photoPath.take(300),
                        "cleaningLogs" to cage.cleaningLogs.take(200),
                        "maintenanceLogs" to cage.maintenanceLogs.take(200),
                        "notes" to cage.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveSupplier(aviary: Aviary, supplier: Supplier): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("suppliers")
        val docRef = if (supplier.id.isBlank()) col.document() else col.document(supplier.id)
        return try {
            val uid = requireUserId()
            if (supplier.id.isBlank()) {
                docRef.set(supplier.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to supplier.name.trim().take(100),
                        "phone" to supplier.phone.take(40),
                        "location" to supplier.location.take(150),
                        "notes" to supplier.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveInventoryItem(aviary: Aviary, item: InventoryItem): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("inventory")
        val docRef = if (item.id.isBlank()) col.document() else col.document(item.id)
        return try {
            val uid = requireUserId()
            if (item.id.isBlank()) {
                docRef.set(item.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "category" to item.category.take(60),
                        "productName" to item.productName.trim().take(100),
                        "quantity" to item.quantity.coerceAtLeast(0.0),
                        "unit" to item.unit.take(30),
                        "unitPrice" to item.unitPrice.coerceAtLeast(0.0),
                        "supplierId" to item.supplierId.take(128),
                        "supplierName" to item.supplierName.take(100),
                        "purchaseDate" to item.purchaseDate.take(32),
                        "expiryDate" to item.expiryDate.take(32),
                        "minStockLevel" to item.minStockLevel.coerceAtLeast(0.0),
                        "consumptionLogs" to item.consumptionLogs.take(300),
                        "notes" to item.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveHealthRecord(
        aviary: Aviary,
        record: HealthRecord,
        alsoLogMedicalExpense: Boolean,
    ): Result<String> {
        val aviaryRef = db.collection("aviaries").document(aviary.id)
        val docRef = if (record.id.isBlank()) aviaryRef.collection("health_records").document()
        else aviaryRef.collection("health_records").document(record.id)
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            if (record.id.isBlank()) {
                batch.set(docRef, record.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap())
                if (record.subjectType == "Bird") {
                    val birdUpdates = mutableMapOf<String, Any>(
                        "healthStatus" to if (record.quarantined) "Quarantined" else record.recoveryStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (record.vaccination.isNotBlank()) birdUpdates["vaccinationSummary"] = record.vaccination.take(300)
                    if (record.quarantined && record.isolationCageId.isNotBlank()) {
                        birdUpdates["cageId"] = record.isolationCageId
                        birdUpdates["cageLabel"] = "Quarantine"
                    }
                    batch.update(aviaryRef.collection("birds").document(record.subjectId), birdUpdates)
                } else if (record.subjectType == "Animal") {
                    val animalUpdates = mutableMapOf<String, Any>(
                        "healthStatus" to if (record.quarantined) "Quarantined" else record.recoveryStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (record.vaccination.isNotBlank()) animalUpdates["vaccinationSummary"] = record.vaccination.take(300)
                    batch.update(aviaryRef.collection("animals").document(record.subjectId), animalUpdates)
                } else {
                    batch.update(
                        aviaryRef.collection("chicks").document(record.subjectId),
                        mapOf(
                            "healthStatus" to if (record.quarantined) "Quarantined" else record.recoveryStatus,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (alsoLogMedicalExpense && record.medicalExpense > 0.0) {
                    val expRef = aviaryRef.collection("expenses").document()
                    val expense = LedgerEntry(
                        aviaryId = aviary.id,
                        memberUids = aviary.memberUids,
                        category = if (record.vetName.isNotBlank()) "Veterinary expenses" else "Medicines",
                        title = "Medical: ${record.subjectLabel.ifBlank { record.subjectId }}",
                        amount = record.medicalExpense,
                        date = record.recordDate,
                        birdId = if (record.subjectType == "Bird") record.subjectId else "",
                        notes = record.diagnosis,
                        createdBy = uid
                    )
                    batch.set(expRef, expense.toCreateMap())
                }
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "recoveryStatus" to record.recoveryStatus.take(60),
                        "quarantined" to record.quarantined,
                        "diagnosis" to record.diagnosis.take(500),
                        "medication" to record.medication.take(200),
                        "dosageInstructions" to record.dosageInstructions.take(300),
                        "followUpDate" to record.followUpDate.take(32),
                        "notes" to record.notes.take(1500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            coreRepo.appendActivityLog(aviary, "HEALTH", record.subjectType, record.subjectId, "Logged health record: ${record.recoveryStatus}")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveCustomer(aviary: Aviary, customer: Customer): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("customers")
        val docRef = if (customer.id.isBlank()) col.document() else col.document(customer.id)
        return try {
            val uid = requireUserId()
            if (customer.id.isBlank()) {
                docRef.set(customer.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to customer.name.trim().take(100),
                        "phone" to customer.phone.take(40),
                        "location" to customer.location.take(150),
                        "enquiries" to customer.enquiries.take(100),
                        "notes" to customer.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun completeSale(
        aviary: Aviary,
        sale: Sale,
        bird: Bird? = null,
        chick: Chick? = null,
        animal: PetAnimal? = null,
    ): Result<String> {
        val aviaryRef = db.collection("aviaries").document(aviary.id)
        val saleRef = aviaryRef.collection("sales").document()
        val incomeRef = aviaryRef.collection("income").document()
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val profit = sale.sellingPrice - sale.purchaseCost
            val createdSale = sale.copy(
                aviaryId = aviary.id,
                memberUids = aviary.memberUids,
                profit = profit,
                createdBy = uid
            )
            batch.set(saleRef, createdSale.toCreateMap())

            if (bird != null) {
                batch.update(
                    aviaryRef.collection("birds").document(bird.id),
                    mapOf("availabilityStatus" to "Sold", "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            if (animal != null) {
                batch.update(
                    aviaryRef.collection("animals").document(animal.id),
                    mapOf("availabilityStatus" to "Sold", "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            if (chick != null) {
                batch.update(
                    aviaryRef.collection("chicks").document(chick.id),
                    mapOf("status" to "Sold", "updatedAt" to FieldValue.serverTimestamp())
                )
                if (chick.pairId.isNotBlank()) {
                    batch.update(
                        aviaryRef.collection("breeding_pairs").document(chick.pairId),
                        mapOf("chicksSoldCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            }

            if (sale.amountPaid > 0.0) {
                val category = when (sale.subjectType) {
                    "Chick" -> "Chick sales"
                    "Egg" -> "Egg sales"
                    "Animal" -> "Pet / Animal sales"
                    else -> "Bird sales"
                }
                val income = LedgerEntry(
                    aviaryId = aviary.id,
                    memberUids = aviary.memberUids,
                    category = category,
                    title = "Invoice ${sale.invoiceNumber} - ${sale.customerName}",
                    amount = sale.amountPaid,
                    date = sale.saleDate,
                    saleId = saleRef.id,
                    speciesId = sale.speciesId,
                    birdId = sale.subjectId,
                    createdBy = uid
                )
                batch.set(incomeRef, income.toCreateMap())
            }
            batch.commit().await()
            coreRepo.appendActivityLog(aviary, "SALE", sale.subjectType, sale.subjectId, "Sold to ${sale.customerName} (${sale.invoiceNumber})")
            Result.success(saleRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, saleRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateSalePayment(
        aviary: Aviary,
        sale: Sale,
        additionalPayment: Double,
        paymentMethod: String,
        dateStr: String,
    ): Result<Unit> {
        val aviaryRef = db.collection("aviaries").document(aviary.id)
        val saleRef = aviaryRef.collection("sales").document(sale.id)
        return try {
            val uid = requireUserId()
            val newPaid = (sale.amountPaid + additionalPayment).coerceAtMost(sale.sellingPrice)
            val newStatus = when {
                newPaid >= sale.sellingPrice -> "Paid"
                newPaid > 0.0 -> "Partially Paid"
                else -> "Pending"
            }
            val batch = db.batch()
            batch.update(
                saleRef,
                mapOf(
                    "amountPaid" to newPaid,
                    "paymentStatus" to newStatus,
                    "paymentMethod" to paymentMethod.take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (additionalPayment > 0.0) {
                val incRef = aviaryRef.collection("income").document()
                val income = LedgerEntry(
                    aviaryId = aviary.id,
                    memberUids = aviary.memberUids,
                    category = "Bird sales",
                    title = "Payment ${sale.invoiceNumber} - ${sale.customerName}",
                    amount = additionalPayment,
                    date = dateStr,
                    saleId = sale.id,
                    speciesId = sale.speciesId,
                    createdBy = uid
                )
                batch.set(incRef, income.toCreateMap())
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, saleRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveExpense(aviary: Aviary, entry: LedgerEntry): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("expenses")
        val docRef = if (entry.id.isBlank()) col.document() else col.document(entry.id)
        return try {
            val uid = requireUserId()
            if (entry.id.isBlank()) {
                docRef.set(entry.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "category" to entry.category.take(60),
                        "title" to entry.title.trim().take(120),
                        "amount" to entry.amount.coerceAtLeast(0.0),
                        "date" to entry.date.take(32),
                        "speciesId" to entry.speciesId.take(128),
                        "pairId" to entry.pairId.take(128),
                        "notes" to entry.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveIncome(aviary: Aviary, entry: LedgerEntry): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("income")
        val docRef = if (entry.id.isBlank()) col.document() else col.document(entry.id)
        return try {
            val uid = requireUserId()
            if (entry.id.isBlank()) {
                docRef.set(entry.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "category" to entry.category.take(60),
                        "title" to entry.title.trim().take(120),
                        "amount" to entry.amount.coerceAtLeast(0.0),
                        "date" to entry.date.take(32),
                        "speciesId" to entry.speciesId.take(128),
                        "pairId" to entry.pairId.take(128),
                        "notes" to entry.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveTask(aviary: Aviary, task: AviaryTask): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("tasks")
        val docRef = if (task.id.isBlank()) col.document() else col.document(task.id)
        return try {
            val uid = requireUserId()
            if (task.id.isBlank()) {
                docRef.set(task.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to task.title.trim().take(150),
                        "category" to task.category.take(60),
                        "dueDate" to task.dueDate.take(32),
                        "priority" to task.priority,
                        "recurrence" to task.recurrence,
                        "completed" to task.completed,
                        "assignedToUid" to task.assignedToUid.take(128),
                        "notes" to task.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleTask(aviaryId: String, taskId: String, completed: Boolean): Result<Unit> {
        val path = "aviaries/$aviaryId/tasks/$taskId"
        return try {
            requireUserId()
            db.document(path).update(mapOf("completed" to completed, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveNotification(aviary: Aviary, item: NotificationItem): Result<String> {
        val docRef = db.collection("aviaries").document(aviary.id).collection("notifications").document()
        return try {
            val uid = requireUserId()
            docRef.set(item.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(aviaryId: String, notificationId: String): Result<Unit> {
        val path = "aviaries/$aviaryId/notifications/$notificationId"
        return try {
            requireUserId()
            db.document(path).update(mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun exportBackupJson(aviaryId: String): Result<String> {
        return try {
            requireUserId()
            val aviaryRef = db.collection("aviaries").document(aviaryId)
            val root = JSONObject()
            root.put("version", 1)
            root.put("aviaryId", aviaryId)
            val collections = listOf(
                "species", "birds", "animals", "breeding_pairs", "clutches", "eggs",
                "incubators", "chicks", "cages", "inventory", "suppliers",
                "health_records", "customers", "sales", "expenses", "income", "tasks", "alarms"
            )
            val collectionsObj = JSONObject()
            for (col in collections) {
                val snap = aviaryRef.collection(col).get().await()
                val arr = JSONArray()
                snap.documents.forEach { doc ->
                    val obj = JSONObject()
                    obj.put("_docId", doc.id)
                    doc.data?.forEach { (k, v) ->
                        if (k != "createdAt" && k != "updatedAt" && k != "memberUids" && k != "aviaryId" && k != "createdBy") {
                            obj.put(k, v)
                        }
                    }
                    arr.put(obj)
                }
                collectionsObj.put(col, arr)
            }
            root.put("collections", collectionsObj)
            Result.success(root.toString(2))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "aviaries/$aviaryId")
            Result.failure(e)
        }
    }

    suspend fun restoreBackupJson(aviary: Aviary, jsonString: String): Result<Int> {
        return try {
            val uid = requireUserId()
            val root = JSONObject(jsonString)
            val collectionsObj = root.getJSONObject("collections")
            val aviaryRef = db.collection("aviaries").document(aviary.id)
            var restoredCount = 0
            val keys = collectionsObj.keys()
            while (keys.hasNext()) {
                val colName = keys.next()
                val arr = collectionsObj.getJSONArray(colName)
                for (i in 0 until arr.length()) {
                    val item = arr.getJSONObject(i)
                    val docId = item.optString("_docId").takeIf { it.matches(Regex("^[a-zA-Z0-9_\\-]+$")) }
                    val docRef = if (docId != null) aviaryRef.collection(colName).document(docId)
                    else aviaryRef.collection(colName).document()

                    val map = mutableMapOf<String, Any>(
                        "aviaryId" to aviary.id,
                        "memberUids" to aviary.memberUids,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    val fieldKeys = item.keys()
                    while (fieldKeys.hasNext()) {
                        val fk = fieldKeys.next()
                        if (fk == "_docId") continue
                        val value = item.get(fk)
                        if (value != JSONObject.NULL) {
                            map[fk] = jsonValueToKotlin(value)
                        }
                    }
                    docRef.set(map).await()
                    restoredCount++
                }
            }
            coreRepo.appendActivityLog(aviary, "RESTORE", "Backup", aviary.id, "Restored $restoredCount records from backup")
            Result.success(restoredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "aviaries/${aviary.id}")
            Result.failure(e)
        }
    }

    private fun jsonValueToKotlin(value: Any): Any = when (value) {
        is JSONArray -> (0 until value.length()).map { jsonValueToKotlin(value.get(it)) }
        is JSONObject -> buildMap<String, Any> {
            val ks = value.keys()
            while (ks.hasNext()) {
                val k = ks.next()
                val v = value.get(k)
                if (v != JSONObject.NULL) put(k, jsonValueToKotlin(v))
            }
        }
        else -> value
    }
}
