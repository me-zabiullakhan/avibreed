package com.example.data.repository

import com.example.data.model.Aviary
import com.example.data.model.AviaryAlarm
import com.example.data.model.AviaryShowcase
import com.example.data.model.NotificationItem
import com.example.data.model.PetAnimal
import com.example.util.SmartDailyCandidate
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CommunityAndAnimalsRepository(
    private val db: FirebaseFirestore,
    private val coreRepo: AviaryCoreRepository,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Sign-In required.")

    // -------------------- PET ANIMALS --------------------

    fun observeAnimals(aviaryId: String, uid: String): Flow<List<PetAnimal>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "animals")

    suspend fun saveAnimal(aviary: Aviary, animal: PetAnimal): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("animals")
        val docRef = if (animal.id.isBlank()) col.document() else col.document(animal.id)
        return try {
            val uid = requireUserId()
            require(animal.animalCode.isNotBlank()) { "Animal ID / Code is required" }
            require(animal.speciesName.isNotBlank()) { "Animal species or type is required" }
            if (animal.id.isBlank()) {
                val payload = animal.copy(
                    aviaryId = aviary.id,
                    memberUids = aviary.memberUids,
                    createdBy = uid
                ).toCreateMap()
                docRef.set(payload).await()
                coreRepo.appendActivityLog(aviary, "CREATE", "Animal", docRef.id, "Added animal ${animal.displayTitle()}")
            } else {
                docRef.update(
                    mapOf(
                        "animalCode" to animal.animalCode.trim().take(40),
                        "name" to animal.name.trim().take(80),
                        "tagOrMicrochip" to animal.tagOrMicrochip.trim().take(40),
                        "speciesId" to animal.speciesId.take(128),
                        "speciesName" to animal.speciesName.trim().take(80),
                        "breedOrMorph" to animal.breedOrMorph.trim().take(80),
                        "category" to animal.category.ifBlank { "Small Mammals" }.take(60),
                        "gender" to animal.gender.takeIf { it in listOf("Male", "Female", "Unknown") }.orEmpty().ifBlank { "Unknown" },
                        "birthDate" to animal.birthDate.take(32),
                        "purchaseDate" to animal.purchaseDate.take(32),
                        "purchasePrice" to animal.purchasePrice.coerceAtLeast(0.0),
                        "purchaseSource" to animal.purchaseSource.take(120),
                        "marketValue" to animal.marketValue.coerceAtLeast(0.0),
                        "sellingPrice" to animal.sellingPrice.coerceAtLeast(0.0),
                        "photoPaths" to animal.photoPaths.take(20),
                        "fatherId" to animal.fatherId.take(128),
                        "motherId" to animal.motherId.take(128),
                        "healthStatus" to animal.healthStatus.take(60),
                        "vaccinationSummary" to animal.vaccinationSummary.take(300),
                        "enclosureLabel" to animal.enclosureLabel.take(80),
                        "dietNotes" to animal.dietNotes.take(400),
                        "breedingStatus" to animal.breedingStatus.take(60),
                        "availabilityStatus" to animal.availabilityStatus,
                        "transferHistory" to animal.transferHistory.take(100),
                        "notes" to animal.notes.take(2000),
                        "archived" to animal.archived,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                coreRepo.appendActivityLog(aviary, "UPDATE", "Animal", docRef.id, "Updated animal ${animal.displayTitle()}")
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnimal(aviary: Aviary, animal: PetAnimal): Result<Unit> {
        val path = "aviaries/${aviary.id}/animals/${animal.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            coreRepo.appendActivityLog(aviary, "DELETE", "Animal", animal.id, "Removed ${animal.displayTitle()}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // -------------------- CUSTOM ALARMS --------------------

    fun observeAlarms(aviaryId: String, uid: String): Flow<List<AviaryAlarm>> =
        coreRepo.observeAviaryCollection<AviaryAlarm>(aviaryId, uid, "alarms")
            .map { list -> list.sortedWith(compareBy({ it.hour }, { it.minute })) }

    suspend fun saveAlarm(aviary: Aviary, alarm: AviaryAlarm): Result<AviaryAlarm> {
        val col = db.collection("aviaries").document(aviary.id).collection("alarms")
        val docRef = if (alarm.id.isBlank()) col.document() else col.document(alarm.id)
        return try {
            val uid = requireUserId()
            require(alarm.title.trim().isNotEmpty()) { "Alarm title is required" }
            val normalized = alarm.copy(
                id = docRef.id,
                aviaryId = aviary.id,
                memberUids = aviary.memberUids,
                title = alarm.title.trim().take(120),
                category = alarm.category.ifBlank { "Custom" }.take(60),
                hour = alarm.hour.coerceIn(0L, 23L),
                minute = alarm.minute.coerceIn(0L, 59L),
                repeatDays = alarm.repeatDays.filter { it in 1L..7L }.distinct().sorted(),
                createdBy = uid
            )
            if (alarm.id.isBlank()) {
                docRef.set(normalized.toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to normalized.title,
                        "category" to normalized.category,
                        "hour" to normalized.hour,
                        "minute" to normalized.minute,
                        "repeatDays" to normalized.repeatDays,
                        "enabled" to normalized.enabled,
                        "soundEnabled" to normalized.soundEnabled,
                        "vibrateEnabled" to normalized.vibrateEnabled,
                        "linkedEntityLabel" to normalized.linkedEntityLabel.take(120),
                        "notes" to normalized.notes.take(500),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(normalized)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleAlarm(aviaryId: String, alarmId: String, enabled: Boolean): Result<Unit> {
        val path = "aviaries/$aviaryId/alarms/$alarmId"
        return try {
            requireUserId()
            db.document(path).update(mapOf("enabled" to enabled, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAlarm(aviaryId: String, alarmId: String): Result<Unit> {
        val path = "aviaries/$aviaryId/alarms/$alarmId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // -------------------- AVIARY SHOWCASE SHARING --------------------

    fun observeMyShowcase(aviaryId: String): Flow<AviaryShowcase?> = flow {
        if (aviaryId.isBlank()) {
            emit(null)
            return@flow
        }
        val uid = auth.currentUser?.uid.orEmpty()
        val path = "showcases/$aviaryId"
        emitAll(
            db.collection("showcases").document(aviaryId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(AviaryShowcase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (fsError != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    fun observePublicShowcases(): Flow<List<AviaryShowcase>> = flow {
        val uid = auth.currentUser?.uid.orEmpty()
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("showcases")
                .whereEqualTo("visibility", "Public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AviaryShowcase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (fsError != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError, OperationType.LIST, "showcases")
                    }
                    emit(emptyList())
                }
        )
    }

    fun observeSharedWithMeShowcases(uid: String): Flow<List<AviaryShowcase>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("showcases")
                .whereEqualTo("visibility", "Private")
                .whereArrayContains("allowedMemberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AviaryShowcase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.ownerId != uid }
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (fsError != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError, OperationType.LIST, "showcases")
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun saveShowcase(aviary: Aviary, showcase: AviaryShowcase): Result<Unit> {
        val docRef = db.collection("showcases").document(aviary.id)
        return try {
            val uid = requireUserId()
            val snap = docRef.get().await()
            val visibility = showcase.visibility.takeIf { it in listOf("Off", "Private", "Public") } ?: "Off"
            val cleanCodes = showcase.allowedAviaryCodes
                .map { it.trim().uppercase() }
                .filter { it.isNotBlank() && !it.equals(aviary.aviaryCode, ignoreCase = true) }
                .distinct()
                .take(50)

            val resolvedIds = mutableListOf<String>()
            val resolvedMemberUids = mutableSetOf<String>()
            val resolvedCodes = mutableListOf<String>()
            for (code in cleanCodes) {
                val entry = coreRepo.lookupAviaryByCode(code).getOrElse {
                    return Result.failure(IllegalArgumentException("Aviary code $code not found. Verify the code and try again."))
                }
                resolvedCodes += entry.aviaryCode
                resolvedIds += entry.aviaryId
                resolvedMemberUids.addAll(entry.memberUids)
            }
            val finalIds = resolvedIds.distinct().take(50)
            val finalUids = resolvedMemberUids.toList().distinct().take(200)
            val finalCode = showcase.aviaryCode.ifBlank { aviary.aviaryCode }.trim().uppercase()

            if (!snap.exists()) {
                val payload = showcase.copy(
                    aviaryId = aviary.id,
                    ownerId = aviary.ownerId,
                    aviaryCode = finalCode,
                    aviaryName = showcase.aviaryName.ifBlank { aviary.name },
                    visibility = visibility,
                    allowedAviaryIds = finalIds,
                    allowedAviaryCodes = resolvedCodes.distinct(),
                    allowedMemberUids = finalUids,
                    createdBy = uid
                ).toCreateMap()
                docRef.set(payload).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "aviaryCode" to finalCode.take(20),
                    "aviaryName" to showcase.aviaryName.ifBlank { aviary.name }.trim().take(80),
                    "ownerDisplayName" to showcase.ownerDisplayName.trim().take(80),
                    "visibility" to visibility,
                    "privateAccessCode" to showcase.privateAccessCode.trim().take(24),
                    "allowedAviaryIds" to finalIds,
                    "allowedAviaryCodes" to resolvedCodes.distinct().take(50),
                    "allowedMemberUids" to finalUids,
                    "contactName" to showcase.contactName.trim().take(80),
                    "contactPhone" to showcase.contactPhone.trim().take(40),
                    "contactEmail" to showcase.contactEmail.trim().take(120),
                    "cityLocation" to showcase.cityLocation.trim().take(120),
                    "headline" to showcase.headline.trim().take(140),
                    "bio" to showcase.bio.trim().take(500),
                    "items" to showcase.items.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun fetchShowcaseById(showcaseIdOrCode: String, accessCode: String): Result<AviaryShowcase> {
        val raw = showcaseIdOrCode.trim()
        if (!raw.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid Aviary Code or Showcase ID."))
        }
        return try {
            val uid = requireUserId()
            val resolvedDocId = if (raw.uppercase().startsWith("AV-")) {
                coreRepo.lookupAviaryByCode(raw.uppercase()).getOrNull()?.aviaryId ?: raw
            } else {
                raw
            }
            val snap = db.collection("showcases").document(resolvedDocId).get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Showcase not found or currently turned off."))
            }
            val showcase = snap.toObject(AviaryShowcase::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Unable to read showcase."))
            if (showcase.visibility == "Off" && showcase.ownerId != uid) {
                return Result.failure(IllegalStateException("This showcase is currently turned off."))
            }
            if (showcase.visibility == "Private" && showcase.ownerId != uid) {
                val allowedByUid = uid in showcase.allowedMemberUids
                if (!allowedByUid) {
                    if (showcase.allowedMemberUids.isNotEmpty()) {
                        return Result.failure(IllegalStateException("This showcase is restricted to selected aviaries."))
                    }
                    if (showcase.privateAccessCode.isNotBlank() &&
                        !showcase.privateAccessCode.equals(accessCode.trim(), ignoreCase = true)
                    ) {
                        return Result.failure(IllegalArgumentException("Incorrect private access code."))
                    }
                }
            }
            Result.success(showcase)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "showcases/$raw")
            Result.failure(e)
        }
    }

    // -------------------- NOTIFICATIONS & SMART DAILY ALERTS --------------------

    suspend fun saveSmartDailyNotifications(aviary: Aviary, items: List<SmartDailyCandidate>): Result<Int> {
        if (items.isEmpty()) return Result.success(0)
        return try {
            val uid = requireUserId()
            val col = db.collection("aviaries").document(aviary.id).collection("notifications")
            val batch = db.batch()
            items.forEach { item ->
                val ref = col.document()
                val notif = NotificationItem(
                    aviaryId = aviary.id,
                    memberUids = aviary.memberUids,
                    title = item.title.take(120),
                    message = item.message.take(500),
                    category = item.category.ifBlank { "Smart Daily" },
                    read = false,
                    createdBy = uid
                )
                batch.set(ref, notif.toCreateMap())
            }
            batch.commit().await()
            Result.success(items.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "aviaries/${aviary.id}/notifications")
            Result.failure(e)
        }
    }

    suspend fun deleteNotifications(aviaryId: String, notificationIds: List<String>): Result<Unit> {
        val cleanIds = notificationIds.filter { it.isNotBlank() }.distinct()
        if (cleanIds.isEmpty()) return Result.success(Unit)
        return try {
            requireUserId()
            val col = db.collection("aviaries").document(aviaryId).collection("notifications")
            cleanIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id -> batch.delete(col.document(id)) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "aviaries/$aviaryId/notifications")
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(aviaryId: String, unreadIds: List<String>): Result<Unit> {
        if (unreadIds.isEmpty()) return Result.success(Unit)
        return try {
            requireUserId()
            val col = db.collection("aviaries").document(aviaryId).collection("notifications")
            unreadIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { id ->
                    batch.update(col.document(id), mapOf("read" to true, "updatedAt" to FieldValue.serverTimestamp()))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "aviaries/$aviaryId/notifications")
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(aviaryId: String, notificationId: String): Result<Unit> {
        val path = "aviaries/$aviaryId/notifications/$notificationId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
