package org.ucb.dentatrack.Care.Presentation.Composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import edu.ucb.ds.components.fields.MainTextField

import org.ucb.dentatrack.Care.Presentation.Viewmodel.CareState
import org.ucb.dentatrack.ui.components.DentaTrackHeader
import org.ucb.dentatrack.ui.components.DentaTrackSectionTitle

@Composable
fun CareContent(
    state: CareState,
    onBack: () -> Unit,
    onTitleChanged: (String) -> Unit,
    onNoteChanged: (String) -> Unit,
    onAdd: () -> Unit,
    onCheckedChanged: (Int, Boolean) -> Unit,
    onReminderChanged: (Boolean) -> Unit,
    onTestReminder: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    var showAddForm by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(state.message) {
        if (state.message == "Indicación registrada") {
            showAddForm = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        DentaTrackHeader(
            title = "Mis cuidados",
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

            // TRATAMIENTO ACTUAL

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.primary
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        text = "Tratamiento actual",
                        color = colors.onPrimary.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = state.currentTreatment
                            ?: "No hay tratamientos en curso",
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider(
                        color = colors.onPrimary.copy(alpha = 0.25f)
                    )

                    Text(
                        text = "Próxima cita",
                        color = colors.onPrimary.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.titleSmall
                    )

                    val appointment = state.nextAppointment

                    if (appointment != null) {

                        Text(
                            text = appointment.reason,
                            color = colors.onPrimary
                        )

                        Text(
                            text = "${appointment.date} · ${appointment.time}",
                            color = colors.onPrimary
                        )

                        Text(
                            text = appointment.doctor,
                            color = colors.onPrimary
                        )

                    } else {

                        Text(
                            text = "No hay próximas citas agendadas",
                            color = colors.onPrimary
                        )
                    }
                }
            }

            DentaTrackSectionTitle("INDICACIONES DIARIAS")

            // PROGRESO DEL DÍA

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Progreso de hoy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Fecha: ${state.date}",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "${state.completedCount} de ${state.items.size} completadas",
                        color = colors.primary
                    )

                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant
                    )
                }
            }

            // CHECKLIST

            if (state.items.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "Todavía no tienes indicaciones registradas",
                        modifier = Modifier.padding(16.dp)
                    )
                }

            } else {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {

                        state.items.forEach { item ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Checkbox(
                                    checked = item.completedToday,
                                    enabled = !state.isSaving,
                                    onCheckedChange = { checked ->

                                        onCheckedChanged(
                                            item.id,
                                            checked
                                        )
                                    }
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {

                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    if (item.note.isNotBlank()) {

                                        Text(
                                            text = item.note,
                                            color = colors.onSurfaceVariant,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                color = colors.outlineVariant
                            )
                        }
                    }
                }
            }

            // AGREGAR INDICACIÓN

            OutlinedButton(
                onClick = {
                    showAddForm = !showAddForm
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    if (showAddForm)
                        "Ocultar formulario"
                    else
                        "+ Agregar indicación"
                )
            }

            if (showAddForm) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Nueva indicación",
                            style = MaterialTheme.typography.titleMedium
                        )

                        MainTextField(
                            value = state.newTitle,
                            onValueChange = onTitleChanged,
                            label = "Indicación"
                        )

                        MainTextField(
                            value = state.newNote,
                            onValueChange = onNoteChanged,
                            label = "Nota (opcional)"
                        )

                        Button(
                            onClick = onAdd,
                            enabled = !state.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                if (state.isSaving)
                                    "Guardando..."
                                else
                                    "Guardar indicación"
                            )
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

            // RECORDATORIOS

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "⏰ Recordatorios diarios",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (!state.remindersSupported) {

                        Text(
                            text = "Los recordatorios locales todavía " +
                                    "no están disponibles en iOS."
                        )

                    } else {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {

                                Text(
                                    text = "Recordar mis cuidados"
                                )

                                Text(
                                    text = "Aviso diario aproximado a partir de las 20:00",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = state.remindersEnabled,
                                enabled = state.notificationsAllowed,
                                onCheckedChange = onReminderChanged
                            )
                        }

                        if (!state.notificationsAllowed) {

                            Text(
                                text = "Necesitas habilitar las notificaciones " +
                                        "de DentaTrack en los ajustes del dispositivo.",
                                color = colors.error
                            )
                        }

                        if (state.remindersEnabled) {

                            OutlinedButton(
                                onClick = onTestReminder,
                                enabled = !state.isSaving,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Probar notificación ahora")
                            }
                        }
                    }

                    state.reminderMessage?.let { message ->

                        Text(
                            text = message,
                            color = colors.primary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}