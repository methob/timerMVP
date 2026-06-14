package com.free.jonathan.timermvp.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.free.jonathan.timermvp.MainActivity

object AlarmScheduler {

    fun scheduleMvp(
        context: Context,
        nome: String,
        spawnTime: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Verificação de permissão para alarmes exatos (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            agendarAproximado(context, alarmManager, nome, spawnTime)
            return
        }

        // Usar setAlarmClock para máxima precisão e prioridade
        agendarComPrecisaoMaxima(context, alarmManager, nome, spawnTime - 20_000, "warning", nome.hashCode())
        agendarComPrecisaoMaxima(context, alarmManager, nome, spawnTime, "spawn", nome.hashCode() + 1000)
    }

    private fun agendarComPrecisaoMaxima(
        context: Context,
        alarmManager: AlarmManager,
        nome: String,
        triggerTime: Long,
        tipo: String,
        requestCode: Int
    ) {
        if (triggerTime < System.currentTimeMillis()) return

        val intent = Intent(context, MvpAlarmReceiver::class.java).apply {
            putExtra("nome", nome)
            putExtra("tipo", tipo)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // O AlarmClockInfo faz o Android tratar isso como um despertador real,
        // garantindo que o sistema "acorde" exatamente no milissegundo correto.
        val info = AlarmManager.AlarmClockInfo(
            triggerTime,
            PendingIntent.getActivity(
                context, 
                0, 
                Intent(context, MainActivity::class.java), 
                PendingIntent.FLAG_IMMUTABLE
            )
        )

        alarmManager.setAlarmClock(info, pendingIntent)
    }

    private fun agendarAproximado(
        context: Context,
        alarmManager: AlarmManager,
        nome: String,
        spawnTime: Long
    ) {
        val intent = Intent(context, MvpAlarmReceiver::class.java).apply {
            putExtra("nome", nome)
            putExtra("tipo", "spawn")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            nome.hashCode() + 2000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            spawnTime,
            pendingIntent
        )
    }

    fun cancelMvp(context: Context, nome: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MvpAlarmReceiver::class.java)

        val warningIntent = PendingIntent.getBroadcast(
            context,
            nome.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(warningIntent)

        val spawnIntent = PendingIntent.getBroadcast(
            context,
            nome.hashCode() + 1000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(spawnIntent)

        val approxIntent = PendingIntent.getBroadcast(
            context,
            nome.hashCode() + 2000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(approxIntent)
    }
}
