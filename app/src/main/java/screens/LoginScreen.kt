package com.ivan.recetasapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }
    
    var usuarioError by remember { mutableStateOf<String?>(null) }
    var contrasenaError by remember { mutableStateOf<String?>(null) }
    
    fun validarUsuario(texto: String): String? {
        return when {
            texto.isEmpty() -> "El usuario no puede estar vacío"
            texto.length < 4 -> "El usuario debe tener al menos 4 caracteres"
            else -> null
        }
    }
    
    fun validarContrasena(texto: String): String? {
        return when {
            texto.isEmpty() -> "La contraseña no puede estar vacía"
            texto.length < 8 -> "La contraseña debe tener al menos 8 caracteres"
            !texto.any { it.isUpperCase() } -> "Debe contener al menos una mayúscula"
            !texto.any { it in "!@#$%^&*()_+-=[]{}|;':\",./<>?" } -> "Debe contener al menos un carácter especial"
            else -> null
        }
    }
    
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { 
                    Text(
                        "Login",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    ) 
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Usuario",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = usuario,
                onValueChange = { 
                    usuario = it
                    usuarioError = null
                },
                placeholder = { Text("Ingresa tu usuario") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = usuarioError != null,
                supportingText = {
                    if (usuarioError != null) {
                        Text(
                            text = usuarioError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            text = "Mínimo 4 caracteres",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Password",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contrasena,
                onValueChange = { 
                    contrasena = it
                    contrasenaError = null
                },
                placeholder = { Text("Ingresa tu contraseña") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                        Icon(
                            imageVector = if (mostrarContrasena) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (mostrarContrasena) "Ocultar contraseña" else "Mostrar contraseña"
                        )
                    }
                },
                isError = contrasenaError != null,
                supportingText = {
                    if (contrasenaError != null) {
                        Text(
                            text = contrasenaError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(
                            text = "Mínimo 8 caracteres, 1 mayúscula y 1 carácter especial",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val errorUsuario = validarUsuario(usuario)
                    val errorContrasena = validarContrasena(contrasena)
                    
                    usuarioError = errorUsuario
                    contrasenaError = errorContrasena
                    
                    if (errorUsuario == null && errorContrasena == null) {
                        onLoginSuccess(usuario)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Login",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
