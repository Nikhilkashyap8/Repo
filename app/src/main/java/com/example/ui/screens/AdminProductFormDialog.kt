package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PRODUCT_CONDITIONS
import com.example.data.PRODUCT_WRITE_CATEGORIES
import com.example.data.Product
import com.example.ui.theme.NkBlush
import com.example.ui.theme.NkBorder
import com.example.ui.theme.NkInk
import com.example.ui.theme.NkMagenta
import com.example.ui.theme.NkMuted
import com.example.ui.theme.NkRed
import com.example.ui.theme.NkRedBg
import com.example.ui.theme.NkWhite

private val BUNDLED_IMAGE_PRESETS = listOf(
    "Phone Photo" to "drawable:img_prod_smartphone",
    "Earbuds Photo" to "drawable:img_prod_earbuds",
    "Phones Banner" to "drawable:img_hero_smartphones",
    "Accessories Flat-lay" to "drawable:img_hero_accessories"
)

@Composable
fun AdminProductFormDialog(
    initialProduct: Product?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: String,
        description: String,
        price: Long,
        mrp: Long,
        stockCount: Long,
        inStock: Boolean,
        condition: String,
        warranty: String,
        rating: Double,
        ratingCount: Long,
        imageUrls: List<String>,
        freeDelivery: Boolean
    ) -> Unit
) {
    var title by remember { mutableStateOf(initialProduct?.title.orEmpty()) }
    var category by remember { mutableStateOf(initialProduct?.category ?: "Smartphones") }
    var description by remember { mutableStateOf(initialProduct?.description.orEmpty()) }
    var priceText by remember { mutableStateOf(initialProduct?.price?.toString().orEmpty()) }
    var mrpText by remember { mutableStateOf(initialProduct?.mrp?.toString().orEmpty()) }
    var stockText by remember { mutableStateOf((initialProduct?.stockCount ?: 5L).toString()) }
    var inStock by remember { mutableStateOf(initialProduct?.inStock ?: true) }
    var condition by remember { mutableStateOf(initialProduct?.condition ?: "Refurbished - Superb") }
    var warranty by remember { mutableStateOf(initialProduct?.warranty ?: "6 Months Store Warranty") }
    var ratingText by remember { mutableStateOf((initialProduct?.rating ?: 4.4).toString()) }
    var imageUrlsText by remember {
        mutableStateOf(
            initialProduct?.imageUrls?.joinToString("\n").orEmpty()
                .ifBlank { "drawable:img_prod_smartphone" }
        )
    }
    var freeDelivery by remember { mutableStateOf(initialProduct?.freeDelivery ?: true) }
    var formError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = NkWhite,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NkBlush)
                        .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (initialProduct == null) "Add New Product" else "Edit Product",
                        style = MaterialTheme.typography.titleLarge,
                        color = NkInk
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = NkInk)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; formError = null },
                        label = { Text("Product Title *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_prod_title_input")
                    )

                    Text("Category", style = MaterialTheme.typography.labelMedium, color = NkMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PRODUCT_WRITE_CATEGORIES) { cat ->
                            FilterChip(
                                selected = cat == category,
                                onClick = { category = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NkMagenta,
                                    selectedLabelColor = NkWhite
                                )
                            )
                        }
                    }

                    Text("Condition", style = MaterialTheme.typography.labelMedium, color = NkMuted)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PRODUCT_CONDITIONS) { cond ->
                            FilterChip(
                                selected = cond == condition,
                                onClick = { condition = cond },
                                label = { Text(cond) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NkMagenta,
                                    selectedLabelColor = NkWhite
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter { c -> c.isDigit() }; formError = null },
                            label = { Text("Selling ₹ *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("admin_prod_price_input")
                        )
                        OutlinedTextField(
                            value = mrpText,
                            onValueChange = { mrpText = it.filter { c -> c.isDigit() }; formError = null },
                            label = { Text("MRP ₹ *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("admin_prod_mrp_input")
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = stockText,
                            onValueChange = { stockText = it.filter { c -> c.isDigit() }; formError = null },
                            label = { Text("Stock Count") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ratingText,
                            onValueChange = { ratingText = it },
                            label = { Text("Rating (0-5)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = warranty,
                        onValueChange = { warranty = it },
                        label = { Text("Warranty Label") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Full Description") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        "Image URLs (one per line, up to 8) or tap a studio preset:",
                        style = MaterialTheme.typography.labelMedium,
                        color = NkMuted
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(BUNDLED_IMAGE_PRESETS) { (label, token) ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NkBlush,
                                border = BorderStroke(1.dp, NkBorder),
                                onClick = {
                                    val lines = imageUrlsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
                                    if (!lines.contains(token) && lines.size < 8) {
                                        lines.add(token)
                                        imageUrlsText = lines.joinToString("\n")
                                    }
                                }
                            ) {
                                Text(
                                    text = "+ $label",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = NkMagenta,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = imageUrlsText,
                        onValueChange = { imageUrlsText = it },
                        label = { Text("https://... or drawable:...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("In Stock", style = MaterialTheme.typography.bodyMedium, color = NkInk)
                        Switch(
                            checked = inStock,
                            onCheckedChange = { inStock = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = NkMagenta)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Free Delivery Badge", style = MaterialTheme.typography.bodyMedium, color = NkInk)
                        Switch(
                            checked = freeDelivery,
                            onCheckedChange = { freeDelivery = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = NkMagenta)
                        )
                    }

                    if (!formError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = NkRedBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formError.orEmpty(),
                                color = NkRed,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = {
                            val price = priceText.toLongOrNull() ?: 0L
                            val mrp = mrpText.toLongOrNull() ?: price
                            val stock = stockText.toLongOrNull() ?: 0L
                            val rating = (ratingText.toDoubleOrNull() ?: 4.3).coerceIn(0.0, 5.0)
                            val images = imageUrlsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(8)

                            formError = when {
                                title.trim().length < 2 -> "Title must be at least 2 characters."
                                price <= 0L -> "Enter a valid selling price in ₹."
                                mrp < price -> "MRP must be greater than or equal to selling price."
                                else -> null
                            }

                            if (formError == null) {
                                onSave(
                                    title.trim(),
                                    category,
                                    description.trim(),
                                    price,
                                    mrp,
                                    stock,
                                    inStock,
                                    condition,
                                    warranty.trim(),
                                    rating,
                                    initialProduct?.ratingCount ?: 12L,
                                    images,
                                    freeDelivery
                                )
                            }
                        },
                        enabled = !busy,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NkMagenta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_save_product_button")
                    ) {
                        if (busy) {
                            CircularProgressIndicator(color = NkWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text(if (initialProduct == null) "Save Product" else "Update Product")
                        }
                    }
                }
            }
        }
    }
}
