package com.aistudio.condorai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.condorai.data.CondorStorage
import com.aistudio.condorai.data.GeminiApiService
import com.aistudio.condorai.data.LicenseManager
import com.aistudio.condorai.model.AppScreen
import com.aistudio.condorai.model.CondorDefaults
import com.aistudio.condorai.model.CreditState
import com.aistudio.condorai.model.LicenseTier
import com.aistudio.condorai.model.PricingPlan
import com.aistudio.condorai.model.Project
import com.aistudio.condorai.model.SeoData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CondorUiState(
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val credits: CreditState = CreditState(),
    val projects: List<Project> = emptyList(),
    val pricingPlans: List<PricingPlan> = CondorDefaults.PRICING_PLANS,
    val activeProject: Project? = null,
    val editorPrompt: String = "",
    val editorTemplate: String = "startup",
    val editorCode: String = "",
    val editorSeo: SeoData? = null,
    val editorShowCode: Boolean = true,
    val editorMobileViewport: Boolean = false,
    val isGenerating: Boolean = false,
    val isPotenziando: Boolean = false,
    val isAnalyzingSeo: Boolean = false,
    val generationSeconds: Int = 0,
    val showPinDialog: Boolean = false,
    val pinError: String? = null,
    val toastMessage: String? = null
) {
    val canGenerate: Boolean
        get() = credits.unlimited || (credits.licenseType == LicenseTier.LIMITED && credits.remaining > 0)
}

class CondorViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = CondorStorage(application)
    private val licenseConfig = LicenseManager.loadConfig(application)
    private val gemini = GeminiApiService()

    private val _uiState = MutableStateFlow(
        CondorUiState(
            credits = storage.loadCredits(),
            projects = storage.loadProjects(),
            pricingPlans = storage.loadPricingPlans()
        ).let { initial ->
            if (initial.credits.licenseType == LicenseTier.LOCKED) {
                initial.copy(showPinDialog = true)
            } else {
                initial
            }
        }
    )
    val uiState: StateFlow<CondorUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(currentScreen = screen) }
    }

    fun openNewProject() {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.EDITOR,
                activeProject = null,
                editorPrompt = "",
                editorTemplate = "startup",
                editorCode = "",
                editorSeo = null,
                editorShowCode = true
            )
        }
    }

    fun openProject(project: Project) {
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.EDITOR,
                activeProject = project,
                editorPrompt = project.description,
                editorTemplate = project.template,
                editorCode = project.code,
                editorSeo = project.seo,
                editorShowCode = project.code.isBlank()
            )
        }
    }

    fun deleteProject(projectId: String) {
        val updated = _uiState.value.projects.filterNot { it.id == projectId }
        storage.saveProjects(updated)
        _uiState.update { it.copy(projects = updated, toastMessage = "Progetto eliminato.") }
    }

    fun updatePrompt(value: String) {
        _uiState.update { it.copy(editorPrompt = value) }
    }

    fun appendChipToPrompt(chipText: String) {
        _uiState.update { state ->
            val addition = chipText.removePrefix("+ ").lowercase()
            val updated = if (state.editorPrompt.isBlank()) {
                "Sito web professionale con $addition"
            } else {
                "${state.editorPrompt.trim()}, con $addition"
            }
            state.copy(editorPrompt = updated)
        }
    }

    fun updateTemplate(templateId: String) {
        _uiState.update { it.copy(editorTemplate = templateId) }
    }

    fun updateCode(newCode: String) {
        _uiState.update { it.copy(editorCode = newCode) }
    }

    fun setEditorShowCode(showCode: Boolean) {
        _uiState.update { it.copy(editorShowCode = showCode) }
    }

    fun setMobileViewport(mobile: Boolean) {
        _uiState.update { it.copy(editorMobileViewport = mobile) }
    }

    fun openPinDialog() {
        _uiState.update { it.copy(showPinDialog = true, pinError = null) }
    }

    fun dismissPinDialog() {
        if (_uiState.value.credits.licenseType == LicenseTier.LOCKED) return
        _uiState.update { it.copy(showPinDialog = false, pinError = null) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun activatePin(rawPin: String): Boolean {
        val clean = rawPin.trim()
        if (LicenseManager.isLimitedPin(clean, licenseConfig)) {
            val newCredits = CreditState(
                unlimited = false,
                licenseType = LicenseTier.LIMITED,
                remaining = licenseConfig.limitedCredits,
                maxCredits = licenseConfig.limitedCredits,
                activatedPin = licenseConfig.limitedPin
            )
            storage.saveCredits(newCredits)
            _uiState.update {
                it.copy(
                    credits = newCredits,
                    showPinDialog = false,
                    pinError = null,
                    toastMessage = "Licenza Limitata attivata (${licenseConfig.limitedCredits} generazioni)."
                )
            }
            return true
        }

        if (LicenseManager.isMasterPin(clean, licenseConfig)) {
            val newCredits = CreditState(
                unlimited = true,
                licenseType = LicenseTier.UNLIMITED,
                remaining = 999,
                maxCredits = 999,
                activatedPin = CondorDefaults.MASKED_MASTER_PIN,
                purchasedPlanName = _uiState.value.credits.purchasedPlanName ?: "Licenza Master Completa"
            )
            storage.saveCredits(newCredits)
            _uiState.update {
                it.copy(
                    credits = newCredits,
                    showPinDialog = false,
                    pinError = null,
                    toastMessage = "Licenza Completa Master sbloccata!"
                )
            }
            return true
        }

        _uiState.update {
            it.copy(
                pinError = "PIN non valido. Usa \"${licenseConfig.limitedPin}\" per la prova oppure il PIN Master riservato."
            )
        }
        return false
    }

    fun completePurchase(plan: PricingPlan, buyerName: String) {
        val newCredits = if (plan.licenseType == LicenseTier.LIMITED) {
            CreditState(
                unlimited = false,
                licenseType = LicenseTier.LIMITED,
                remaining = licenseConfig.limitedCredits,
                maxCredits = licenseConfig.limitedCredits,
                activatedPin = licenseConfig.limitedPin
            )
        } else {
            CreditState(
                unlimited = true,
                licenseType = LicenseTier.UNLIMITED,
                remaining = 999,
                maxCredits = 999,
                activatedPin = CondorDefaults.MASKED_MASTER_PIN,
                purchasedPlanName = "${plan.name} (${buyerName.ifBlank { "Cliente" }})"
            )
        }
        storage.saveCredits(newCredits)
        _uiState.update {
            it.copy(
                credits = newCredits,
                toastMessage = if (newCredits.unlimited) {
                    "Acquisto completato! Licenza Illimitata Master attiva."
                } else {
                    "Licenza Limitata attivata con PIN condor."
                }
            )
        }
    }

    fun updatePricingPlans(plans: List<PricingPlan>) {
        if (!_uiState.value.credits.unlimited) {
            showToast("Solo la licenza Master può modificare il listino prezzi.")
            return
        }
        storage.savePricingPlans(plans)
        _uiState.update { it.copy(pricingPlans = plans, toastMessage = "Listino prezzi aggiornato!") }
    }

    fun potenziaPrompt() {
        val prompt = _uiState.value.editorPrompt.trim()
        if (prompt.isEmpty()) {
            showToast("Scrivi prima una breve descrizione da potenziare.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPotenziando = true) }
            try {
                val enhanced = gemini.potenziaPrompt(prompt)
                _uiState.update {
                    it.copy(
                        editorPrompt = enhanced,
                        toastMessage = "⚡ Descrizione potenziata con successo!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(toastMessage = e.localizedMessage ?: "Errore durante il potenziamento.")
                }
            } finally {
                _uiState.update { it.copy(isPotenziando = false) }
            }
        }
    }

    fun generateWebsite() {
        val state = _uiState.value
        val prompt = state.editorPrompt.trim()
        if (prompt.isEmpty()) {
            showToast("Inserisci prima la descrizione dei prodotti o del sito.")
            return
        }
        if (!state.canGenerate) {
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.PRICING,
                    toastMessage = "Crediti esauriti o licenza bloccata. Attiva il PIN o acquista un piano."
                )
            }
            return
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var seconds = 0
            while (true) {
                _uiState.update { it.copy(generationSeconds = seconds) }
                delay(1000L)
                seconds++
            }
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isGenerating = true,
                    editorShowCode = true,
                    editorCode = "",
                    generationSeconds = 0
                )
            }
            try {
                var latestHtml = ""
                gemini.generateWebsiteStream(prompt, state.editorTemplate).collect { partialHtml ->
                    latestHtml = partialHtml
                    _uiState.update { it.copy(editorCode = partialHtml) }
                }
                if (latestHtml.isBlank()) {
                    throw IllegalStateException("Nessun codice HTML generato dal modello AI. Riprova.")
                }

                // Deduct limited credit only after successful generation
                val updatedCredits = if (state.credits.unlimited) {
                    state.credits
                } else {
                    state.credits.copy(remaining = (state.credits.remaining - 1).coerceAtLeast(0))
                }
                storage.saveCredits(updatedCredits)

                val saved = saveProjectInternal(
                    code = latestHtml,
                    prompt = prompt,
                    template = state.editorTemplate,
                    seo = state.editorSeo
                )
                _uiState.update {
                    it.copy(
                        credits = updatedCredits,
                        activeProject = saved,
                        editorCode = latestHtml,
                        editorShowCode = false,
                        toastMessage = "✓ Sito sviluppato con successo!"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(toastMessage = e.localizedMessage ?: "Errore durante la generazione.")
                }
            } finally {
                timerJob?.cancel()
                _uiState.update { it.copy(isGenerating = false) }
            }
        }
    }

    fun analyzeSeo() {
        val code = _uiState.value.editorCode
        if (code.isBlank()) {
            showToast("Genera prima un sito per analizzare la SEO.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingSeo = true) }
            try {
                val seo = gemini.analyzeSeo(code)
                val saved = saveProjectInternal(
                    code = code,
                    prompt = _uiState.value.editorPrompt,
                    template = _uiState.value.editorTemplate,
                    seo = seo
                )
                _uiState.update {
                    it.copy(
                        editorSeo = seo,
                        activeProject = saved,
                        toastMessage = "SEO analizzata: punteggio ${seo.score}/100"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } finally {
                _uiState.update { it.copy(isAnalyzingSeo = false) }
            }
        }
    }

    fun saveCurrentProject(): Project {
        val state = _uiState.value
        val saved = saveProjectInternal(
            code = state.editorCode,
            prompt = state.editorPrompt,
            template = state.editorTemplate,
            seo = state.editorSeo
        )
        _uiState.update { it.copy(activeProject = saved, toastMessage = "Progetto salvato!") }
        return saved
    }

    private fun saveProjectInternal(
        code: String,
        prompt: String,
        template: String,
        seo: SeoData?
    ): Project {
        val existing = _uiState.value.activeProject
        val now = System.currentTimeMillis()
        val project = Project(
            id = existing?.id ?: "proj_$now",
            name = existing?.name ?: prompt.take(28).trim().ifEmpty { "Sito AI" },
            description = prompt,
            code = code,
            template = template,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
            seo = seo
        )
        val currentList = _uiState.value.projects
        val updatedList = if (currentList.any { it.id == project.id }) {
            currentList.map { if (it.id == project.id) project else it }
        } else {
            listOf(project) + currentList
        }
        storage.saveProjects(updatedList)
        _uiState.update { it.copy(projects = updatedList) }
        return project
    }
}
