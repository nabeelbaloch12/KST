package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KstDatabase
import com.example.data.KstSettingsStore
import com.example.data.MenuItemEntity
import com.example.data.MenuRepository
import com.example.util.CartEntryReceipt
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class KstViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MenuRepository(KstDatabase.getInstance(application).menuItemDao())
    private val settings = KstSettingsStore(application)

    private val _uiState = MutableStateFlow(
        KstUiState(
            whatsappNumber = settings.whatsappNumber,
            qrBaseUrl = settings.qrBaseUrl,
            customLogoPath = settings.customLogoPath,
            tableNumber = settings.lastSelectedTable
        )
    )
    val uiState: StateFlow<KstUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        viewModelScope.launch {
            repository.allItems.collect { items ->
                _uiState.update { it.copy(allItems = items) }
            }
        }
    }

    fun applyQrTableFromDeepLink(tableParam: String?) {
        val parsed = tableParam?.trim()?.toIntOrNull()
        if (parsed != null && parsed in 1..200) {
            settings.lastSelectedTable = parsed
            _uiState.update {
                it.copy(
                    appMode = AppMode.CUSTOMER,
                    tableNumber = parsed,
                    isTableLockedByQr = true,
                    snackbarMessage = "Table #$parsed locked from QR code"
                )
            }
        }
    }

    fun setAppMode(mode: AppMode) {
        _uiState.update { it.copy(appMode = mode) }
    }

    fun setAdminSubTab(tab: AdminSubTab) {
        _uiState.update { it.copy(adminSubTab = tab) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateAdminSearchQuery(query: String) {
        _uiState.update { it.copy(adminSearchQuery = query) }
    }

    fun setCustomerName(name: String) {
        _uiState.update { it.copy(customerName = name) }
    }

    fun selectTable(table: Int?) {
        settings.lastSelectedTable = table
        _uiState.update {
            it.copy(
                tableNumber = table,
                isTableLockedByQr = false,
                showTablePicker = false
            )
        }
    }

    fun unlockQrTable() {
        _uiState.update { it.copy(isTableLockedByQr = false, showTablePicker = true) }
    }

    fun setShowTablePicker(show: Boolean) {
        _uiState.update { it.copy(showTablePicker = show) }
    }

    fun setShowCartSheet(show: Boolean) {
        _uiState.update { it.copy(showCartSheet = show) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    // --- Cart Operations ---
    private fun cartKey(itemId: Int, variant: String?) = "$itemId|${variant ?: "STD"}"

    fun quantityFor(itemId: Int, variant: String?): Int {
        return _uiState.value.cart[cartKey(itemId, variant)]?.quantity ?: 0
    }

    fun addToCart(item: MenuItemEntity, variant: String? = null) {
        if (!item.available) return
        val unitPrice = if (variant == "Half" && item.halfPrice != null) item.halfPrice else item.price
        val key = cartKey(item.id, variant)
        _uiState.update { state ->
            val updated = state.cart.toMutableMap()
            val existing = updated[key]
            if (existing != null) {
                updated[key] = existing.copy(quantity = existing.quantity + 1, unitPrice = unitPrice)
            } else {
                updated[key] = CartItem(
                    key = key,
                    menuItemId = item.id,
                    name = item.name,
                    category = item.category,
                    variant = variant,
                    unitPrice = unitPrice,
                    quantity = 1
                )
            }
            state.copy(cart = updated)
        }
    }

    fun decrementCartItem(key: String) {
        _uiState.update { state ->
            val updated = state.cart.toMutableMap()
            val existing = updated[key] ?: return@update state
            if (existing.quantity <= 1) {
                updated.remove(key)
            } else {
                updated[key] = existing.copy(quantity = existing.quantity - 1)
            }
            state.copy(cart = updated)
        }
    }

    fun incrementCartItem(key: String) {
        _uiState.update { state ->
            val updated = state.cart.toMutableMap()
            val existing = updated[key] ?: return@update state
            updated[key] = existing.copy(quantity = existing.quantity + 1)
            state.copy(cart = updated)
        }
    }

    fun updateCartItemNote(key: String, note: String) {
        _uiState.update { state ->
            val updated = state.cart.toMutableMap()
            val existing = updated[key] ?: return@update state
            updated[key] = existing.copy(note = note)
            state.copy(cart = updated)
        }
    }

    fun clearCart() {
        _uiState.update { it.copy(cart = emptyMap()) }
    }

    fun buildFormattedReceipt(): String {
        val s = _uiState.value
        val entries = s.cartItemsList.map {
            CartEntryReceipt(
                name = it.name,
                variant = it.variant,
                qty = it.quantity,
                unitPrice = it.unitPrice,
                note = it.note
            )
        }
        return WhatsAppHelper.buildOrderReceipt(
            tableNumber = s.tableNumber,
            customerName = s.customerName,
            items = entries,
            total = s.cartTotal
        )
    }

    // --- Admin Menu Operations ---
    fun addMenuItem(
        name: String,
        category: String,
        price: Int,
        halfPrice: Int?,
        description: String
    ) {
        viewModelScope.launch {
            val nextOrder = (_uiState.value.allItems.maxOfOrNull { it.sortOrder } ?: 0) + 1
            repository.addItem(
                MenuItemEntity(
                    name = name.trim(),
                    category = category,
                    price = price,
                    halfPrice = halfPrice,
                    description = description.trim(),
                    available = true,
                    sortOrder = nextOrder
                )
            )
            showMessage("Added \"$name\" to $category")
        }
    }

    fun updateMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.updateItem(item)
            showMessage("Updated \"${item.name}\"")
        }
    }

    fun toggleAvailability(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.setAvailability(item.id, !item.available)
        }
    }

    fun deleteMenuItem(item: MenuItemEntity) {
        viewModelScope.launch {
            repository.deleteItem(item)
            // Remove from cart if present
            _uiState.update { state ->
                val filtered = state.cart.filterValues { it.menuItemId != item.id }
                state.copy(cart = filtered, snackbarMessage = "Deleted \"${item.name}\"")
            }
        }
    }

    fun resetMenuToDefault() {
        viewModelScope.launch {
            repository.resetToDefault()
            _uiState.update {
                it.copy(
                    cart = emptyMap(),
                    snackbarMessage = "KST FOODS default menu restored (98 items)"
                )
            }
        }
    }

    // --- Admin Settings & QR Config ---
    fun updateWhatsappNumber(number: String) {
        settings.whatsappNumber = number
        _uiState.update {
            it.copy(
                whatsappNumber = settings.whatsappNumber,
                snackbarMessage = "WhatsApp number saved: +${settings.whatsappNumber}"
            )
        }
    }

    fun updateQrBaseUrl(url: String) {
        settings.qrBaseUrl = url
        _uiState.update {
            it.copy(
                qrBaseUrl = settings.qrBaseUrl,
                snackbarMessage = "QR Base URL updated"
            )
        }
    }

    fun setQrBatchMode(batch: Boolean) {
        _uiState.update { it.copy(isQrBatchMode = batch) }
    }

    fun updateSingleQrTable(table: Int) {
        _uiState.update { it.copy(singleQrTable = table.coerceIn(1, 200)) }
    }

    fun updateBatchRange(start: Int, end: Int) {
        val safeStart = start.coerceIn(1, 200)
        val safeEnd = end.coerceIn(safeStart, minOf(safeStart + 29, 200))
        _uiState.update { it.copy(batchStartTable = safeStart, batchEndTable = safeEnd) }
    }

    fun uploadCustomLogo(uri: Uri) {
        viewModelScope.launch {
            val savedPath = settings.saveCustomLogoFromUri(uri)
            if (savedPath != null) {
                _uiState.update {
                    it.copy(
                        customLogoPath = savedPath,
                        customLogoVersion = System.currentTimeMillis(),
                        snackbarMessage = "KST FOODS logo.png updated"
                    )
                }
            } else {
                showMessage("Could not load selected image")
            }
        }
    }

    fun resetCustomLogo() {
        settings.clearCustomLogo()
        _uiState.update {
            it.copy(
                customLogoPath = null,
                customLogoVersion = System.currentTimeMillis(),
                snackbarMessage = "Reverted to KST FOODS stylized wordmark"
            )
        }
    }
}
