package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.AppMode
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ChampagneGoldDeep
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.ChampagneTextMuted
import com.example.ui.theme.GoldBorderStrong
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.KstRed
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.ObsidianSurfaceHigh
import com.example.ui.theme.SlateTextSecondary
import com.example.util.WhatsAppHelper

@Composable
fun KstLogoMark(
    customLogoPath: String?,
    customLogoVersion: Long,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal = Alignment.Start,
    kstSize: TextUnit = 30.sp,
    foodsSize: TextUnit = 12.sp,
    maxLogoHeightDp: Int = 50
) {
    val uploadedBitmap = remember(customLogoPath, customLogoVersion) {
        if (!customLogoPath.isNullOrBlank()) {
            try {
                BitmapFactory.decodeFile(customLogoPath)
            } catch (_: Exception) {
                null
            }
        } else null
    }

    if (uploadedBitmap != null) {
        Image(
            bitmap = uploadedBitmap.asImageBitmap(),
            contentDescription = "KST FOODS logo",
            contentScale = ContentScale.Fit,
            modifier = modifier.heightIn(max = maxLogoHeightDp.dp)
        )
    } else {
        Column(
            modifier = modifier,
            horizontalAlignment = alignment
        ) {
            Text(
                text = "KST",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = com.example.ui.theme.PlusJakartaSansFontFamily,
                    fontSize = kstSize,
                    lineHeight = kstSize * 0.92f,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.6.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.7f),
                        offset = Offset(1.5f, 2f),
                        blurRadius = 4f
                    )
                ),
                color = KstRed,
                maxLines = 1
            )
            Text(
                text = "FOODS",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = com.example.ui.theme.PlusJakartaSansFontFamily,
                    fontSize = foodsSize,
                    lineHeight = foodsSize * 1.05f,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (foodsSize.value * 0.36f).sp
                ),
                color = ChampagneGoldBright,
                maxLines = 1
            )
        }
    }
}

@Composable
fun KstHeader(
    appMode: AppMode,
    tableNumber: Int?,
    isTableLocked: Boolean,
    customLogoPath: String?,
    customLogoVersion: Long,
    onModeChange: (AppMode) -> Unit,
    onTableClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBackground, ObsidianSurface.copy(alpha = 0.96f))
                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                KstLogoMark(
                    customLogoPath = customLogoPath,
                    customLogoVersion = customLogoVersion,
                    alignment = Alignment.Start,
                    kstSize = 30.sp,
                    foodsSize = 11.5.sp,
                    maxLogoHeightDp = 46
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = KstRed,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = stringResource(R.string.restaurant_address),
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Table Badge Button (48.dp touch target guaranteed)
            Surface(
                onClick = onTableClick,
                shape = RoundedCornerShape(14.dp),
                color = if (isTableLocked) ChampagneGoldSoft else ObsidianSurfaceElevated,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .border(
                        width = 1.dp,
                        color = if (isTableLocked) GoldBorderStrong else ObsidianBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .testTag("table_badge_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isTableLocked) Icons.Rounded.Lock else Icons.Rounded.TableRestaurant,
                        contentDescription = if (isTableLocked) "Table locked from QR" else "Select table",
                        tint = ChampagneGoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tableNumber?.let { "Table #$it" } ?: "Table",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGoldBright,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Clean Animated Switch between Customer Menu & Admin Panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianSurface)
                .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ModeSwitchTab(
                label = stringResource(R.string.tab_customer_menu),
                icon = Icons.Rounded.RestaurantMenu,
                selected = appMode == AppMode.CUSTOMER,
                onClick = { onModeChange(AppMode.CUSTOMER) },
                testTag = "mode_customer_tab",
                modifier = Modifier.weight(1f)
            )
            ModeSwitchTab(
                label = stringResource(R.string.tab_admin_panel),
                icon = Icons.Rounded.AdminPanelSettings,
                selected = appMode == AppMode.ADMIN,
                onClick = { onModeChange(AppMode.ADMIN) },
                testTag = "mode_admin_tab",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ModeSwitchTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) ChampagneGold else Color.Transparent,
        animationSpec = tween(220),
        label = "modeTabBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) ObsidianBackground else ChampagneTextMuted,
        animationSpec = tween(220),
        label = "modeTabText"
    )

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ShimmerActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    gradientColors: List<Color> = listOf(ChampagneGoldDeep, ChampagneGold, ChampagneGoldBright),
    contentColor: Color = ObsidianBackground,
    enabled: Boolean = true,
    testTag: String = "shimmer_cta"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )

    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled) Brush.horizontalGradient(gradientColors)
                else Brush.horizontalGradient(listOf(ObsidianSurfaceHigh, ObsidianSurfaceHigh))
            )
            .drawWithContent {
                drawContent()
                if (enabled) {
                    val w = size.width
                    val h = size.height
                    val startX = shimmerOffset * w
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(startX + w * 0.35f, h)
                        )
                    )
                }
            }
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (enabled) contentColor else SlateTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) contentColor else SlateTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FloatingCartBar(
    itemCount: Int,
    totalAmount: Int,
    tableNumber: Int?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeScale by animateFloatAsState(
        targetValue = if (itemCount > 0) 1f else 0.7f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 400f),
        label = "cartBadgeScale"
    )
    val pulseTransition = rememberInfiniteTransition(label = "cartPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            color = ObsidianSurfaceElevated,
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .border(1.2.dp, GoldBorderStrong, RoundedCornerShape(18.dp))
                .testTag("floating_cart_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianSurfaceElevated,
                                ChampagneGoldDeep.copy(alpha = 0.25f)
                            )
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .scale(badgeScale * pulseScale)
                            .clip(CircleShape)
                            .background(ChampagneGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = itemCount.toString(),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ObsidianBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.cart_button_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = IvoryText
                        )
                        Text(
                            text = tableNumber?.let { "Table #$it" } ?: "Tap to select table",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGoldBright
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = WhatsAppHelper.formatRs(totalAmount),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGoldBright
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(KstRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open cart",
                            tint = IvoryText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TablePickerDialog(
    currentTable: Int?,
    isLocked: Boolean,
    onSelectTable: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurfaceElevated,
        titleContentColor = IvoryText,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.TableRestaurant,
                    contentDescription = null,
                    tint = ChampagneGoldBright,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isLocked) "QR Table Locked" else "Select Your Table",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        },
        text = {
            Column {
                Text(
                    text = if (isLocked && currentTable != null) {
                        "Table #$currentTable was locked by scanning the table QR code. Select another table below only if you moved."
                    } else {
                        "Choose your dining table number or select Takeaway / Walk-in."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateTextSecondary
                )
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    onClick = { onSelectTable(null) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (currentTable == null) ChampagneGoldSoft else ObsidianSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .border(
                            1.dp,
                            if (currentTable == null) ChampagneGold else ObsidianBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .testTag("select_takeaway_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = ChampagneGoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Takeaway / Walk-in",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (currentTable == null) ChampagneGoldBright else IvoryText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.height(220.dp)
                ) {
                    items((1..20).toList()) { num ->
                        val selected = currentTable == num
                        Surface(
                            onClick = { onSelectTable(num) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) ChampagneGold else ObsidianSurface,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .border(
                                    1.dp,
                                    if (selected) ChampagneGoldBright else ObsidianBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .testTag("pick_table_$num")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "#$num",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) ObsidianBackground else IvoryText
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = ChampagneGoldBright)
            }
        }
    )
}
