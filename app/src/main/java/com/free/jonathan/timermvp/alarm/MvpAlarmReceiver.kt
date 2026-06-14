package com.free.jonathan.timermvp.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Vibrator
import android.os.VibrationEffect
import androidx.core.app.NotificationCompat
import com.free.jonathan.timermvp.R

class MvpAlarmReceiver: BroadcastReceiver() {

    companion object {
        private var currentRingtone: Ringtone? = null
        const val ACTION_STOP_ALARM = "com.free.jonathan.timermvp.STOP_ALARM"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_STOP_ALARM) {
            currentRingtone?.stop()
            currentRingtone = null
            val notifId = intent.getIntExtra("notif_id", 0)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.cancel(notifId)
            return
        }

        val nome = intent.getStringExtra("nome") ?: "MVP"
        val tipo = intent.getStringExtra("tipo") ?: "spawn"

        tocarSomAlarme(context)
        vibrar(context)
        exibirNotificacao(context, nome, tipo)
    }

    private fun tocarSomAlarme(context: Context) {
        try {
            currentRingtone?.stop() // Para o anterior se houver
            val alert = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            val r = RingtoneManager.getRingtone(context, alert)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                r.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            }
            r.play()
            currentRingtone = r
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun vibrar(context: Context) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(2000, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(2000)
        }
    }

    private fun exibirNotificacao(context: Context, nome: String, tipo: String) {
        val channelId = "mvp_force_alarm_v4" 
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notifId = nome.hashCode() + tipo.hashCode()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "MVP Alarms High",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                setBypassDnd(true)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        // Intent para o botão de parar
        val stopIntent = Intent(context, MvpAlarmReceiver::class.java).apply {
            action = ACTION_STOP_ALARM
            putExtra("notif_id", notifId)
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context, 
            notifId, 
            stopIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val mensagem = if (tipo == "warning")
            "$nome nasce em 20 segundos!"
        else
            "$nome já nasceu!"

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("ALERTA MVP: $nome")
            .setContentText(mensagem)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .addAction(R.drawable.ic_launcher_foreground, "DESLIGAR ALARME", stopPendingIntent)
            .setDeleteIntent(stopPendingIntent) // Para o som se o usuário limpar a notificação
            .build()

        manager.notify(notifId, notification)
    }
}
