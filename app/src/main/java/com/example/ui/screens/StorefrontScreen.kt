package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PRODUCT_CATEGORIES
import com.example.data.Product
import com.example.data.StoreSettings
import com.example.data.UiState
import com.example.ui.components.ProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.NkBlush
import com.example.ui.theme.NkBorder
import com.example.ui.theme.NkGreen
import com.example.ui.theme.NkGreenBg
import com.example.ui.theme.NkInk
import com.example.ui.theme.NkMagenta
import com.example.ui.theme.NkMagentaDark
import com.example.ui.theme.NkMuted
import com.example.ui.theme.NkPink
import com.example.ui.theme.NkSurfaceAlt
import com.example.ui.theme.NkWhite
import kotlinx.coroutines.delay

@Composable
fun StorefrontScreen(
    productsState: UiState<List<Product>>,
    settings: StoreSettings,
    searchQuery: String,
    selectedCategory: String,
    cartCount: Int,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onProductClick: (Product) -> Unit,
    onCartClick: () -> Unit,
    onAdminLoginClick: () -> Unit
) {
    Scaffold(
        containerColor = NkWhite,
        topBar = {
            StickyStoreHeader(
                storeName = settings.storeName,
                searchQuery = searchQuery,
                cartCount = cartCount,
                announcement = settings.announcementText,
                onSearchChange = onSearchChange,
                onCartClick = onCartClick
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val columns = if (maxWidth >= 700.dp) 4 else 2

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero banner slider
                item(span = { GridItemSpan(columns) }) {
                    HeroBannerSlider(
                        codCharge = settings.codCharge,
                        freeDeliveryAbove = settings.freeDeliveryAbove,
                        onShopPhones = { onCategorySelect("Smartphones") },
                        onShopAccessories = { onCategorySelect("Earbuds") }
                    )
                }

                // Trust strip
                item(span = { GridItemSpan(columns) }) {
                    TrustHighlightsRow(settings)
                }

                // Category chips
                item(span = { GridItemSpan(columns) }) {
                    CategoryChipsRow(
                        selectedCategory = selectedCategory,
                        onCategorySelect = onCategorySelect
                    )
                }

                // Section title
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (selectedCategory == "All") "Featured Products" else selectedCategory,
                            style = MaterialTheme.typography.titleLarge,
                            color = NkInk
                        )
                        if (productsState is UiState.Success) {
                            Text(
                                text = "${productsState.data.size} items",
                                style = MaterialTheme.typography.bodySmall,
                                color = NkMuted
                            )
                        }
                    }
                }

                when (productsState) {
                    is UiState.Loading -> {
                        item(span = { GridItemSpan(columns) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 56.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = NkMagenta)
                            }
                        }
                    }

                    is UiState.Error -> {
                        item(span = { GridItemSpan(columns) }) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = NkBlush,
                                border = BorderStroke(1.dp, NkBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Could not load catalog",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NkInk
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = productsState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NkMuted
                                    )
                                }
                            }
                        }
                    }

                    is UiState.Success -> {
                        if (productsState.data.isEmpty()) {
                            item(span = { GridItemSpan(columns) }) {
                                EmptyCatalogCard(
                                    isFiltered = searchQuery.isNotBlank() || selectedCategory != "All",
                                    onClearFilters = {
                                        onSearchChange("")
                                        onCategorySelect("All")
                                    }
                                )
                            }
                        } else {
                            items(productsState.data, key = { it.id }) { product ->
                                ProductGridCard(
                                    product = product,
                                    codCharge = settings.codCharge,
                                    onClick = { onProductClick(product) }
                                )
                            }
                        }
                    }
                }

                // Storefront Footer with discreet Admin Login link
                item(span = { GridItemSpan(columns) }) {
                    StoreFooter(
                        storeName = settings.storeName,
                        onAdminLoginClick = onAdminLoginClick
                    )
                }
            }
        }
    }
}

