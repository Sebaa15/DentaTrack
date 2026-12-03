package org.ucb.dentatrack.TreatmentPlan.Presentation.Viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import org.ucb.dentatrack.ArtificialIntelligence.Domain.UseCase.ExplainTreatmentPlanUseCase
import org.ucb.dentatrack.ArtificialIntelligence.Domain.Security.AiTokenStore
import org.ucb.dentatrack.Login.Domain.UseCase.GetCurrentUserUseCase

import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStep
import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStepStatus
import org.ucb.dentatrack.TreatmentPlan.Domain.UseCase.GetTreatmentPlanUseCase
import org.ucb.dentatrack.TreatmentPlan.Domain.UseCase.SaveTreatmentStepUseCase

import kotlin.coroutines.cancellation.CancellationException

class TreatmentPlanViewModel(

    private val getTreatmentPlanUseCase: GetTreatmentPlanUseCase,

    private val saveTreatmentStepUseCase: SaveTreatmentStepUseCase,

    private val getCurrentUserUseCase: GetCurrentUserUseCase,

    private val explainTreatmentPlanUseCase: ExplainTreatmentPlanUseCase,

    private val aiTokenStore: AiTokenStore

) : ViewModel() {

    private val _state = MutableStateFlow(
        TreatmentPlanState(
            aiToken = aiTokenStore.load()
        )
    )

    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<TreatmentPlanEffect>()

    val effect = _effect.asSharedFlow()

    fun emitEvent(event: TreatmentPlanEvent) {

        when (event) {

            is TreatmentPlanEvent.Start -> {
                loadPlan(event.userId)
            }

            is TreatmentPlanEvent.TitleChanged -> {
                _state.update {
                    it.copy(
                        title = event.value,
                        error = null
                    )
                }
            }

            is TreatmentPlanEvent.DateChanged -> {
                _state.update {
                    it.copy(date = event.value)
                }
            }

            is TreatmentPlanEvent.NoteChanged -> {
                _state.update {
                    it.copy(note = event.value)
                }
            }

            is TreatmentPlanEvent.StatusChanged -> {
                _state.update {
                    it.copy(editingStatus = event.status)
                }
            }

            is TreatmentPlanEvent.EditClicked -> {

                if (!state.value.isSaving) {

                    val step = state.value.steps.find {
                        it.id == event.stepId
                    }

                    if (step != null) {

                        _state.update {
                            it.copy(
                                editingId = step.id,
                                title = step.title,
                                date = step.date,
                                note = step.note,
                                editingStatus = step.status,
                                message = null,
                                error = null
                            )
                        }
                    }
                }
            }

            TreatmentPlanEvent.NewClicked -> {

                if (!state.value.isSaving) {
                    clearForm()
                }
            }

            TreatmentPlanEvent.SaveClicked -> {
                saveStep()
            }

            is TreatmentPlanEvent.AiTokenChanged -> {

                aiTokenStore.save(event.value)

                _state.update {
                    it.copy(
                        aiToken = event.value,
                        aiError = null
                    )
                }
            }

            TreatmentPlanEvent.ExplainWithAiClicked -> {
                explainPlanWithAi()
            }

            TreatmentPlanEvent.BackClicked -> {

                viewModelScope.launch {
                    _effect.emit(
                        TreatmentPlanEffect.NavigateBack
                    )
                }
            }
            TreatmentPlanEvent.LoadDemoPlanClicked -> {
                loadDemoPlan()
            }
        }
    }

    private fun loadPlan(userId: String) {

        viewModelScope.launch {

            _state.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {

                val currentUser = getCurrentUserUseCase()

                if (currentUser?.id != userId) {

                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Sesión no válida"
                        )
                    }

                    return@launch
                }

                val steps = getTreatmentPlanUseCase(userId)

                _state.update {
                    it.copy(
                        userId = userId,
                        steps = steps,
                        isLoading = false,
                        aiAnalysis = null,
                        hasRequestedAiAnalysis = false,
                        aiError = null
                    )
                }

            } catch (e: Exception) {

                println("PLAN_LOAD_ERROR: ${e.message}")

                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Error al cargar el plan"
                    )
                }
            }
        }
    }

    private fun saveStep() {

        val current = state.value

        val userId = current.userId ?: return

        // Si el usuario ya solicitó un análisis,
        // volveremos a consultar la IA después de guardar.
        val shouldRefreshAi =
            current.hasRequestedAiAnalysis

        if (
            current.isSaving ||
            current.isLoading ||
            current.isExplaining
        ) {
            return
        }

        if (current.title.isBlank()) {

            _state.update {
                it.copy(
                    error = "Ingrese el nombre de la etapa"
                )
            }

            return
        }

        viewModelScope.launch {

            _state.update {
                it.copy(
                    isSaving = true,
                    error = null,
                    message = null
                )
            }

            try {

                saveTreatmentStepUseCase(
                    userId = userId,
                    step = TreatmentStep(
                        id = current.editingId,
                        title = current.title,
                        date = current.date,
                        note = current.note,
                        status = current.editingStatus
                    )
                )

                val updatedSteps =
                    getTreatmentPlanUseCase(userId)

                _state.update {
                    it.copy(
                        steps = updatedSteps,
                        isSaving = false,
                        editingId = 0,
                        title = "",
                        date = "",
                        note = "",
                        editingStatus = TreatmentStepStatus.PENDING,
                        message = "Etapa guardada correctamente",
                        aiAnalysis = null,
                        aiError = null
                    )
                }

                // HAPPY PATH DE IA:
                // Se vuelve a solicitar una respuesta real
                // usando el tratamiento actualizado.
                if (
                    shouldRefreshAi &&
                    updatedSteps.isNotEmpty()
                ) {
                    explainPlanWithAi()
                }

            } catch (e: Exception) {

                println("PLAN_SAVE_ERROR: ${e.message}")

                _state.update {
                    it.copy(
                        isSaving = false,
                        error = "Error al guardar la etapa"
                    )
                }
            }
        }
    }

    private fun clearForm() {

        _state.update {
            it.copy(
                editingId = 0,
                title = "",
                date = "",
                note = "",
                editingStatus = TreatmentStepStatus.PENDING,
                error = null,
                message = null
            )
        }
    }

    private fun explainPlanWithAi() {

        val current = state.value

        if (
            current.isLoading ||
            current.isSaving ||
            current.isExplaining
        ) {
            return
        }

        if (current.steps.isEmpty()) {

            _state.update {
                it.copy(
                    aiError = "No existen etapas para explicar"
                )
            }

            return
        }

        if (current.aiToken.isBlank()) {

            _state.update {
                it.copy(
                    aiError = "Introduce el token temporal"
                )
            }

            return
        }

        val currentSteps = current.steps.toList()

        val accessToken = current.aiToken.trim()

        viewModelScope.launch {

            _state.update {
                it.copy(
                    isExplaining = true,
                    hasRequestedAiAnalysis = true,
                    aiAnalysis = null,
                    aiError = null
                )
            }

            try {

                val analysis = explainTreatmentPlanUseCase(
                    steps = currentSteps,
                    accessToken = accessToken
                )

                _state.update {
                    it.copy(
                        isExplaining = false,
                        aiAnalysis = analysis
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _state.update {
                    it.copy(
                        isExplaining = false,
                        aiError = e.message
                            ?: "No se pudo generar la explicación"
                    )
                }
            }
        }
    }
    private fun loadDemoPlan() {

        val current = state.value

        val userId = current.userId ?: return

        if (
            current.isLoading ||
            current.isSaving ||
            current.isExplaining
        ) {
            return
        }

        if (current.steps.isNotEmpty()) {

            _state.update {
                it.copy(
                    message = "Ya tienes etapas registradas. " +
                            "No se modificó tu tratamiento."
                )
            }

            return
        }

        viewModelScope.launch {

            _state.update {
                it.copy(
                    isSaving = true,
                    error = null,
                    message = null
                )
            }

            try {

                // Verificamos nuevamente para evitar duplicados.
                val existingSteps =
                    getTreatmentPlanUseCase(userId)

                if (existingSteps.isNotEmpty()) {

                    _state.update {
                        it.copy(
                            steps = existingSteps,
                            isSaving = false,
                            message = "El tratamiento ya contiene etapas."
                        )
                    }

                    return@launch
                }

                val demoSteps = listOf(

                    TreatmentStep(
                        title = "Evaluación inicial",
                        date = "10/11/2026",
                        note = "Radiografías y diagnóstico completo",
                        status = TreatmentStepStatus.COMPLETED
                    ),

                    TreatmentStep(
                        title = "Limpieza dental",
                        date = "14/11/2026",
                        note = "Profilaxis y destartraje",
                        status = TreatmentStepStatus.COMPLETED
                    ),

                    TreatmentStep(
                        title = "Restauración pieza 16",
                        date = "21/11/2026",
                        note = "Restauración con composite en curso",
                        status = TreatmentStepStatus.IN_PROGRESS
                    ),

                    TreatmentStep(
                        title = "Control final",
                        date = "28/11/2026",
                        note = "Revisión del resultado del tratamiento",
                        status = TreatmentStepStatus.PENDING
                    )
                )

                // Guardamos cada etapa mediante el UseCase existente.
                demoSteps.forEach { step ->

                    saveTreatmentStepUseCase(
                        userId = userId,
                        step = step
                    )
                }

                // Cargamos nuevamente desde Room.
                val updatedSteps =
                    getTreatmentPlanUseCase(userId)

                _state.update {
                    it.copy(
                        steps = updatedSteps,
                        isSaving = false,
                        aiAnalysis = null,
                        hasRequestedAiAnalysis = false,
                        aiError = null,
                        message = "Caso de demostración cargado correctamente"
                    )
                }

            } catch (e: Exception) {

                println("DEMO_PLAN_ERROR: ${e.message}")

                _state.update {
                    it.copy(
                        isSaving = false,
                        error = "No se pudo cargar el caso de demostración"
                    )
                }
            }
        }
    }
}