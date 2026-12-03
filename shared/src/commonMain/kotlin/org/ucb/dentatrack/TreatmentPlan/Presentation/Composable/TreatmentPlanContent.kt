package org.ucb.dentatrack.TreatmentPlan.Presentation.Composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

import edu.ucb.ds.components.fields.MainTextField

import org.ucb.dentatrack.ArtificialIntelligence.Domain.Model.AiMood
import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStep
import org.ucb.dentatrack.TreatmentPlan.Domain.Model.TreatmentStepStatus
import org.ucb.dentatrack.TreatmentPlan.Presentation.Viewmodel.TreatmentPlanState

import org.ucb.dentatrack.ui.components.DentaTrackHeader
import org.ucb.dentatrack.ui.components.DentaTrackSectionTitle

@Composable
fun TreatmentPlanContent(
    state: TreatmentPlanState,
    onBack: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onDateChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onStatusChanged: (TreatmentStepStatus) -> Unit,
    onEditStep: (Int) -> Unit,
    onNewStep: () -> Unit,
    onSave: () -> Unit,
    onAiTokenChanged: (String) -> Unit,
    onExplainWithAi: () -> Unit,
    onLoadDemoPlan: () -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val scroll = rememberScrollState()

    var showEditor by remember {
        mutableStateOf(false)
    }

    var showConnection by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(state.message) {
        if (state.message == "Etapa guardada correctamente") {
            showEditor = false
        }
    }

    LaunchedEffect(showEditor, state.editingId) {
        if (showEditor) {
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .verticalScroll(scroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        DentaTrackHeader(
            title = "Plan de tratamiento",
            onBack = onBack
        )

        if (state.isLoading) {

            CircularProgressIndicator()

        } else if (state.userId == null) {

            Text(
                text = state.error ?: "Sesión no disponible",
                color = colors.error
            )

        } else {

            // PROGRESO GENERAL

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.primary
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Progreso general",
                            modifier = Modifier.weight(1f),
                            color = colors.onPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "${state.completedCount} / ${state.steps.size}",
                            color = colors.onPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        color = colors.onPrimary,
                        trackColor = colors.onPrimary.copy(alpha = 0.28f)
                    )

                    Text(
                        text = "${(state.progress * 100).toInt()} % completado",
                        color = colors.onPrimary.copy(alpha = 0.90f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            DentaTrackSectionTitle("ETAPAS DEL TRATAMIENTO")

            if (state.steps.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "Todavía no existen etapas registradas. " +
                                "Agrega la primera para comenzar.",
                        modifier = Modifier.padding(18.dp)
                    )
                }
                Button(
                    onClick = onLoadDemoPlan,
                    enabled = !state.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                ) {

                    Text(
                        text = if (state.isSaving)
                            "Cargando demostración..."
                        else
                            "✦ Cargar caso de demostración"
                    )
                }

                Text(
                    text = "Se agregarán cuatro etapas de ejemplo " +
                            "para probar el análisis con inteligencia artificial.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            } else {

                state.steps.forEachIndexed { index, step ->

                    TreatmentTimelineCard(
                        step = step,
                        isLast = index == state.steps.lastIndex,
                        onEdit = {
                            onEditStep(step.id)
                            showEditor = true
                        }
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    onNewStep()
                    showEditor = true
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving && !state.isExplaining
            ) {
                Text("+ Agregar etapa")
            }

            // INTELIGENCIA ARTIFICIAL

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "✦  Análisis con inteligencia artificial",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Recibe una explicación y una valoración " +
                                "de tu progreso, generadas a partir " +
                                "de las etapas registradas.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    // CONFIGURACIÓN DE CONEXIÓN

                    if (state.aiToken.isBlank() || showConnection) {

                        OutlinedTextField(
                            value = state.aiToken,
                            onValueChange = onAiTokenChanged,
                            label = {
                                Text("Token de conexión (demo)")
                            },
                            visualTransformation =
                                PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "La conexión se guarda en este dispositivo. " +
                                    "Para distribuir el APK sin este paso, " +
                                    "el servidor debe admitir autenticación automática.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )

                        if (state.aiToken.isNotBlank()) {

                            TextButton(
                                onClick = {
                                    showConnection = false
                                }
                            ) {
                                Text("Ocultar configuración")
                            }
                        }

                    } else {

                        TextButton(
                            onClick = {
                                showConnection = true
                            }
                        ) {
                            Text("⚙ Configuración de conexión")
                        }
                    }

                    Button(
                        onClick = onExplainWithAi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        enabled = state.steps.isNotEmpty() &&
                                !state.isSaving &&
                                !state.isExplaining
                    ) {

                        Text(
                            text = when {
                                state.isExplaining -> "Analizando..."
                                state.aiAnalysis != null -> "Actualizar análisis"
                                else -> "Explicar mi tratamiento"
                            }
                        )
                    }

                    // ESTADO DE CARGA

                    if (state.isExplaining) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp)
                            )

                            Text(
                                text = "Consultando el análisis del tratamiento..."
                            )
                        }
                    }

                    // RESULTADO GENERADO POR GROQ

                    state.aiAnalysis?.let { analysis ->

                        HorizontalDivider()

                        val emoji = when (analysis.feedback.mood) {
                            AiMood.STARTING -> "🙂"
                            AiMood.PROGRESSING -> "😊"
                            AiMood.COMPLETED -> "😄"
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.primaryContainer
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = "$emoji  Valoración del progreso",
                                    color = colors.onPrimaryContainer,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = analysis.feedback.message,
                                    color = colors.onPrimaryContainer
                                )
                            }
                        }

                        Text(
                            text = "Tu tratamiento, explicado",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = analysis.explanation
                                .replace("**", "")
                                .replace("###", "")
                                .replace("##", ""),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    state.aiError?.let { error ->

                        Text(
                            text = error,
                            color = colors.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Text(
                        text = "Información orientativa. " +
                                "No reemplaza la evaluación del odontólogo.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // FORMULARIO PARA AGREGAR O EDITAR ETAPAS

            if (showEditor) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = if (state.editingId == 0)
                                "Nueva etapa"
                            else
                                "Editar etapa",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        MainTextField(
                            value = state.title,
                            onValueChange = onTitleChanged,
                            label = "Nombre de la etapa"
                        )

                        MainTextField(
                            value = state.date,
                            onValueChange = onDateChanged,
                            label = "Fecha o referencia"
                        )

                        MainTextField(
                            value = state.note,
                            onValueChange = onNoteChanged,
                            label = "Observaciones"
                        )

                        Text(
                            text = "Estado de la etapa",
                            style = MaterialTheme.typography.titleMedium
                        )

                        val statuses = listOf(
                            TreatmentStepStatus.PENDING to "Pendiente",
                            TreatmentStepStatus.IN_PROGRESS to "En curso",
                            TreatmentStepStatus.COMPLETED to "Completada"
                        )

                        statuses.forEach { (status, label) ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                RadioButton(
                                    selected = state.editingStatus == status,
                                    enabled = !state.isSaving,
                                    onClick = {
                                        onStatusChanged(status)
                                    }
                                )

                                Text(label)
                            }
                        }

                        Button(
                            onClick = onSave,
                            enabled = !state.isSaving &&
                                    !state.isExplaining,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = if (state.isSaving)
                                    "Guardando..."
                                else
                                    "Guardar etapa"
                            )
                        }

                        TextButton(
                            onClick = {
                                onNewStep()
                                showEditor = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar formulario")
                        }
                    }
                }
            }

            state.message?.let {
                Text(
                    text = it,
                    color = colors.primary
                )
            }

            state.error?.let {
                Text(
                    text = it,
                    color = colors.error
                )
            }
        }
    }
}

@Composable
private fun TreatmentTimelineCard(
    step: TreatmentStep,
    isLast: Boolean,
    onEdit: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val (symbol, tint, label) = when (step.status) {

        TreatmentStepStatus.COMPLETED ->
            Triple("✓", colors.primary, "Completada")

        TreatmentStepStatus.IN_PROGRESS ->
            Triple("●", colors.error, "En curso")

        TreatmentStepStatus.PENDING ->
            Triple("○", colors.outline, "Pendiente")
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = symbol,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!isLast) {

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(64.dp)
                        .background(colors.outlineVariant)
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surface
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.Top
                ) {

                    Text(
                        text = step.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (step.date.isNotBlank()) {

                        Spacer(Modifier.width(6.dp))

                        Text(
                            text = step.date,
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Text(
                    text = label,
                    color = tint,
                    style = MaterialTheme.typography.labelMedium
                )

                if (step.note.isNotBlank()) {

                    Text(
                        text = step.note,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                TextButton(
                    onClick = onEdit
                ) {
                    Text("Editar etapa")
                }
            }
        }
    }
}