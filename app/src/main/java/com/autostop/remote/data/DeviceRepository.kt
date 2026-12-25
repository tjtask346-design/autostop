package com.autostop.remote.data

import android.content.Context
import android.os.Build
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.random.Random

data class DeviceDoc(
    val deviceId: String = "",
    val deviceName: String = "",
    val model: String = "",
    val androidVersion: Int = 0,
    val fcmToken: String = "",
    val role: String = "both",
    val batteryPercent: Int = 0,
    val accessibilityEnabled: Boolean = false,
    val deviceAdminEnabled: Boolean = false,
    val lastSeen: Long = 0L,
    val registeredAt: Long = 0L,
    val ownerUid: String = "",
    val ownerEmail: String = ""
)

data class PairingDoc(
    val pairingId: String = "",
    val controllerUid: String = "",
    val controllerDeviceId: String = "",
    val controllerEmail: String = "",
    val targetUid: String = "",
    val targetDeviceId: String = "",
    val targetDeviceName: String = "",
    val targetEmail: String = "",
    val targetBattery: Int = 0,
    val targetLastSeen: Long = 0L,
    val targetAccessibilityEnabled: Boolean = false,
    val targetAdminEnabled: Boolean = false,
    val status: String = "PENDING",
    val createdAt: Long = 0L,
    val approvedAt: Long = 0L,
    val revokedAt: Long = 0L
)

class DeviceRepository(private val context: Context) {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val prefs = context.getSharedPreferences("autostop", Context.MODE_PRIVATE)

    val deviceId: String get() = prefs.getString("installation_id", "") ?: ""
    val uid: String get() = auth.currentUser?.uid ?: ""
    val email: String get() = auth.currentUser?.email ?: ""

