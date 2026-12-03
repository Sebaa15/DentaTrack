package org.ucb.dentatrack.Home.Presentation.Composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import edu.ucb.ds.components.cards.MainCard

import org.ucb.dentatrack.Home.Presentation.Viewmodel.HomeState

@Composable
fun HomeContent(
    state: HomeState,
    onOdontogramClick: () -> Unit,
    onSettings: () -> Unit,
    onPlanClick: () -> Unit,
    onAppointmentsClick: () -> Unit,
    onCareClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {

        // CABECERA

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.inverseSurface
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 24.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = "Buenos días,",
                        color = colors.inverseOnSurface.copy(
                            alpha = 0.75f
                        )
                    )

                    Text(
                        text = state.userName.ifBlank {
                            "DentaTrack"
                        },
                        color = colors.inverseOnSurface,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = state.userName
                            .trim()
                            .take(1)
                            .uppercase()
                            .ifBlank { "D" },
                        color = colors.onPrimaryContainer,
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                TextButton(onClick = onSettings) {

                    Text(
                        text = "Ajustes",
                        color = colors.inverseOnSurface
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            when {

                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.error != null -> {
                    Text(
                        text = state.error,
                        color = colors.error
                    )
                }

                else -> {

                    NextAppointmentCard(
                        state = state,
                        onAppointmentsClick = onAppointmentsClick
                    )

                    TreatmentProgressCard(
                        state = state,
                        onPlanClick = onPlanClick
                    )

                    Text(
                        text = "Accesos rápidos",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    // DISTRIBUCIÓN ADAPTABLE

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        if (maxWidth < 360.dp) {

                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                                HomeActionCard(
                                    title = "Mi tratamiento",
                                    subtitle = "Ver progreso",
                                    symbol = "📋",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onPlanClick
                                )

                                HomeActionCard(
                                    title = "Odontograma",
                                    subtitle = "Mis piezas dentales",
                                    symbol = "🦷",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onOdontogramClick
                                )

                                HomeActionCard(
                                    title = "Mis citas",
                                    subtitle = "Ver citas",
                                    symbol = "📅",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onAppointmentsClick
                                )

                                HomeActionCard(
                                    title = "Mis cuidados",
                                    subtitle = "Indicaciones",
                                    symbol = "✓",
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onCareClick
                                )
                            }

                        } else {

                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {

                                    HomeActionCard(
                                        title = "Mi tratamiento",
                                        subtitle = "Ver progreso",
                                        symbol = "📋",
                                        modifier = Modifier.weight(1f),
                                        onClick = onPlanClick
                                    )

                                    HomeActionCard(
                                        title = "Odontograma",
                                        subtitle = "Mis piezas dentales",
                                        symbol = "🦷",
                                        modifier = Modifier.weight(1f),
                                        onClick = onOdontogramClick
                                    )
                                }

                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(12.dp)
                                ) {

                                    HomeActionCard(
                                        title = "Mis citas",
                                        subtitle = "Ver citas",
                                        symbol = "📅",
                                        modifier = Modifier.weight(1f),
                                        onClick = onAppointmentsClick
                                    )

                                    HomeActionCard(
                                        title = "Mis cuidados",
                                        subtitle = "Indicaciones",
                                        symbol = "✓",
                                        modifier = Modifier.weight(1f),
                                        onClick = onCareClick
                                    )
                                }
                            }
                        }
                    }

                    // RECORDATORIO

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colors.surfaceVariant
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            Text(
                                text = "💡",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Column(
                                verticalArrangement =
                                    Arrangement.spacedBy(6.dp)
                            ) {

                                Text(
                                    text = "Recordatorio",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Revisa tus cuidados y mantén " +
                                            "al día tus próximas citas.",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                TextButton(onClick = onCareClick) {
                                    Text("Ver mis cuidados")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NextAppointmentCard(
    state: HomeState,
    onAppointmentsClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val appointment = state.nextAppointment

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.primary
        )
    ) {

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = "Próxima cita",
                color = colors.onPrimary.copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelLarge
            )

            when {

                state.appointmentError != null -> {

                    Text(
                        text = state.appointmentError,
                        color = colors.onPrimary
                    )
                }

                appointment == null -> {

                    Text(
                        text = "No tienes citas agendadas",
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Button(
                        onClick = onAppointmentsClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.surface,
                            contentColor = colors.onSurface
                        )
                    ) {
                        Text("Agendar cita")
                    }
                }

                else -> {

                    Text(
                        text = "${formatAppointmentDate(appointment.date)} · ${appointment.time}",
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = appointment.reason,
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = appointment.doctor,
                        color = colors.onPrimary.copy(alpha = 0.85f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        OutlinedButton(
                            onClick = onAppointmentsClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Detalles",
                                color = colors.onPrimary
                            )
                        }

                        Button(
                            onClick = onAppointmentsClick,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.surface,
                                contentColor = colors.onSurface
                            )
                        ) {
                            Text("Reprogramar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TreatmentProgressCard(
    state: HomeState,
    onPlanClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Progreso del tratamiento",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${state.progressPercentage}%",
                    color = colors.primary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            LinearProgressIndicator(
                progress = { state.planProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = colors.primary,
                trackColor = colors.surfaceVariant
            )

            Text(
                text = state.planError
                    ?: if (state.totalSteps == 0)
                        "Todavía no tienes etapas registradas"
                    else
                        "${state.completedSteps} de ${state.totalSteps} etapas completadas",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            TextButton(onClick = onPlanClick) {
                Text("Ver mi tratamiento")
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    symbol: String,
    modifier: Modifier,
    onClick: () -> Unit
) {

    MainCard(
        onClick = onClick,
        modifier = modifier.heightIn(min = 120.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (
                        title == "Mi tratamiento" ||
                        title == "Mis cuidados"
                    ) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    RoundedCornerShape(16.dp)
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatAppointmentDate(date: String): String {

    val parts = date.split("-")

    if (parts.size != 3) return date

    val month = parts[1].toIntOrNull() ?: return date

    val months = listOf(
        "Ene", "Feb", "Mar", "Abr",
        "May", "Jun", "Jul", "Ago",
        "Sep", "Oct", "Nov", "Dic"
    )

    if (month !in 1..12) return date

    val day = parts[2].toIntOrNull()?.toString()
        ?: parts[2]

    return "$day ${months[month - 1]}"
}