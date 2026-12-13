package com.aistudio.condorai.model

enum class LicenseTier {
    LOCKED,
    LIMITED,
    UNLIMITED
}

data class SeoData(
    val title: String = "",
    val description: String = "",
    val keywords: List<String> = emptyList(),
    val score: Int = 0
)

data class Project(
    val id: String,
    val name: String,
    val description: String,
    val code: String = "",
    val template: String = "startup",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val seo: SeoData? = null
)

data class CreditState(
    val unlimited: Boolean = false,
    val licenseType: LicenseTier = LicenseTier.LIMITED,
    val remaining: Int = 5,
    val maxCredits: Int = 5,
    val activatedPin: String? = null,
    val purchasedPlanName: String? = null
)

data class PricingPlan(
    val id: String,
    val name: String,
    val subtitle: String,
    val price: Int,
    val originalPrice: Int? = null,
    val badge: String? = null,
    val licenseType: LicenseTier,
    val pinDisplay: String,
    val creditsLabel: String,
    val features: List<String>,
    val highlighted: Boolean = false
)

data class SiteTemplate(
    val id: String,
    val name: String,
    val description: String,
    val colorHex: Long
)

enum class AppScreen {
    DASHBOARD,
    EDITOR,
    PRICING
}

object CondorDefaults {
    const val LIMITED_PIN = "condor"
    const val LIMITED_CREDITS = 5
    const val MASKED_MASTER_PIN = "••••@#"
    const val MASTER_PIN_HASH = "5a1354c03327b0d914c2e1b6db2b216aca3ff1593d97d82156c88bf7a09c2532"

    val TEMPLATES = listOf(
        SiteTemplate("startup", "Tech Startup", "Design moderno con accenti neon per software e innovazione.", 0xFFFF6B35),
        SiteTemplate("business", "Business Pro", "Pulito, istituzionale e affidabile per servizi professionali.", 0xFF60A5FA),
        SiteTemplate("portfolio", "Creative Portfolio", "Layout minimalista a griglia per artisti e designer.", 0xFFC084FC),
        SiteTemplate("ecommerce", "E-commerce", "Griglia prodotti vibrante orientata a vendite e conversioni.", 0xFF00FF88),
        SiteTemplate("underground", "Underground", "Stile hacker-inspired ad alto contrasto con font monospazio.", 0xFFFF0080)
    )

    val PRICING_PLANS = listOf(
        PricingPlan(
            id = "limited_demo",
            name = "Licenza Limitata",
            subtitle = "Versione Demo & Valutazione",
            price = 0,
            badge = "PIN: condor",
            licenseType = LicenseTier.LIMITED,
            pinDisplay = "condor",
            creditsLabel = "5 Generazioni AI Incluse",
            features = listOf(
                "Accesso con PIN dedicato: condor",
                "Fino a 5 generazioni di siti web",
                "Anteprima Desktop & Mobile in tempo reale",
                "Export .ZIP dei siti generati",
                "Aggiornabile in qualsiasi momento con PIN Master"
            )
        ),
        PricingPlan(
            id = "starter_single",
            name = "Licenza Standard Pro",
            subtitle = "Uso Professionale & Freelance",
            price = 1490,
            originalPrice = 2200,
            licenseType = LicenseTier.UNLIMITED,
            pinDisplay = MASKED_MASTER_PIN,
            creditsLabel = "Generazioni AI Illimitate",
            features = listOf(
                "Licenza Definitiva sbloccata dopo acquisto",
                "Generazione siti web illimitata",
                "Tutti i template professionali inclusi",
                "Esportazione .ZIP dei siti generati",
                "Sorgente completo Android/Python/Web"
            )
        ),
        PricingPlan(
            id = "business_pro",
            name = "Licenza Business Studio",
            subtitle = "La scelta migliore per vendere siti",
            price = 2990,
            originalPrice = 4500,
            badge = "PIÙ VENDUTO",
            licenseType = LicenseTier.UNLIMITED,
            pinDisplay = MASKED_MASTER_PIN,
            creditsLabel = "Illimitato + AI Potenzia + SEO",
            highlighted = true,
            features = listOf(
                "Licenza Definitiva completa e illimitata",
                "Tasto ⚡ POTENZIA per espansione automatica prompt",
                "Modulo SEO Intelligence integrato",
                "Pacchetto Android Kotlin + Python .EXE",
                "Aggiornamenti futuri e supporto prioritario"
            )
        ),
        PricingPlan(
            id = "agency_reseller",
            name = "Licenza Agency Master",
            subtitle = "Diritti Commerciali & Rivendita Esclusiva",
            price = 7500,
            originalPrice = 12000,
            badge = "WHITE-LABEL",
            licenseType = LicenseTier.UNLIMITED,
            pinDisplay = MASKED_MASTER_PIN,
            creditsLabel = "Master Illimitato + Listino Editabile",
            features = listOf(
                "Accesso Master completo + Gestione Prezzi",
                "Personalizzazione listino prezzi commerciale",
                "Diritti di rivendita e installazioni clienti",
                "Pacchetto sorgente completo multi-piattaforma",
                "Supporto tecnico diretto dedicato"
            )
        )
    )
}
