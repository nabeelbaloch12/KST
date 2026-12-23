package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val price: Int,
    val halfPrice: Int? = null,
    val description: String = "",
    val available: Boolean = true,
    val sortOrder: Int = 0,
    val featured: Boolean = false
)
