package com.example.ui

import com.example.data.KstMenuDefaults
import com.example.data.MenuItemEntity

enum class AppMode {
    CUSTOMER,
    ADMIN
}

enum class AdminSubTab {
    MENU,
    SETTINGS,
    QR_CODES
}

data class CartItem(
    val key: String, // "$menuItemId|${variant ?: "STD"}"
    val menuItemId: Int,
    val name: String,
    val category: String,
    val variant: String?, // null, "Full", or "Half"
    val unitPrice: Int,
    val quantity: Int,
    val note: String = ""
) {
    val lineTotal: Int get() = unitPrice * quantity
}

data class KstUiState(
    val appMode: AppMode = AppMode.CUSTOMER,
    val adminSubTab: AdminSubTab = AdminSubTab.MENU,
    val allItems: List<MenuItemEntity> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val adminSearchQuery: String = "",
    val tableNumber: Int? = null,
    val isTableLockedByQr: Boolean = false,
    val customerName: String = "",
    val cart: Map<String, CartItem> = emptyMap(),
    val whatsappNumber: String = KstMenuDefaults.DEFAULT_WHATSAPP_NUMBER,
    val qrBaseUrl: String = KstMenuDefaults.DEFAULT_QR_BASE_URL,
    val customLogoPath: String? = null,
    val customLogoVersion: Long = 0L,
    val singleQrTable: Int = 1,
    val batchStartTable: Int = 1,
    val batchEndTable: Int = 10,
    val showCartSheet: Boolean = false,
    val showTablePicker: Boolean = false,
    val isQrBatchMode: Boolean = true,
    val snackbarMessage: String? = null
) {
    val filteredCustomerItems: List<MenuItemEntity>
        get() {
            val q = searchQuery.trim().lowercase()
            return allItems.filter { item ->
                val matchesCat = selectedCategory == "All" || item.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    item.name.lowercase().contains(q) ||
                    item.description.lowercase().contains(q) ||
                    item.category.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }

    val filteredAdminItems: List<MenuItemEntity>
        get() {
            val q = adminSearchQuery.trim().lowercase()
            return allItems.filter { item ->
                q.isEmpty() ||
                    item.name.lowercase().contains(q) ||
                    item.category.lowercase().contains(q) ||
                    item.description.lowercase().contains(q)
            }
        }

    val cartItemsList: List<CartItem>
        get() = cart.values.toList()

    val cartItemCount: Int
        get() = cart.values.sumOf { it.quantity }

    val cartTotal: Int
        get() = cart.values.sumOf { it.lineTotal }
}
