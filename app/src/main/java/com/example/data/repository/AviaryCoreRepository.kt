package com.example.data.repository

import android.util.Log
import com.example.data.model.ActivityLog
import com.example.data.model.Aviary
import com.example.data.model.AviaryDirectoryEntry
import com.example.data.model.AviaryMember
import com.example.data.model.Bird
import com.example.data.model.BirdTransferRequest
import com.example.data.model.Species
import com.example.data.model.StaffInvite
import com.example.data.model.UserProfile
import com.example.domain.BreedingAnalytics
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AviaryCoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private val tokenRefreshMutex = Mutex()
    @Volatile
    private var lastForcedTokenRefreshMs = 0L

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Sign in required.")

    private fun extractFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun isTransientAuthPermissionError(error: Throwable): Boolean {
        val code = extractFirestoreException(error)?.code ?: return false
        return code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            code == FirebaseFirestoreException.Code.UNAUTHENTICATED
    }

    private suspend fun refreshAuthTokenThrottled(uid: String, force: Boolean = true) {
        val user = auth.currentUser ?: return
        if (user.uid != uid) return
        tokenRefreshMutex.withLock {
            val now = System.currentTimeMillis()
            // When force is true, allow refresh if at least 400ms passed; when not forced, throttle to 2000ms
            val minInterval = if (force) 400L else 2_000L
            if (now - lastForcedTokenRefreshMs >= minInterval) {
                runCatching { user.getIdToken(force).await() }
                lastForcedTokenRefreshMs = System.currentTimeMillis()
            }
        }
    }

    private suspend fun DocumentReference.getServerFirst(): DocumentSnapshot = try {
        get(Source.SERVER).await()
    } catch (_: Exception) {
        try {
            get(Source.DEFAULT).await()
        } catch (_: Exception) {
            get().await()
        }
    }

    private suspend fun Query.getServerFirst(): QuerySnapshot = try {
        get(Source.SERVER).await()
    } catch (_: Exception) {
        try {
            get(Source.DEFAULT).await()
        } catch (_: Exception) {
            get().await()
        }
    }

    internal inline fun <reified T> observeAviaryCollection(
        aviaryId: String,
        uid: String,
        collectionName: String,
    ): Flow<List<T>> = flow {
        if (aviaryId.isBlank() || uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "aviaries/$aviaryId/$collectionName"
        emitAll(
            db.collection("aviaries").document(aviaryId).collection(collectionName)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(T::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .retryWhen { cause, attempt ->
                    if (isTransientAuthPermissionError(cause) && attempt < 6 && auth.currentUser?.uid == uid) {
                        refreshAuthTokenThrottled(uid, force = true)
                        delay(400L * (attempt + 1))
                        true
                    } else {
                        false
                    }
                }
                .catch { error ->
                    val fsError = extractFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .retryWhen { cause, attempt ->
                    if (isTransientAuthPermissionError(cause) && attempt < 6 && auth.currentUser?.uid == uid) {
                        refreshAuthTokenThrottled(uid, force = true)
                        delay(400L * (attempt + 1))
                        true
                    } else {
                        false
                    }
                }
                .catch { error ->
                    val fsError = extractFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAviaries(uid: String): Flow<List<Aviary>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("aviaries")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Aviary::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .retryWhen { cause, attempt ->
                    if (isTransientAuthPermissionError(cause) && attempt < 6 && auth.currentUser?.uid == uid) {
                        refreshAuthTokenThrottled(uid, force = true)
                        delay(400L * (attempt + 1))
                        true
                    } else {
                        false
                    }
                }
                .catch { error ->
                    val fsError = extractFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, "aviaries")
                    }
                    throw error
                }
        )
    }

    fun observeMembers(aviaryId: String, uid: String): Flow<List<AviaryMember>> =
        observeAviaryCollection(aviaryId, uid, "members")

    fun observeSpecies(aviaryId: String, uid: String): Flow<List<Species>> =
        observeAviaryCollection(aviaryId, uid, "species")

    fun observeBirds(aviaryId: String, uid: String): Flow<List<Bird>> =
        observeAviaryCollection(aviaryId, uid, "birds")

    fun observeActivityLogs(aviaryId: String, uid: String): Flow<List<ActivityLog>> =
        observeAviaryCollection<ActivityLog>(aviaryId, uid, "activity_logs")
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }

    suspend fun ensureUserAndDefaultAviary(user: FirebaseUser, pendingPhoneNumber: String = ""): Result<String> {
        val uid = user.uid
        var currentOp = OperationType.GET
        var currentPath = "users/$uid"
        var createdNewAviaryAcrossAttempts = false
        return try {
            suspend fun runProvisioning(forceTokenRefresh: Boolean): String {
                runCatching { user.getIdToken(forceTokenRefresh).await() }

                val resolvedDisplayName = user.displayName?.trim()?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")?.trim()?.takeIf { it.isNotBlank() }
                    ?: user.phoneNumber?.trim()?.takeIf { it.isNotBlank() }
                    ?: "Aviary Keeper"
                val cleanEmail = user.email.orEmpty().trim().take(120)
                val cleanPhone = pendingPhoneNumber.trim().ifBlank { user.phoneNumber.orEmpty().trim() }.take(40)

                val userRef = db.collection("users").document(uid)
                currentOp = OperationType.GET
                currentPath = "users/$uid"
                val userSnap = userRef.getServerFirst()

                currentOp = OperationType.LIST
                currentPath = "aviaries"
                val aviariesSnap = runCatching {
                    db.collection("aviaries")
                        .whereArrayContains("memberUids", uid)
                        .getServerFirst()
                }.getOrElse { err ->
                    Log.w("AviaryCoreRepository", "aviaries arrayContains query failed, trying ownerId: ${err.localizedMessage}")
                    runCatching {
                        db.collection("aviaries")
                            .whereEqualTo("ownerId", uid)
                            .getServerFirst()
                    }.getOrNull() ?: db.collection("aviaries").limit(0).get(com.google.firebase.firestore.Source.DEFAULT).await()
                }

                if (!forceTokenRefresh && (!userSnap.exists() || aviariesSnap.isEmpty)) {
                    refreshAuthTokenThrottled(uid, force = true)
                    delay(150)
                }

                var activeAviaryId = (userSnap.get("activeAviaryId") as? String).orEmpty()
                var pendingSpeciesSeed: Pair<DocumentReference, List<Pair<String, Species>>>? = null
                if (aviariesSnap.isEmpty) {
                    createdNewAviaryAcrossAttempts = true
                    val aviaryRef = db.collection("aviaries").document()
                    val aviaryId = aviaryRef.id
                    val generatedCode = generateUniqueAviaryCode()
                    val firstWord = resolvedDisplayName
                        .split(Regex("\\s+"))
                        .firstOrNull()
                        ?.takeIf { it.isNotBlank() }
                        ?: "My"
                    val aviaryName = "$firstWord Aviary".take(80)
                    val defaultAviary = Aviary(
                        ownerId = uid,
                        memberUids = listOf(uid),
                        name = aviaryName,
                        contactPhone = cleanPhone,
                        contactEmail = cleanEmail,
                        currencyCode = "USD",
                        useMetricUnits = true,
                        aviaryCode = generatedCode,
                    )
                    currentOp = OperationType.CREATE
                    currentPath = "aviaries/$aviaryId"
                    aviaryRef.set(defaultAviary.toCreateMap()).await()

                    val dirEntry = AviaryDirectoryEntry(
                        aviaryCode = generatedCode,
                        aviaryId = aviaryId,
                        aviaryName = aviaryName,
                        ownerId = uid,
                        ownerName = resolvedDisplayName,
                        memberUids = listOf(uid)
                    )
                    runCatching {
                        db.collection("aviary_directory").document(generatedCode).set(dirEntry.toCreateMap()).await()
                    }

                    val ownerMember = AviaryMember(
                        aviaryId = aviaryId,
                        userId = uid,
                        memberUids = listOf(uid),
                        displayName = resolvedDisplayName,
                        email = cleanEmail,
                        role = "Owner",
                        createdBy = uid,
                    )
                    currentOp = OperationType.CREATE
                    currentPath = "aviaries/$aviaryId/members/$uid"
                    aviaryRef.collection("members").document(uid).set(ownerMember.toCreateMap()).await()

                    pendingSpeciesSeed = aviaryRef to PredefinedSpeciesSeeder.buildDefaultSpecies(aviaryId, uid, listOf(uid))
                    activeAviaryId = aviaryId
                } else {
                    if (activeAviaryId.isBlank() || aviariesSnap.documents.none { it.id == activeAviaryId }) {
                        activeAviaryId = aviariesSnap.documents.first().id
                    }
                    aviariesSnap.documents.forEach { doc ->
                        val existingAviary = doc.toObject(Aviary::class.java)
                        if (existingAviary != null && existingAviary.ownerId == uid) {
                            if (existingAviary.aviaryCode.isBlank()) {
                                ensureAviaryCode(existingAviary)
                            }
                            runCatching {
                                val spCol = db.collection("aviaries").document(doc.id).collection("species")
                                val hasAnySpecies = !spCol.whereArrayContains("memberUids", uid).limit(1).get().await().isEmpty
                                if (!hasAnySpecies) {
                                    PredefinedSpeciesSeeder.buildDefaultSpecies(doc.id, uid, existingAviary.memberUids.ifEmpty { listOf(uid) })
                                        .chunked(400)
                                        .forEach { chunk ->
                                            val batch = db.batch()
                                            chunk.forEach { (spId, sp) ->
                                                batch.set(spCol.document(spId), sp.toCreateMap())
                                            }
                                            batch.commit().await()
                                        }
                                }
                            }
                        }
                    }
                }

                if (!userSnap.exists()) {
                    val monthYear = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(Locale.US)
                    val profile = UserProfile(
                        userId = uid,
                        displayName = resolvedDisplayName,
                        email = cleanEmail,
                        phoneNumber = cleanPhone,
                        memberSince = monthYear,
                        emailVerified = user.isEmailVerified,
                        photoUrl = user.photoUrl?.toString()?.take(900).orEmpty(),
                        activeAviaryId = activeAviaryId,
                        preferredCurrency = "USD",
                        useMetricUnits = true,
                        experienceMode = "Advanced",
                        modeSelected = true,
                    )
                    currentOp = OperationType.CREATE
                    currentPath = "users/$uid"
                    userRef.set(profile.toCreateMap()).await()
                } else {
                    val updates = buildUserProfileRepairUpdates(userSnap, user)
                    if ((userSnap.get("activeAviaryId") as? String).orEmpty() != activeAviaryId) {
                        updates["activeAviaryId"] = activeAviaryId
                    }
                    if ((userSnap.get("memberSince") as? String).isNullOrBlank()) {
                        updates["memberSince"] = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(Locale.US)
                    }
                    if (user.isEmailVerified && (userSnap.get("emailVerified") as? Boolean) != true) {
                        updates["emailVerified"] = true
                    }
                    if (pendingPhoneNumber.trim().isNotBlank() && pendingPhoneNumber.trim().take(40) != (userSnap.get("phoneNumber") as? String)) {
                        updates["phoneNumber"] = pendingPhoneNumber.trim().take(40)
                    } else if (cleanPhone.isNotBlank() && (userSnap.get("phoneNumber") as? String).isNullOrBlank()) {
                        updates["phoneNumber"] = cleanPhone
                    }
                    if (updates.isNotEmpty()) {
                        updates["updatedAt"] = FieldValue.serverTimestamp()
                        currentOp = OperationType.UPDATE
                        currentPath = "users/$uid"
                        val updateRes = runCatching { userRef.update(updates).await() }
                        if (updateRes.isFailure) {
                            val minimalUpdates = mutableMapOf<String, Any>(
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                            if (activeAviaryId.isNotBlank()) minimalUpdates["activeAviaryId"] = activeAviaryId
                            if (userSnap.get("modeSelected") == null) minimalUpdates["modeSelected"] = true
                            val minimalRes = runCatching { userRef.update(minimalUpdates).await() }
                            if (minimalRes.isFailure) {
                                runCatching {
                                    val sanitized = buildSanitizedFullUserProfileMap(userSnap, user, updates)
                                    userRef.set(sanitized).await()
                                }
                            }
                        }
                    }
                }

                if (pendingSpeciesSeed != null) {
                    val (aviaryRef, allSpecies) = pendingSpeciesSeed
                    runCatching {
                        allSpecies.chunked(400).forEach { chunk ->
                            val batch = db.batch()
                            chunk.forEach { (speciesDocId, species) ->
                                batch.set(aviaryRef.collection("species").document(speciesDocId), species.toCreateMap())
                            }
                            batch.commit().await()
                        }
                    }
                }
                return activeAviaryId
            }

            val resolvedId = try {
                runProvisioning(forceTokenRefresh = false)
            } catch (firstErr: FirebaseFirestoreException) {
                if (firstErr.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                    firstErr.code == FirebaseFirestoreException.Code.UNAUTHENTICATED
                ) {
                    delay(350)
                    runProvisioning(forceTokenRefresh = true)
                } else {
                    throw firstErr
                }
            }
            runCatching { user.getIdToken(true).await() }
            Result.success(resolvedId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, currentOp, currentPath)
            Result.failure(AviaryOperationException("${currentOp.value} $currentPath", e))
        }
    }

    private suspend fun <T> withUserRetry(user: FirebaseUser, block: suspend () -> T): T {
        return try {
            block()
        } catch (firstErr: FirebaseFirestoreException) {
            if (firstErr.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
                firstErr.code == FirebaseFirestoreException.Code.UNAUTHENTICATED
            ) {
                delay(250)
                runCatching { user.getIdToken(true).await() }
                block()
            } else {
                throw firstErr
            }
        }
    }

    suspend fun updateUserPreferences(
        preferredCurrency: String,
        useMetricUnits: Boolean,
        activeAviaryId: String? = null,
        dashboardWidgets: List<String>? = null,
        notificationsEnabled: Boolean? = null,
        themeMode: String? = null,
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            withUserRetry(user) {
                val userRef = db.collection("users").document(uid)
                val snap = userRef.getServerFirst()
                if (!snap.exists()) {
                    val profile = buildDefaultUserProfile(
                        user = user,
                        activeAviaryId = activeAviaryId.orEmpty(),
                        preferredCurrency = preferredCurrency.ifBlank { "USD" }.take(8),
                        useMetricUnits = useMetricUnits,
                        themeMode = themeMode?.takeIf { it in listOf("White", "Black", "Sunset", "Auto") } ?: "White",
                        experienceMode = "Advanced",
                        modeSelected = true,
                    )
                    userRef.set(profile.toCreateMap()).await()
                } else {
                    val desired = mutableMapOf<String, Any>(
                        "preferredCurrency" to preferredCurrency.ifBlank { "USD" }.take(8),
                        "useMetricUnits" to useMetricUnits,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (activeAviaryId != null) desired["activeAviaryId"] = activeAviaryId.take(128)
                    if (dashboardWidgets != null) desired["dashboardWidgets"] = dashboardWidgets.take(20)
                    if (notificationsEnabled != null) desired["notificationsEnabled"] = notificationsEnabled
                    if (themeMode != null && themeMode in listOf("White", "Black", "Sunset", "Auto")) {
                        desired["themeMode"] = themeMode
                    }
                    applyResilientUserUpdate(userRef, snap, user, desired)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(AviaryOperationException("update $path", e))
        }
    }

    suspend fun updateDashboardWidgets(widgets: List<String>): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        val clean = widgets.distinct().take(20)
        return try {
            withUserRetry(user) {
                val userRef = db.collection("users").document(uid)
                val snap = userRef.getServerFirst()
                if (!snap.exists()) {
                    val activeAviaryId = runCatching {
                        db.collection("aviaries")
                            .whereArrayContains("memberUids", uid)
                            .limit(1)
                            .getServerFirst()
                            .documents
                            .firstOrNull()
                            ?.id
                            .orEmpty()
                    }.getOrDefault("")
                    val profile = buildDefaultUserProfile(
                        user = user,
                        activeAviaryId = activeAviaryId,
                        modeSelected = true
                    ).copy(dashboardWidgets = clean)
                    userRef.set(profile.toCreateMap()).await()
                } else {
                    applyResilientUserUpdate(
                        userRef,
                        snap,
                        user,
                        mapOf("dashboardWidgets" to clean)
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(AviaryOperationException("update $path", e))
        }
    }

    suspend fun updateThemeMode(themeMode: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        val validTheme = themeMode.takeIf { it in listOf("White", "Black", "Sunset", "Auto") } ?: "White"
        return try {
            withUserRetry(user) {
                val userRef = db.collection("users").document(uid)
                val snap = userRef.getServerFirst()
                if (!snap.exists()) {
                    val activeAviaryId = runCatching {
                        db.collection("aviaries")
                            .whereArrayContains("memberUids", uid)
                            .limit(1)
                            .getServerFirst()
                            .documents
                            .firstOrNull()
                            ?.id
                            .orEmpty()
                    }.getOrDefault("")
                    val profile = buildDefaultUserProfile(
                        user = user,
                        activeAviaryId = activeAviaryId,
                        themeMode = validTheme,
                        experienceMode = "Advanced",
                        modeSelected = true,
                    )
                    userRef.set(profile.toCreateMap()).await()
                } else {
                    val minimal = mapOf(
                        "themeMode" to validTheme,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    applyResilientUserUpdate(userRef, snap, user, minimal)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(AviaryOperationException("update $path", e))
        }
    }

    private fun buildDefaultUserProfile(
        user: FirebaseUser,
        activeAviaryId: String = "",
        preferredCurrency: String = "USD",
        useMetricUnits: Boolean = true,
        themeMode: String = "White",
        experienceMode: String = "Advanced",
        modeSelected: Boolean = true,
    ): UserProfile {
        val monthYear = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(Locale.US)
        return UserProfile(
            userId = user.uid,
            displayName = user.displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                ?: user.phoneNumber?.takeIf { it.isNotBlank() }
                ?: "Aviary Keeper",
            email = user.email.orEmpty().trim().take(120),
            photoUrl = user.photoUrl?.toString()?.take(900).orEmpty(),
            activeAviaryId = activeAviaryId.take(128),
            preferredCurrency = preferredCurrency,
            useMetricUnits = useMetricUnits,
            themeMode = themeMode,
            memberSince = monthYear,
            emailVerified = user.isEmailVerified,
            experienceMode = experienceMode,
            modeSelected = modeSelected,
        )
    }

    private fun buildUserProfileRepairUpdates(snap: DocumentSnapshot, user: FirebaseUser): MutableMap<String, Any> {
        val uid = user.uid
        val updates = mutableMapOf<String, Any>()
        if ((snap.get("userId") as? String) != uid) {
            updates["userId"] = uid
        }
        val existingName = (snap.get("displayName") as? String).orEmpty().trim()
        if (existingName.isEmpty()) {
            updates["displayName"] = (
                user.displayName?.trim()?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                    ?: user.phoneNumber?.takeIf { it.isNotBlank() }
                    ?: "Aviary Keeper"
                ).take(80)
        } else if (existingName.length > 80) {
            updates["displayName"] = existingName.take(80)
        }
        val existingCurrency = (snap.get("preferredCurrency") as? String).orEmpty().trim()
        if (existingCurrency.isEmpty() || existingCurrency.length > 8) {
            updates["preferredCurrency"] = "USD"
        }
        if (snap.get("useMetricUnits") !is Boolean) {
            updates["useMetricUnits"] = true
        }
        if (snap.contains("photoUrl")) {
            val existingPhoto = snap.get("photoUrl") as? String
            if (existingPhoto == null) {
                updates["photoUrl"] = ""
            } else if (existingPhoto.length > 900) {
                updates["photoUrl"] = existingPhoto.take(900)
            }
        }
        if (snap.contains("email")) {
            val existingEmail = snap.get("email") as? String
            if (existingEmail == null) {
                updates["email"] = user.email.orEmpty().trim().take(120)
            } else if (existingEmail.length > 120) {
                updates["email"] = existingEmail.take(120)
            }
        }
        if (snap.contains("activeAviaryId")) {
            val existingAviaryId = snap.get("activeAviaryId") as? String
            if (existingAviaryId == null) {
                updates["activeAviaryId"] = ""
            } else if (existingAviaryId.length > 128) {
                updates["activeAviaryId"] = existingAviaryId.take(128)
            }
        }
        if (snap.contains("notificationsEnabled") && snap.get("notificationsEnabled") !is Boolean) {
            updates["notificationsEnabled"] = true
        }
        if (snap.contains("emailVerified") && snap.get("emailVerified") !is Boolean) {
            updates["emailVerified"] = user.isEmailVerified
        }
        if (snap.get("modeSelected") !is Boolean) {
            updates["modeSelected"] = true
        }
        val existingExperienceMode = snap.get("experienceMode") as? String
        if (existingExperienceMode !in listOf("Simple", "Advanced")) {
            updates["experienceMode"] = "Advanced"
        }
        if (snap.contains("dashboardWidgets")) {
            val rawWidgets = snap.get("dashboardWidgets")
            if (rawWidgets != null && (rawWidgets !is List<*> || rawWidgets.size > 20 || rawWidgets.any { it !is String })) {
                val cleaned = (rawWidgets as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.take(20)
                    ?.takeIf { it.isNotEmpty() }
                    ?: UserProfile.DEFAULT_WIDGETS
                updates["dashboardWidgets"] = cleaned
            }
        }
        val existingTheme = snap.get("themeMode") as? String
        if (snap.contains("themeMode") && existingTheme !in listOf("White", "Black", "Sunset", "Auto")) {
            updates["themeMode"] = "White"
        }
        if (snap.contains("preferredLanguage")) {
            val existingLang = snap.get("preferredLanguage") as? String
            if (existingLang == null) {
                updates["preferredLanguage"] = "English"
            } else if (existingLang.length > 32) {
                updates["preferredLanguage"] = existingLang.take(32)
            }
        }
        if (snap.contains("bio")) {
            val existingBio = snap.get("bio") as? String
            if (existingBio == null) {
                updates["bio"] = ""
            } else if (existingBio.length > 300) {
                updates["bio"] = existingBio.take(300)
            }
        }
        if (snap.contains("memberSince")) {
            val existingSince = snap.get("memberSince") as? String
            if (existingSince == null) {
                updates["memberSince"] = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(Locale.US)
            } else if (existingSince.length > 32) {
                updates["memberSince"] = existingSince.take(32)
            }
        }
        if (snap.contains("phoneNumber")) {
            val existingPhone = snap.get("phoneNumber") as? String
            if (existingPhone == null) {
                updates["phoneNumber"] = ""
            } else if (existingPhone.length > 40) {
                updates["phoneNumber"] = existingPhone.take(40)
            }
        }
        return updates
    }

    private fun buildSanitizedFullUserProfileMap(
        snap: DocumentSnapshot,
        user: FirebaseUser,
        overrides: Map<String, Any>,
    ): Map<String, Any> {
        val uid = user.uid
        val monthYear = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(Locale.US)
        val rawName = (snap.get("displayName") as? String)?.trim().orEmpty()
        val resolvedName = rawName.ifBlank {
            user.displayName?.trim()?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                ?: user.phoneNumber?.takeIf { it.isNotBlank() }
                ?: "Aviary Keeper"
        }.take(80)
        val rawWidgets = (snap.get("dashboardWidgets") as? List<*>)
            ?.filterIsInstance<String>()
            ?.take(20)
            ?: UserProfile.DEFAULT_WIDGETS
        val existingCreatedAt = runCatching { snap.getTimestamp("createdAt") }.getOrNull()
        val map = linkedMapOf<String, Any>(
            "userId" to uid,
            "displayName" to resolvedName,
            "email" to ((snap.get("email") as? String)?.trim().takeIf { !it.isNullOrBlank() } ?: user.email.orEmpty().trim()).take(120),
            "photoUrl" to ((snap.get("photoUrl") as? String) ?: user.photoUrl?.toString().orEmpty()).take(900),
            "activeAviaryId" to (snap.get("activeAviaryId") as? String).orEmpty().take(128),
            "preferredCurrency" to ((snap.get("preferredCurrency") as? String)?.trim()?.takeIf { it.isNotBlank() } ?: "USD").take(8),
            "useMetricUnits" to ((snap.get("useMetricUnits") as? Boolean) ?: true),
            "dashboardWidgets" to rawWidgets,
            "notificationsEnabled" to ((snap.get("notificationsEnabled") as? Boolean) ?: true),
            "themeMode" to ((snap.get("themeMode") as? String)?.takeIf { it in listOf("White", "Black", "Sunset", "Auto") } ?: "White"),
            "phoneNumber" to (snap.get("phoneNumber") as? String).orEmpty().take(40),
            "bio" to (snap.get("bio") as? String).orEmpty().take(300),
            "memberSince" to ((snap.get("memberSince") as? String)?.takeIf { it.isNotBlank() } ?: monthYear).take(32),
            "preferredLanguage" to ((snap.get("preferredLanguage") as? String)?.takeIf { it.isNotBlank() } ?: "English").take(32),
            "emailVerified" to ((snap.get("emailVerified") as? Boolean) ?: user.isEmailVerified),
            "experienceMode" to ((snap.get("experienceMode") as? String)?.takeIf { it in listOf("Simple", "Advanced") } ?: "Advanced"),
            "modeSelected" to ((snap.get("modeSelected") as? Boolean) ?: true),
            "createdAt" to (existingCreatedAt ?: FieldValue.serverTimestamp()),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        overrides.forEach { (k, v) -> map[k] = v }
        return map
    }

    private suspend fun applyResilientUserUpdate(
        userRef: DocumentReference,
        snap: DocumentSnapshot,
        user: FirebaseUser,
        desiredUpdates: Map<String, Any>,
    ) {
        val minimal = desiredUpdates.toMutableMap().apply {
            put("updatedAt", FieldValue.serverTimestamp())
        }
        try {
            userRef.update(minimal).await()
        } catch (firstErr: FirebaseFirestoreException) {
            if (firstErr.code != FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                firstErr.code != FirebaseFirestoreException.Code.UNAUTHENTICATED
            ) {
                throw firstErr
            }
            runCatching { user.getIdToken(true).await() }
            val freshSnap = runCatching { userRef.getServerFirst() }.getOrDefault(snap)
            if (!freshSnap.exists()) {
                val base = buildDefaultUserProfile(user = user, modeSelected = true).toCreateMap().toMutableMap()
                desiredUpdates.forEach { (k, v) -> base[k] = v }
                base["createdAt"] = FieldValue.serverTimestamp()
                base["updatedAt"] = FieldValue.serverTimestamp()
                userRef.set(base).await()
                return
            }
            val repaired = buildUserProfileRepairUpdates(freshSnap, user)
            desiredUpdates.forEach { (k, v) -> repaired[k] = v }
            repaired["updatedAt"] = FieldValue.serverTimestamp()
            try {
                userRef.update(repaired).await()
            } catch (secondErr: FirebaseFirestoreException) {
                if (secondErr.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    val sanitized = buildSanitizedFullUserProfileMap(freshSnap, user, desiredUpdates)
                    userRef.set(sanitized).await()
                } else {
                    throw secondErr
                }
            }
        }
    }

    suspend fun updateExperienceMode(mode: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val normalized = if (mode == "Simple") "Simple" else "Advanced"
            withUserRetry(user) {
                val userRef = db.collection("users").document(uid)
                val snap = userRef.getServerFirst()
                if (!snap.exists()) {
                    val activeAviaryId = runCatching {
                        db.collection("aviaries")
                            .whereArrayContains("memberUids", uid)
                            .limit(1)
                            .getServerFirst()
                            .documents
                            .firstOrNull()
                            ?.id
                            .orEmpty()
                    }.getOrDefault("")
                    val profile = buildDefaultUserProfile(
                        user = user,
                        activeAviaryId = activeAviaryId,
                        experienceMode = normalized,
                        modeSelected = true,
                    )
                    userRef.set(profile.toCreateMap()).await()
                } else {
                    val minimal = mapOf(
                        "experienceMode" to normalized,
                        "modeSelected" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    applyResilientUserUpdate(userRef, snap, user, minimal)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(AviaryOperationException("update $path", e))
        }
    }

    suspend fun updateUserProfileDetails(
        displayName: String,
        phoneNumber: String,
        bio: String,
        photoUrl: String,
        preferredLanguage: String,
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not signed in"))
        val uid = user.uid
        val path = "users/$uid"
        return try {
            require(displayName.trim().isNotEmpty()) { "Display name cannot be empty" }
            withUserRetry(user) {
                val userRef = db.collection("users").document(uid)
                val snap = userRef.getServerFirst()
                if (!snap.exists()) {
                    val profile = buildDefaultUserProfile(user = user, modeSelected = true).copy(
                        displayName = displayName.trim().take(80),
                        phoneNumber = phoneNumber.trim().take(40),
                        bio = bio.trim().take(300),
                        photoUrl = photoUrl.trim().take(900),
                        preferredLanguage = preferredLanguage.ifBlank { "English" }.take(32),
                    )
                    userRef.set(profile.toCreateMap()).await()
                } else {
                    val details = mapOf(
                        "displayName" to displayName.trim().take(80),
                        "phoneNumber" to phoneNumber.trim().take(40),
                        "bio" to bio.trim().take(300),
                        "photoUrl" to photoUrl.trim().take(900),
                        "preferredLanguage" to preferredLanguage.ifBlank { "English" }.take(32),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    applyResilientUserUpdate(userRef, snap, user, details)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(AviaryOperationException("update $path", e))
        }
    }

    suspend fun deleteUserProfileDoc(uid: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun generateUniqueAviaryCode(): String {
        repeat(6) {
            val candidate = BreedingAnalytics.generateAviaryCode()
            val exists = runCatching {
                db.collection("aviary_directory").document(candidate).get().await().exists()
            }.getOrDefault(false)
            if (!exists) return candidate
        }
        return BreedingAnalytics.generateAviaryCode()
    }

    suspend fun ensureAviaryCode(aviary: Aviary): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        if (aviary.aviaryCode.isNotBlank()) return Result.success(aviary.aviaryCode)
        if (aviary.ownerId != uid) return Result.failure(IllegalStateException("Only aviary owner can generate a code"))
        return try {
            val code = generateUniqueAviaryCode()
            db.collection("aviaries").document(aviary.id).update(
                mapOf("aviaryCode" to code, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            val dirEntry = AviaryDirectoryEntry(
                aviaryCode = code,
                aviaryId = aviary.id,
                aviaryName = aviary.name,
                ownerId = aviary.ownerId,
                ownerName = auth.currentUser?.displayName.orEmpty(),
                memberUids = aviary.memberUids
            )
            db.collection("aviary_directory").document(code).set(dirEntry.toCreateMap()).await()
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun lookupAviaryByCode(code: String): Result<AviaryDirectoryEntry> {
        val clean = code.trim().uppercase()
        if (!clean.matches(Regex("^[A-Z0-9\\-]{4,20}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid aviary code (e.g. AV-7K4M9Q)."))
        }
        val path = "aviary_directory/$clean"
        return try {
            requireUserId()
            val snap = db.collection("aviary_directory").document(clean).get().await()
            val entry = if (snap.exists()) {
                snap.toObject(AviaryDirectoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            if (entry == null) {
                Result.failure(IllegalStateException("No aviary found for code $clean."))
            } else {
                Result.success(entry)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun createAviary(
        name: String,
        address: String,
        phone: String,
        email: String,
        currencyCode: String,
        useMetricUnits: Boolean,
        logoPath: String = "",
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val ref = db.collection("aviaries").document()
        return try {
            require(name.trim().isNotEmpty()) { "Aviary name is required" }
            val code = generateUniqueAviaryCode()
            val aviary = Aviary(
                ownerId = uid,
                memberUids = listOf(uid),
                name = name.trim(),
                address = address.trim(),
                contactPhone = phone.trim(),
                contactEmail = email.trim(),
                logoPath = logoPath,
                currencyCode = currencyCode.ifBlank { "USD" },
                useMetricUnits = useMetricUnits,
                aviaryCode = code,
            )
            ref.set(aviary.toCreateMap()).await()
            val dirEntry = AviaryDirectoryEntry(
                aviaryCode = code,
                aviaryId = ref.id,
                aviaryName = name.trim(),
                ownerId = uid,
                ownerName = auth.currentUser?.displayName.orEmpty(),
                memberUids = listOf(uid)
            )
            runCatching {
                db.collection("aviary_directory").document(code).set(dirEntry.toCreateMap()).await()
            }

            val member = AviaryMember(
                aviaryId = ref.id,
                userId = uid,
                memberUids = listOf(uid),
                displayName = auth.currentUser?.displayName ?: "Owner",
                email = auth.currentUser?.email.orEmpty(),
                role = "Owner",
                createdBy = uid,
            )
            ref.collection("members").document(uid).set(member.toCreateMap()).await()
            PredefinedSpeciesSeeder.buildDefaultSpecies(ref.id, uid, listOf(uid))
                .chunked(4)
                .forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { (spId, sp) ->
                        batch.set(ref.collection("species").document(spId), sp.toCreateMap())
                    }
                    batch.commit().await()
                }

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.getServerFirst()
            if (userSnap.exists()) {
                auth.currentUser?.let { currentUser ->
                    applyResilientUserUpdate(userRef, userSnap, currentUser, mapOf("activeAviaryId" to ref.id))
                } ?: userRef.update(
                    mapOf("activeAviaryId" to ref.id, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
            } else {
                auth.currentUser?.let { currentUser ->
                    userRef.set(buildDefaultUserProfile(currentUser, activeAviaryId = ref.id, modeSelected = true).toCreateMap()).await()
                }
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun updateAviary(
        aviaryId: String,
        name: String,
        address: String,
        phone: String,
        email: String,
        currencyCode: String,
        useMetricUnits: Boolean,
        logoPath: String,
    ): Result<Unit> {
        val path = "aviaries/$aviaryId"
        return try {
            requireUserId()
            require(name.trim().isNotEmpty()) { "Aviary name cannot be empty" }
            val aviaryDoc = db.collection("aviaries").document(aviaryId)
            val snap = aviaryDoc.get().await()
            val existingCode = snap.getString("aviaryCode").orEmpty()
            val updates = mapOf(
                "name" to name.trim().take(80),
                "address" to address.trim().take(200),
                "contactPhone" to phone.trim().take(40),
                "contactEmail" to email.trim().take(120),
                "logoPath" to logoPath.take(300),
                "currencyCode" to currencyCode.ifBlank { "USD" }.take(8),
                "useMetricUnits" to useMetricUnits,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            aviaryDoc.update(updates).await()
            if (existingCode.isNotBlank()) {
                runCatching {
                    db.collection("aviary_directory").document(existingCode).update(
                        mapOf("aviaryName" to name.trim().take(80), "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveTeamMember(
        aviary: Aviary,
        memberUid: String,
        displayName: String,
        email: String,
        role: String,
        permissions: Map<String, Boolean>,
    ): Result<Unit> {
        val path = "aviaries/${aviary.id}/members/$memberUid"
        return try {
            val actorUid = requireUserId()
            val cleanUid = memberUid.trim()
            require(cleanUid.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) { "Member UID must be alphanumeric/underscore/hyphen" }
            require(displayName.isNotBlank()) { "Display name required" }
            val updatedMembers = (aviary.memberUids + cleanUid).distinct().take(50)
            val memberDoc = db.collection("aviaries").document(aviary.id)
                .collection("members").document(cleanUid)
            val existingSnap = memberDoc.get().await()

            val batch = db.batch()
            if (updatedMembers != aviary.memberUids) {
                batch.update(
                    db.collection("aviaries").document(aviary.id),
                    mapOf("memberUids" to updatedMembers, "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            if (existingSnap.exists()) {
                batch.update(
                    memberDoc,
                    mapOf(
                        "memberUids" to updatedMembers,
                        "displayName" to displayName.trim().take(80),
                        "email" to email.trim().take(120),
                        "role" to role,
                        "canManageBirds" to (permissions["canManageBirds"] ?: true),
                        "canManageBreeding" to (permissions["canManageBreeding"] ?: true),
                        "canManageHealth" to (permissions["canManageHealth"] ?: true),
                        "canManageFinance" to (permissions["canManageFinance"] ?: false),
                        "canManageTeam" to (permissions["canManageTeam"] ?: false),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val member = AviaryMember(
                    aviaryId = aviary.id,
                    userId = cleanUid,
                    memberUids = updatedMembers,
                    displayName = displayName.trim(),
                    email = email.trim(),
                    role = role,
                    canManageBirds = permissions["canManageBirds"] ?: true,
                    canManageBreeding = permissions["canManageBreeding"] ?: true,
                    canManageHealth = permissions["canManageHealth"] ?: true,
                    canManageFinance = permissions["canManageFinance"] ?: false,
                    canManageTeam = permissions["canManageTeam"] ?: false,
                    createdBy = actorUid
                )
                batch.set(memberDoc, member.toCreateMap())
            }
            batch.commit().await()
            if (aviary.aviaryCode.isNotBlank()) {
                runCatching {
                    db.collection("aviary_directory").document(aviary.aviaryCode).update(
                        mapOf("memberUids" to updatedMembers, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            propagateMemberUids(aviary.id, updatedMembers)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun staffInviteDocId(aviaryCode: String, emailLower: String): String {
        val cleanCode = aviaryCode.trim().uppercase().replace(Regex("[^A-Z0-9\\-]"), "")
        val emailHash = sha256Hex(emailLower.trim().lowercase(Locale.US)).take(16)
        return "${cleanCode}_$emailHash"
    }

    fun observeAviaryStaffInvites(aviaryId: String, uid: String): Flow<List<StaffInvite>> = flow {
        if (aviaryId.isBlank() || uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("staff_invites")
                .whereArrayContains("managerUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.aviaryId == aviaryId && it.status != "Revoked" }
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (fsError != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError, OperationType.LIST, "staff_invites")
                    }
                    emit(emptyList())
                }
        )
    }

    fun observePendingStaffInvitesForEmail(email: String?): Flow<List<StaffInvite>> = flow {
        val cleanEmail = email?.trim()?.lowercase(Locale.US).orEmpty()
        if (cleanEmail.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val uid = auth.currentUser?.uid.orEmpty()
        emitAll(
            db.collection("staff_invites")
                .whereEqualTo("emailLower", cleanEmail)
                .snapshots()
                .map { snap ->
                    snap.toObjects(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.status == "Pending" }
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (fsError != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError, OperationType.LIST, "staff_invites")
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun createOrUpdateStaffInvite(
        aviary: Aviary,
        displayName: String,
        email: String,
        password: String,
        role: String,
        permissions: Map<String, Boolean>,
    ): Result<StaffInvite> {
        val actorUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Google Sign-In required."))
        val emailClean = email.trim()
        val emailLower = emailClean.lowercase(Locale.US)
        val nameClean = displayName.trim()
        if (nameClean.isEmpty()) return Result.failure(IllegalArgumentException("Staff display name is required."))
        if (!emailClean.contains("@") || !emailClean.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter a valid staff email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val normalizedRole = role.takeIf { it in listOf("Admin", "Manager", "Staff", "Viewer") } ?: "Staff"
        val code = if (aviary.aviaryCode.isNotBlank()) aviary.aviaryCode.trim().uppercase()
        else ensureAviaryCode(aviary).getOrElse { return Result.failure(it) }

        val inviteId = staffInviteDocId(code, emailLower)
        val docRef = db.collection("staff_invites").document(inviteId)
        return try {
            val salt = generateSaltHex()
            val passwordHash = sha256Hex("$salt:$password")
            val managerUids = listOf(aviary.ownerId, actorUid).filter { it.isNotBlank() }.distinct().take(50)
            val canBirds = permissions["canManageBirds"] ?: true
            val canBreeding = permissions["canManageBreeding"] ?: true
            val canHealth = permissions["canManageHealth"] ?: true
            val canFinance = permissions["canManageFinance"] ?: false
            val canTeam = permissions["canManageTeam"] ?: false

            val existing = docRef.get().await()
            val invite = StaffInvite(
                id = inviteId,
                aviaryId = aviary.id,
                aviaryCode = code,
                aviaryName = aviary.name,
                ownerId = aviary.ownerId,
                managerUids = managerUids,
                displayName = nameClean,
                email = emailClean,
                emailLower = emailLower,
                salt = salt,
                passwordHash = passwordHash,
                role = normalizedRole,
                canManageBirds = canBirds,
                canManageBreeding = canBreeding,
                canManageHealth = canHealth,
                canManageFinance = canFinance,
                canManageTeam = canTeam,
                status = "Pending",
                createdBy = existing.getString("createdBy")?.takeIf { it.isNotBlank() } ?: actorUid,
            )

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "aviaryName" to aviary.name.trim().take(80),
                        "managerUids" to managerUids,
                        "displayName" to nameClean.take(80),
                        "email" to emailClean.take(120),
                        "emailLower" to emailLower.take(120),
                        "salt" to salt,
                        "passwordHash" to passwordHash,
                        "role" to normalizedRole,
                        "canManageBirds" to canBirds,
                        "canManageBreeding" to canBreeding,
                        "canManageHealth" to canHealth,
                        "canManageFinance" to canFinance,
                        "canManageTeam" to canTeam,
                        "status" to "Pending",
                        "claimedByUid" to "",
                        "claimedByEmail" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(invite.toCreateMap()).await()
            }

            appendActivityLog(aviary, "CREATE", "StaffInvite", inviteId, "Created staff access for $emailClean ($normalizedRole)")
            Result.success(invite)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resetStaffInvitePassword(
        aviary: Aviary,
        invite: StaffInvite,
        newPassword: String,
    ): Result<Unit> {
        val actorUid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Google Sign-In required."))
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val docRef = db.collection("staff_invites").document(invite.id)
        return try {
            val salt = generateSaltHex()
            val passwordHash = sha256Hex("$salt:$newPassword")
            val managerUids = (invite.managerUids + actorUid + aviary.ownerId).filter { it.isNotBlank() }.distinct().take(50)
            docRef.update(
                mapOf(
                    "managerUids" to managerUids,
                    "salt" to salt,
                    "passwordHash" to passwordHash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(aviary, "UPDATE", "StaffInvite", invite.id, "Updated password for ${invite.email}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun revokeStaffInvite(aviary: Aviary, invite: StaffInvite): Result<Unit> {
        val path = "staff_invites/${invite.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            appendActivityLog(aviary, "DELETE", "StaffInvite", invite.id, "Removed staff invite for ${invite.email}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun claimStaffInviteWithCredentials(
        aviaryCodeInput: String,
        emailInput: String,
        passwordInput: String,
        preloadedInvite: StaffInvite? = null,
    ): Result<StaffInvite> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Please sign in first."))
        val uid = user.uid
        val emailLower = emailInput.trim().lowercase(Locale.US)
        if (!emailLower.contains("@") || !emailLower.contains(".")) {
            return Result.failure(IllegalArgumentException("Enter the staff email set by the owner."))
        }
        if (passwordInput.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter the staff password set by the owner."))
        }

        return try {
            val resolvedInvite: StaffInvite? = when {
                preloadedInvite != null -> {
                    val snap = db.collection("staff_invites").document(preloadedInvite.id).get().await()
                    if (snap.exists()) snap.toObject(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else preloadedInvite
                }
                aviaryCodeInput.trim().isNotBlank() -> {
                    val cleanCode = aviaryCodeInput.trim().uppercase()
                    if (!cleanCode.matches(Regex("^[A-Z0-9\\-]{4,20}$"))) {
                        return Result.failure(IllegalArgumentException("Enter a valid aviary code (e.g. AV-7K4M9Q)."))
                    }
                    val docId = staffInviteDocId(cleanCode, emailLower)
                    val snap = db.collection("staff_invites").document(docId).get().await()
                    if (snap.exists()) snap.toObject(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) else null
                }
                emailLower == user.email?.trim()?.lowercase(Locale.US) -> {
                    val snap = db.collection("staff_invites").whereEqualTo("emailLower", emailLower).get().await()
                    snap.toObjects(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .firstOrNull { it.status == "Pending" }
                        ?: snap.toObjects(StaffInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).firstOrNull()
                }
                else -> {
                    return Result.failure(IllegalArgumentException("Enter the Aviary Code provided by your aviary owner."))
                }
            }

            val invite = resolvedInvite
                ?: return Result.failure(IllegalStateException("No matching staff invite found. Check the Aviary Code and Staff Email."))
            if (invite.emailLower != emailLower) {
                return Result.failure(IllegalArgumentException("Staff email does not match this invitation."))
            }
            if (invite.status == "Revoked") {
                return Result.failure(IllegalStateException("This staff invitation was revoked by the owner."))
            }
            if (invite.status == "Active" && invite.claimedByUid.isNotBlank() && invite.claimedByUid != uid) {
                return Result.failure(IllegalStateException("This staff account is already linked to another user."))
            }

            val computedHash = sha256Hex("${invite.salt}:$passwordInput")
            if (computedHash != invite.passwordHash) {
                return Result.failure(IllegalArgumentException("Incorrect staff password. Check with your aviary owner."))
            }

            val inviteRef = db.collection("staff_invites").document(invite.id)
            if (invite.status == "Pending") {
                inviteRef.update(
                    mapOf(
                        "status" to "Active",
                        "claimedByUid" to uid,
                        "claimedByEmail" to (user.email ?: emailLower).take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val dirRef = db.collection("aviary_directory").document(invite.aviaryCode)
            val dirEntry = runCatching {
                dirRef.get().await().toObject(AviaryDirectoryEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }.getOrNull()
            val memberListForDoc = ((dirEntry?.memberUids.orEmpty()) + invite.ownerId + uid)
                .filter { it.isNotBlank() }
                .distinct()
                .take(50)

            val memberRef = db.collection("aviaries").document(invite.aviaryId)
                .collection("members").document(uid)
            val memberSnap = memberRef.get().await()
            if (memberSnap.exists()) {
                memberRef.update(
                    mapOf(
                        "memberUids" to FieldValue.arrayUnion(uid),
                        "displayName" to invite.displayName.ifBlank { user.displayName ?: "Staff" }.take(80),
                        "email" to (user.email ?: invite.email).take(120),
                        "role" to invite.role,
                        "canManageBirds" to invite.canManageBirds,
                        "canManageBreeding" to invite.canManageBreeding,
                        "canManageHealth" to invite.canManageHealth,
                        "canManageFinance" to invite.canManageFinance,
                        "canManageTeam" to invite.canManageTeam,
                        "inviteId" to invite.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val member = AviaryMember(
                    aviaryId = invite.aviaryId,
                    userId = uid,
                    memberUids = memberListForDoc,
                    displayName = invite.displayName.ifBlank { user.displayName ?: "Staff" },
                    email = user.email?.takeIf { it.isNotBlank() } ?: invite.email,
                    role = invite.role,
                    canManageBirds = invite.canManageBirds,
                    canManageBreeding = invite.canManageBreeding,
                    canManageHealth = invite.canManageHealth,
                    canManageFinance = invite.canManageFinance,
                    canManageTeam = invite.canManageTeam,
                    inviteId = invite.id,
                    createdBy = uid
                )
                memberRef.set(member.toCreateMap()).await()
            }

            db.collection("aviaries").document(invite.aviaryId).update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            runCatching {
                dirRef.update(
                    mapOf(
                        "memberUids" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val userRef = db.collection("users").document(uid)
            val userSnap = userRef.getServerFirst()
            if (!userSnap.exists()) {
                val monthYear = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(Locale.US)
                val resolvedName = invite.displayName.ifBlank {
                    user.displayName?.trim()?.takeIf { it.isNotBlank() }
                        ?: invite.email.substringBefore("@").ifBlank { "Aviary Staff" }
                }
                val profile = UserProfile(
                    userId = uid,
                    displayName = resolvedName,
                    email = (user.email?.takeIf { it.isNotBlank() } ?: invite.email).trim().take(120),
                    phoneNumber = user.phoneNumber.orEmpty().trim().take(40),
                    memberSince = monthYear,
                    emailVerified = user.isEmailVerified,
                    photoUrl = user.photoUrl?.toString()?.take(900).orEmpty(),
                    activeAviaryId = invite.aviaryId,
                    preferredCurrency = "USD",
                    useMetricUnits = true,
                    experienceMode = "Advanced",
                    modeSelected = true,
                )
                userRef.set(profile.toCreateMap()).await()
            } else {
                val desired = mutableMapOf<String, Any>("activeAviaryId" to invite.aviaryId)
                if ((userSnap.get("memberSince") as? String).isNullOrBlank()) {
                    desired["memberSince"] = SimpleDateFormat("MMM yyyy", Locale.US).format(Date()).uppercase(Locale.US)
                }
                applyResilientUserUpdate(userRef, userSnap, user, desired)
            }

            Result.success(invite.copy(status = "Active", claimedByUid = uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "staff_invites/${preloadedInvite?.id ?: emailLower}")
            Result.failure(e)
        }
    }

    suspend fun syncAllMemberUids(aviary: Aviary): Result<Unit> {
        return try {
            requireUserId()
            propagateMemberUids(aviary.id, aviary.memberUids)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "aviaries/${aviary.id}")
            Result.failure(e)
        }
    }

    private suspend fun propagateMemberUids(aviaryId: String, memberUids: List<String>) {
        val actorUid = auth.currentUser?.uid ?: return
        val normalizedUids = (memberUids + actorUid).filter { it.isNotBlank() }.distinct().take(50)
        val collections = listOf(
            "members", "species", "birds", "animals", "breeding_pairs", "clutches", "eggs",
            "incubators", "chicks", "cages", "inventory", "suppliers", "health_records",
            "customers", "sales", "expenses", "income", "tasks", "alarms", "notifications"
        )
        val aviaryRef = db.collection("aviaries").document(aviaryId)
        for (col in collections) {
            val snap = runCatching {
                aviaryRef.collection(col)
                    .whereArrayContains("memberUids", actorUid)
                    .get()
                    .await()
            }.getOrNull() ?: continue
            if (snap.isEmpty) continue
            val docsNeedingSync = snap.documents.filter { doc ->
                @Suppress("UNCHECKED_CAST")
                val current = (doc.get("memberUids") as? List<String>).orEmpty()
                !current.containsAll(normalizedUids) || current.size != normalizedUids.size
            }
            docsNeedingSync.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc ->
                    batch.update(doc.reference, mapOf("memberUids" to normalizedUids, "updatedAt" to FieldValue.serverTimestamp()))
                }
                batch.commit().await()
            }
        }
    }

    suspend fun saveSpecies(aviary: Aviary, species: Species): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("species")
        val docRef = if (species.id.isBlank()) col.document() else col.document(species.id)
        return try {
            val uid = requireUserId()
            require(species.name.trim().isNotEmpty()) { "Species name is required" }
            val minC = species.typicalClutchMin.coerceIn(1L, 30L)
            val maxC = species.typicalClutchMax.coerceIn(minC, 40L)
            if (species.id.isBlank()) {
                val payload = species.copy(
                    aviaryId = aviary.id,
                    memberUids = aviary.memberUids,
                    typicalClutchMin = minC,
                    typicalClutchMax = maxC,
                    createdBy = uid
                ).toCreateMap()
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to species.name.trim().take(80),
                        "scientificName" to species.scientificName.trim().take(100),
                        "incubationDays" to species.incubationDays.coerceIn(5L, 120L),
                        "typicalClutchMin" to minC,
                        "typicalClutchMax" to maxC,
                        "breedingMaturityMonths" to species.breedingMaturityMonths.coerceIn(0L, 240L),
                        "mutations" to species.mutations.take(50),
                        "varieties" to species.varieties.take(50),
                        "nestingRequirements" to species.nestingRequirements.take(500),
                        "dietRequirements" to species.dietRequirements.take(500),
                        "breedingSeason" to species.breedingSeason.take(120),
                        "eggChickDevelopmentNotes" to species.eggChickDevelopmentNotes.take(1000),
                        "careNotes" to species.careNotes.take(1000),
                        "category" to species.category.ifBlank { "Finches & Softbills" }.take(60),
                        "animalClass" to (species.animalClass.takeIf { it in listOf("Bird", "Animal") } ?: "Bird"),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            appendActivityLog(aviary, if (species.id.isBlank()) "CREATE" else "UPDATE", "Species", docRef.id, "Saved species ${species.name}")
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun syncPredefinedCatalog(aviary: Aviary): Result<Int> {
        return try {
            val uid = requireUserId()
            val col = db.collection("aviaries").document(aviary.id).collection("species")
            val existingSnap = col.whereArrayContains("memberUids", uid).get().await()
            val existingIds = existingSnap.documents.map { it.id }.toSet()
            val catalog = PredefinedSpeciesSeeder.buildDefaultSpecies(aviary.id, uid, aviary.memberUids)
            val missing = catalog.filter { (id, _) -> id !in existingIds }

            missing.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (id, sp) ->
                    batch.set(col.document(id), sp.toCreateMap())
                }
                batch.commit().await()
            }

            // Ensure existing Zebra Finch species includes Jumbo Finch & Exhibition Jumbo subcategories
            val zebraDoc = existingSnap.documents.firstOrNull { it.id == "sp_zebra_finch" }
            if (zebraDoc != null) {
                @Suppress("UNCHECKED_CAST")
                val existingVars = (zebraDoc.get("varieties") as? List<String>).orEmpty()
                if ("Jumbo Finch" !in existingVars) {
                    val updatedVars = (existingVars + listOf("Jumbo Finch", "Exhibition Jumbo")).distinct().take(50)
                    col.document("sp_zebra_finch").update(
                        mapOf("varieties" to updatedVars, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
            Result.success(missing.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "aviaries/${aviary.id}/species")
            Result.failure(e)
        }
    }

    suspend fun deleteSpecies(aviaryId: String, speciesId: String): Result<Unit> {
        val path = "aviaries/$aviaryId/species/$speciesId"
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

    suspend fun saveBird(aviary: Aviary, bird: Bird): Result<String> {
        val col = db.collection("aviaries").document(aviary.id).collection("birds")
        val docRef = if (bird.id.isBlank()) col.document() else col.document(bird.id)
        return try {
            val uid = requireUserId()
            require(bird.birdCode.isNotBlank()) { "Bird ID / Code is required" }
            require(bird.speciesId.isNotBlank()) { "Species is required" }
            if (bird.id.isBlank()) {
                val payload = bird.copy(
                    aviaryId = aviary.id,
                    memberUids = aviary.memberUids,
                    createdBy = uid
                ).toCreateMap()
                docRef.set(payload).await()
                appendActivityLog(aviary, "CREATE", "Bird", docRef.id, "Registered ${bird.displayTitle()}")
            } else {
                val updates = mutableMapOf<String, Any>(
                    "birdCode" to bird.birdCode.trim().take(40),
                    "name" to bird.name.trim().take(80),
                    "ringNumber" to bird.ringNumber.trim().take(40),
                    "speciesId" to bird.speciesId,
                    "speciesName" to bird.speciesName.trim().take(80),
                    "variety" to bird.variety.trim().take(80),
                    "mutation" to bird.mutation.trim().take(160),
                    "splitFor" to bird.splitFor.trim().take(160),
                    "gender" to bird.gender,
                    "birthDate" to bird.birthDate.take(32),
                    "estimatedAgeMonths" to bird.estimatedAgeMonths.coerceIn(0L, 1200L),
                    "purchaseDate" to bird.purchaseDate.take(32),
                    "purchasePrice" to bird.purchasePrice.coerceAtLeast(0.0),
                    "purchaseSource" to bird.purchaseSource.take(120),
                    "marketValue" to bird.marketValue.coerceAtLeast(0.0),
                    "sellingPrice" to bird.sellingPrice.coerceAtLeast(0.0),
                    "photoPaths" to bird.photoPaths.take(20),
                    "photoTimeline" to bird.photoTimeline.take(50),
                    "dnaReportLabel" to bird.dnaReportLabel.trim().take(80),
                    "dnaReportPath" to bird.dnaReportPath.take(300),
                    "documentPaths" to bird.documentPaths.take(20),
                    "publicCode" to bird.publicCode.trim().take(32),
                    "publicPageEnabled" to bird.publicPageEnabled,
                    "fatherId" to bird.fatherId.take(128),
                    "motherId" to bird.motherId.take(128),
                    "fatherName" to bird.fatherName.trim().take(80),
                    "motherName" to bird.motherName.trim().take(80),
                    "healthStatus" to bird.healthStatus.take(60),
                    "vaccinationSummary" to bird.vaccinationSummary.take(300),
                    "cageId" to bird.cageId.take(128),
                    "cageLabel" to bird.cageLabel.take(80),
                    "breedingStatus" to bird.breedingStatus.take(60),
                    "availabilityStatus" to bird.availabilityStatus,
                    "transferHistory" to bird.transferHistory.take(100),
                    "customFields" to bird.customFields.entries.take(20).associate { it.key.take(40) to it.value.take(200) },
                    "notes" to bird.notes.take(2000),
                    "archived" to bird.archived,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                appendActivityLog(aviary, "UPDATE", "Bird", docRef.id, "Updated ${bird.displayTitle()}")
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun bulkSaveBirds(aviary: Aviary, birds: List<Bird>): Result<Int> {
        return try {
            val uid = requireUserId()
            var count = 0
            birds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { bird ->
                    val ref = db.collection("aviaries").document(aviary.id).collection("birds").document()
                    batch.set(ref, bird.copy(aviaryId = aviary.id, memberUids = aviary.memberUids, createdBy = uid).toCreateMap())
                    count++
                }
                batch.commit().await()
            }
            appendActivityLog(aviary, "BULK_CREATE", "Bird", "", "Bulk registered $count birds")
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "aviaries/${aviary.id}/birds")
            Result.failure(e)
        }
    }

    suspend fun transferBirdCage(
        aviary: Aviary,
        bird: Bird,
        newCageId: String,
        newCageLabel: String,
        dateStr: String,
        reason: String,
    ): Result<Unit> {
        val path = "aviaries/${aviary.id}/birds/${bird.id}"
        return try {
            requireUserId()
            val entry = mapOf(
                "date" to dateStr,
                "from" to (bird.cageLabel.ifBlank { "Unassigned" }),
                "to" to newCageLabel,
                "type" to "Cage Transfer",
                "note" to reason.take(160)
            )
            val newHistory = (bird.transferHistory + entry).takeLast(100)
            db.document(path).update(
                mapOf(
                    "cageId" to newCageId,
                    "cageLabel" to newCageLabel,
                    "transferHistory" to newHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(aviary, "TRANSFER", "Bird", bird.id, "Transferred ${bird.displayTitle()} to $newCageLabel")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun transferBirdBetweenAviaries(
        sourceAviary: Aviary,
        targetAviary: Aviary,
        bird: Bird,
        dateStr: String,
        note: String,
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val entry = mapOf(
                "date" to dateStr,
                "from" to sourceAviary.name,
                "to" to targetAviary.name,
                "type" to "Aviary Transfer",
                "note" to note.take(160)
            )
            val newHistory = (bird.transferHistory + entry).takeLast(100)
            val targetBirdRef = db.collection("aviaries").document(targetAviary.id).collection("birds").document()
            val sourceBirdRef = db.collection("aviaries").document(sourceAviary.id).collection("birds").document(bird.id)

            val movedBird = bird.copy(
                id = "",
                aviaryId = targetAviary.id,
                memberUids = targetAviary.memberUids,
                cageId = "",
                cageLabel = "Incoming Transfer",
                transferHistory = newHistory,
                createdBy = uid
            )
            targetBirdRef.set(movedBird.toCreateMap()).await()
            sourceBirdRef.update(
                mapOf(
                    "availabilityStatus" to "Retired",
                    "archived" to true,
                    "cageId" to "",
                    "cageLabel" to "Transferred to ${targetAviary.name}",
                    "transferHistory" to newHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            appendActivityLog(sourceAviary, "TRANSFER_OUT", "Bird", bird.id, "Transferred ${bird.displayTitle()} to ${targetAviary.name}")
            appendActivityLog(targetAviary, "TRANSFER_IN", "Bird", targetBirdRef.id, "Received ${bird.displayTitle()} from ${sourceAviary.name}")
            Result.success(targetBirdRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "aviaries/${sourceAviary.id}/birds/${bird.id}")
            Result.failure(e)
        }
    }

    fun observeIncomingTransfers(uid: String): Flow<List<BirdTransferRequest>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("bird_transfers")
                .whereArrayContains("targetMemberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BirdTransferRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (fsError != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError, OperationType.LIST, "bird_transfers")
                    }
                    emit(emptyList())
                }
        )
    }

    fun observeOutgoingTransfers(uid: String): Flow<List<BirdTransferRequest>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            db.collection("bird_transfers")
                .whereArrayContains("sourceMemberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(BirdTransferRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (fsError != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError, OperationType.LIST, "bird_transfers")
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun requestBirdTransferByCode(
        sourceAviary: Aviary,
        targetAviaryCode: String,
        bird: Bird,
        note: String,
    ): Result<String> {
        val transferRef = db.collection("bird_transfers").document()
        return try {
            val uid = requireUserId()
            val targetEntry = lookupAviaryByCode(targetAviaryCode).getOrElse { return Result.failure(it) }
            if (targetEntry.aviaryId == sourceAviary.id) {
                return Result.failure(IllegalArgumentException("Target aviary is already the bird's current aviary."))
            }
            val birdSnapshot = buildMap<String, Any> {
                put("birdCode", bird.birdCode.trim().take(40))
                if (bird.name.isNotBlank()) put("name", bird.name.trim().take(80))
                if (bird.ringNumber.isNotBlank()) put("ringNumber", bird.ringNumber.trim().take(40))
                put("speciesId", bird.speciesId)
                put("speciesName", bird.speciesName.trim().take(80))
                if (bird.variety.isNotBlank()) put("variety", bird.variety.trim().take(80))
                if (bird.mutation.isNotBlank()) put("mutation", bird.mutation.trim().take(80))
                put("gender", bird.gender.takeIf { it in listOf("Male", "Female", "Unknown") } ?: "Unknown")
                if (bird.birthDate.isNotBlank()) put("birthDate", bird.birthDate.take(32))
                put("estimatedAgeMonths", bird.estimatedAgeMonths.coerceIn(0L, 1200L))
                if (bird.fatherName.isNotBlank()) put("fatherName", bird.fatherName.trim().take(80))
                if (bird.motherName.isNotBlank()) put("motherName", bird.motherName.trim().take(80))
                if (bird.healthStatus.isNotBlank()) put("healthStatus", bird.healthStatus.take(60))
                if (bird.vaccinationSummary.isNotBlank()) put("vaccinationSummary", bird.vaccinationSummary.take(300))
                if (bird.notes.isNotBlank()) put("notes", bird.notes.take(1500))
                put("photoPaths", bird.photoPaths.take(10))
            }
            val req = BirdTransferRequest(
                sourceAviaryId = sourceAviary.id,
                sourceAviaryCode = sourceAviary.aviaryCode,
                sourceAviaryName = sourceAviary.name,
                sourceMemberUids = sourceAviary.memberUids,
                fromUid = uid,
                fromName = auth.currentUser?.displayName ?: "Keeper",
                targetAviaryId = targetEntry.aviaryId,
                targetAviaryCode = targetEntry.aviaryCode,
                targetAviaryName = targetEntry.aviaryName,
                targetMemberUids = targetEntry.memberUids,
                birdId = bird.id,
                birdTitle = bird.displayTitle(),
                speciesName = bird.speciesName,
                ringNumber = bird.ringNumber,
                gender = bird.gender,
                birdSnapshot = birdSnapshot,
                note = note.trim(),
                status = "Pending",
                sourceSynced = false
            )
            val sourceBirdRef = db.collection("aviaries").document(sourceAviary.id).collection("birds").document(bird.id)
            val batch = db.batch()
            batch.set(transferRef, req.toCreateMap())
            batch.update(
                sourceBirdRef,
                mapOf(
                    "availabilityStatus" to "Reserved",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            appendActivityLog(
                sourceAviary,
                "TRANSFER_REQUEST",
                "Bird",
                bird.id,
                "Sent transfer request for ${bird.displayTitle()} to ${targetEntry.aviaryName} (${targetEntry.aviaryCode})"
            )
            Result.success(transferRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, transferRef.path)
            Result.failure(e)
        }
    }

    suspend fun respondToBirdTransfer(
        transfer: BirdTransferRequest,
        targetAviary: Aviary,
        accept: Boolean,
        matchingSpeciesId: String? = null,
    ): Result<Unit> {
        val transferRef = db.collection("bird_transfers").document(transfer.id)
        return try {
            val uid = requireUserId()
            if (transfer.status != "Pending") {
                return Result.failure(IllegalStateException("Transfer request was already ${transfer.status.lowercase()}."))
            }
            if (accept) {
                val snap = transfer.birdSnapshot
                val targetBirdRef = db.collection("aviaries").document(targetAviary.id).collection("birds").document()
                val dateStr = BreedingAnalytics.todayIso()
                val historyEntry = mapOf(
                    "date" to dateStr,
                    "from" to "${transfer.sourceAviaryName} (${transfer.sourceAviaryCode.ifBlank { transfer.sourceAviaryId }})",
                    "to" to targetAviary.name,
                    "type" to "Aviary Transfer",
                    "note" to transfer.note.take(160)
                )
                @Suppress("UNCHECKED_CAST")
                val photos = (snap["photoPaths"] as? List<String>).orEmpty()
                val importedBird = Bird(
                    aviaryId = targetAviary.id,
                    memberUids = targetAviary.memberUids,
                    birdCode = (snap["birdCode"] as? String).orEmpty().ifBlank { "TR-${targetBirdRef.id.take(6).uppercase()}" },
                    name = (snap["name"] as? String).orEmpty(),
                    ringNumber = (snap["ringNumber"] as? String).orEmpty(),
                    speciesId = matchingSpeciesId?.takeIf { it.isNotBlank() }
                        ?: (snap["speciesId"] as? String).orEmpty().ifBlank { "sp_custom" },
                    speciesName = (snap["speciesName"] as? String).orEmpty().ifBlank { transfer.speciesName.ifBlank { "Bird" } },
                    variety = (snap["variety"] as? String).orEmpty(),
                    mutation = (snap["mutation"] as? String).orEmpty(),
                    gender = (snap["gender"] as? String).orEmpty().ifBlank { transfer.gender },
                    birthDate = (snap["birthDate"] as? String).orEmpty(),
                    estimatedAgeMonths = (snap["estimatedAgeMonths"] as? Number)?.toLong() ?: 0L,
                    fatherName = (snap["fatherName"] as? String).orEmpty(),
                    motherName = (snap["motherName"] as? String).orEmpty(),
                    healthStatus = (snap["healthStatus"] as? String).orEmpty().ifBlank { "Healthy" },
                    vaccinationSummary = (snap["vaccinationSummary"] as? String).orEmpty(),
                    cageLabel = "Incoming Transfer",
                    breedingStatus = "Ready",
                    availabilityStatus = "Available",
                    transferHistory = listOf(historyEntry),
                    notes = (snap["notes"] as? String).orEmpty(),
                    photoPaths = photos,
                    createdBy = uid,
                )
                val batch = db.batch()
                batch.set(targetBirdRef, importedBird.toCreateMap())
                batch.update(
                    transferRef,
                    mapOf(
                        "status" to "Accepted",
                        "respondedBy" to uid,
                        "acceptedBirdId" to targetBirdRef.id,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
                appendActivityLog(
                    targetAviary,
                    "TRANSFER_IN",
                    "Bird",
                    targetBirdRef.id,
                    "Accepted ${transfer.birdTitle} from ${transfer.sourceAviaryName}"
                )
            } else {
                transferRef.update(
                    mapOf(
                        "status" to "Declined",
                        "respondedBy" to uid,
                        "acceptedBirdId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, transferRef.path)
            Result.failure(e)
        }
    }

    suspend fun reconcileOutgoingTransfer(
        sourceAviary: Aviary,
        transfer: BirdTransferRequest,
        currentBirds: List<Bird>,
    ): Result<Unit> {
        if (transfer.sourceAviaryId != sourceAviary.id || transfer.sourceSynced) return Result.success(Unit)
        if (transfer.status !in listOf("Accepted", "Declined")) return Result.success(Unit)
        val transferRef = db.collection("bird_transfers").document(transfer.id)
        return try {
            requireUserId()
            val birdRef = db.collection("aviaries").document(sourceAviary.id).collection("birds").document(transfer.birdId)
            val bird = currentBirds.firstOrNull { it.id == transfer.birdId }
                ?: runCatching { birdRef.get().await().toObject(Bird::class.java) }.getOrNull()
            val batch = db.batch()
            if (bird != null) {
                if (transfer.status == "Accepted") {
                    val entry = mapOf(
                        "date" to BreedingAnalytics.todayIso(),
                        "from" to sourceAviary.name,
                        "to" to "${transfer.targetAviaryName} (${transfer.targetAviaryCode})",
                        "type" to "Aviary Transfer",
                        "note" to transfer.note.take(160)
                    )
                    batch.update(
                        birdRef,
                        mapOf(
                            "availabilityStatus" to "Retired",
                            "archived" to true,
                            "cageId" to "",
                            "cageLabel" to "Transferred to ${transfer.targetAviaryName}",
                            "transferHistory" to (bird.transferHistory + entry).takeLast(100),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    batch.update(
                        birdRef,
                        mapOf(
                            "availabilityStatus" to "Available",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.update(
                transferRef,
                mapOf(
                    "sourceSynced" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteBird(aviary: Aviary, bird: Bird): Result<Unit> {
        val path = "aviaries/${aviary.id}/birds/${bird.id}"
        return try {
            requireUserId()
            db.document(path).delete().await()
            appendActivityLog(aviary, "DELETE", "Bird", bird.id, "Removed ${bird.displayTitle()}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun appendActivityLog(
        aviary: Aviary,
        action: String,
        entityType: String,
        entityId: String,
        summary: String,
    ) {
        val user = auth.currentUser ?: return
        val logRef = db.collection("aviaries").document(aviary.id).collection("activity_logs").document()
        val log = ActivityLog(
            aviaryId = aviary.id,
            memberUids = aviary.memberUids,
            actorUid = user.uid,
            actorName = user.displayName ?: "Keeper",
            action = action,
            entityType = entityType,
            entityId = entityId,
            summary = summary,
            createdBy = user.uid
        )
        runCatching { logRef.set(log.toCreateMap()).await() }
    }
}
