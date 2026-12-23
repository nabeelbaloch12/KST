package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.KstMenuDefaults
import com.example.data.MenuItemEntity
import com.example.ui.AdminSubTab
import com.example.ui.KstUiState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.ChampagneTextMuted
import com.example.ui.theme.EmeraldAvailable
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.KstRed
import com.example.ui.theme.KstRedSoft
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppGreenDark
import com.example.util.WhatsAppHelper

@Composable
fun AdminPanelScreen(
    uiState: KstUiState,
    onSubTabChange: (AdminSubTab) -> Unit,
    onAdminSearchChange: (String) -> Unit,
    onAddItem: (name: String, category: String, price: Int, halfPrice: Int?, description: String) -> Unit,
    onUpdateItem: (MenuItemEntity) -> Unit,
    onToggleAvailability: (MenuItemEntity) -> Unit,
    onDeleteItem: (MenuItemEntity) -> Unit,
    onResetDefaultMenu: () -> Unit,
    onSaveWhatsappNumber: (String) -> Unit,
    onSaveQrBaseUrl: (String) -> Unit,
    onUploadLogo: (Uri) -> Unit,
    onResetLogo: () -> Unit,
    onQrBatchModeChange: (Boolean) -> Unit,
    onSingleQrTableChange: (Int) -> Unit,
    onBatchRangeChange: (Int, Int) -> Unit,
    onSimulateQrScan: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Admin Sub-Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AdminTabPill(
                label = stringResource(R.string.admin_tab_menu),
                icon = Icons.Rounded.RestaurantMenu,
                selected = uiState.adminSubTab == AdminSubTab.MENU,
                onClick = { onSubTabChange(AdminSubTab.MENU) },
                testTag = "admin_tab_menu",
                modifier = Modifier.weight(1f)
            )
            AdminTabPill(
                label = stringResource(R.string.admin_tab_settings),
                icon = Icons.Rounded.Phone,
                selected = uiState.adminSubTab == AdminSubTab.SETTINGS,
                onClick = { onSubTabChange(AdminSubTab.SETTINGS) },
                testTag = "admin_tab_settings",
                modifier = Modifier.weight(1f)
            )
            AdminTabPill(
                label = stringResource(R.string.admin_tab_qr),
                icon = Icons.Rounded.QrCode2,
                selected = uiState.adminSubTab == AdminSubTab.QR_CODES,
                onClick = { onSubTabChange(AdminSubTab.QR_CODES) },
                testTag = "admin_tab_qr",
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedContent(
            targetState = uiState.adminSubTab,
            label = "adminSubTabContent",
            modifier = Modifier.weight(1f)
        ) { tab ->
            when (tab) {
                AdminSubTab.MENU -> AdminMenuManagerTab(
                    uiState = uiState,
                    onSearchChange = onAdminSearchChange,
                    onAddItem = onAddItem,
                    onUpdateItem = onUpdateItem,
                    onToggleAvailability = onToggleAvailability,
                    onDeleteItem = onDeleteItem,
                    onResetDefaultMenu = onResetDefaultMenu
                )

                AdminSubTab.SETTINGS -> AdminSettingsTab(
                    whatsappNumber = uiState.whatsappNumber,
                    qrBaseUrl = uiState.qrBaseUrl,
                    customLogoPath = uiState.customLogoPath,
                    customLogoVersion = uiState.customLogoVersion,
                    onSaveWhatsappNumber = onSaveWhatsappNumber,
                    onSaveQrBaseUrl = onSaveQrBaseUrl,
                    onUploadLogo = onUploadLogo,
                    onResetLogo = onResetLogo
                )

                AdminSubTab.QR_CODES -> TableQrGeneratorTab(
                    uiState = uiState,
                    onBatchModeChange = onQrBatchModeChange,
                    onSingleTableChange = onSingleQrTableChange,
                    onBatchRangeChange = onBatchRangeChange,
                    onSimulateScan = onSimulateQrScan
                )
            }
        }
    }
}