@Composable
private fun StickyStoreHeader(
    storeName: String,
    searchQuery: String,
    cartCount: Int,
    announcement: String,
    onSearchChange: (String) -> Unit,
    onCartClick: () -> Unit
) {
    Surface(
        color = NkWhite,
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            // Top announcement ribbon
            if (announcement.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(NkMagenta, NkPink))
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = announcement,
                        style = MaterialTheme.typography.labelSmall,
                        color = NkWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Brand + Cart row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.linearGradient(listOf(NkMagenta, NkPink))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = NkWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = storeName.ifBlank { "NK Communication" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NkMagentaDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Refurbished Phones & Accessories",
                            style = MaterialTheme.typography.labelSmall,
                            color = NkMuted
                        )
                    }
                }

                IconButton(
                    onClick = onCartClick,
                    modifier = Modifier.testTag("header_cart_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(
                                    containerColor = NkPink,
                                    contentColor = NkWhite
                                ) {
                                    Text(if (cartCount > 9) "9+" else "$cartCount")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = "Shopping cart",
                            tint = NkInk,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Search bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 10.dp)
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = NkSurfaceAlt,
                border = BorderStroke(1.dp, NkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = NkMagenta,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Try searching by product or category",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NkMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = NkInk),
                            cursorBrush = SolidColor(NkMagenta),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = NkMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerSlider(
    codCharge: Long,
    freeDeliveryAbove: Long,
    onShopPhones: () -> Unit,
    onShopAccessories: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 2 })

    LaunchedEffect(Unit) {
        while (true) {
            delay(4500L)
            val next = (pagerState.currentPage + 1) % 2
            pagerState.animateScrollToPage(next)
        }
    }

    Column {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
        ) { page ->
            if (page == 0) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onShopPhones)
                        .testTag("hero_banner_phones")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_smartphones),
                            contentDescription = "Certified refurbished smartphones",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            NkMagentaDark.copy(alpha = 0.88f),
                                            NkMagenta.copy(alpha = 0.45f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                                .fillMaxWidth(0.62f)
                        ) {
                            Surface(
                                color = NkWhite.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "CERTIFIED REFURBISHED",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NkWhite,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Flagship Phones\nSave up to 50%",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NkWhite,
                                lineHeight = 24.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (codCharge == 0L) "Free COD • 6-Mo Warranty" else "COD ₹$codCharge • 6-Mo Warranty",
                                style = MaterialTheme.typography.labelMedium,
                                color = NkWhite.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, NkBorder),
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(onClick = onShopAccessories)
                        .testTag("hero_banner_accessories")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_accessories),
                            contentDescription = "New mobile accessories",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            NkWhite.copy(alpha = 0.96f),
                                            NkBlush.copy(alpha = 0.72f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                                .fillMaxWidth(0.58f)
                        ) {
                            Surface(
                                color = NkMagenta,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "NEW ACCESSORIES",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NkWhite,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Earbuds, GaN\n& Fast Cables",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NkInk,
                                lineHeight = 24.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (freeDeliveryAbove > 0L) "Free Delivery ₹$freeDeliveryAbove+" else "Fast Pan-India Delivery",
                                style = MaterialTheme.typography.labelMedium,
                                color = NkMagenta
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(2) { idx ->
                val active = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .height(5.dp)
                        .width(if (active) 20.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) NkMagenta else NkBorder)
                )
            }
        }
    }
}

