package com.free.jonathan.timermvp.helper

import com.free.jonathan.timermvp.data.entity.MvpEntity

object TimeHelper {
    fun remainingMillis(mvp: MvpEntity): Long {
        val ultimaMorte = mvp.ultimaMorte ?: return -1L
        val nascimento = ultimaMorte + (mvp.respawnMinutos * 60_000L)
        return nascimento - System.currentTimeMillis()
    }

    fun formatTime(
        millis: Long
    ): String {

        val totalSeconds = millis / 1000
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }
}