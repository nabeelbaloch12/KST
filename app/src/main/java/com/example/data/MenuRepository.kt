package com.example.data

import kotlinx.coroutines.flow.Flow

class MenuRepository(private val dao: MenuItemDao) {
    val allItems: Flow<List<MenuItemEntity>> = dao.getAllItems()

    suspend fun ensureSeeded() {
        if (dao.count() == 0) {
            dao.insertAll(KstMenuDefaults.buildDefaultMenu())
        }
    }

    suspend fun resetToDefault() {
        dao.clearAll()
        dao.insertAll(KstMenuDefaults.buildDefaultMenu())
    }

    suspend fun addItem(item: MenuItemEntity) {
        dao.insert(item)
    }

    suspend fun updateItem(item: MenuItemEntity) {
        dao.update(item)
    }

    suspend fun deleteItem(item: MenuItemEntity) {
        dao.delete(item)
    }

    suspend fun setAvailability(id: Int, available: Boolean) {
        dao.setAvailability(id, available)
    }
}
