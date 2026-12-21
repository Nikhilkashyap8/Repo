package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartItem
import com.example.data.StoreSettings
import com.example.ui.components.ProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.NkBlush
import com.example.ui.theme.NkBorder
import com.example.ui.theme.NkGreen
import com.example.ui.theme.NkInk
import com.example.ui.theme.NkMagenta
import com.example.ui.theme.NkMuted
import com.example.ui.theme.NkRed
import com.example.ui.theme.NkRedBg
import com.example.ui.theme.NkSurfaceAlt
import com.example.ui.theme.NkWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutScreen(
    cartItems: List<CartItem>,
    settings: StoreSettings,
    isPlacingOrder: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onQuantityChange: (productId: String, newQty: Int) -> Unit,
    onRemoveItem: (productId: String) -> Unit,
    onClearError: () -> Unit,
    onPlaceOrder: (
        name: String,
        phone: String,
        pincode: String,
        address: String,
        cityState: String,
        paymentMode: String
    ) -> Unit
) {
    BackHandler(onBack = onBack)

    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var pincode by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var cityState by rememberSaveable { mutableStateOf("") }
    var paymentMode by rememberSaveable { mutableStateOf("COD") }
    var localValidationError by rememberSaveable { mutableStateOf<String?>(null) }

    val subtotal = cartItems.sumOf { it.lineTotal }
    val deliveryFee = settings.effectiveDeliveryFee(subtotal)
    val codCharge = settings.effectiveCodCharge(subtotal, paymentMode)
    val grandTotal = subtotal + deliveryFee + codCharge

    Scaffold(
        containerColor = NkSurfaceAlt,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Cart & Checkout",
                        style = MaterialTheme.typography.titleLarge,
                        color = NkInk
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("checkout_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = NkInk
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NkWhite)
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(color = NkWhite, shadowElevation = 10.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Payable",
                                style = MaterialTheme.typography.labelSmall,
                                color = NkMuted
                            )
                            Text(
                                text = formatInr(grandTotal),
                                style = MaterialTheme.typography.titleLarge,
                                color = NkInk
                            )
                        }

                        Button(
                            onClick = {
                                onClearError()
                                val cleanPhone = phone.filter { it.isDigit() }
                                val cleanPin = pincode.filter { it.isDigit() }
                                localValidationError = when {
                                    name.trim().length < 2 -> "Please enter your full name."
                                    cleanPhone.length != 10 -> "Enter a valid 10-digit mobile number."
                                    cleanPin.length != 6 -> "Enter a valid 6-digit pincode."
                                    address.trim().length < 5 -> "Enter your complete house/street address."
                                    cityState.trim().length < 2 -> "Enter your city and state."
                                    else -> null
                                }
                                if (localValidationError == null) {
                                    onPlaceOrder(
                                        name.trim(),
                                        cleanPhone,
                                        cleanPin,
                                        address.trim(),
                                        cityState.trim(),
                                        paymentMode
                                    )
                                }
                            },
                            enabled = !isPlacingOrder,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NkMagenta),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("place_order_button")
                        ) {
                            if (isPlacingOrder) {
                                CircularProgressIndicator(
                                    color = NkWhite,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = "Place Order",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NkWhite,
                    border = BorderStroke(1.dp, NkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCartCheckout,
                            contentDescription = null,
                            tint = NkMagenta.copy(alpha = 0.6f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Your cart is empty",
                            style = MaterialTheme.typography.titleLarge,
                            color = NkInk
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Explore certified refurbished phones and new accessories.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NkMuted
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(containerColor = NkMagenta),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Continue Shopping")
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cart Items
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NkWhite,
                    border = BorderStroke(1.dp, NkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Order Items (${cartItems.sumOf { it.quantity }})",
                            style = MaterialTheme.typography.titleMedium,
                            color = NkInk
                        )
                        Spacer(Modifier.height(8.dp))
                        cartItems.forEachIndexed { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductImage(
                                    imageUrl = item.product.imageUrls.firstOrNull(),
                                    contentDescription = item.product.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(NkSurfaceAlt)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.product.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NkInk,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = formatInr(item.product.price),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NkMagenta
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onQuantityChange(item.product.id, item.quantity - 1) },
                                            modifier = Modifier.testTag("qty_minus_${item.product.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Remove,
                                                contentDescription = "Decrease quantity",
                                                tint = NkInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Text(
                                            text = "${item.quantity}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = NkInk,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                        IconButton(
                                            onClick = { onQuantityChange(item.product.id, item.quantity + 1) },
                                            modifier = Modifier.testTag("qty_plus_${item.product.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = "Increase quantity",
                                                tint = NkInk,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { onRemoveItem(item.product.id) },
                                    modifier = Modifier.testTag("remove_item_${item.product.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove item",
                                        tint = NkMuted
                                    )
                                }
                            }
                            if (idx < cartItems.lastIndex) {
                                HorizontalDivider(color = NkBorder)
                            }
                        }
                    }
                }

                // Payment Mode
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NkWhite,
                    border = BorderStroke(1.dp, NkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Payment Option",
                            style = MaterialTheme.typography.titleMedium,
                            color = NkInk
                        )
                        Spacer(Modifier.height(8.dp))

                        val effectiveCod = settings.effectiveCodCharge(subtotal, "COD")
                        PaymentOptionRow(
                            selected = paymentMode == "COD",
                            title = "Cash on Delivery (COD)",
                            subtitle = if (effectiveCod == 0L) "FREE COD on this order" else "Extra ${formatInr(effectiveCod)} handling charge",
                            icon = Icons.Rounded.Payments,
                            onClick = { paymentMode = "COD" },
                            tag = "payment_cod_option"
                        )
                        Spacer(Modifier.height(8.dp))
                        PaymentOptionRow(
                            selected = paymentMode == "Prepaid",
                            title = "Online Payment / UPI (Prepaid)",
                            subtitle = "Zero COD fee • Pay securely after confirmation",
                            icon = Icons.Rounded.QrCode2,
                            onClick = { paymentMode = "Prepaid" },
                            tag = "payment_prepaid_option"
                        )
                    }
                }

                // Delivery Address Form
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NkWhite,
                    border = BorderStroke(1.dp, NkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Delivery Details",
                            style = MaterialTheme.typography.titleMedium,
                            color = NkInk
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; localValidationError = null },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = {
                                    phone = it.filter { c -> c.isDigit() }.take(10)
                                    localValidationError = null
                                },
                                label = { Text("10-digit Mobile") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(1.3f).testTag("checkout_phone_input")
                            )
                            OutlinedTextField(
                                value = pincode,
                                onValueChange = {
                                    pincode = it.filter { c -> c.isDigit() }.take(6)
                                    localValidationError = null
                                },
                                label = { Text("Pincode") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("checkout_pincode_input")
                            )
                        }

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it; localValidationError = null },
                            label = { Text("House No., Street, Landmark") },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_address_input")
                        )

                        OutlinedTextField(
                            value = cityState,
                            onValueChange = { cityState = it; localValidationError = null },
                            label = { Text("City / State") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_city_input")
                        )
                    }
                }

                // Error alert
                val displayError = localValidationError ?: errorMessage
                if (!displayError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NkRedBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayError,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NkRed,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Price Summary
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NkWhite,
                    border = BorderStroke(1.dp, NkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Price Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = NkInk
                        )
                        SummaryRow("Items Subtotal", formatInr(subtotal))
                        SummaryRow(
                            "Delivery Fee",
                            if (deliveryFee == 0L) "FREE" else formatInr(deliveryFee),
                            valueColor = if (deliveryFee == 0L) NkGreen else NkInk
                        )
                        SummaryRow(
                            "COD Charge",
                            if (codCharge == 0L) "FREE" else formatInr(codCharge),
                            valueColor = if (codCharge == 0L) NkGreen else NkInk
                        )
                        HorizontalDivider(color = NkBorder)
                        SummaryRow(
                            label = "Order Total",
                            value = formatInr(grandTotal),
                            bold = true
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun PaymentOptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) NkBlush else NkSurfaceAlt,
        border = BorderStroke(1.dp, if (selected) NkMagenta else NkBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = NkMagenta)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) NkMagenta else NkMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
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
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = NkInk
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) NkInk else NkMuted
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}
