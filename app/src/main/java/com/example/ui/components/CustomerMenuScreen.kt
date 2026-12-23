package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.KstMenuDefaults
import com.example.data.MenuItemEntity
import com.example.ui.CartItem
import com.example.ui.KstUiState
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.ChampagneGoldSoft
import com.example.ui.theme.ChampagneTextMuted
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.IvoryText
import com.example.ui.theme.KstRed
import com.example.ui.theme.KstRedSoft
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.SlateTextSecondary
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.launch

@Composable
fun CustomerMenuScreen(
    uiState: KstUiState,
    onCategorySelected: (String) -> Unit,
    onSearchChanged: (String) -> Unit,
    onAddToCart: (MenuItemEntity, String?) -> Unit,
    onDecrement: (String) -> Unit,
    onIncrement: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val categories = remember { listOf("All") + KstMenuDefaults.CATEGORIES }
    val filteredItems = uiState.filteredCustomerItems
    val showBanner = uiState.searchQuery.isBlank() && uiState.selectedCategory == "All"

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 680.dp
        val bottomPad = if (uiState.cartItemCount > 0) 112.dp else 32.dp

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(bottom = bottomPad),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Search Bar
            item(key = "search_bar") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChanged,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            color = SlateTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search menu",
                            tint = ChampagneGoldBright
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChanged("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = SlateTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ObsidianSurface,
                        unfocusedContainerColor = ObsidianSurface,
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        cursorColor = ChampagneGoldBright
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .testTag("menu_search_input")
                )
            }

            // Editorial Hero Banner
            if (showBanner) {
                item(key = "hero_banner") {
                    HeroCulinaryBanner(
                        onExploreDeals = {
                            onCategorySelected("Deals")
                            scope.launch { listState.animateScrollToItem(2) }
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Visual Spotlight Cards
                item(key = "spotlights") {
                    SpotlightStrip(
                        onSelectCategory = { cat ->
                            onCategorySelected(cat)
                            scope.launch { listState.animateScrollToItem(1) }
                        }
                    )
                }
            }

            // Category Pills
            item(key = "categories") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(categories, key = { it }) { category ->
                        val selected = uiState.selectedCategory == category
                        val bgColor by animateColorAsState(
                            targetValue = if (selected) ChampagneGold else ObsidianSurfaceElevated,
                            animationSpec = tween(200),
                            label = "catPillBg"
                        )
                        val textColor by animateColorAsState(
                            targetValue = if (selected) ObsidianBackground else ChampagneTextMuted,
                            animationSpec = tween(200),
                            label = "catPillText"
                        )
                        Surface(
                            onClick = { onCategorySelected(category) },
                            shape = RoundedCornerShape(50),
                            color = bgColor,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (selected) ChampagneGoldBright else ObsidianBorder,
                                    shape = RoundedCornerShape(50)
                                )
                                .testTag("category_pill_${category.lowercase().replace(" ", "_")}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = textColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Section Title
            item(key = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(ChampagneGold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uiState.selectedCategory == "All") "Full Signature Menu" else uiState.selectedCategory,
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText
                        )
                    }
                    Text(
                        text = "${filteredItems.size} items",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGoldBright
                    )
                }
            }

            // Empty search result state
            if (filteredItems.isEmpty()) {
                item(key = "empty_state") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Restaurant,
                            contentDescription = null,
                            tint = ChampagneGold.copy(alpha = 0.6f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No matching dishes found",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try searching for Zinger, Karahi, Malai Boti, or Deal 01.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateTextSecondary
                        )
                    }
                }
            } else if (isWide) {
                val rows = filteredItems.chunked(2)
                itemsIndexed(rows, key = { idx, pair -> "row_${pair.first().id}_$idx" }) { _, pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEachIndexed { colIdx, item ->
                            Box(modifier = Modifier.weight(1f)) {
                                MenuItemCard(
                                    item = item,
                                    cart = uiState.cart,
                                    index = colIdx,
                                    onAdd = onAddToCart,
                                    onDecrement = onDecrement,
                                    onIncrement = onIncrement
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                itemsIndexed(filteredItems, key = { _, item -> item.id }) { idx, item ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        MenuItemCard(
                            item = item,
                            cart = uiState.cart,
                            index = idx,
                            onAdd = onAddToCart,
                            onDecrement = onDecrement,
                            onIncrement = onIncrement
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCulinaryBanner(
    onExploreDeals: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, GoldBorderSubtle, RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_feast),
            contentDescription = "KST Foods sizzling charcoal BBQ platter and zinger burger",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.2f),
                            ObsidianBackground.copy(alpha = 0.68f),
                            ObsidianBackground.copy(alpha = 0.94f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(KstRed)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = IvoryText,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.hero_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryText
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.hero_title),
                style = MaterialTheme.typography.headlineLarge,
                color = IvoryText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.hero_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = ChampagneTextMuted,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(10.dp))
            ShimmerActionButton(
                text = stringResource(R.string.hero_cta),
                onClick = onExploreDeals,
                testTag = "hero_explore_deals_button"
            )
        }
    }
}

@Composable
private fun SpotlightStrip(
    onSelectCategory: (String) -> Unit
) {
    val spotlights = remember {
        listOf(
            Triple("Deals", "Value Feasts", R.drawable.img_deals_platter),
            Triple("Burgers", "Crispy Zingers", R.drawable.img_zinger_burger),
            Triple("Karahi", "Wok & BBQ", R.drawable.img_bbq_karahi)
        )
    }

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(spotlights, key = { it.first }) { (category, subtitle, imageRes) ->
            Box(
                modifier = Modifier
                    .width(148.dp)
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ObsidianBorder, RoundedCornerShape(16.dp))
                    .clickable { onSelectCategory(category) }
                    .testTag("spotlight_${category.lowercase()}")
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "$category spotlight",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, ObsidianBackground.copy(alpha = 0.88f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ChampagneGoldBright
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
                        color = ChampagneTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuItemCard(
    item: MenuItemEntity,
    cart: Map<String, CartItem>,
    index: Int,
    onAdd: (MenuItemEntity, String?) -> Unit,
    onDecrement: (String) -> Unit,
    onIncrement: (String) -> Unit
) {
    // Smooth staggered entrance animation for visible initial items
    var visible by remember(item.id) { mutableStateOf(index >= 8) }
    LaunchedEffect(item.id) {
        visible = true
    }

    val hasVariants = item.halfPrice != null
    var selectedVariant by remember(item.id) { mutableStateOf(if (hasVariants) "Full" else null) }
    val activePrice = if (selectedVariant == "Half" && item.halfPrice != null) item.halfPrice else item.price
    val cartKey = "${item.id}|${selectedVariant ?: "STD"}"
    val qtyInCart = cart[cartKey]?.quantity ?: 0

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240, delayMillis = (index.coerceAtMost(6)) * 30)) +
            slideInVertically(tween(260, delayMillis = (index.coerceAtMost(6)) * 30)) { it / 6 }
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ObsidianSurface,
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (item.available) 1f else 0.58f)
                .border(
                    width = 1.dp,
                    color = if (qtyInCart > 0) ChampagneGold else if (item.featured) GoldBorderSubtle else ObsidianBorder,
                    shape = RoundedCornerShape(18.dp)
                )
                .testTag("menu_item_card_${item.id}")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = item.category.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                            if (item.featured && item.available) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(ChampagneGoldSoft)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = ChampagneGoldBright,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "POPULAR",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = ChampagneGoldBright
                                    )
                                }
                            }
                            if (!item.available) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(KstRedSoft)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.sold_out_badge),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = KstRed
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )

                        if (item.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateTextSecondary,
                                lineHeight = 17.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = WhatsAppHelper.formatRs(activePrice),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ChampagneGoldBright
                        )
                        if (hasVariants && item.halfPrice != null) {
                            Text(
                                text = if (selectedVariant == "Full") "Half ${WhatsAppHelper.formatRs(item.halfPrice)}"
                                else "Full ${WhatsAppHelper.formatRs(item.price)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = SlateTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Full / Half Segmented Selector for Karahi items
                    if (hasVariants && item.halfPrice != null) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(10.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Full", "Half").forEach { variant ->
                                val isSelected = selectedVariant == variant
                                Surface(
                                    onClick = { selectedVariant = variant },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) ChampagneGoldSoft else Color.Transparent,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .border(
                                            width = if (isSelected) 1.dp else 0.dp,
                                            color = if (isSelected) ChampagneGold else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .testTag("variant_${item.id}_${variant.lowercase()}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "$variant • ${if (variant == "Full") item.price else item.halfPrice}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) ChampagneGoldBright else SlateTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    // Add button or +/- stepper (strict 48.dp targets)
                    if (!item.available) {
                        Text(
                            text = "Unavailable",
                            style = MaterialTheme.typography.labelMedium,
                            color = KstRed,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else if (qtyInCart == 0) {
                        Surface(
                            onClick = { onAdd(item, selectedVariant) },
                            shape = RoundedCornerShape(12.dp),
                            color = ChampagneGold,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("add_item_button_${item.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add ${item.name}",
                                    tint = ObsidianBackground,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ObsidianBackground
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianSurfaceElevated)
                                .border(1.dp, ChampagneGold, RoundedCornerShape(12.dp))
                        ) {
                            IconButton(
                                onClick = { onDecrement(cartKey) },
                                modifier = Modifier.testTag("dec_item_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Decrease quantity",
                                    tint = ChampagneGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = qtyInCart.toString(),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { onIncrement(cartKey) },
                                modifier = Modifier.testTag("inc_item_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Increase quantity",
                                    tint = ChampagneGoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