    suspend fun registerDevice(): Result<DeviceDoc> {
        return try {
            val uid = uid
            if (uid.isEmpty()) return Result.failure(Exception("Not signed in"))
            val fcmToken = try {
                com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
            } catch (_: Exception) { prefs.getString("fcm_token", "") ?: "" }

            val doc = DeviceDoc(
                deviceId = deviceId,
                deviceName = "${Build.MANUFACTURER} ${Build.MODEL}",
                model = Build.MODEL,
                androidVersion = Build.VERSION.SDK_INT,
                fcmToken = fcmToken,
                role = "both",
                batteryPercent = readBattery(),
                accessibilityEnabled = isAccessibilityEnabled(),
                deviceAdminEnabled = isAdminActive(),
                lastSeen = System.currentTimeMillis(),
                registeredAt = System.currentTimeMillis(),
                ownerUid = uid,
                ownerEmail = email
            )
            firestore.collection("users").document(uid)
                .collection("devices").document(deviceId).set(doc).await()
            Result.success(doc)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun heartbeat() {
        try {
            val uid = uid
            if (uid.isEmpty()) return
            val battery = readBattery()
            val acc = isAccessibilityEnabled()
            val admin = isAdminActive()
            val now = System.currentTimeMillis()

            try {
                firestore.collection("users").document(uid)
                    .collection("devices").document(deviceId)
                    .update(mapOf(
                        "lastSeen" to now,
                        "batteryPercent" to battery,
                        "accessibilityEnabled" to acc,
                        "deviceAdminEnabled" to admin
                    )).await()
            } catch (_: Exception) {}

            try {
                val pairings = firestore.collection("pairings")
                    .whereEqualTo("targetUid", uid)
                    .whereEqualTo("status", "APPROVED")
                    .get().await()
                for (doc in pairings.documents) {
                    doc.reference.update(mapOf(
                        "targetBattery" to battery,
                        "targetLastSeen" to now,
                        "targetAccessibilityEnabled" to acc,
                        "targetAdminEnabled" to admin
                    )).await()
                }
            } catch (_: Exception) {}
        } catch (_: Exception) {}
    }

    suspend fun createPairingCode(): Result<String> {
        return try {
            val uid = uid
            if (uid.isEmpty()) return Result.failure(Exception("Not signed in"))
            val code = generateCode()
            val expiresAt = System.currentTimeMillis() + 15 * 60 * 1000L   // 15 min
            firestore.collection("pairingCodes").document(code).set(
                mapOf(
                    "code" to code,
                    "targetUid" to uid,
                    "targetDeviceId" to deviceId,
                    "deviceName" to "${Build.MANUFACTURER} ${Build.MODEL}",
                    "ownerEmail" to email,
                    "expiresAt" to expiresAt,
                    "used" to false,
                    "createdAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(code)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun generateCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..6).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    suspend fun redeemPairingCode(code: String): Result<String> {
        return try {
            val controllerUid = uid
            if (controllerUid.isEmpty()) return Result.failure(Exception("Not signed in"))
            val upper = code.toUpperCase()
            val codeRef = firestore.collection("pairingCodes").document(upper)
            val pairingId = UUID.randomUUID().toString()
            var error: String? = null

            firestore.runTransaction { txn ->
                val codeDoc = txn.get(codeRef)
                if (!codeDoc.exists()) { error = "Invalid code"; return@runTransaction null }
                val targetUid = codeDoc.getString("targetUid") ?: ""
                if (targetUid.isEmpty()) { error = "Bad code doc"; return@runTransaction null }
                val used = codeDoc.getBoolean("used") ?: false
                if (used) { error = "Code already used"; return@runTransaction null }
                val expiresAt = codeDoc.getLong("expiresAt") ?: 0L
                if (System.currentTimeMillis() > expiresAt) { error = "Code expired"; return@runTransaction null }
                if (targetUid == controllerUid) { error = "Cannot pair with self"; return@runTransaction null }

                val pairing = PairingDoc(
                    pairingId = pairingId,
                    controllerUid = controllerUid,
                    controllerDeviceId = deviceId,
                    controllerEmail = email,
                    targetUid = targetUid,
                    targetDeviceId = codeDoc.getString("targetDeviceId") ?: "",
                    targetDeviceName = codeDoc.getString("deviceName") ?: "Unknown",
                    targetEmail = codeDoc.getString("ownerEmail") ?: "",
                    status = "PENDING",
                    createdAt = System.currentTimeMillis()
                )
                txn.set(firestore.collection("pairings").document(pairingId), pairing)
                txn.update(codeRef, "used", true)
                null
            }.await()

            if (error != null) Result.failure(Exception(error))
            else Result.success(pairingId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approvePairing(pairingId: String): Result<Unit> {
        return try {
            firestore.collection("pairings").document(pairingId).update(
                mapOf("status" to "APPROVED", "approvedAt" to System.currentTimeMillis())
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun revokePairing(pairingId: String): Result<Unit> {
        return try {
            firestore.collection("pairings").document(pairingId).update(
                mapOf("status" to "REVOKED", "revokedAt" to System.currentTimeMillis())
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getControllerPairings(): Result<List<PairingDoc>> {
        return try {
            val uid = uid
            if (uid.isEmpty()) return Result.failure(Exception("Not signed in"))
            val approved = firestore.collection("pairings")
                .whereEqualTo("controllerUid", uid)
                .whereEqualTo("status", "APPROVED")
                .get().await().toObjects(PairingDoc::class.java)
            val pending = firestore.collection("pairings")
                .whereEqualTo("controllerUid", uid)
                .whereEqualTo("status", "PENDING")
                .get().await().toObjects(PairingDoc::class.java)
            Result.success(approved + pending)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTargetPairings(): Result<List<PairingDoc>> {
        return try {
            val uid = uid
            if (uid.isEmpty()) return Result.failure(Exception("Not signed in"))
            val snapshot = firestore.collection("pairings")
                .whereEqualTo("targetUid", uid)
                .whereEqualTo("status", "APPROVED")
                .get().await()
            Result.success(snapshot.toObjects(PairingDoc::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPendingPairings(): Result<List<PairingDoc>> {
        return try {
            val uid = uid
            if (uid.isEmpty()) return Result.failure(Exception("Not signed in"))
            val snapshot = firestore.collection("pairings")
                .whereEqualTo("targetUid", uid)
                .whereEqualTo("status", "PENDING")
                .get().await()
            Result.success(snapshot.toObjects(PairingDoc::class.java))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDeviceDoc(ownerUid: String, deviceId: String): DeviceDoc? {
        return try {
            firestore.collection("users").document(ownerUid)
                .collection("devices").document(deviceId).get().await()
                .toObject(DeviceDoc::class.java)
        } catch (_: Exception) {
            null
        }
    }

    private fun readBattery(): Int = try {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as android.os.BatteryManager
        bm.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
    } catch (_: Exception) { 0 }

    private fun isAccessibilityEnabled(): Boolean {
        return try {
            val enabled = android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            )
            if (enabled == null) false
            else enabled.contains("AutoStopAccessibilityService")
        } catch (_: Exception) {
            false
        }
    }

    private fun isAdminActive(): Boolean = try {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
        val admin = android.content.ComponentName(context, com.autostop.remote.admin.AdminReceiver::class.java)
        dpm.isAdminActive(admin)
    } catch (_: Exception) { false }
}
