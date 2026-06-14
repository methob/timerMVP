package com.free.jonathan.timermvp.data.repository

import com.free.jonathan.timermvp.data.dao.MvpDao
import com.free.jonathan.timermvp.data.entity.MvpEntity

class MvpRepository(
    private val dao: MvpDao
) {

    val mvps = dao.getAll()

    suspend fun update(mvp: MvpEntity) {
        dao.update(mvp)
    }

    suspend fun save(mvp: MvpEntity) {
        dao.insert(mvp)
    }
}