package org.ucb.dentatrack.Appointments.Presentation.Composable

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

import org.ucb.dentatrack.Appointments.Domain.Model.Appointment
import org.ucb.dentatrack.Appointments.Domain.Model.AppointmentStatus
import org.ucb.dentatrack.Appointments.Presentation.Viewmodel.AppointmentsState
import org.ucb.dentatrack.ui.components.DentaTrackHeader
import org.ucb.dentatrack.ui.components.DentaTrackSectionTitle

@Composable
fun AppointmentsContent(
    state: AppointmentsState,
    onBack: () -> Unit,
    onReasonChanged: (String) -> Unit,
    onDoctorChanged: (String) -> Unit,
    onDateChanged: (String) -> Unit,
    onTimeChanged: (String) -> Unit,
    onEdit: (Int) -> Unit,
    onNew: () -> Unit,
    onSave: () -> Unit,
    onCancel: (Int) -> Unit,
    onConfirmCancel: () -> Unit,
    onDismissCancel: () -> Unit,
    onComplete: (Int) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    var showForm by remember {
        mutableStateOf(false)
    }

    val scroll = rememberScrollState()

    LaunchedEffect(state.message) {
        if (state.message == "Cita guardada correctamente") {
            showForm = false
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
            title = "Mis citas",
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

            val scheduled = state.appointments
                .filter {
                    it.status == AppointmentStatus.SCHEDULED
                }
                .sortedWith(
                    compareBy<Appointment> { it.date }
                        .thenBy { it.time }
                )

            val history = state.appointments
                .filter {
                    it.status != AppointmentStatus.SCHEDULED
                }
                .sortedWith(
                    compareByDescending<Appointment> { it.date }
                        .thenByDescending { it.time }
                )

            DentaTrackSectionTitle("PRÓXIMA CITA")

            if (scheduled.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {

                    Text(
                        text = "Todavía no tienes citas agendadas",
                        modifier = Modifier.padding(20.dp)
                    )
                }

            } else {

                val nextAppointment = scheduled.first()

                AppointmentCard(
                    appointment = nextAppointment,
                    highlighted = true,
                    enabled = !state.isSaving,
                    onEdit = {
                        onEdit(nextAppointment.id)
                        showForm = true
                    },
                    onCancel = {
                        onCancel(nextAppointment.id)
                    },
                    onComplete = {
                        onComplete(nextAppointment.id)
                    }
                )
            }

            if (scheduled.size > 1) {

                DentaTrackSectionTitle("OTRAS CITAS AGENDADAS")

                scheduled.drop(1).forEach { appointment ->

                    AppointmentCard(
                        appointment = appointment,
                        highlighted = false,
                        enabled = !state.isSaving,
                        onEdit = {
                            onEdit(appointment.id)
                            showForm = true
                        },
                        onCancel = {
                            onCancel(appointment.id)
                        },
                        onComplete = {
                            onComplete(appointment.id)
                        }
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    onNew()
                    showForm = !showForm
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {

                Text(
                    text = if (showForm)
                        "Cerrar formulario"
                    else
                        "+ Agendar nueva cita"
                )
            }

            // FORMULARIO

            if (showForm) {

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
                                "Agendar cita"
                            else
                                "Reprogramar cita",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        MainTextField(
                            value = state.reason,
                            onValueChange = onReasonChanged,
                            label = "Motivo de la cita"
                        )

                        MainTextField(
                            value = state.doctor,
                            onValueChange = onDoctorChanged,
                            label = "Odontólogo"
                        )

                        MainTextField(
                            value = state.date,
                            onValueChange = onDateChanged,
                            label = "Fecha (AAAA-MM-DD)"
                        )

                        MainTextField(
                            value = state.time,
                            onValueChange = onTimeChanged,
                            label = "Hora (HH:mm)"
                        )

                        Text(
                            text = "Ejemplo: 2026-11-24 y 16:30",
                            color = colors.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Button(
                            onClick = onSave,
                            enabled = !state.isSaving,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = when {
                                    state.isSaving -> "Guardando..."
                                    state.editingId == 0 -> "Guardar cita"
                                    else -> "Guardar reprogramación"
                                }
                            )
                        }

                        if (state.editingId != 0) {

                            TextButton(
                                onClick = {
                                    onNew()
                                    showForm = false
                                }
                            ) {
                                Text("Cancelar edición")
                            }
                        }
                    }
                }
            }

            state.error?.let {
                Text(it, color = colors.error)
            }

            state.message?.let {
                Text(it, color = colors.primary)
            }

            // HISTORIAL

            DentaTrackSectionTitle("HISTORIAL")

            if (history.isEmpty()) {

                Text(
                    text = "Aún no tienes citas en el historial",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )

            } else {

                history.forEach { appointment ->
                    AppointmentHistoryCard(appointment)
                }
            }
        }
    }

    // CONFIRMACIÓN DE CANCELACIÓN

    if (state.pendingCancelId != null) {

        AlertDialog(
            onDismissRequest = onDismissCancel,
            title = {
                Text("Cancelar cita")
            },
            text = {
                Text("¿Estás seguro de que deseas cancelar esta cita?")
            },
            confirmButton = {
                TextButton(onClick = onConfirmCancel) {
                    Text("Sí, cancelar")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissCancel) {
                    Text("Volver")
                }
            }
        )
    }
}

@Composable
private fun AppointmentCard(
    appointment: Appointment,
    highlighted: Boolean,
    enabled: Boolean,
    onEdit: () -> Unit,
    onCancel: () -> Unit,
    onComplete: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val textColor = if (highlighted) {
        colors.inverseOnSurface
    } else {
        colors.onSurface
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted)
                colors.inverseSurface
            else
                colors.surface
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            if (highlighted) {

                Text(
                    text = "PRÓXIMA CITA",
                    color = textColor.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Text(
                text = "${appointment.date} · ${appointment.time}",
                color = textColor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = appointment.reason,
                color = textColor,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = appointment.doctor,
                color = textColor.copy(alpha = 0.8f),
                style = MaterialTheme.typography.bodyMedium
            )

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {

                if (maxWidth < 345.dp) {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        OutlinedButton(
                            onClick = onCancel,
                            enabled = enabled,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancelar")
                        }

                        Button(
                            onClick = onEdit,
                            enabled = enabled,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reprogramar")
                        }
                    }

                } else {

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        OutlinedButton(
                            onClick = onCancel,
                            enabled = enabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancelar")
                        }

                        Button(
                            onClick = onEdit,
                            enabled = enabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reprogramar")
                        }
                    }
                }
            }

            TextButton(
                onClick = onComplete,
                enabled = enabled
            ) {

                Text(
                    text = "Marcar como realizada",
                    color = if (highlighted)
                        textColor
                    else
                        colors.primary
                )
            }
        }
    }
}

@Composable
private fun AppointmentHistoryCard(
    appointment: Appointment
) {

    val colors = MaterialTheme.colorScheme

    val status = when (appointment.status) {
        AppointmentStatus.COMPLETED -> "Realizada"
        AppointmentStatus.CANCELLED -> "Cancelada"
        AppointmentStatus.SCHEDULED -> "Agendada"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = appointment.reason,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = status,
                    color = if (
                        appointment.status == AppointmentStatus.CANCELLED
                    ) colors.error else colors.primary,
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Text(
                text = "${appointment.date} · ${appointment.time}",
                color = colors.onSurfaceVariant
            )

            Text(
                text = appointment.doctor,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}