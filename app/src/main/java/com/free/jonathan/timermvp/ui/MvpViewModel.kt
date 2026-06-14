package com.free.jonathan.timermvp.ui

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.free.jonathan.timermvp.alarm.AlarmScheduler
import com.free.jonathan.timermvp.data.entity.MvpEntity
import com.free.jonathan.timermvp.data.repository.MvpRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MvpViewModel(private val repository: MvpRepository): ViewModel() {

    val mvps =
        repository.mvps.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            emptyList()
        )


    fun updateMorte(
        context: Context,
        mvp: MvpEntity,
        novaData: Long?
    ) {
        if (novaData != null) {
            val spawnTime = novaData + (mvp.respawnMinutos * 60_000L)
            AlarmScheduler.scheduleMvp(context, mvp.nome, spawnTime)
        } else {
            AlarmScheduler.cancelMvp(context, mvp.nome)
        }

        viewModelScope.launch {
            repository.update(
                mvp.copy(
                    ultimaMorte = novaData
                )
            )
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    fun save(
        context: Context,
        id: String,
        nome: String,
        mapa: String,
        respawn: Int,
        gifUrl: String? = null
    ) {
        val ultimaMorte = System.currentTimeMillis()
        val spawnTime = ultimaMorte + (respawn * 60_000L)

        AlarmScheduler.scheduleMvp(
            context,
            nome,
            spawnTime
        )

        viewModelScope.launch {
            repository.save(
                MvpEntity(
                    id = id,
                    nome = nome,
                    mapa = mapa,
                    respawnMinutos = respawn,
                    ultimaMorte = ultimaMorte,
                    gifUrl = gifUrl
                )
            )
        }
    }
}
