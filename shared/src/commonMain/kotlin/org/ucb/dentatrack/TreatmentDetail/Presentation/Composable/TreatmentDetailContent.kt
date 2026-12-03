package org.ucb.dentatrack.TreatmentDetail.Presentation.Composable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import edu.ucb.ds.components.buttons.MainButton

import org.ucb.dentatrack.Odontogram.Domain.Model.ToothStatus
import org.ucb.dentatrack.TreatmentDetail.Presentation.Viewmodel.TreatmentDetailState
import org.ucb.dentatrack.ui.components.DentaTrackHeader

@Composable
fun TreatmentDetailContent(
    state: TreatmentDetailState,
    onBack: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        DentaTrackHeader(
            title = "Detalle de pieza dental",
            onBack = onBack
        )

        if (state.isLoading) {

            CircularProgressIndicator()

        } else if (state.error != null) {

            Text(
                text = state.error,
                color = colors.error
            )

        } else {

            state.tooth?.let { tooth ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Text(
                            text = "Pieza ${tooth.number}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        HorizontalDivider()

                        Text(
                            text = "Estado dental",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Surface(
                            color = colors.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Text(
                                text = getStatusText(tooth.status),
                                modifier = Modifier.padding(12.dp),
                                color = colors.onPrimaryContainer
                            )
                        }

                        HorizontalDivider()

                        Text(
                            text = "Tratamiento u observación",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = tooth.treatment
                                ?.takeIf { it.isNotBlank() }
                                ?: "Sin tratamiento u observaciones registradas",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                Text(
                    text = "La información corresponde al odontograma " +
                            "guardado del paciente.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        MainButton(
            text = "Volver al odontograma",
            onClick = onBack
        )
    }
}

private fun getStatusText(
    status: ToothStatus
): String {

    return when (status) {

        ToothStatus.HEALTHY ->
            "Saludable"

        ToothStatus.OBSERVATION ->
            "En observación"

        ToothStatus.IN_TREATMENT ->
            "En tratamiento"

        ToothStatus.COMPLETED ->
            "Tratamiento finalizado"

        ToothStatus.MISSING ->
            "Pieza ausente"

        ToothStatus.UNREGISTERED ->
            "Sin registro"
    }
}