package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppMode
import com.example.ui.KstViewModel
import com.example.ui.components.AdminPanelScreen
import com.example.ui.components.CartBottomSheet
import com.example.ui.components.CustomerMenuScreen
import com.example.ui.components.FloatingCartBar
import com.example.ui.components.KstHeader
import com.example.ui.components.TablePickerDialog
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.KstFoodsTheme
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.util.WhatsAppHelper

class MainActivity : ComponentActivity() {
    private val viewModel: KstViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        handleTableDeepLink(intent)

        setContent {
            KstFoodsTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val context = LocalContext.current

                // System back returns from Admin Panel to Customer Menu
                BackHandler(enabled = uiState.appMode == AppMode.ADMIN) {
                    viewModel.setAppMode(AppMode.CUSTOMER)
                }

                LaunchedEffect(uiState.snackbarMessage) {
                    uiState.snackbarMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearSnackbar()
                    }
                }

                Scaffold(
                    containerColor = ObsidianBackground,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = ObsidianSurfaceElevated,
                                contentColor = IvoryText,
                                actionColor = ChampagneGold,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.padding(bottom = if (uiState.cartItemCount > 0 && uiState.appMode == AppMode.CUSTOMER) 76.dp else 8.dp)
                            )
                        }
                    }
                ) { _ ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ObsidianBackground)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            KstHeader(
                                appMode = uiState.appMode,
                                tableNumber = uiState.tableNumber,
                                isTableLocked = uiState.isTableLockedByQr,
                                customLogoPath = uiState.customLogoPath,
                                customLogoVersion = uiState.customLogoVersion,
                                onModeChange = viewModel::setAppMode,
                                onTableClick = { viewModel.setShowTablePicker(true) }
                            )

                            AnimatedContent(
                                targetState = uiState.appMode,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "mainAppMode",
                                modifier = Modifier.weight(1f)
                            ) { mode ->
                                when (mode) {
                                    AppMode.CUSTOMER -> CustomerMenuScreen(
                                        uiState = uiState,
                                        onCategorySelected = viewModel::selectCategory,
                                        onSearchChanged = viewModel::updateSearchQuery,
                                        onAddToCart = viewModel::addToCart,
                                        onDecrement = viewModel::decrementCartItem,
                                        onIncrement = viewModel::incrementCartItem
                                    )

                                    AppMode.ADMIN -> AdminPanelScreen(
                                        uiState = uiState,
                                        onSubTabChange = viewModel::setAdminSubTab,
                                        onAdminSearchChange = viewModel::updateAdminSearchQuery,
                                        onAddItem = viewModel::addMenuItem,
                                        onUpdateItem = viewModel::updateMenuItem,
                                        onToggleAvailability = viewModel::toggleAvailability,
                                        onDeleteItem = viewModel::deleteMenuItem,
                                        onResetDefaultMenu = viewModel::resetMenuToDefault,
                                        onSaveWhatsappNumber = viewModel::updateWhatsappNumber,
                                        onSaveQrBaseUrl = viewModel::updateQrBaseUrl,
                                        onUploadLogo = viewModel::uploadCustomLogo,
                                        onResetLogo = viewModel::resetCustomLogo,
                                        onQrBatchModeChange = viewModel::setQrBatchMode,
                                        onSingleQrTableChange = viewModel::updateSingleQrTable,
                                        onBatchRangeChange = viewModel::updateBatchRange,
                                        onSimulateQrScan = { table ->
                                            viewModel.applyQrTableFromDeepLink(table.toString())
                                        }
                                    )
                                }
                            }
                        }

                        // Floating Cart Bar in Customer mode
                        AnimatedVisibility(
                            visible = uiState.appMode == AppMode.CUSTOMER && uiState.cartItemCount > 0,
                            enter = slideInVertically { it } + fadeIn(),
                            exit = slideOutVertically { it } + fadeOut(),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            FloatingCartBar(
                                itemCount = uiState.cartItemCount,
                                totalAmount = uiState.cartTotal,
                                tableNumber = uiState.tableNumber,
                                onClick = { viewModel.setShowCartSheet(true) }
                            )
                        }
                    }
                }

                if (uiState.showCartSheet) {
                    CartBottomSheet(
                        uiState = uiState,
                        onDismiss = { viewModel.setShowCartSheet(false) },
                        onIncrement = viewModel::incrementCartItem,
                        onDecrement = viewModel::decrementCartItem,
                        onNoteChange = viewModel::updateCartItemNote,
                        onCustomerNameChange = viewModel::setCustomerName,
                        onChangeTableClick = {
                            if (uiState.isTableLockedByQr) viewModel.unlockQrTable()
                            else viewModel.setShowTablePicker(true)
                        },
                        onClearCart = viewModel::clearCart,
                        onOrderWhatsApp = {
                            val receipt = viewModel.buildFormattedReceipt()
                            WhatsAppHelper.openWhatsAppOrder(
                                context = context,
                                phoneDigits = uiState.whatsappNumber,
                                message = receipt
                            )
                        },
                        onCopyReceipt = {
                            val receipt = viewModel.buildFormattedReceipt()
                            WhatsAppHelper.copyToClipboard(context, receipt)
                            viewModel.showMessage(getString(R.string.receipt_copied_toast))
                        }
                    )
                }

                if (uiState.showTablePicker) {
                    TablePickerDialog(
                        currentTable = uiState.tableNumber,
                        isLocked = uiState.isTableLockedByQr,
                        onSelectTable = viewModel::selectTable,
                        onDismiss = { viewModel.setShowTablePicker(false) }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleTableDeepLink(intent)
    }

    private fun handleTableDeepLink(intent: Intent?) {
        val data = intent?.data ?: return
        val tableParam = data.getQueryParameter("table")
        if (!tableParam.isNullOrBlank()) {
            viewModel.applyQrTableFromDeepLink(tableParam)
        }
    }
}