@Composable
private fun AdminTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) ChampagneGoldSoft else Color.Transparent,
        animationSpec = tween(200),
        label = "adminPillBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) ChampagneGoldBright else ChampagneTextMuted,
        animationSpec = tween(200),
        label = "adminPillFg"
    )

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) GoldBorderSubtle else Color.Transparent,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AdminMenuManagerTab(
    uiState: KstUiState,
    onSearchChange: (String) -> Unit,
    onAddItem: (name: String, category: String, price: Int, halfPrice: Int?, description: String) -> Unit,
    onUpdateItem: (MenuItemEntity) -> Unit,
    onToggleAvailability: (MenuItemEntity) -> Unit,
    onDeleteItem: (MenuItemEntity) -> Unit,
    onResetDefaultMenu: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var deletingItem by remember { mutableStateOf<MenuItemEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val availableCount = remember(uiState.allItems) { uiState.allItems.count { it.available } }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Stats Strip
        item(key = "stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatChip("Total", uiState.allItems.size.toString(), ChampagneGoldBright, Modifier.weight(1f))
                StatChip("Available", availableCount.toString(), EmeraldAvailable, Modifier.weight(1f))
                StatChip("Sold Out", (uiState.allItems.size - availableCount).toString(), KstRed, Modifier.weight(1f))
            }
        }

        // Actions Row: Add New + Reset Default
        item(key = "actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShimmerActionButton(
                    text = stringResource(R.string.add_item_label),
                    leadingIcon = Icons.Rounded.Add,
                    onClick = { showAddDialog = true },
                    modifier = Modifier.weight(1f),
                    testTag = "admin_add_item_button"
                )
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("admin_reset_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = ChampagneGoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.reset_menu_label),
                        color = ChampagneGoldBright,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Admin Search
        item(key = "admin_search") {
            OutlinedTextField(
                value = uiState.adminSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Filter menu items to edit…", color = SlateTextSecondary) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ChampagneGoldBright)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ObsidianSurface,
                    unfocusedContainerColor = ObsidianSurface,
                    focusedBorderColor = ChampagneGold,
                    unfocusedBorderColor = ObsidianBorder,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_search_input")
            )
        }

        // Editable Menu Items
        items(uiState.filteredAdminItems, key = { it.id }) { item ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ObsidianSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (item.available) ObsidianBorder else KstRedSoft,
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.available) IvoryText else SlateTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (item.halfPrice != null) {
                                "Full ${WhatsAppHelper.formatRs(item.price)} / Half ${WhatsAppHelper.formatRs(item.halfPrice)}"
                            } else {
                                WhatsAppHelper.formatRs(item.price)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGoldBright
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = item.available,
                            onCheckedChange = { onToggleAvailability(item) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBackground,
                                checkedTrackColor = EmeraldAvailable,
                                uncheckedThumbColor = IvoryText,
                                uncheckedTrackColor = KstRedSoft
                            ),
                            modifier = Modifier.testTag("toggle_available_${item.id}")
                        )
                        IconButton(
                            onClick = { editingItem = item },
                            modifier = Modifier.testTag("edit_item_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit ${item.name}",
                                tint = ChampagneGoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { deletingItem = item },
                            modifier = Modifier.testTag("delete_item_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete ${item.name}",
                                tint = KstRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        MenuItemEditorDialog(
            initialItem = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, cat, price, half, desc ->
                onAddItem(name, cat, price, half, desc)
                showAddDialog = false
            }
        )
    }

    editingItem?.let { current ->
        MenuItemEditorDialog(
            initialItem = current,
            onDismiss = { editingItem = null },
            onSave = { name, cat, price, half, desc ->
                onUpdateItem(
                    current.copy(
                        name = name,
                        category = cat,
                        price = price,
                        halfPrice = half,
                        description = desc
                    )
                )
                editingItem = null
            }
        )
    }

    deletingItem?.let { current ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Delete Menu Item?", color = IvoryText) },
            text = {
                Text(
                    "Remove \"${current.name}\" from the KST FOODS menu?",
                    color = SlateTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem(current)
                        deletingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = KstRed, contentColor = IvoryText)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) {
                    Text("Cancel", color = ChampagneTextMuted)
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ObsidianSurfaceElevated,
            title = { Text("Reset to Default Menu?", color = IvoryText) },
            text = {
                Text(
                    "This restores all 98 authentic KST FOODS deals and dishes, discarding custom edits.",
                    color = SlateTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDefaultMenu()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBackground)
                ) { Text("Restore Default") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = ChampagneTextMuted)
                }
            }
        )
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = ObsidianSurface,
        modifier = modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateTextSecondary
            )
        }
    }
}

@Composable
private fun MenuItemEditorDialog(
    initialItem: MenuItemEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, price: Int, halfPrice: Int?, description: String) -> Unit
) {
    var name by remember { mutableStateOf(initialItem?.name ?: "") }
    var category by remember { mutableStateOf(initialItem?.category ?: "Deals") }
    var priceText by remember { mutableStateOf(initialItem?.price?.toString() ?: "") }
    var halfPriceText by remember { mutableStateOf(initialItem?.halfPrice?.toString() ?: "") }
    var description by remember { mutableStateOf(initialItem?.description ?: "") }
    val validPrice = priceText.toIntOrNull()?.takeIf { it > 0 }
    val canSave = name.isNotBlank() && validPrice != null

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated,
        title = {
            Text(
                text = if (initialItem == null) "Add Menu Item / Deal" else "Edit Menu Item",
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryText
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item / Deal Name") },
                    singleLine = true,
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("editor_name_input")
                )

                Text("Category", style = MaterialTheme.typography.labelMedium, color = ChampagneGoldBright)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(KstMenuDefaults.CATEGORIES, key = { it }) { cat ->
                        val selected = category == cat
                        Surface(
                            onClick = { category = cat },
                            shape = RoundedCornerShape(50),
                            color = if (selected) ChampagneGold else ObsidianSurface,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .border(
                                    1.dp,
                                    if (selected) ChampagneGoldBright else ObsidianBorder,
                                    RoundedCornerShape(50)
                                )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) ObsidianBackground else IvoryText
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Price (Rs)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = darkFieldColors(),
                        modifier = Modifier.weight(1f).testTag("editor_price_input")
                    )
                    OutlinedTextField(
                        value = halfPriceText,
                        onValueChange = { halfPriceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Half Rs (opt)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = darkFieldColors(),
                        modifier = Modifier.weight(1f).testTag("editor_half_price_input")
                    )
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Deal Contents") },
                    maxLines = 3,
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("editor_desc_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (canSave && validPrice != null) {
                        onSave(
                            name.trim(),
                            category,
                            validPrice,
                            halfPriceText.toIntOrNull()?.takeIf { it > 0 },
                            description.trim()
                        )
                    }
                },
                enabled = canSave,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBackground),
                modifier = Modifier.testTag("editor_save_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ChampagneTextMuted)
            }
        }
    )
}

