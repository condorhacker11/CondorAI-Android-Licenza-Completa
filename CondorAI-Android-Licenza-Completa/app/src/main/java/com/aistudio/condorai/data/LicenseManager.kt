package com.aistudio.condorai.data

import android.content.Context
import com.aistudio.condorai.model.CondorDefaults
import org.json.JSONObject
import java.security.MessageDigest

data class LicenseConfig(
    val defaultMode: String = "locked",
    val limitedPin: String = CondorDefaults.LIMITED_PIN,
    val masterPinHash: String = CondorDefaults.MASTER_PIN_HASH,
    val limitedCredits: Int = CondorDefaults.LIMITED_CREDITS
)

object LicenseManager {

    fun loadConfig(context: Context): LicenseConfig {
        return try {
            val raw = context.assets.open("license.config.json").bufferedReader().use { it.readText() }
            val json = JSONObject(raw)
            LicenseConfig(
                defaultMode = json.optString("defaultMode", "locked"),
                limitedPin = json.optString("limitedPin", CondorDefaults.LIMITED_PIN),
                masterPinHash = json.optString("masterPinHash", CondorDefaults.MASTER_PIN_HASH),
                limitedCredits = json.optInt("limitedCredits", CondorDefaults.LIMITED_CREDITS)
            )
        } catch (_: Exception) {
            LicenseConfig()
        }
    }

    fun sha256(value: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun isMasterPin(pin: String, config: LicenseConfig): Boolean {
        if (pin.isBlank()) return false
        return sha256(pin.trim()) == config.masterPinHash
    }

    fun isLimitedPin(pin: String, config: LicenseConfig): Boolean {
        return pin.trim().equals(config.limitedPin, ignoreCase = true)
    }
}
