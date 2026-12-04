package com.example.data.repository

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = Firebase.auth.currentUser
    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

class AviaryOperationException(
    val step: String,
    override val cause: Throwable
) : Exception("$step: ${cause.message}", cause)

fun Throwable.toUserFriendlyMessage(): String {
    val opError = generateSequence(this) { it.cause }
        .filterIsInstance<AviaryOperationException>()
        .firstOrNull()
    val fsError = generateSequence(this) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    return when (fsError?.code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> {
            val detail = opError?.step?.takeIf { it.isNotBlank() }?.let { " [$it]" }.orEmpty()
            "Permission denied for this aviary action$detail. Check your team role or sign in again."
        }
        FirebaseFirestoreException.Code.UNAVAILABLE ->
            "Offline or network unavailable. Changes will sync when reconnected."
        FirebaseFirestoreException.Code.NOT_FOUND ->
            "Requested aviary record was not found."
        else -> fsError?.localizedMessage ?: localizedMessage ?: "An unexpected error occurred."
    }
}
