package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CustomerOrder
import com.example.data.ORDER_STATUSES
import com.example.data.Product
import com.example.data.StoreSettings
import com.example.data.UiState
import com.example.data.performSignOut
import com.example.ui.AdminViewModel
import com.example.ui.components.ProductImage
import com.example.ui.components.formatInr
import com.example.ui.theme.NkAmber
import com.example.ui.theme.NkAmberBg
import com.example.ui.theme.NkBlush
import com.example.ui.theme.NkBlue
import com.example.ui.theme.NkBlueBg
import com.example.ui.theme.NkBorder
import com.example.ui.theme.NkGreen
import com.example.ui.theme.NkGreenBg
import com.example.ui.theme.NkInk
import com.example.ui.theme.NkMagenta
import com.example.ui.theme.NkMuted
import com.example.ui.theme.NkRed
import com.example.ui.theme.NkRedBg
import com.example.ui.theme.NkSurfaceAlt
import com.example.ui.theme.NkWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    ownerEmail: String,
    onBackToStore: () -> Unit,
    onSignedOut: () -> Unit
) {
    BackHandler(onBack = onBackToStore)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val ordersState by adminViewModel.ordersState.collectAsStateWithLifecycle()
    val productsState by adminViewModel.productsState.collectAsStateWithLifecycle()
    val settings by adminViewModel.settingsState.collectAsStateWithLifecycle()
    val busy by adminViewModel.busy.collectAsStateWithLifecycle()
    val message by adminViewModel.message.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showProductForm by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var deleteProductTarget by remember { mutableStateOf<Product?>(null) }
    var deleteOrderTarget by remember { mutableStateOf<CustomerOrder?>(null) }

    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message.orEmpty())
            adminViewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = NkSurfaceAlt,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.background(NkWhite)) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Owner Dashboard",
                                style = MaterialTheme.typography.titleLarge,
                                color = NkInk
                            )
                            Text(
                                text = ownerEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = NkGreen
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackToStore) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to storefront",
                                tint = NkInk
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                performSignOut(credentialManager, scope) {
                                    onSignedOut()
                                }
                            },
                            modifier = Modifier.testTag("admin_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Sign Out",
                                tint = NkRed
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = NkWhite)
                )

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = NkWhite,
                    contentColor = NkMagenta,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = NkMagenta
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Orders") },
                        icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Products") },
                        icon = { Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Settings") },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductForm = true
                    },
                    containerColor = NkMagenta,
                    contentColor = NkWhite,
                    modifier = Modifier.testTag("admin_add_product_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add product")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> AdminOrdersTab(
                    ordersState = ordersState,
                    onStatusChange = { orderId, status -> adminViewModel.updateOrderStatus(orderId, status) },
                    onDeleteClick = { deleteOrderTarget = it },
                    onCallClick = { phone ->
                        try {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                        } catch (_: Exception) { }
                    }
                )

                1 -> AdminProductsTab(
                    productsState = productsState,
                    busy = busy,
                    onToggleStock = { product, inStock -> adminViewModel.toggleStock(product, inStock) },
                    onEditClick = { product ->
                        editingProduct = product
                        showProductForm = true
                    },
                    onDeleteClick = { deleteProductTarget = it },
                    onSeedStarterClick = { adminViewModel.seedStarterCatalog() }
                )

                2 -> AdminSettingsTab(
                    settings = settings,
                    busy = busy,
                    onSave = { updated -> adminViewModel.saveSettings(updated) }
                )
            }
        }
    }

    if (showProductForm) {
        AdminProductFormDialog(
            initialProduct = editingProduct,
            busy = busy,
            onDismiss = { showProductForm = false },
            onSave = { title, cat, desc, price, mrp, stock, inStock, cond, warranty, rating, ratingCount, imgs, freeDel ->
                adminViewModel.saveProduct(
                    productId = editingProduct?.id,
                    title = title,
                    category = cat,
                    description = desc,
                    price = price,
                    mrp = mrp,
                    stockCount = stock,
                    inStock = inStock,
                    condition = cond,
                    warranty = warranty,
                    rating = rating,
                    ratingCount = ratingCount,
                    imageUrls = imgs,
                    freeDelivery = freeDel,
                    onSuccess = { showProductForm = false }
                )
            }
        )
    }

    deleteProductTarget?.let { product ->
        AlertDialog(
            onDismissRequest = { deleteProductTarget = null },
            title = { Text("Delete Product?") },
            text = { Text("Remove \"${product.title}\" permanently from the storefront?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.deleteProduct(product.id)
                        deleteProductTarget = null
                    }
                ) { Text("Delete", color = NkRed) }
            },
            dismissButton = {
                TextButton(onClick = { deleteProductTarget = null }) { Text("Cancel") }
            }
        )
    }

    deleteOrderTarget?.let { order ->
        AlertDialog(
            onDismissRequest = { deleteOrderTarget = null },
            title = { Text("Delete Order?") },
            text = { Text("Delete order ${order.orderNumber} for ${order.customerName}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        adminViewModel.deleteOrder(order.id)
                        deleteOrderTarget = null
                    }
                ) { Text("Delete", color = NkRed) }
            },
            dismissButton = {
                TextButton(onClick = { deleteOrderTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminOrdersTab(
    ordersState: UiState<List<CustomerOrder>>,
    onStatusChange: (orderId: String, status: String) -> Unit,
    onDeleteClick: (CustomerOrder) -> Unit,
    onCallClick: (String) -> Unit
) {
    when (ordersState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NkMagenta)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(ordersState.message, color = NkRed)
        }
        is UiState.Success -> {
            if (ordersState.data.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = NkMagenta.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No customer orders yet", style = MaterialTheme.typography.titleMedium, color = NkInk)
                        Text("New COD & Prepaid orders will appear here live.", style = MaterialTheme.typography.bodySmall, color = NkMuted)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(ordersState.data, key = { it.id }) { order ->
                        AdminOrderCard(
                            order = order,
                            onStatusChange = { newStatus -> onStatusChange(order.id, newStatus) },
                            onDeleteClick = { onDeleteClick(order) },
                            onCallClick = { onCallClick(order.phone) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: CustomerOrder,
    onStatusChange: (String) -> Unit,
    onDeleteClick: () -> Unit,
    onCallClick: () -> Unit
) {
    var statusMenuExpanded by remember { mutableStateOf(false) }

    val (badgeBg, badgeFg) = when (order.status) {
        "Confirmed" -> NkBlueBg to NkBlue
        "Shipped" -> NkBlush to NkMagenta
        "Delivered" -> NkGreenBg to NkGreen
        "Cancelled" -> NkRedBg to NkRed
        else -> NkAmberBg to NkAmber
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NkWhite,
        border = BorderStroke(1.dp, NkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(order.orderNumber, style = MaterialTheme.typography.titleSmall, color = NkInk)
                    Text(
                        text = "${order.paymentMode} • ${formatInr(order.totalAmount)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NkMagenta
                    )
                }

                Box {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(8.dp),
                        onClick = { statusMenuExpanded = true },
                        modifier = Modifier.testTag("order_status_dropdown_${order.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.status,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = badgeFg
                            )
                            Icon(
                                imageVector = Icons.Rounded.ArrowDropDown,
                                contentDescription = "Change order status",
                                tint = badgeFg,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = statusMenuExpanded,
                        onDismissRequest = { statusMenuExpanded = false }
                    ) {
                        ORDER_STATUSES.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st) },
                                onClick = {
                                    statusMenuExpanded = false
                                    if (st != order.status) onStatusChange(st)
                                }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = NkBorder)

            Text(
                text = "${order.customerName}  •  ${order.phone}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = NkInk
            )
            Text(
                text = "${order.address}, ${order.cityState} - ${order.pincode}",
                style = MaterialTheme.typography.bodySmall,
                color = NkMuted
            )

            Spacer(Modifier.height(2.dp))
            order.items.forEach { item ->
                Text(
                    text = "• ${item.title} ×${item.quantity} (${formatInr(item.price * item.quantity)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = NkInk
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCallClick) {
                    Icon(Icons.Rounded.Call, contentDescription = "Call customer", tint = NkGreen)
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete order", tint = NkMuted)
                }
            }
        }
    }
}

@Composable
private fun AdminProductsTab(
    productsState: UiState<List<Product>>,
    busy: Boolean,
    onToggleStock: (Product, Boolean) -> Unit,
    onEditClick: (Product) -> Unit,
    onDeleteClick: (Product) -> Unit,
    onSeedStarterClick: () -> Unit
) {
    when (productsState) {
        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = NkMagenta)
        }
        is UiState.Error -> Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(productsState.message, color = NkRed)
        }
        is UiState.Success -> {
            if (productsState.data.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = NkMagenta.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No products added yet", style = MaterialTheme.typography.titleMedium, color = NkInk)
                        Text("Tap + to add your own product, or quickly load 6 starter items.", style = MaterialTheme.typography.bodySmall, color = NkMuted)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onSeedStarterClick,
                            enabled = !busy,
                            colors = ButtonDefaults.buttonColors(containerColor = NkMagenta),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("admin_seed_catalog_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Load Starter Catalog (6 items)")
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(productsState.data, key = { it.id }) { product ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = NkWhite,
                            border = BorderStroke(1.dp, NkBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ProductImage(
                                    imageUrl = product.imageUrls.firstOrNull(),
                                    contentDescription = product.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(NkSurfaceAlt)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = product.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = NkInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatInr(product.price)} (MRP ${formatInr(product.mrp)}) • Stock: ${product.stockCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NkMuted
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (product.inStock) "In Stock" else "Out of Stock",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (product.inStock) NkGreen else NkRed
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Switch(
                                            checked = product.inStock,
                                            onCheckedChange = { onToggleStock(product, it) },
                                            colors = SwitchDefaults.colors(checkedTrackColor = NkGreen)
                                        )
                                    }
                                }
                                Column {
                                    IconButton(onClick = { onEditClick(product) }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit product", tint = NkMagenta)
                                    }
                                    IconButton(onClick = { onDeleteClick(product) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete product", tint = NkRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSettingsTab(
    settings: StoreSettings,
    busy: Boolean,
    onSave: (StoreSettings) -> Unit
) {
    var storeName by remember(settings.storeName) { mutableStateOf(settings.storeName) }
    var codCharge by remember(settings.codCharge) { mutableStateOf(settings.codCharge.toString()) }
    var freeCodAbove by remember(settings.freeCodAbove) { mutableStateOf(settings.freeCodAbove.toString()) }
    var deliveryFee by remember(settings.deliveryFee) { mutableStateOf(settings.deliveryFee.toString()) }
    var freeDeliveryAbove by remember(settings.freeDeliveryAbove) { mutableStateOf(settings.freeDeliveryAbove.toString()) }
    var announcement by remember(settings.announcementText) { mutableStateOf(settings.announcementText) }
    var whatsapp by remember(settings.whatsappNumber) { mutableStateOf(settings.whatsappNumber) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NkWhite,
            border = BorderStroke(1.dp, NkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Pricing & COD Controls",
                    style = MaterialTheme.typography.titleMedium,
                    color = NkInk
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = codCharge,
                        onValueChange = { codCharge = it.filter { c -> c.isDigit() } },
                        label = { Text("COD Charge (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("settings_cod_charge_input")
                    )
                    OutlinedTextField(
                        value = freeCodAbove,
                        onValueChange = { freeCodAbove = it.filter { c -> c.isDigit() } },
                        label = { Text("Free COD ≥ (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = deliveryFee,
                        onValueChange = { deliveryFee = it.filter { c -> c.isDigit() } },
                        label = { Text("Delivery Fee (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = freeDeliveryAbove,
                        onValueChange = { freeDeliveryAbove = it.filter { c -> c.isDigit() } },
                        label = { Text("Free Del. ≥ (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NkWhite,
            border = BorderStroke(1.dp, NkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Storefront Branding",
                    style = MaterialTheme.typography.titleMedium,
                    color = NkInk
                )
                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Store Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = announcement,
                    onValueChange = { announcement = it.take(180) },
                    label = { Text("Top Announcement Banner Text") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = whatsapp,
                    onValueChange = { whatsapp = it.filter { c -> c.isDigit() }.take(15) },
                    label = { Text("WhatsApp Order Number (e.g. 919876543210)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(
            onClick = {
                onSave(
                    StoreSettings(
                        codCharge = codCharge.toLongOrNull() ?: 0L,
                        freeCodAbove = freeCodAbove.toLongOrNull() ?: 0L,
                        deliveryFee = deliveryFee.toLongOrNull() ?: 0L,
                        freeDeliveryAbove = freeDeliveryAbove.toLongOrNull() ?: 0L,
                        announcementText = announcement.trim(),
                        whatsappNumber = whatsapp.trim(),
                        storeName = storeName.trim().ifBlank { "NK Communication" }
                    )
                )
            },
            enabled = !busy,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NkMagenta),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("settings_save_button")
        ) {
            if (busy) {
                CircularProgressIndicator(color = NkWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            } else {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Settings", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
