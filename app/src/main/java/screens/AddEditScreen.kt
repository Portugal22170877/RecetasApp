package com.ivan.recetasapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ivan.recetasapp.data.Receta
import com.ivan.recetasapp.viewmodel.RecetaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: RecetaViewModel,
    recetaId: Int?,
    onNavigateBack: () -> Unit
) {
    val isEditMode = recetaId != null && recetaId != 0
    var receta by remember { mutableStateOf<Receta?>(null) }

    var nombre by remember { mutableStateOf("") }
    var imagen by remember { mutableStateOf("") }
    var ingredientes by remember { mutableStateOf("") }
    var instrucciones by remember { mutableStateOf("") }
    var tiempoPreparacion by remember { mutableStateOf("") }
    var dificultadExpanded by remember { mutableStateOf(false) }
    var dificultad by remember { mutableStateOf("Fácil") }
    var categoriaExpanded by remember { mutableStateOf(false) }
    var categoria by remember { mutableStateOf("Desayuno") }

    val dificultades = listOf("Fácil", "Media", "Difícil")
    val categorias = listOf("Desayuno", "Comida", "Cena", "Postre", "Snack")

    if (isEditMode && recetaId != null) {
        LaunchedEffect(recetaId) {
            viewModel.getRecetaById(recetaId).collect { r ->
                r?.let {
                    receta = it
                    nombre = it.nombre
                    imagen = it.imagen
                    ingredientes = it.ingredientes
                    instrucciones = it.instrucciones
                    tiempoPreparacion = it.tiempoPreparacion.toString()
                    dificultad = it.dificultad
                    categoria = it.categoria
                }
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Receta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Recetas")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Nombre",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                placeholder = { Text("Nombre de la receta") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                text = "Imagen",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = imagen,
                onValueChange = { imagen = it },
                placeholder = { Text("imagen (opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text(
                text = "Ingredientes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = ingredientes,
                onValueChange = { ingredientes = it },
                placeholder = { Text("Ingredientes separados por coma") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            Text(
                text = "Tiempo",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = tiempoPreparacion,
                onValueChange = { tiempoPreparacion = it },
                placeholder = { Text("Tiempo en minutos") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Text(
                text = "Intruciones",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = instrucciones,
                onValueChange = { instrucciones = it },
                placeholder = { Text("Pasos de preparación") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 6
            )

            Text(
                text = "Categoria",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ExposedDropdownMenuBox(
                expanded = categoriaExpanded,
                onExpandedChange = { categoriaExpanded = !categoriaExpanded }
            ) {
                OutlinedTextField(
                    value = categoria,
                    onValueChange = {},
                    readOnly = true,
                    placeholder = { Text("Selecciona categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoriaExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = categoriaExpanded,
                    onDismissRequest = { categoriaExpanded = false }
                ) {
                    categorias.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                categoria = option
                                categoriaExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val tiempo = tiempoPreparacion.toIntOrNull() ?: 0
                    if (nombre.isNotBlank() && tiempo > 0) {
                        if (isEditMode && receta != null) {
                            viewModel.updateReceta(
                                receta!!.copy(
                                    nombre = nombre,
                                    imagen = imagen,
                                    ingredientes = ingredientes,
                                    instrucciones = instrucciones,
                                    tiempoPreparacion = tiempo,
                                    dificultad = dificultad,
                                    categoria = categoria
                                )
                            )
                        } else {
                            viewModel.insertReceta(
                                Receta(
                                    nombre = nombre,
                                    imagen = imagen,
                                    ingredientes = ingredientes,
                                    instrucciones = instrucciones,
                                    tiempoPreparacion = tiempo,
                                    dificultad = dificultad,
                                    categoria = categoria
                                )
                            )
                        }
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = nombre.isNotBlank() && tiempoPreparacion.toIntOrNull() != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = if (isEditMode) "Guardar" else "Crear",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}