@Composable
private fun TrustHighlightsRow(settings: StoreSettings) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TrustPill(
            icon = Icons.Rounded.Verified,
            label = "32-Pt Checked",
            modifier = Modifier.weight(1f)
        )
        TrustPill(
            icon = Icons.Rounded.LocalShipping,
            label = if (settings.codCharge == 0L) "Free COD" else "COD ₹${settings.codCharge}",
            modifier = Modifier.weight(1f)
        )
        TrustPill(
            icon = Icons.Rounded.Storefront,
            label = "6-Mo Warranty",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TrustPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = NkBlush,
        border = BorderStroke(1.dp, NkMagenta.copy(alpha = 0.14f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NkMagenta,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = NkMagentaDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CategoryChipsRow(
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(PRODUCT_CATEGORIES) { category ->
            val selected = category == selectedCategory
            FilterChip(
                selected = selected,
                onClick = { onCategorySelect(category) },
                label = {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = NkSurfaceAlt,
                    labelColor = NkInk,
                    selectedContainerColor = NkMagenta,
                    selectedLabelColor = NkWhite
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = NkBorder,
                    selectedBorderColor = NkMagenta
                ),
                modifier = Modifier.testTag("category_chip_${category.lowercase()}")
            )
        }
    }
}

@Composable
private fun ProductGridCard(
    product: Product,
    codCharge: Long,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NkWhite,
        border = BorderStroke(1.dp, NkBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("product_card_${product.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(NkSurfaceAlt)
            ) {
                ProductImage(
                    imageUrl = product.imageUrls.firstOrNull(),
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Condition badge
                if (product.condition.startsWith("Refurbished")) {
                    Surface(
                        color = NkMagenta,
                        shape = RoundedCornerShape(bottomEnd = 10.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "REFURBISHED",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NkWhite,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                // Out of stock overlay
                if (!product.inStock) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = NkInk,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "OUT OF STOCK",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NkWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = NkInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(6.dp))

                // Price + MRP + Discount row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = formatInr(product.price),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = NkInk
                    )
                    if (product.mrp > product.price) {
                        Text(
                            text = formatInr(product.mrp),
                            style = MaterialTheme.typography.labelSmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = NkMuted,
                            maxLines = 1
                        )
                    }
                }

                if (product.discountPercent > 0) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${product.discountPercent}% off",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NkGreen
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Free delivery / COD chip
                Surface(
                    color = if (product.freeDelivery) NkGreenBg else NkBlush,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (product.freeDelivery) "Free Delivery" else if (codCharge == 0L) "Free COD" else "COD Available",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (product.freeDelivery) NkGreen else NkMagenta,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Spacer(Modifier.height(6.dp))

                // Rating pill
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = NkGreen,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f", product.rating),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NkWhite
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = NkWhite,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                    if (product.ratingCount > 0) {
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "(${product.ratingCount})",
                            style = MaterialTheme.typography.labelSmall,
                            color = NkMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCatalogCard(
    isFiltered: Boolean,
    onClearFilters: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NkSurfaceAlt,
        border = BorderStroke(1.dp, NkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Storefront,
                contentDescription = null,
                tint = NkMagenta.copy(alpha = 0.7f),
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isFiltered) "No matching products found" else "New stock arriving soon",
                style = MaterialTheme.typography.titleMedium,
                color = NkInk
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isFiltered) {
                    "Try a different keyword or select another category."
                } else {
                    "Store owner can sign in from the footer to add phones, accessories, or load the starter catalog."
                },
                style = MaterialTheme.typography.bodySmall,
                color = NkMuted
            )
            if (isFiltered) {
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onClearFilters) {
                    Text("Clear filters", color = NkMagenta)
                }
            }
        }
    }
}

@Composable
private fun StoreFooter(
    storeName: String,
    onAdminLoginClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = NkBorder)
        Spacer(Modifier.height(14.dp))
        Text(
            text = "© 2026 ${storeName.ifBlank { "NK Communication" }} • Certified Refurbished & New Accessories",
            style = MaterialTheme.typography.bodySmall,
            color = NkMuted
        )
        Spacer(Modifier.height(4.dp))
        TextButton(
            onClick = onAdminLoginClick,
            modifier = Modifier.testTag("footer_admin_login_link")
        ) {
            Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                tint = NkMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "Owner Admin Login",
                style = MaterialTheme.typography.labelMedium,
                color = NkMuted
            )
        }
    }
}
