package org.ucb.dentatrack.Register.Presentation.Composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import edu.ucb.ds.components.buttons.MainButton
import edu.ucb.ds.components.fields.MainTextField

import org.ucb.dentatrack.Register.Presentation.VIewmodel.RegisterState

@Composable
fun RegisterContent(
    state: RegisterState,
    onFullNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onBackToLogin: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text("← Volver")
        }

        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Tu información dental, en un solo lugar",
            color = colors.onSurfaceVariant
        )

        Card(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surface
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                MainTextField(
                    value = state.fullName,
                    onValueChange = onFullNameChanged,
                    label = "Nombre completo"
                )

                MainTextField(
                    value = state.email,
                    onValueChange = onEmailChanged,
                    label = "Correo electrónico",
                    keyboardType = KeyboardType.Email
                )

                MainTextField(
                    value = state.password,
                    onValueChange = onPasswordChanged,
                    label = "Contraseña",
                    isPassword = true
                )

                MainTextField(
                    value = state.confirmPassword,
                    onValueChange = onConfirmPasswordChanged,
                    label = "Confirmar contraseña",
                    isPassword = true
                )

                state.error?.let { error ->

                    Text(
                        text = error,
                        color = colors.error
                    )
                }

                MainButton(
                    text = "Crear cuenta",
                    onClick = onRegisterClick
                )

                TextButton(
                    onClick = onBackToLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ya tengo una cuenta")
                }
            }
        }
    }
}