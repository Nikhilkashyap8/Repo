package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.data.StoreSettings
import com.example.ui.components.ProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.NkBlush
import com.example.ui.theme.NkBorder
import com.example.ui.theme.NkGreen
import com.example.ui.theme.NkGreenBg
import com.example.ui.theme.NkInk
import com.example.ui.theme.NkMagenta
import com.example.ui.theme.NkMuted
import com.example.ui.theme.NkPink
import com.example.ui.theme.NkRed
import com.example.ui.theme.NkRedBg
import com.example.ui.theme.NkSurfaceAlt
import com.example.ui.theme.NkWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    settings: StoreSettings,
    cartCount: Int,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    BackHandler(onBack = onBack)

    val images = if (product.imageUrls.isNotEmpty()) product.imageUrls else listOf("")
    val pagerState = rememberPagerState(pageCount = { images.size })
    val codFee = settings.effectiveCodCharge(product.price, "COD")
    val deliveryFee = settings.effectiveDeliveryFee(product.price)

    Scaffold(
        containerColor = NkWhite,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.titleMedium,
                        color = NkInk
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = NkInk
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onCartClick,
                        modifier = Modifier.testTag("detail_cart_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (cartCount > 0) {
                                    Badge(containerColor = NkPink, contentColor = NkWhite) {
                                        Text(if (cartCount > 9) "9+" else "$cartCount")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingCart,
                                contentDescription = "Cart",
                                tint = NkInk
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NkWhite)
            )
        },
        bottomBar = {
            Surface(
                color = NkWhite,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onAddToCart,
                        enabled = product.inStock,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, if (product.inStock) NkMagenta else NkBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("add_to_cart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddShoppingCart,
                            contentDescription = null,
                            tint = if (product.inStock) NkMagenta else NkMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Add to Cart",
                            color = if (product.inStock) NkMagenta else NkMuted,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Button(
                        onClick = onBuyNow,
                        enabled = product.inStock,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NkMagenta,
                            contentColor = NkWhite,
                            disabledContainerColor = NkBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("buy_now_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (product.inStock) "Buy Now" else "Out of Stock",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Image Gallery Slider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.05f)
                    .background(NkSurfaceAlt)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    ProductImage(
                        imageUrl = images[page],
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (product.discountPercent > 0) {
                    Surface(
                        color = NkPink,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NkWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (images.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 12.dp)
                            .clip(CircleShape)
                            .background(NkInk.copy(alpha = 0.35f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        repeat(images.size) { index ->
                            val active = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(if (active) 7.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) NkWhite else NkWhite.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Condition + Stock badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (product.condition.startsWith("Refurbished")) NkBlush else NkSurfaceAlt,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(
                            1.dp,
                            if (product.condition.startsWith("Refurbished")) NkMagenta.copy(alpha = 0.25f) else NkBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = if (product.condition.startsWith("Refurbished")) NkMagenta else NkInk,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = product.condition,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (product.condition.startsWith("Refurbished")) NkMagenta else NkInk
                            )
                        }
                    }

                    Surface(
                        color = if (product.inStock) NkGreenBg else NkRedBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (product.inStock) "In Stock (${product.stockCount} left)" else "Out of Stock",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (product.inStock) NkGreen else NkRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = product.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = NkInk
                )

                Spacer(Modifier.height(8.dp))

                // Rating & Price
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = NkGreen,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f", product.rating),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NkWhite
                            )
                            Spacer(Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = NkWhite,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${product.ratingCount} ratings",
                        style = MaterialTheme.typography.bodySmall,
                        color = NkMuted
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = formatInr(product.price),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 28.sp),
                        color = NkInk
                    )
                    if (product.mrp > product.price) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = formatInr(product.mrp),
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = NkMuted,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Save ${formatInr(product.mrp - product.price)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NkGreen,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Delivery & Dynamic COD info card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NkSurfaceAlt,
                    border = BorderStroke(1.dp, NkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InfoRow(
                            icon = Icons.Rounded.LocalShipping,
                            title = if (deliveryFee == 0L || product.freeDelivery) "Free Delivery" else "Delivery Fee: ${formatInr(deliveryFee)}",
                            subtitle = if (settings.freeDeliveryAbove > 0L) "Free delivery on orders above ${formatInr(settings.freeDeliveryAbove)}" else "Tracked courier dispatch across India",
                            tint = NkGreen
                        )
                        HorizontalDivider(color = NkBorder)
                        InfoRow(
                            icon = Icons.Rounded.Payments,
                            title = if (codFee == 0L) "Cash on Delivery: FREE" else "Cash on Delivery: ${formatInr(codFee)} charge",
                            subtitle = if (settings.freeCodAbove > 0L) "Free COD on orders ₹${settings.freeCodAbove}+ (or pay Online ₹0 fee)" else "Pay zero extra fee with Prepaid / UPI orders",
                            tint = NkMagenta
                        )
                        if (product.warranty.isNotBlank()) {
                            HorizontalDivider(color = NkBorder)
                            InfoRow(
                                icon = Icons.Rounded.Shield,
                                title = product.warranty,
                                subtitle = "Backed by NK Communication quality assurance",
                                tint = NkInk
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Product Details",
                    style = MaterialTheme.typography.titleMedium,
                    color = NkInk
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = product.description.ifBlank { "Quality-checked mobile product supplied directly by NK Communication." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = NkMuted
                )

                Spacer(Modifier.height(16.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NkBlush,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = NkMagenta,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Every order is carefully inspected and safely bubble-packed before dispatch.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NkInk
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = NkInk
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = NkMuted
            )
        }
    }
}
