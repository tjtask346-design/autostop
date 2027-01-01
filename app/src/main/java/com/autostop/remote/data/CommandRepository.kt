package com.autostop.remote.data

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class CommandDoc(
    val commandId: String = "",
    val pairingId: String = "",
    val controllerUid: String = "",
    val targetUid: String = "",
    val commandType: String = "",
    val payload: String = "",
    val status: String = "PENDING",
    val createdAt: Long = 0L,
    val expiresAt: Long = 0L,
    val executedAt: Long = 0L,
    val executionResult: String = ""
)

object CommandTypes {
    const val EXIT_CURRENT_APP = "EXIT_CURRENT_APP"
    const val LOCK_SCREEN = "LOCK_SCREEN"
    const val CLEAR_RECENTS = "CLEAR_RECENTS"
    const val GET_DEVICE_STATUS = "GET_DEVICE_STATUS"
    const val FULL_OFF = "FULL_OFF"
    const val HIDE_APP = "HIDE_APP"
    const val SHOW_APP = "SHOW_APP"
    const val PRANK_ON = "PRANK_ON"
    const val PRANK_OFF = "PRANK_OFF"
    const val PRANK_MSG = "PRANK_MSG"
}

object CommandStatus {
    const val PENDING = "PENDING"
    const val EXECUTING = "EXECUTING"
    const val SUCCESS = "SUCCESS"
    const val FAILED = "FAILED"
    const val EXPIRED = "EXPIRED"
    const val REJECTED = "REJECTED"
}

class CommandRepository {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun sendCommand(pairing: PairingDoc, commandType: String, payload: String = ""): Result<String> = try {
        if (pairing.status != "APPROVED") {
            throw IllegalStateException("Pairing is not approved")
        }
        val commandId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val doc = CommandDoc(
            commandId = commandId,
            pairingId = pairing.pairingId,
            controllerUid = pairing.controllerUid,
            targetUid = pairing.targetUid,
            commandType = commandType,
            payload = payload,
            status = CommandStatus.PENDING,
            createdAt = now,
            expiresAt = now + 300_000L   // 5 min — offline victim-এর জন্য
        )
        firestore.collection("commands").document(commandId).set(doc).await()
        Result.success(commandId)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun updateStatus(commandId: String, status: String, result: String? = null): Result<Unit> = try {
        val updates = mutableMapOf<String, Any>(
            "status" to status,
            "executedAt" to System.currentTimeMillis()
        )
        if (result != null) updates["executionResult"] = result
        firestore.collection("commands").document(commandId).update(updates).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun getLatestCommand(targetUid: String, controllerUid: String): CommandDoc? = try {
        // Avoid composite index: equality filters only, sort client-side
        val snapshot = firestore.collection("commands")
            .whereEqualTo("targetUid", targetUid)
            .whereEqualTo("controllerUid", controllerUid)
            .limit(50)
            .get().await()
        snapshot.documents
            .mapNotNull { it.toObject(CommandDoc::class.java) }
            .maxByOrNull { it.createdAt }
    } catch (_: Exception) { null }
}
