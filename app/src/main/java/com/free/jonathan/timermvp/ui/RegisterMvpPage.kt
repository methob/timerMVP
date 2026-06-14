package com.free.jonathan.timermvp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddMvpScreen(
    viewModel: MvpViewModel,
    onBack: () -> Unit
) {
    var id by remember { mutableStateOf("") }
    var nome by remember { mutableStateOf("") }
    var mapa by remember { mutableStateOf("") }
    var respawn by remember { mutableStateOf("") }
    var gifUrl by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = id,
            onValueChange = { id = it },
            label = { Text("ID (ex: baphomet)") }
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome") }
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = mapa,
            onValueChange = { mapa = it },
            label = { Text("Mapa") }
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = respawn,
            onValueChange = { respawn = it },
            label = { Text("Respawn (min)") }
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = gifUrl,
            onValueChange = { gifUrl = it },
            label = { Text("URL do GIF (opcional)") }
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.save(
                    context,
                    id,
                    nome,
                    mapa,
                    respawn.toInt(),
                    gifUrl.takeIf { it.isNotBlank() }
                )
                onBack()
            }
        ) {
            Text("Salvar")
        }
    }
}
