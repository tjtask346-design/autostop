package com.autostop.remote.ui
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import androidx.lifecycle.lifecycleScope
import com.autostop.remote.data.CommandRepository
import com.autostop.remote.data.CommandTypes
import com.autostop.remote.data.PairingDoc
import com.autostop.remote.service.AuthorServerService
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class PrankControlActivity : AppCompatActivity() {

    private lateinit var tvTarget: TextView
    private lateinit var tvStatus: TextView
    private lateinit var etMessage: EditText
    private lateinit var btnOn: MaterialButton
    private lateinit var btnOff: MaterialButton
    private lateinit var btnSend: MaterialButton

    private val cmdRepo by lazy { CommandRepository() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }

    private var mode: String = MODE_DIFNET
    private var pairingId: String = ""
    private var pairingLabel: String = ""
    private var cachedPairing: PairingDoc? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_DIFNET
        pairingId = intent.getStringExtra(EXTRA_PAIRING_ID).orEmpty()
        pairingLabel = intent.getStringExtra(EXTRA_PAIRING_LABEL).orEmpty().trim()

        val bgDark = Color.parseColor("#061109")
        val cardDark = Color.parseColor("#0C1C12")
        val cardStroke = Color.parseColor("#1D4D2B")
        val neonGreen = Color.parseColor("#30FF2D")
        val brightGreen = Color.parseColor("#64FF69")
        val paleGreen = Color.parseColor("#B8F5BE")
        val mutedGreen = Color.parseColor("#6B9972")

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgDark)
            setPadding(dp(20))
        }

        val tvTitle = TextView(this).apply {
            text = "PRANK CONSOLE"
            textSize = 22f
            setTextColor(brightGreen)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        root.addView(tvTitle)

        val modeLabel = if (mode == MODE_SAMENET) {
            if (pairingLabel.isNotBlank()) "SameNet · $pairingLabel" else "SameNet · Local Session"
        } else {
            if (pairingLabel.isNotBlank()) "DifNet · $pairingLabel" else "DifNet · ${pairingId.take(8)}…"
        }

        tvTarget = TextView(this).apply {
            text = modeLabel
            textSize = 14f
            setTextColor(paleGreen)
            setPadding(0, dp(4), 0, dp(18))
        }
        root.addView(tvTarget)

        val cardBg = GradientDrawable().apply {
            setColor(cardDark)
            cornerRadius = dp(16).toFloat()
            setStroke(dp(1), cardStroke)
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg
            setPadding(dp(16))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val btnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        btnOn = MaterialButton(this).apply {
            text = "PRANK ON"
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#134A21"))
            setTextColor(brightGreen)
            strokeColor = ColorStateList.valueOf(neonGreen)
            strokeWidth = dp(1)
            cornerRadius = dp(12)
            layoutParams = LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginEnd = dp(6) }
            setOnClickListener { dispatchCommand(CommandTypes.PRANK_ON, "") }
        }

        btnOff = MaterialButton(this).apply {
            text = "PRANK OFF"
            backgroundTintList = ColorStateList.valueOf(Color.parseColor("#2A1418"))
            setTextColor(Color.parseColor("#FF8A9B"))
            strokeColor = ColorStateList.valueOf(Color.parseColor("#C94A5D"))
            strokeWidth = dp(1)
            cornerRadius = dp(12)
            layoutParams = LinearLayout.LayoutParams(0, dp(50), 1f).apply { marginStart = dp(6) }
            setOnClickListener { dispatchCommand(CommandTypes.PRANK_OFF, "") }
        }

        btnRow.addView(btnOn)
        btnRow.addView(btnOff)
        card.addView(btnRow)

        val inputBg = GradientDrawable().apply {
            setColor(Color.parseColor("#08140C"))
            cornerRadius = dp(10).toFloat()
            setStroke(dp(1), Color.parseColor("#245E34"))
        }

        etMessage = EditText(this).apply {
            hint = "কিরে? বা যেকোনো মেসেজ লিখুন..."
            setTextColor(Color.WHITE)
            setHintTextColor(mutedGreen)
            background = inputBg
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14) }
        }
        card.addView(etMessage)

        btnSend = MaterialButton(this).apply {
            text = "SEND TO VICTIM"
            backgroundTintList = ColorStateList.valueOf(neonGreen)
            setTextColor(Color.parseColor("#041206"))
            cornerRadius = dp(12)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(50)
            ).apply { topMargin = dp(12) }
            setOnClickListener {
                val msg = etMessage.text?.toString()?.trim().orEmpty()
                if (msg.isEmpty()) {
                    Toast.makeText(this@PrankControlActivity, "আগে কিছু লিখুন", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                dispatchCommand(CommandTypes.PRANK_MSG, msg)
            }
        }
        card.addView(btnSend)
        root.addView(card)

        tvStatus = TextView(this).apply {
            text = "Status: Ready"
            textSize = 13f
            setTextColor(paleGreen)
            setPadding(dp(4), dp(14), 0, 0)
        }
        root.addView(tvStatus)

        setContentView(
            ComposeView(this).apply {
                setContent {
                    var statusText by remember { mutableStateOf("Ready") }
                    var sending by remember { mutableStateOf(false) }
                    PrankConsoleScreen(
                        target = if (mode.equals(MODE_DIFNET, ignoreCase = true)) "DifNet ($pairingId)" else "SameNet (Local WiFi)",
                        status = statusText,
                        enabled = !sending,
                        onBack = { finish() },
                        onPrankOn = {
                            sending = true
                            statusText = "Sending PRANK_ON..."
                            lifecycleScope.launch {
                                val reply = if (mode.equals(MODE_DIFNET, ignoreCase = true)) sendViaDifNet("PRANK_ON", "") else sendViaSameNet("PRANK_ON", "")
                                statusText = reply
                                sending = false
                            }
                        },
                        onPrankOff = {
                            sending = true
                            statusText = "Sending PRANK_OFF..."
                            lifecycleScope.launch {
                                val reply = if (mode.equals(MODE_DIFNET, ignoreCase = true)) sendViaDifNet("PRANK_OFF", "") else sendViaSameNet("PRANK_OFF", "")
                                statusText = reply
                                sending = false
                            }
                        },
                        onSend = { msg ->
                            val trimmed = msg.trim()
                            if (trimmed.isEmpty()) {
                                Toast.makeText(this@PrankControlActivity, "আগে কিছু লিখুন", Toast.LENGTH_SHORT).show()
                            } else {
                                sending = true
                                statusText = "Sending message..."
                                lifecycleScope.launch {
                                    val reply = if (mode.equals(MODE_DIFNET, ignoreCase = true)) sendViaDifNet("PRANK_MSG", trimmed) else sendViaSameNet("PRANK_MSG", trimmed)
                                    statusText = reply
                                    sending = false
                                }
                            }
                        }
                    )
                }
            }
        )
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun dispatchCommand(type: String, payload: String) {
        setControlsEnabled(false)
        tvStatus.text = "Status: Sending $type..."

        lifecycleScope.launch {
            val statusText = if (mode == MODE_SAMENET) {
                sendViaSameNet(type, payload)
            } else {
                sendViaDifNet(type, payload)
            }
            tvStatus.text = "Status: $statusText"
            setControlsEnabled(true)
        }
    }

    private suspend fun sendViaSameNet(type: String, payload: String): String = withContext(Dispatchers.IO) {
        val svc = AuthorServerService.instance
            ?: return@withContext "FAIL: SameNet server service is not running"
        val wire = if (type == CommandTypes.PRANK_MSG) "PRANK_MSG|$payload" else type
        return@withContext try {
            svc.sendCommand(wire).toString()
        } catch (e: Exception) {
            "FAIL: ${e.message}"
        }
    }

    private suspend fun sendViaDifNet(type: String, payload: String): String {
        if (pairingId.isBlank()) return "FAIL: missing pairingId"
        val pairing = cachedPairing ?: fetchPairingById(pairingId)?.also { cachedPairing = it }
            ?: return "FAIL: pairing not found"

        val result = cmdRepo.sendCommand(pairing, type, payload)
        return if (result.isSuccess) {
            "OK: sent $type"
        } else {
            "FAIL: ${result.exceptionOrNull()?.message ?: "unknown error"}"
        }
    }

    private suspend fun fetchPairingById(id: String): PairingDoc? {
        return try {
            val uid = auth.currentUser?.uid
            val snap = if (!uid.isNullOrBlank()) {
                firestore.collection("pairings")
                    .whereEqualTo("controllerUid", uid)
                    .get()
                    .await()
            } else {
                firestore.collection("pairings")
                    .whereEqualTo("pairingId", id)
                    .limit(1)
                    .get()
                    .await()
            }
            snap.documents.mapNotNull { doc ->
                doc.toObject(PairingDoc::class.java)?.copy(
                    pairingId = doc.getString("pairingId").orEmpty().ifBlank { doc.id }
                )
            }.firstOrNull { it.pairingId == id }
        } catch (_: Exception) {
            null
        }
    }

    private fun setControlsEnabled(enabled: Boolean) {
        btnOn.isEnabled = enabled
        btnOff.isEnabled = enabled
        btnSend.isEnabled = enabled
    }

    companion object {
        const val MODE_DIFNET = "DIFNET"
        const val MODE_SAMENET = "SAMENET"

        const val EXTRA_MODE = "mode"
        const val EXTRA_PAIRING_ID = "pairing_id"
        const val EXTRA_PAIRING_LABEL = "pairing_label"

        fun launchDifNet(ctx: Context, pairingId: String, label: String = "") {
            ctx.startActivity(
                Intent(ctx, PrankControlActivity::class.java).apply {
                    putExtra(EXTRA_MODE, MODE_DIFNET)
                    putExtra(EXTRA_PAIRING_ID, pairingId)
                    putExtra(EXTRA_PAIRING_LABEL, label)
                }
            )
        }

        fun launchSameNet(ctx: Context, label: String = "") {
            ctx.startActivity(
                Intent(ctx, PrankControlActivity::class.java).apply {
                    putExtra(EXTRA_MODE, MODE_SAMENET)
                    putExtra(EXTRA_PAIRING_LABEL, label)
                }
            )
        }
    }
}