@Composable
private fun AdminSettingsTab(
    whatsappNumber: String,
    qrBaseUrl: String,
    customLogoPath: String?,
    customLogoVersion: Long,
    onSaveWhatsappNumber: (String) -> Unit,
    onSaveQrBaseUrl: (String) -> Unit,
    onUploadLogo: (Uri) -> Unit,
    onResetLogo: () -> Unit
) {
    val context = LocalContext.current
    var waInput by remember(whatsappNumber) { mutableStateOf(whatsappNumber) }
    var urlInput by remember(qrBaseUrl) { mutableStateOf(qrBaseUrl) }
    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUploadLogo(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Logo Upload Card (logo.png)
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = ChampagneGoldBright)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Original Logo (logo.png)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGoldBright
                    )
                }
                Text(
                    text = "Upload your exact KST FOODS logo.png image file. It appears in the header, Table Tent cards, and printed PDFs. The bold red KST / gold FOODS wordmark is shown by default.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianBackground)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    KstLogoMark(
                        customLogoPath = customLogoPath,
                        customLogoVersion = customLogoVersion,
                        alignment = Alignment.CenterHorizontally,
                        maxLogoHeightDp = 76
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShimmerActionButton(
                        text = if (customLogoPath != null) "Replace logo.png" else "Upload logo.png",
                        leadingIcon = Icons.Rounded.Upload,
                        onClick = {
                            logoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "upload_logo_button"
                    )
                    if (customLogoPath != null) {
                        OutlinedButton(
                            onClick = onResetLogo,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .heightIn(min = 50.dp)
                                .testTag("reset_logo_button")
                        ) {
                            Text("Wordmark", color = ChampagneGoldBright)
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GoldBorderSubtle, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "WhatsApp Order Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ChampagneGoldBright
                )
                Text(
                    text = "Orders sent by diners are formatted as a receipt and directed straight to this WhatsApp Business or personal number (country code, no + or spaces).",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
                OutlinedTextField(
                    value = waInput,
                    onValueChange = { waInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("WhatsApp Number (e.g., 923312453409)") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Phone, contentDescription = null, tint = WhatsAppGreen)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("settings_whatsapp_input")
                )
                ShimmerActionButton(
                    text = "Save WhatsApp Number",
                    leadingIcon = Icons.Rounded.Save,
                    onClick = { onSaveWhatsappNumber(waInput) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_whatsapp_button"
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ObsidianBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "QR Deep-Link Base URL",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IvoryText
                )
                Text(
                    text = "Every generated table tent QR code encodes <BaseURL>?table=N. Use your hosted web URL or kstfoods://menu for native app launches.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateTextSecondary
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("QR Base URL") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = ChampagneGoldBright)
                    },
                    singleLine = true,
                    colors = darkFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("settings_qr_url_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { urlInput = KstMenuDefaults.DEFAULT_QR_BASE_URL },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("Web URL", color = ChampagneGoldBright)
                    }
                    OutlinedButton(
                        onClick = { urlInput = "kstfoods://menu" },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Text("App Scheme", color = ChampagneGoldBright)
                    }
                }
                ShimmerActionButton(
                    text = "Save QR Base URL",
                    leadingIcon = Icons.Rounded.Save,
                    onClick = { onSaveQrBaseUrl(urlInput) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_qr_url_button"
                )
            }
        }

        // Quick WhatsApp Test Dispatch
        ShimmerActionButton(
            text = "Send Test Receipt to +$whatsappNumber",
            leadingIcon = Icons.Rounded.Chat,
            gradientColors = listOf(WhatsAppGreenDark, WhatsAppGreen),
            contentColor = IvoryText,
            onClick = {
                WhatsAppHelper.openWhatsAppOrder(
                    context = context,
                    phoneDigits = whatsappNumber,
                    message = "*KST FOODS — Test Connection*\nWhatsApp table ordering is active and ready!"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "test_whatsapp_button"
        )
    }
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = ObsidianBackground,
    unfocusedContainerColor = ObsidianBackground,
    focusedBorderColor = ChampagneGold,
    unfocusedBorderColor = ObsidianBorder,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedLabelColor = ChampagneGoldBright,
    unfocusedLabelColor = SlateTextSecondary
)
