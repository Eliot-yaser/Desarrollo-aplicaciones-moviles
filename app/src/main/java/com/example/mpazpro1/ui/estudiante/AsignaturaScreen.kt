package com.example.mpazpro1.ui.estudiante

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mpazpro1.ui.componentes.AsignaturaUi

@Composable
fun AsignaturaScreen(
    asignatura: AsignaturaUi,
    estudianteId: Int,
    onVolver: () -> Unit,
    onComenzarActividad: () -> Unit,
    onVerDesafios: () -> Unit,
    onVerContenido: () -> Unit,
    onPruebaFinal: () -> Unit,
    onVerAvance: () -> Unit
) {

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {

            // ======================================
            // ENCABEZADO DE LA ASIGNATURA
            // ======================================

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(asignatura.color)
                    .padding(8.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(onClick = onVolver) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }

                Text(
                    text = asignatura.nombre,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))

            ResumenAvanceAsignatura(
                estudianteId = estudianteId,
                asignatura = asignatura,
                onVerAvance = onVerAvance,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(24.dp))

            // ======================================
            // OBJETIVOS DE APRENDIZAJE
            // ======================================

            Text(
                text = "Mis objetivos de aprendizaje",
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                ),

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    val contenido = aprendizajeDemo(asignatura.id)

                    Text(
                        contenido.unidad,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        contenido.objetivo,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "Objetivo asignado de demostración · Datos ficticios",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onVerContenido,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver contenido y ejemplos")
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = onComenzarActividad,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Comenzar actividad")
                    }

                    Spacer(Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = onVerDesafios,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Mis desafíos")
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = onPruebaFinal,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Prueba final")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ======================================
            // MATERIALES AUTORIZADOS POR UTP
            // EVA3 - ONLINE Y OFFLINE
            // ======================================

            MaterialesEstudiante(
                asignaturaId = asignatura.id,
                estudianteId = estudianteId
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}
