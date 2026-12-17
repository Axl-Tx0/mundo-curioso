package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.VioletPrimary

data class HomeGuideStep(
    val targetKey: String,
    val buttonTitle: String,
    val description: String,
    val listItemIndex: Int
)

fun buildHomeGuideSteps(
    hasAdminCard: Boolean,
    hasPendingMomBanner: Boolean,
    hasUpdateBanner: Boolean = false
): List<HomeGuideStep> {
    val updateOffset = if (hasUpdateBanner) 1 else 0
    val adminOffset = if (hasAdminCard) 1 else 0
    val momBannerOffset = if (hasPendingMomBanner) 1 else 0
    val baseGridIdx = 8 + updateOffset + adminOffset + momBannerOffset

    return listOf(
        HomeGuideStep(
            targetKey = "profile_selector",
            buttonTitle = "Botón Perfil (Esperanza / Juliet)",
            description = "sirve para cambiar entre Esperanza y Juliet y guardar las estrellas, lecturas y progreso de cada alumna.",
            listItemIndex = 1
        ),
        HomeGuideStep(
            targetKey = "session_access",
            buttonTitle = "Botón Iniciar sesión / Cuenta",
            description = "sirve para entrar con tu usuario y contraseña o cuenta autorizada y desbloquear toda la aplicación.",
            listItemIndex = 2
        ),
        HomeGuideStep(
            targetKey = "learn_to_read",
            buttonTitle = "Botón Aprender a leer con audio",
            description = "sirve para escuchar las letras y sílabas en voz alta (por ejemplo: la P con la A suena PA).",
            listItemIndex = 5 + updateOffset + adminOffset
        ),
        HomeGuideStep(
            targetKey = "finish_day",
            buttonTitle = "Botón Finalizar mi día",
            description = "sirve para realizar el examen diario corto de Mimo y comprobar lo aprendido hoy.",
            listItemIndex = 6 + updateOffset + adminOffset
        ),
        HomeGuideStep(
            targetKey = "reinforcement",
            buttonTitle = "Botón Para practicar",
            description = "sirve para repasar automáticamente los temas que necesitan más práctica.",
            listItemIndex = 6 + updateOffset + adminOffset
        ),
        HomeGuideStep(
            targetKey = "nav_matematicas",
            buttonTitle = "Botón Matemáticas",
            description = "sirve para practicar sumas, multiplicaciones y problemas explicados paso a paso.",
            listItemIndex = baseGridIdx
        ),
        HomeGuideStep(
            targetKey = "nav_lectura",
            buttonTitle = "Botón Lectura",
            description = "sirve para aprender vocales, consonantes, sílabas y comprensión de textos.",
            listItemIndex = baseGridIdx
        ),
        HomeGuideStep(
            targetKey = "nav_escritura",
            buttonTitle = "Botón Escritura",
            description = "sirve para practicar ortografía, dictado y redacción creativa.",
            listItemIndex = baseGridIdx + 1
        ),
        HomeGuideStep(
            targetKey = "nav_cuentos",
            buttonTitle = "Botón Cuentos",
            description = "sirve para leer historias divertidas y ganar estrellas respondiendo preguntas.",
            listItemIndex = baseGridIdx + 1
        ),
        HomeGuideStep(
            targetKey = "nav_juegos",
            buttonTitle = "Botón Juegos",
            description = "sirve para entrenar la memoria, la lógica y la agilidad mental jugando.",
            listItemIndex = baseGridIdx + 2
        ),
        HomeGuideStep(
            targetKey = "nav_descubre",
            buttonTitle = "Botón Descubre",
            description = "sirve para explorar ciencias, el espacio, animales y datos curiosos.",
            listItemIndex = baseGridIdx + 2
        ),
        HomeGuideStep(
            targetKey = "nav_progreso",
            buttonTitle = "Botón Mi progreso",
            description = "sirve para revisar tus estrellas, medallas y el nivel alcanzado en cada materia.",
            listItemIndex = baseGridIdx + 3
        ),
        HomeGuideStep(
            targetKey = "nav_retos",
            buttonTitle = "Botón Retos y calendario",
            description = "sirve para completar las misiones diarias y ver el calendario de estudio y descanso.",
            listItemIndex = baseGridIdx + 3
        ),
        HomeGuideStep(
            targetKey = "nav_actividades_mama",
            buttonTitle = "Botón Actividades de Mamá",
            description = "sirve para resolver las tareas o proyectos especiales asignados por Mamá o tu tutor.",
            listItemIndex = baseGridIdx + 4
        ),
        HomeGuideStep(
            targetKey = "nav_familia",
            buttonTitle = "Botón Zona Familiar",
            description = "sirve para iniciar sesión con Google, ajustar accesibilidad, abrir el Panel para Mamá o ir a Administración.",
            listItemIndex = baseGridIdx + 4
        )
    )
}

@Composable
fun InteractiveButtonGuideCard(
    step: HomeGuideStep,
    stepIndex: Int,
    totalSteps: Int,
    onAcceptNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLast = stepIndex >= totalSteps - 1
    Card(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, SunnyYellow),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF19152B),
            contentColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = modifier
            .widthIn(max = 680.dp)
            .fillMaxWidth()
            .testTag("app_guide_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VioletPrimary.copy(alpha = 0.25f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = SunnyYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Guía de bienvenida • ${stepIndex + 1} de $totalSteps",
                            style = MaterialTheme.typography.labelLarge,
                            color = SunnyYellow
                        )
                    }
                }

                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("guide_skip_button")
                ) {
                    Text("Omitir", color = Color(0xFFD5CFF0))
                }
            }

            Text(
                text = step.buttonTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SunnyYellow
            )

            Text(
                text = "${step.buttonTitle}: ${step.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )

            Button(
                onClick = onAcceptNext,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SunnyYellow,
                    contentColor = Color(0xFF1E1B2E)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("guide_accept_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF1E1B2E)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLast) "Aceptar y comenzar" else "Aceptar",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
