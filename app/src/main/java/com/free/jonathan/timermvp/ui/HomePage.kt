package com.free.jonathan.timermvp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.free.jonathan.timermvp.data.entity.MvpEntity

@Composable
fun HomeScreen(
    viewModel: MvpViewModel,
    onAddClick: () -> Unit
) {
    val mvps by viewModel.mvps.collectAsState()
    var search by remember { mutableStateOf("") }

    val filteredMvps = remember(mvps, search) {
        mvps.filter { it.nome.contains(search, ignoreCase = true) }
            .sortedWith(
                compareBy<MvpEntity> { it.ultimaMorte == null } // Sem dados por último
                    .thenBy { 
                        // Entre os que têm timer, os que nascem primeiro (nascimento menor) vêm primeiro
                        if (it.ultimaMorte != null) {
                            it.ultimaMorte + (it.respawnMinutos * 60_000L)
                        } else {
                            Long.MAX_VALUE
                        }
                    }
            )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            OutlinedTextField(
                value = search,
                onValueChange = {
                    search = it
                },
                label = {
                    Text("Buscar MVP")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            LazyColumn {
                items(filteredMvps) { mvp ->
                    MvpItem(mvp, viewModel)
                }
            }
        }
    }
}

