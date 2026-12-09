package com.example.data.repository

import com.example.data.model.Aviary
import com.example.data.model.Bird
import com.example.data.model.BreedingPair
import com.example.data.model.Chick
import com.example.data.model.Clutch
import com.example.data.model.Egg
import com.example.data.model.Incubator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class BreedingRepository(
    private val db: FirebaseFirestore,
    private val coreRepo: AviaryCoreRepository,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required.")

    fun observePairs(aviaryId: String, uid: String): Flow<List<BreedingPair>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "breeding_pairs")

    fun observeClutches(aviaryId: String, uid: String): Flow<List<Clutch>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "clutches")

    fun observeEggs(aviaryId: String, uid: String): Flow<List<Egg>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "eggs")

    fun observeIncubators(aviaryId: String, uid: String): Flow<List<Incubator>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "incubators")

    fun observeChicks(aviaryId: String, uid: String): Flow<List<Chick>> =
        coreRepo.observeAviaryCollection(aviaryId, uid, "chicks")

    suspend fun savePair(aviary: Aviary, pair: BreedingPair): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("breeding_pairs")
        val docRef = if (pair.id.isBlank()) col.document() else col.document(pair.id)
        return try {
            val uid = requireUserId()
            require(pair.maleBirdId != pair.femaleBirdId) { "Male and female birds must be different" }
            if (pair.id.isBlank()) {
                val batch = db.batch()
                val created = pair.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid)
                batch.set(docRef, created.toCreateMap())
                if (pair.status !in listOf("Separated", "Retired", "Resting")) {
                    val birdsCol = db.collection("aviaries").document(aviary.id).collection("birds")
                    batch.update(birdsCol.document(pair.maleBirdId), mapOf("availabilityStatus" to "Paired", "breedingStatus" to pair.status, "updatedAt" to FieldValue.serverTimestamp()))
                    batch.update(birdsCol.document(pair.femaleBirdId), mapOf("availabilityStatus" to "Paired", "breedingStatus" to pair.status, "updatedAt" to FieldValue.serverTimestamp()))
                }
                batch.commit().await()
                coreRepo.appendActivityLog(aviary, "CREATE", "BreedingPair", docRef.id, "Created pair ${pair.pairCode}")
            } else {
                docRef.update(
                    mapOf(
                        "pairCode" to pair.pairCode.trim().take(40),
                        "maleBirdId" to pair.maleBirdId,
                        "femaleBirdId" to pair.femaleBirdId,
                        "maleLabel" to pair.maleLabel.take(100),
                        "femaleLabel" to pair.femaleLabel.take(100),
                        "speciesId" to pair.speciesId,
                        "speciesName" to pair.speciesName.take(80),
                        "pairingDate" to pair.pairingDate.take(32),
                        "breedingStartDate" to pair.breedingStartDate.take(32),
                        "restUntilDate" to pair.restUntilDate.take(32),
                        "photoPath" to pair.photoPath.take(300),
                        "cageId" to pair.cageId.take(128),
                        "cageLabel" to pair.cageLabel.take(80),
                        "nestBoxCode" to pair.nestBoxCode.take(40),
                        "status" to pair.status,
                        "compatibilityScore" to pair.compatibilityScore.coerceIn(0L, 100L),
                        "compatibilityNotes" to pair.compatibilityNotes.take(500),
                        "seasonLabel" to pair.seasonLabel.take(40),
                        "pairingHistory" to pair.pairingHistory.take(100),
                        "notes" to pair.notes.take(2000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                coreRepo.appendActivityLog(aviary, "UPDATE", "BreedingPair", docRef.id, "Updated pair ${pair.pairCode} (${pair.status})")
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun separateOrReactivatePair(
        aviary: Aviary,
        pair: BreedingPair,
        newStatus: String,
        dateStr: String,
        note: String,
    ): Result<Unit> {
        val pairRef = db.collection("aviaries").document(aviary.id).collection("breeding_pairs").document(pair.id)
        return try {
            requireUserId()
            val event = mapOf("date" to dateStr, "status" to newStatus, "note" to note.take(160))
            val updatedHistory = (pair.pairingHistory + event).takeLast(100)
            val batch = db.batch()
            batch.update(
                pairRef,
                mapOf(
                    "status" to newStatus,
                    "pairingHistory" to updatedHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val birdsCol = db.collection("aviaries").document(aviary.id).collection("birds")
            val birdAvailability = if (newStatus in listOf("Separated", "Retired")) "Available" else "Paired"
            batch.update(birdsCol.document(pair.maleBirdId), mapOf("availabilityStatus" to birdAvailability, "breedingStatus" to newStatus, "updatedAt" to FieldValue.serverTimestamp()))
            batch.update(birdsCol.document(pair.femaleBirdId), mapOf("availabilityStatus" to birdAvailability, "breedingStatus" to newStatus, "updatedAt" to FieldValue.serverTimestamp()))
            batch.commit().await()
            coreRepo.appendActivityLog(aviary, "STATUS", "BreedingPair", pair.id, "Pair ${pair.pairCode} changed to $newStatus")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, pairRef.path)
            Result.failure(e)
        }
    }

    suspend fun deletePair(aviary: Aviary, pair: BreedingPair): Result<Unit> {
        val path = "aviaries/${aviary.id}/breeding_pairs/${pair.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            val birdsCol = db.collection("aviaries").document(aviary.id).collection("birds")
            listOf(pair.maleBirdId, pair.femaleBirdId).filter { it.isNotBlank() }.forEach { bId ->
                runCatching {
                    birdsCol.document(bId).update(
                        mapOf(
                            "availabilityStatus" to "Available",
                            "breedingStatus" to "Not Breeding",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            coreRepo.appendActivityLog(aviary, "DELETE", "BreedingPair", pair.id, "Deleted pair ${pair.pairCode}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveClutch(aviary: Aviary, clutch: Clutch): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("clutches")
        val docRef = if (clutch.id.isBlank()) col.document() else col.document(clutch.id)
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            if (clutch.id.isBlank()) {
                batch.set(docRef, clutch.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap())
                val pairRef = db.collection("aviaries").document(aviary.id).collection("breeding_pairs").document(clutch.pairId)
                batch.update(pairRef, mapOf("clutchesCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()))
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "clutchCode" to clutch.clutchCode.trim().take(40),
                        "layingStartDate" to clutch.layingStartDate.take(32),
                        "incubationMode" to clutch.incubationMode,
                        "incubatorId" to clutch.incubatorId.take(128),
                        "seasonLabel" to clutch.seasonLabel.take(40),
                        "status" to clutch.status.take(40),
                        "notes" to clutch.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            coreRepo.appendActivityLog(aviary, if (clutch.id.isBlank()) "CREATE" else "UPDATE", "Clutch", docRef.id, "Saved clutch ${clutch.clutchCode}")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    companion object {
        private val activeEggStatuses = setOf("Newly Laid", "Under Observation", "Fertile", "Incubating")

        internal fun resolveAutoBreedingStatus(
            pairEggs: List<Egg>,
            isNewEggAdded: Boolean,
            newEggStatus: String,
        ): String? {
            if (pairEggs.isEmpty()) return null
            val hasActiveEggs = pairEggs.any { it.status in activeEggStatuses }
            val allHatched = pairEggs.all { it.status == "Hatched" }
            val allDoneWithSomeHatched = pairEggs.any { it.status == "Hatched" } && !hasActiveEggs
            return when {
                allHatched || allDoneWithSomeHatched -> "Not Breeding"
                hasActiveEggs || (isNewEggAdded && newEggStatus != "Hatched") -> "Breeding"
                else -> null
            }
        }
    }

    suspend fun saveEgg(
        aviary: Aviary,
        egg: Egg,
        allClutchEggs: List<Egg>,
        allPairEggs: List<Egg>,
        pair: BreedingPair? = null,
    ): Result<String> {
        val aviaryRef = db.collection("aviaries").document(aviary.id)
        val col = aviaryRef.collection("eggs")
        val docRef = if (egg.id.isBlank()) col.document() else col.document(egg.id)
        return try {
            val uid = requireUserId()
            val isNewEgg = egg.id.isBlank()
            val updatedEgg = egg.copy(id = docRef.id, aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = egg.createdBy.ifBlank { uid })
            val clutchList = allClutchEggs.filter { it.id != docRef.id } + updatedEgg
            val pairList = allPairEggs.filter { it.id != docRef.id } + updatedEgg

            val pairRef = aviaryRef.collection("breeding_pairs").document(egg.pairId)
            val resolvedPair = pair ?: runCatching {
                pairRef.get().await().toObject(BreedingPair::class.java)
            }.getOrNull()
            val autoStatus = resolveAutoBreedingStatus(
                pairEggs = pairList,
                isNewEggAdded = isNewEgg,
                newEggStatus = egg.status
            )
            val birdsCol = aviaryRef.collection("birds")
            val parentBirdIdsToUpdate = if (autoStatus != null && resolvedPair != null) {
                listOf(resolvedPair.maleBirdId, resolvedPair.femaleBirdId)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .filter { id -> runCatching { birdsCol.document(id).get().await().exists() }.getOrDefault(false) }
            } else {
                emptyList()
            }

            val batch = db.batch()
            if (isNewEgg) {
                batch.set(docRef, updatedEgg.toCreateMap())
            } else {
                batch.update(
                    docRef,
                    mapOf(
                        "eggNumber" to egg.eggNumber.trim().take(40),
                        "layingDate" to egg.layingDate.take(32),
                        "weightGrams" to egg.weightGrams.coerceAtLeast(0.0),
                        "condition" to egg.condition.take(80),
                        "photoPath" to egg.photoPath.take(300),
                        "incubationMode" to egg.incubationMode,
                        "incubatorId" to egg.incubatorId.take(128),
                        "candlingDate" to egg.candlingDate.take(32),
                        "candlingResult" to egg.candlingResult,
                        "candlingPhotoPath" to egg.candlingPhotoPath.take(300),
                        "turningLogs" to egg.turningLogs.take(200),
                        "expectedHatchDate" to egg.expectedHatchDate.take(32),
                        "actualHatchDate" to egg.actualHatchDate.take(32),
                        "status" to egg.status,
                        "statusHistory" to egg.statusHistory.take(50),
                        "seasonLabel" to egg.seasonLabel.take(40),
                        "chickId" to egg.chickId.take(128),
                        "notes" to egg.notes.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Recompute Clutch stats from real records
            val clutchRef = aviaryRef.collection("clutches").document(egg.clutchId)
            batch.update(
                clutchRef,
                mapOf(
                    "totalEggs" to clutchList.size.toLong(),
                    "fertileEggs" to clutchList.count { it.status == "Fertile" || it.candlingResult == "Fertile" || it.status == "Hatched" }.toLong(),
                    "infertileEggs" to clutchList.count { it.status == "Infertile" || it.candlingResult == "Infertile" }.toLong(),
                    "hatchedEggs" to clutchList.count { it.status == "Hatched" }.toLong(),
                    "failedEggs" to clutchList.count { it.status in listOf("Failed to Hatch", "Broken", "Removed", "Dead in shell", "Dead In Shell") }.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Recompute Pair stats + auto breeding status
            val pairUpdates = mutableMapOf<String, Any>(
                "eggsLaidCount" to pairList.size.toLong(),
                "fertileEggsCount" to pairList.count { it.status == "Fertile" || it.candlingResult == "Fertile" || it.status == "Hatched" }.toLong(),
                "hatchedCount" to pairList.count { it.status == "Hatched" }.toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (autoStatus != null) {
                pairUpdates["status"] = autoStatus
            }
            batch.update(pairRef, pairUpdates)

            if (autoStatus != null) {
                parentBirdIdsToUpdate.forEach { birdId ->
                    batch.update(
                        birdsCol.document(birdId),
                        mapOf("breedingStatus" to autoStatus, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            }

            batch.commit().await()
            coreRepo.appendActivityLog(aviary, if (isNewEgg) "CREATE" else "UPDATE", "Egg", docRef.id, "Egg ${egg.eggNumber} (${egg.status})")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun addEggForPair(
        aviary: Aviary,
        pair: BreedingPair,
        egg: Egg,
        existingClutches: List<Clutch>,
        allPairEggs: List<Egg>,
    ): Result<String> {
        val aviaryRef = db.collection("aviaries").document(aviary.id)
        val eggRef = aviaryRef.collection("eggs").document()
        return try {
            val uid = requireUserId()
            val pairClutches = existingClutches.filter { it.pairId == pair.id }
            val resolvedSeasonYear = Regex("(19|20)\\d{2}").find(egg.seasonLabel)?.value
                ?: egg.layingDate.trim().take(4).takeIf { it.length == 4 && it.all { c -> c.isDigit() } }
                ?: Regex("(19|20)\\d{2}").find(pair.seasonLabel)?.value
                ?: pair.seasonLabel
            val explicitClutch = egg.clutchId.takeIf { it.isNotBlank() }?.let { cid ->
                pairClutches.firstOrNull { it.id == cid }
            }
            val seasonMatchingClutches = if (resolvedSeasonYear.isNotBlank()) {
                pairClutches.filter { c ->
                    val cYear = Regex("(19|20)\\d{2}").find(c.seasonLabel)?.value
                        ?: c.layingStartDate.trim().take(4).takeIf { it.length == 4 && it.all { ch -> ch.isDigit() } }
                    cYear == resolvedSeasonYear
                }
            } else pairClutches
            val existingClutch = explicitClutch
                ?: seasonMatchingClutches
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
                    .firstOrNull { it.status == "Active" }
                ?: seasonMatchingClutches.maxByOrNull { it.createdAt?.seconds ?: 0L }
            val creatingClutch = existingClutch == null
            val clutchRef = if (existingClutch == null) {
                aviaryRef.collection("clutches").document()
            } else {
                aviaryRef.collection("clutches").document(existingClutch.id)
            }
            val resolvedEgg = egg.copy(
                id = eggRef.id,
                aviaryId = aviary.id,
                memberUids = aviary.memberUids,
                clutchId = clutchRef.id,
                pairId = pair.id,
                speciesId = pair.speciesId,
                seasonLabel = resolvedSeasonYear,
                createdBy = uid
            )
            val pairList = allPairEggs + resolvedEgg
            val clutchEggsList = pairList.filter { it.clutchId == clutchRef.id }
            val autoStatus = resolveAutoBreedingStatus(
                pairEggs = pairList,
                isNewEggAdded = true,
                newEggStatus = resolvedEgg.status
            ) ?: "Breeding"
            val birdsCol = aviaryRef.collection("birds")
            val parentBirdIdsToUpdate = listOf(pair.maleBirdId, pair.femaleBirdId)
                .filter { it.isNotBlank() }
                .distinct()
                .filter { id -> runCatching { birdsCol.document(id).get().await().exists() }.getOrDefault(false) }

            val batch = db.batch()
            if (creatingClutch) {
                val newClutch = Clutch(
                    aviaryId = aviary.id,
                    memberUids = aviary.memberUids,
                    clutchCode = "CL-${pairClutches.size + 1}",
                    pairId = pair.id,
                    speciesId = pair.speciesId,
                    speciesName = pair.speciesName,
                    layingStartDate = resolvedEgg.layingDate,
                    incubationMode = resolvedEgg.incubationMode,
                    incubatorId = resolvedEgg.incubatorId,
                    seasonLabel = resolvedSeasonYear,
                    totalEggs = clutchEggsList.size.toLong(),
                    fertileEggs = clutchEggsList.count { it.status == "Fertile" || it.candlingResult == "Fertile" || it.status == "Hatched" }.toLong(),
                    infertileEggs = clutchEggsList.count { it.status == "Infertile" || it.candlingResult == "Infertile" }.toLong(),
                    hatchedEggs = clutchEggsList.count { it.status == "Hatched" }.toLong(),
                    failedEggs = clutchEggsList.count { it.status in listOf("Failed to Hatch", "Broken", "Removed", "Dead in shell", "Dead In Shell") }.toLong(),
                    status = "Active",
                    createdBy = uid
                )
                batch.set(clutchRef, newClutch.toCreateMap())
            } else {
                batch.update(
                    clutchRef,
                    mapOf(
                        "totalEggs" to clutchEggsList.size.toLong(),
                        "fertileEggs" to clutchEggsList.count { it.status == "Fertile" || it.candlingResult == "Fertile" || it.status == "Hatched" }.toLong(),
                        "infertileEggs" to clutchEggsList.count { it.status == "Infertile" || it.candlingResult == "Infertile" }.toLong(),
                        "hatchedEggs" to clutchEggsList.count { it.status == "Hatched" }.toLong(),
                        "failedEggs" to clutchEggsList.count { it.status in listOf("Failed to Hatch", "Broken", "Removed", "Dead in shell", "Dead In Shell") }.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(eggRef, resolvedEgg.toCreateMap())
            val pairUpdates = mutableMapOf<String, Any>(
                "eggsLaidCount" to pairList.size.toLong(),
                "fertileEggsCount" to pairList.count { it.status == "Fertile" || it.candlingResult == "Fertile" || it.status == "Hatched" }.toLong(),
                "hatchedCount" to pairList.count { it.status == "Hatched" }.toLong(),
                "status" to autoStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (creatingClutch) {
                pairUpdates["clutchesCount"] = FieldValue.increment(1L)
            }
            batch.update(aviaryRef.collection("breeding_pairs").document(pair.id), pairUpdates)
            parentBirdIdsToUpdate.forEach { birdId ->
                batch.update(
                    birdsCol.document(birdId),
                    mapOf("breedingStatus" to autoStatus, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.commit().await()
            coreRepo.appendActivityLog(aviary, "CREATE", "Egg", eggRef.id, "Added egg ${resolvedEgg.eggNumber} to ${pair.pairCode}")
            Result.success(eggRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, eggRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteEgg(aviary: Aviary, egg: Egg): Result<Unit> {
        if (aviary.id.isBlank() || egg.id.isBlank()) return Result.success(Unit)
        val eggRef = db.collection("aviaries").document(aviary.id).collection("eggs").document(egg.id)
        return try {
            eggRef.delete().await()
            coreRepo.appendActivityLog(aviary, "DELETE", "Egg", egg.id, "Deleted egg ${egg.eggNumber}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, eggRef.path)
            Result.failure(e)
        }
    }

    suspend fun hatchEggAndCreateChick(
        aviary: Aviary,
        egg: Egg,
        pair: BreedingPair?,
        speciesName: String,
        hatchDate: String,
        birthWeightGrams: Double,
        ringNumber: String,
        chickCode: String,
        feedingSchedule: String,
        allClutchEggs: List<Egg>,
        allPairEggs: List<Egg>,
    ): Result<String> {
        val aviaryRef = db.collection("aviaries").document(aviary.id)
        val chickRef = aviaryRef.collection("chicks").document()
        val eggRef = aviaryRef.collection("eggs").document(egg.id)
        return try {
            val uid = requireUserId()
            val pairRef = aviaryRef.collection("breeding_pairs").document(egg.pairId)
            val resolvedPair = pair ?: runCatching {
                pairRef.get().await().toObject(BreedingPair::class.java)
            }.getOrNull()
            val updatedEgg = egg.copy(status = "Hatched", actualHatchDate = hatchDate, chickId = chickRef.id)
            val clutchList = allClutchEggs.filter { it.id != egg.id } + updatedEgg
            val pairList = allPairEggs.filter { it.id != egg.id } + updatedEgg
            val autoStatus = resolveAutoBreedingStatus(
                pairEggs = pairList,
                isNewEggAdded = false,
                newEggStatus = "Hatched"
            )
            val birdsCol = aviaryRef.collection("birds")
            val parentBirdIdsToUpdate = if (autoStatus != null && resolvedPair != null) {
                listOf(resolvedPair.maleBirdId, resolvedPair.femaleBirdId)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .filter { id -> runCatching { birdsCol.document(id).get().await().exists() }.getOrDefault(false) }
            } else {
                emptyList()
            }

            val batch = db.batch()
            val generatedCode = "AVM-${chickRef.id.take(4).uppercase()}-${chickRef.id.takeLast(4).uppercase()}"
            val chick = Chick(
                aviaryId = aviary.id,
                memberUids = aviary.memberUids,
                chickCode = chickCode.ifBlank { "CHK-${egg.eggNumber}" },
                eggId = egg.id,
                clutchId = egg.clutchId,
                pairId = egg.pairId,
                fatherId = resolvedPair?.maleBirdId.orEmpty(),
                motherId = resolvedPair?.femaleBirdId.orEmpty(),
                fatherName = resolvedPair?.maleLabel.orEmpty(),
                motherName = resolvedPair?.femaleLabel.orEmpty(),
                speciesId = egg.speciesId,
                speciesName = speciesName,
                hatchDate = hatchDate,
                ringNumber = ringNumber,
                birthWeightGrams = birthWeightGrams,
                currentWeightGrams = birthWeightGrams,
                growthLogs = if (birthWeightGrams > 0) listOf(
                    mapOf("date" to hatchDate, "weight" to birthWeightGrams.toString(), "note" to "Hatch weight")
                ) else emptyList(),
                feedingSchedule = feedingSchedule,
                publicCode = generatedCode,
                status = "Newly Hatched",
                createdBy = uid
            )
            batch.set(chickRef, chick.toCreateMap())
            batch.update(
                eggRef,
                mapOf(
                    "status" to "Hatched",
                    "actualHatchDate" to hatchDate,
                    "chickId" to chickRef.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                aviaryRef.collection("clutches").document(egg.clutchId),
                mapOf(
                    "hatchedEggs" to clutchList.count { it.status == "Hatched" }.toLong(),
                    "survivingChicks" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val pairUpdates = mutableMapOf<String, Any>(
                "hatchedCount" to pairList.count { it.status == "Hatched" }.toLong(),
                "survivingChicksCount" to FieldValue.increment(1L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (autoStatus != null) {
                pairUpdates["status"] = autoStatus
            }
            batch.update(pairRef, pairUpdates)

            if (autoStatus != null) {
                parentBirdIdsToUpdate.forEach { birdId ->
                    batch.update(
                        birdsCol.document(birdId),
                        mapOf("breedingStatus" to autoStatus, "updatedAt" to FieldValue.serverTimestamp())
                    )
                }
            }

            batch.commit().await()
            coreRepo.appendActivityLog(aviary, "HATCH", "Chick", chickRef.id, "Hatched egg ${egg.eggNumber} into chick ${chick.chickCode}")
            Result.success(chickRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, chickRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveIncubator(aviary: Aviary, incubator: Incubator): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("incubators")
        val docRef = if (incubator.id.isBlank()) col.document() else col.document(incubator.id)
        return try {
            val uid = requireUserId()
            if (incubator.id.isBlank()) {
                docRef.set(incubator.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap()).await()
            } else {
                docRef.update(
                    mapOf(
                        "incubatorCode" to incubator.incubatorCode.trim().take(40),
                        "name" to incubator.name.trim().take(80),
                        "capacity" to incubator.capacity.coerceIn(1L, 5000L),
                        "targetTempC" to incubator.targetTempC.coerceIn(20.0, 50.0),
                        "targetHumidityPct" to incubator.targetHumidityPct.coerceIn(10.0, 100.0),
                        "turningScheduleHours" to incubator.turningScheduleHours.coerceIn(0L, 48L),
                        "envLogs" to incubator.envLogs.take(200),
                        "maintenanceLogs" to incubator.maintenanceLogs.take(100),
                        "notes" to incubator.notes.take(1000),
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

    suspend fun saveChick(aviary: Aviary, chick: Chick): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("chicks")
        val docRef = if (chick.id.isBlank()) col.document() else col.document(chick.id)
        return try {
            val uid = requireUserId()
            val resolvedCode = chick.publicCode.ifBlank {
                val idPart = docRef.id.uppercase()
                "AVM-${idPart.take(4).padEnd(4, 'X')}-${idPart.takeLast(4).padStart(4, '0')}"
            }
            if (chick.id.isBlank()) {
                docRef.set(
                    chick.copy(
                        aviaryId = aviary.id,
                        memberUids = aviary.memberUids,
                        publicCode = resolvedCode,
                        createdBy = uid
                    ).toCreateMap()
                ).await()
            } else {
                val updateMap = mutableMapOf<String, Any>(
                    "chickCode" to chick.chickCode.trim().take(40),
                    "fatherId" to chick.fatherId.take(128),
                    "motherId" to chick.motherId.take(128),
                    "fatherName" to chick.fatherName.take(80),
                    "motherName" to chick.motherName.take(80),
                    "hatchDate" to chick.hatchDate.take(32),
                    "gender" to chick.gender,
                    "ringNumber" to chick.ringNumber.take(40),
                    "mutation" to chick.mutation.take(80),
                    "splitFor" to chick.splitFor.take(120),
                    "acquiredFrom" to chick.acquiredFrom.take(120),
                    "birthWeightGrams" to chick.birthWeightGrams.coerceAtLeast(0.0),
                    "currentWeightGrams" to chick.currentWeightGrams.coerceAtLeast(0.0),
                    "growthLogs" to chick.growthLogs.take(300),
                    "feedingSchedule" to chick.feedingSchedule.take(300),
                    "weaningDate" to chick.weaningDate.take(32),
                    "healthStatus" to chick.healthStatus.take(80),
                    "mortalityReason" to chick.mortalityReason.take(300),
                    "mortalityDate" to chick.mortalityDate.take(32),
                    "photoPaths" to chick.photoPaths.take(20),
                    "dnaReportLabel" to chick.dnaReportLabel.take(80),
                    "dnaReportPath" to chick.dnaReportPath.take(300),
                    "documentPaths" to chick.documentPaths.take(20),
                    "publicCode" to resolvedCode.take(32),
                    "publicPageEnabled" to chick.publicPageEnabled,
                    "status" to chick.status,
                    "adultBirdId" to chick.adultBirdId.take(128),
                    "notes" to chick.notes.take(1500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (chick.speciesId.isNotBlank()) updateMap["speciesId"] = chick.speciesId.take(128)
                if (chick.speciesName.isNotBlank()) updateMap["speciesName"] = chick.speciesName.trim().take(80)
                docRef.update(updateMap).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteChick(aviary: Aviary, chick: Chick): Result<Unit> {
        if (aviary.id.isBlank() || chick.id.isBlank()) return Result.success(Unit)
        val chickRef = db.collection("aviaries").document(aviary.id).collection("chicks").document(chick.id)
        return try {
            requireUserId()
            chickRef.delete().await()
            coreRepo.appendActivityLog(aviary, "DELETE", "Chick", chick.id, "Removed chick ${chick.chickCode}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, chickRef.path)
            Result.failure(e)
        }
    }

    suspend fun promoteChickToAdultBird(
        aviary: Aviary,
        chick: Chick,
        birdCode: String,
        cageId: String,
        cageLabel: String,
        sellingPrice: Double,
    ): Result<String> {
        val aviaryRef = db.collection("aviaries").document(aviary.id)
        val birdRef = aviaryRef.collection("birds").document()
        val chickRef = aviaryRef.collection("chicks").document(chick.id)
        return try {
            val uid = requireUserId()
            val newBird = Bird(
                aviaryId = aviary.id,
                memberUids = aviary.memberUids,
                birdCode = birdCode.ifBlank { chick.chickCode },
                name = chick.chickCode,
                ringNumber = chick.ringNumber,
                speciesId = chick.speciesId,
                speciesName = chick.speciesName,
                mutation = chick.mutation,
                splitFor = chick.splitFor,
                gender = chick.gender,
                birthDate = chick.hatchDate,
                purchaseDate = chick.hatchDate,
                purchaseSource = chick.acquiredFrom,
                sellingPrice = sellingPrice,
                marketValue = sellingPrice,
                photoPaths = chick.photoPaths,
                dnaReportLabel = chick.dnaReportLabel,
                dnaReportPath = chick.dnaReportPath,
                documentPaths = chick.documentPaths,
                publicCode = chick.publicCode,
                publicPageEnabled = chick.publicPageEnabled,
                fatherId = chick.fatherId,
                motherId = chick.motherId,
                fatherName = chick.fatherName,
                motherName = chick.motherName,
                healthStatus = chick.healthStatus,
                cageId = cageId,
                cageLabel = cageLabel,
                breedingStatus = "Juvenile/Young Adult",
                availabilityStatus = "Available",
                notes = "Promoted from Chick ${chick.chickCode}. ${chick.notes}".trim(),
                createdBy = uid
            )
            val batch = db.batch()
            batch.set(birdRef, newBird.toCreateMap())
            batch.update(
                chickRef,
                mapOf(
                    "status" to "Adult",
                    "adultBirdId" to birdRef.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            coreRepo.appendActivityLog(aviary, "GRADUATE", "Bird", birdRef.id, "Graduated chick ${chick.chickCode} to adult bird registry")
            Result.success(birdRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, birdRef.path)
            Result.failure(e)
        }
    }
}
