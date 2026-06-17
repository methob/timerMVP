package com.free.jonathan.timermvp.ui

import android.os.Build.VERSION.SDK_INT
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.rememberAsyncImagePainter
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.free.jonathan.timermvp.data.entity.MvpEntity
import com.free.jonathan.timermvp.helper.TimeHelper
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MvpItem(mvp: MvpEntity, viewModel: MvpViewModel) {
    val context = LocalContext.current
    var showTimeDialog by remember { mutableStateOf(false) }

    val imageLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }

    val nascimentoMillis = (mvp.ultimaMorte ?: 0L) + (mvp.respawnMinutos * 60_000L)
    val remaining = nascimentoMillis - now
    val isAvailable = remaining <= 0 && mvp.ultimaMorte != null

    val color = when {
        mvp.ultimaMorte == null -> Color.Gray
        remaining <= 0 -> Color.Green
        remaining <= 20_000 -> Color.Red
        remaining <= 300_000 -> Color(0xFFFF9800)
        else -> Color.LightGray
    }

    if (showTimeDialog) {
        MvpManualTimeDialog(
            onDismiss = { showTimeDialog = false },
            onConfirm = { selectedMillis ->
                viewModel.updateMorte(context, mvp, selectedMillis)
                showTimeDialog = false
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(context)
                    .data(mvp.gifUrl)
                    .setHeader("User-Agent", "Mozilla/5.0")
                    .crossfade(true)
                    .build(),
                imageLoader = imageLoader
            )

            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${mvp.nome}(${mvp.id})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(mvp.mapa, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(8.dp))

                if (mvp.ultimaMorte != null) {
                    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    Text(
                        text = "Nasce às: ${sdf.format(Date(nascimentoMillis))}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = when {
                        mvp.ultimaMorte == null -> "Sem dados de morte."
                        remaining <= 0 -> "DISPONÍVEL"
                        else -> TimeHelper.formatTime(remaining)
                    },
                    color = color,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (mvp.ultimaMorte == null || isAvailable) {
                        Button(
                            onClick = { viewModel.updateMorte(context, mvp, System.currentTimeMillis()) },
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Text("Matei Agora", fontSize = 10.sp, maxLines = 1)
                        }
                    }

                    Button(
                        onClick = { showTimeDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Config. Hora", fontSize = 10.sp, maxLines = 1)
                    }

                    if (mvp.ultimaMorte != null) {
                        Button(
                            onClick = { viewModel.updateMorte(context, mvp, null) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                        ) {
                            Text("Cancelar", fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MvpManualTimeDialog(
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    var hour by remember { mutableStateOf("") }
    var minute by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hora da Morte (Hoje)") },
        text = {
            Column {
                Text("Digite o horário (24h):", fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hour,
                        onValueChange = { if (it.length <= 2) hour = it },
                        label = { Text("HH") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = minute,
                        onValueChange = { if (it.length <= 2) minute = it },
                        label = { Text("MM") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = second,
                        onValueChange = { if (it.length <= 2) second = it },
                        label = { Text("SS") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cal = Calendar.getInstance()
                
                val h = hour.toIntOrNull() ?: cal.get(Calendar.HOUR_OF_DAY)
                val m = minute.toIntOrNull() ?: cal.get(Calendar.MINUTE)
                val s = second.toIntOrNull() ?: 0
                
                cal.set(Calendar.HOUR_OF_DAY, h)
                cal.set(Calendar.MINUTE, m)
                cal.set(Calendar.SECOND, s)
                cal.set(Calendar.MILLISECOND, 0)
                
                onConfirm(cal.timeInMillis)
            }) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Voltar")
            }
        }
    )
}
