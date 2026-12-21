package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CustomerOrder
import com.example.data.StoreSettings
import com.example.ui.components.formatInr
import com.example.ui.theme.NkBlush
import com.example.ui.theme.NkBorder
import com.example.ui.theme.NkGreen
import com.example.ui.theme.NkGreenBg
import com.example.ui.theme.NkInk
import com.example.ui.theme.NkMagenta
import com.example.ui.theme.NkMuted
import com.example.ui.theme.NkSurfaceAlt
import com.example.ui.theme.NkWhite

@Composable
fun OrderConfirmationScreen(
    order: CustomerOrder,
    settings: StoreSettings,
    onContinueShopping: () -> Unit
) {
    BackHandler(onBack = onContinueShopping)
    val context = LocalContext.current

    val whatsappMessage = buildString {
        appendLine("Hello ${settings.storeName.ifBlank { "NK Communication" }}!")
        appendLine("I just placed an order:")
        appendLine("Order ID: ${order.orderNumber}")
        appendLine("Name: ${order.customerName}")
        appendLine("Mobile: ${order.phone}")
        appendLine("Address: ${order.address}, ${order.cityState} - ${order.pincode}")
        appendLine("Payment: ${order.paymentMode}")
        appendLine("Items:")
        order.items.forEach { item ->
            appendLine("- ${item.title} x${item.quantity} (${formatInr(item.price * item.quantity)})")
        }
        appendLine("Total: ${formatInr(order.totalAmount)}")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NkWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(NkGreenBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Order placed",
                tint = NkGreen,
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Order Placed Successfully!",
            style = MaterialTheme.typography.headlineSmall,
            color = NkInk,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Thank you for shopping with ${settings.storeName.ifBlank { "NK Communication" }}. Our team will confirm your order shortly.",
            style = MaterialTheme.typography.bodyMedium,
            color = NkMuted,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(18.dp))

        // Unique Order ID badge
        Surface(
            color = NkBlush,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NkMagenta.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "UNIQUE ORDER ID",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = NkMagenta
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = order.orderNumber,
                    style = MaterialTheme.typography.headlineSmall,
                    color = NkInk,
                    modifier = Modifier.testTag("confirmed_order_id")
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        // Summary Card
        Surface(
            color = NkSurfaceAlt,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, NkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Delivery & Order Summary",
                    style = MaterialTheme.typography.titleMedium,
                    color = NkInk
                )
                Text(
                    text = "${order.customerName} • ${order.phone}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = NkInk
                )
                Text(
                    text = "${order.address}, ${order.cityState} - ${order.pincode}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NkMuted
                )
                HorizontalDivider(color = NkBorder, modifier = Modifier.padding(vertical = 4.dp))
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.title} ×${item.quantity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NkInk,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatInr(item.price * item.quantity),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NkInk
                        )
                    }
                }
                HorizontalDivider(color = NkBorder, modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Payment Mode", style = MaterialTheme.typography.bodySmall, color = NkMuted)
                    Text(order.paymentMode, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = NkMagenta)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Grand Total", style = MaterialTheme.typography.titleMedium, color = NkInk)
                    Text(formatInr(order.totalAmount), style = MaterialTheme.typography.titleMedium, color = NkInk)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Optional WhatsApp Order Button
        val targetPhone = settings.whatsappNumber.filter { it.isDigit() }
        Button(
            onClick = {
                val encoded = Uri.encode(whatsappMessage)
                val uri = if (targetPhone.length >= 10) {
                    Uri.parse("https://wa.me/$targetPhone?text=$encoded")
                } else {
                    Uri.parse("https://wa.me/?text=$encoded")
                }
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                } catch (_: Exception) {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, whatsappMessage)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Order Details"))
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NkGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("whatsapp_order_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Chat,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Send Order on WhatsApp", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(10.dp))

        OutlinedButton(
            onClick = onContinueShopping,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, NkMagenta),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("continue_shopping_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = null,
                tint = NkMagenta,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Back to Storefront", color = NkMagenta, style = MaterialTheme.typography.labelLarge)
        }
    }
}
