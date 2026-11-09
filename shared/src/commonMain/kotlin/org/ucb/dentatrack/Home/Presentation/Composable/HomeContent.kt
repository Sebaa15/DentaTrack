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

        // Encabezado inspirado en Figma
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
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Bienvenido,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inverseOnSurface.copy(
                            alpha = 0.75f
                        )
                    )

                    Text(
                        text = state.userName
                            .ifBlank { "DentaTrack" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.inverseOnSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Avatar con inicial del paciente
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
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onPrimaryContainer
                    )
                }

                Spacer(Modifier.width(8.dp))

                TextButton(
                    onClick = onSettings
                ) {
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

            if (state.isLoading) {

                CircularProgressIndicator()

            } else if (state.error != null) {

                Text(
                    text = state.error,
                    color = colors.error
                )

            } else {

                // Próxima cita
                NextAppointmentCard(
                    state = state,
                    onAppointmentsClick = onAppointmentsClick
                )

                // Progreso del tratamiento
                TreatmentProgressCard(
                    state = state,
                    onPlanClick = onPlanClick
                )

                Text(
                    text = "Accesos rápidos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                // Primera fila
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

                // Segunda fila
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

                // Recordatorio general
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {

                        Text(
                            text = "💡",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = "Recordatorio",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Revisa tus indicaciones de cuidados " +
                                        "y mantén al día tus próximas citas.",
                                style = MaterialTheme.typography.bodySmall
                            )

                            TextButton(
                                onClick = onCareClick
                            ) {
                                Text("Ver mis cuidados")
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
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = "Próxima cita",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onPrimary.copy(alpha = 0.8f)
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
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onPrimary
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
                        text = "${appointment.date} · ${appointment.time}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )

                    Text(
                        text = appointment.reason,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onPrimary
                    )

                    Text(
                        text = appointment.doctor,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimary.copy(alpha = 0.85f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        OutlinedButton(
                            onClick = onAppointmentsClick,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Text("Ver detalle")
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
        shape = RoundedCornerShape(20.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Progreso del tratamiento",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "${state.progressPercentage}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.surfaceVariant)
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth(state.planProgress)
                        .fillMaxHeight()
                        .background(colors.primary)
                )
            }

            Text(
                text = state.planError
                    ?: if (state.totalSteps == 0)
                        "Todavía no tienes etapas registradas"
                    else
                        "${state.completedSteps} de " +
                                "${state.totalSteps} etapas completadas",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )

            TextButton(
                onClick = onPlanClick
            ) {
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
        modifier = modifier.heightIn(min = 128.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}