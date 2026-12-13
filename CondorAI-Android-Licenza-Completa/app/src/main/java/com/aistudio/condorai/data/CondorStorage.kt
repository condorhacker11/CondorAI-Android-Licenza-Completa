package com.aistudio.condorai.data

import android.content.Context
import com.aistudio.condorai.model.CondorDefaults
import com.aistudio.condorai.model.CreditState
import com.aistudio.condorai.model.LicenseTier
import com.aistudio.condorai.model.PricingPlan
import com.aistudio.condorai.model.Project
import com.aistudio.condorai.model.SeoData
import org.json.JSONArray
import org.json.JSONObject

class CondorStorage(context: Context) {

    private val prefs = context.getSharedPreferences("condor_ai_prefs", Context.MODE_PRIVATE)
    private val config = LicenseManager.loadConfig(context)

    fun loadCredits(): CreditState {
        val raw = prefs.getString(KEY_CREDITS, null)
        if (raw != null) {
            try {
                val obj = JSONObject(raw)
                val tier = runCatching {
                    LicenseTier.valueOf(obj.optString("licenseType", LicenseTier.LOCKED.name))
                }.getOrDefault(LicenseTier.LOCKED)
                val isUnlimited = obj.optBoolean("unlimited", false) || tier == LicenseTier.UNLIMITED
                return CreditState(
                    unlimited = isUnlimited,
                    licenseType = if (isUnlimited) LicenseTier.UNLIMITED else tier,
                    remaining = obj.optInt("remaining", 0),
                    maxCredits = obj.optInt("maxCredits", config.limitedCredits),
                    activatedPin = if (isUnlimited) CondorDefaults.MASKED_MASTER_PIN else obj.optString("activatedPin", null),
                    purchasedPlanName = obj.optString("purchasedPlanName", null)
                )
            } catch (_: Exception) {
                // Fall back to default license mode
            }
        }

        return when (config.defaultMode) {
            "unlimited" -> CreditState(
                unlimited = true,
                licenseType = LicenseTier.UNLIMITED,
                remaining = 999,
                maxCredits = 999,
                activatedPin = CondorDefaults.MASKED_MASTER_PIN,
                purchasedPlanName = "Licenza Master Completa"
            )
            "limited" -> CreditState(
                unlimited = false,
                licenseType = LicenseTier.LIMITED,
                remaining = config.limitedCredits,
                maxCredits = config.limitedCredits,
                activatedPin = config.limitedPin
            )
            else -> CreditState(
                unlimited = false,
                licenseType = LicenseTier.LOCKED,
                remaining = 0,
                maxCredits = config.limitedCredits
            )
        }
    }

    fun saveCredits(credits: CreditState) {
        val obj = JSONObject().apply {
            put("unlimited", credits.unlimited)
            put("licenseType", credits.licenseType.name)
            put("remaining", credits.remaining)
            put("maxCredits", credits.maxCredits)
            put("activatedPin", if (credits.unlimited) CondorDefaults.MASKED_MASTER_PIN else credits.activatedPin)
            put("purchasedPlanName", credits.purchasedPlanName)
        }
        prefs.edit().putString(KEY_CREDITS, obj.toString()).apply()
    }

    fun loadProjects(): List<Project> {
        val raw = prefs.getString(KEY_PROJECTS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val seoObj = obj.optJSONObject("seo")
                    val seo = seoObj?.let { s ->
                        val kwArr = s.optJSONArray("keywords")
                        val keywords = buildList {
                            if (kwArr != null) {
                                for (k in 0 until kwArr.length()) add(kwArr.getString(k))
                            }
                        }
                        SeoData(
                            title = s.optString("title"),
                            description = s.optString("description"),
                            keywords = keywords,
                            score = s.optInt("score", 0)
                        )
                    }
                    add(
                        Project(
                            id = obj.getString("id"),
                            name = obj.optString("name", "Sito AI"),
                            description = obj.optString("description", ""),
                            code = obj.optString("code", ""),
                            template = obj.optString("template", "startup"),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                            seo = seo
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveProjects(projects: List<Project>) {
        val arr = JSONArray()
        projects.forEach { p ->
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("description", p.description)
                put("code", p.code)
                put("template", p.template)
                put("createdAt", p.createdAt)
                put("updatedAt", p.updatedAt)
                p.seo?.let { s ->
                    put("seo", JSONObject().apply {
                        put("title", s.title)
                        put("description", s.description)
                        put("keywords", JSONArray(s.keywords))
                        put("score", s.score)
                    })
                }
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_PROJECTS, arr.toString()).apply()
    }

    fun loadPricingPlans(): List<PricingPlan> {
        val raw = prefs.getString(KEY_PLANS, null) ?: return CondorDefaults.PRICING_PLANS
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val tier = runCatching {
                        LicenseTier.valueOf(obj.optString("licenseType", LicenseTier.UNLIMITED.name))
                    }.getOrDefault(LicenseTier.UNLIMITED)
                    val featArr = obj.optJSONArray("features")
                    val features = buildList {
                        if (featArr != null) {
                            for (f in 0 until featArr.length()) add(featArr.getString(f))
                        }
                    }
                    add(
                        PricingPlan(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            subtitle = obj.optString("subtitle", ""),
                            price = obj.optInt("price", 0),
                            originalPrice = if (obj.has("originalPrice") && !obj.isNull("originalPrice")) obj.optInt("originalPrice") else null,
                            badge = obj.optString("badge", null)?.takeIf { it.isNotBlank() },
                            licenseType = tier,
                            pinDisplay = if (tier == LicenseTier.UNLIMITED) CondorDefaults.MASKED_MASTER_PIN else config.limitedPin,
                            creditsLabel = obj.optString("creditsLabel", ""),
                            features = features,
                            highlighted = obj.optBoolean("highlighted", false)
                        )
                    )
                }
            }.ifEmpty { CondorDefaults.PRICING_PLANS }
        } catch (_: Exception) {
            CondorDefaults.PRICING_PLANS
        }
    }

    fun savePricingPlans(plans: List<PricingPlan>) {
        val arr = JSONArray()
        plans.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("subtitle", p.subtitle)
                put("price", p.price)
                if (p.originalPrice != null) put("originalPrice", p.originalPrice)
                if (p.badge != null) put("badge", p.badge)
                put("licenseType", p.licenseType.name)
                put("pinDisplay", if (p.licenseType == LicenseTier.UNLIMITED) CondorDefaults.MASKED_MASTER_PIN else config.limitedPin)
                put("creditsLabel", p.creditsLabel)
                put("features", JSONArray(p.features))
                put("highlighted", p.highlighted)
            })
        }
        prefs.edit().putString(KEY_PLANS, arr.toString()).apply()
    }

    companion object {
        private const val KEY_CREDITS = "condor_credits_v1"
        private const val KEY_PROJECTS = "condor_projects_v1"
        private const val KEY_PLANS = "condor_plans_v1"
    }
}
