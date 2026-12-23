package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KstMenuDefaults
import com.example.ui.KstUiState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.ChampagneTextMuted
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.IvoryText
import com.example.ui.theme.KstRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SlateTextSecondary
import com.example.util.QrCodeGenerator
import com.example.util.TableTentPrinter

@Composable
fun TableQrGeneratorTab(
    uiState: KstUiState,
    onBatchModeChange: (Boolean) -> Unit,
    onSingleTableChange: (Int) -> Unit,
    onBatchRangeChange: (Int, Int) -> Unit,
    onSimulateScan: (Int) -> Unit
) {
    val context = LocalContext.current
    val tableList = remember(uiState.isQrBatchMode, uiState.singleQrTable, uiState.batchStartTable, uiState.batchEndTable) {
        if (uiState.isQrBatchMode) (uiState.batchStartTable..uiState.batchEndTable).toList()
        else listOf(uiState.singleQrTable)
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Generator Controls Card
        item(key = "qr_controls") {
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
                        text = "Table Tent QR Generator",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ChampagneGoldBright
                    )
                    Text(
                        text = "Generates scannable QR codes offline pointing to ${uiState.qrBaseUrl}?table=N styled as printable Table Tent Cards.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary
                    )

                    // Single vs Batch Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianBackground)
                            .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { onBatchModeChange(false) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (!uiState.isQrBatchMode) ChampagneGold else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("qr_mode_single")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Single Table",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!uiState.isQrBatchMode) ObsidianBackground else ChampagneTextMuted
                                )
                            }
                        }
                        Surface(
                            onClick = { onBatchModeChange(true) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.isQrBatchMode) ChampagneGold else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("qr_mode_batch")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Batch Range",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (uiState.isQrBatchMode) ObsidianBackground else ChampagneTextMuted
                                )
                            }
                        }
                    }

                    if (!uiState.isQrBatchMode) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Table Number", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianSurfaceElevated)
                                    .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp))
                            ) {
                                IconButton(onClick = { onSingleTableChange(uiState.singleQrTable - 1) }) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Previous table", tint = ChampagneGoldBright)
                                }
                                Text(
                                    text = "#${uiState.singleQrTable}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ChampagneGoldBright,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                )
                                IconButton(onClick = { onSingleTableChange(uiState.singleQrTable + 1) }) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Next table", tint = ChampagneGoldBright)
                                }
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = uiState.batchStartTable.toString(),
                                onValueChange = { v ->
                                    val start = v.filter { it.isDigit() }.toIntOrNull() ?: 1
                                    onBatchRangeChange(start, maxOf(start, uiState.batchEndTable))
                                },
                                label = { Text("From Table") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ObsidianBackground,
                                    unfocusedContainerColor = ObsidianBackground,
                                    focusedBorderColor = ChampagneGold,
                                    unfocusedBorderColor = ObsidianBorder,
                                    focusedTextColor = IvoryText,
                                    unfocusedTextColor = IvoryText,
                                    focusedLabelColor = ChampagneGoldBright,
                                    unfocusedLabelColor = SlateTextSecondary
                                ),
                                modifier = Modifier.weight(1f).testTag("qr_batch_start_input")
                            )
                            OutlinedTextField(
                                value = uiState.batchEndTable.toString(),
                                onValueChange = { v ->
                                    val end = v.filter { it.isDigit() }.toIntOrNull() ?: uiState.batchStartTable
                                    onBatchRangeChange(uiState.batchStartTable, end)
                                },
                                label = { Text("To Table") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = ObsidianBackground,
                                    unfocusedContainerColor = ObsidianBackground,
                                    focusedBorderColor = ChampagneGold,
                                    unfocusedBorderColor = ObsidianBorder,
                                    focusedTextColor = IvoryText,
                                    unfocusedTextColor = IvoryText,
                                    focusedLabelColor = ChampagneGoldBright,
                                    unfocusedLabelColor = SlateTextSecondary
                                ),
                                modifier = Modifier.weight(1f).testTag("qr_batch_end_input")
                            )
                        }
                    }

                    ShimmerActionButton(
                        text = "${stringResource(R.string.print_tents_label)} (${tableList.size})",
                        leadingIcon = Icons.Rounded.Print,
                        onClick = {
                            TableTentPrinter.printTableTents(
                                context = context,
                                tables = tableList,
                                baseUrl = uiState.qrBaseUrl,
                                whatsappNumber = uiState.whatsappNumber,
                                address = KstMenuDefaults.RESTAURANT_ADDRESS,
                                customLogoPath = uiState.customLogoPath
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "print_table_tents_button"
                    )
                }
            }
        }

        // Live Printable Table Tent Card Previews
        items(tableList, key = { "tent_$it" }) { tableNum ->
            TableTentPreviewCard(
                tableNumber = tableNum,
                qrUrl = "${uiState.qrBaseUrl}?table=$tableNum",
                whatsappNumber = uiState.whatsappNumber,
                customLogoPath = uiState.customLogoPath,
                customLogoVersion = uiState.customLogoVersion,
                onSimulateScan = { onSimulateScan(tableNum) }
            )
        }
    }
}

@Composable
private fun TableTentPreviewCard(
    tableNumber: Int,
    qrUrl: String,
    whatsappNumber: String,
    customLogoPath: String?,
    customLogoVersion: Long,
    onSimulateScan: () -> Unit
) {
    val qrBitmap = remember(qrUrl) {
        QrCodeGenerator.generateBitmap(
            content = qrUrl,
            targetSizePx = 420,
            darkColor = android.graphics.Color.parseColor("#0B0C0F"),
            lightColor = android.graphics.Color.WHITE,
            quietZoneModules = 3
        )
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ObsidianBackground,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, GoldBorderStrong, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .border(0.8.dp, ChampagneGoldSoft, RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(KstRed)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "DINE-IN MENU",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                    color = IvoryText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            KstLogoMark(
                customLogoPath = customLogoPath,
                customLogoVersion = customLogoVersion,
                alignment = Alignment.CenterHorizontally,
                kstSize = 36.sp,
                foodsSize = 14.sp,
                maxLogoHeightDp = 64
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "SCAN TO EXPLORE MENU & ORDER",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = ChampagneTextMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            // White High-Contrast QR Frame
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR code for Table #$tableNumber",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(ChampagneGold)
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "TABLE #$tableNumber",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = ObsidianBackground
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = KstMenuDefaults.RESTAURANT_ADDRESS,
                style = MaterialTheme.typography.bodySmall,
                color = SlateTextSecondary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "WhatsApp: +$whatsappNumber",
                style = MaterialTheme.typography.labelMedium,
                color = ChampagneGoldBright
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = qrUrl,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = SlateTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onSimulateScan,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("simulate_scan_table_$tableNumber")
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = null,
                    tint = ChampagneGoldBright,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Preview as Table #$tableNumber",
                    color = ChampagneGoldBright,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
