package com.free.jonathan.timermvp.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "mvps")
data class MvpEntity(
    @PrimaryKey
    val id: String,
    val nome: String,
    val mapa: String,
    val respawnMinutos: Int,
    val ultimaMorte: Long? = null,
    val gifUrl: String? = null
)
