package org.ucb.dentatrack.Login.presentation.Composable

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import edu.ucb.ds.components.buttons.MainButton
import edu.ucb.ds.components.fields.MainTextField

import org.ucb.dentatrack.Login.presentation.Viewmodel.LoginEvent
import org.ucb.dentatrack.Login.presentation.Viewmodel.LoginState

@Composable
fun LoginContent(
    state: LoginState,
    onRegisterClick: () -> Unit,
    onEvent: (LoginEvent) -> Unit,
    onSettings: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // CABECERA

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.inverseSurface)
                .padding(
                    horizontal = 24.dp,
                    vertical = 34.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Surface(
                color = colors.primary,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.size(70.dp)
            ) {

                Box(
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "D",
                        color = colors.onPrimary,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "DentaTrack",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colors.inverseOnSurface
            )

            Text(
                text = "Tu salud dental, siempre contigo",
                color = colors.inverseOnSurface.copy(alpha = 0.78f),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }

        // FORMULARIO

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(
                topStart = 30.dp,
                topEnd = 30.dp
            ),
            color = colors.surface
        ) {

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {

                Column(
                    modifier = Modifier
                        .widthIn(max = 440.dp)
                        .fillMaxWidth()
                        .padding(
                            horizontal = 24.dp,
                            vertical = 28.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "Iniciar sesión",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Accede a tu información dental",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.height(2.dp))

                    MainTextField(
                        value = state.email,
                        onValueChange = {
                            onEvent(LoginEvent.EmailChanged(it))
                        },
                        label = "Correo electrónico",
                        keyboardType = KeyboardType.Email
                    )

                    MainTextField(
                        value = state.password,
                        onValueChange = {
                            onEvent(LoginEvent.PasswordChanged(it))
                        },
                        label = "Contraseña",
                        isPassword = true
                    )

                    state.error?.let { error ->

                        Text(
                            text = error,
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (state.isLoading) {

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }

                    } else {

                        MainButton(
                            text = "Iniciar sesión",
                            onClick = {
                                onEvent(LoginEvent.LoginClicked)
                            }
                        )
                    }

                    TextButton(
                        onClick = onRegisterClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("¿No tienes cuenta? Regístrate")
                    }

                    TextButton(
                        onClick = onSettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Accesibilidad y apariencia")
                    }
                }
            }
        }
    }
}