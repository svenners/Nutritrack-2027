package com.nutritrack.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.compose.material.icons.filled.AddToHomeScreen
import com.nutritrack.app.MainActivity
import com.nutritrack.app.R
import com.nutritrack.app.data.GeminiLabelVisionService
import com.nutritrack.app.data.GroceryReceipt
import com.nutritrack.app.data.ItemPriceHistory
import com.nutritrack.app.data.PriceHistoryAnalyzer
import com.nutritrack.app.data.PriceHistorySort
import com.nutritrack.app.data.ReceiptScannerAndSheetsService
import com.nutritrack.app.ui.theme.OnPrimaryFixedDark
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.SecondaryAmber
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private enum class ReceiptSortOption {
    DATE_DESC,
    DATE_ASC,
    STORE_ASC
}

@Composable
fun ReceiptTrackingScreen(
    receipts: List<GroceryReceipt>,
    spreadsheetId: String,
    webhookUrl: String,
    driveFolderId: String = ReceiptScannerAndSheetsService.DEFAULT_DRIVE_FOLDER_ID,
    autoLaunchReceiptScan: Boolean = false,
    onAutoLaunchReceiptScanConsumed: () -> Unit = {},
    onAddReceipt: (GroceryReceipt) -> Unit,
    onMarkReceiptSynced: (String, String) -> Unit,
    onDeleteReceipt: (String) -> Unit,
    onMergeImportedReceipts: (List<GroceryReceipt>) -> Int = { 0 },
    onUpdateSheetConfig: (spreadsheetId: String, webhookUrl: String, driveFolderId: String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isScanning by remember { mutableStateOf(false) }
    var isSyncingId by remember { mutableStateOf<String?>(null) }
    var isImportingHistory by remember { mutableStateOf(false) }
    var draftReceipt by remember { mutableStateOf<GroceryReceipt?>(null) }
    var draftReceiptBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showSheetSetupDialog by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableStateOf(0) } // 0 = Receipts, 1 = Price History
    var selectedCurrencyFilter by remember { mutableStateOf("ALL") }
    var selectedStoreFilter by remember { mutableStateOf("ALL") }
    var receiptSort by remember { mutableStateOf(ReceiptSortOption.DATE_DESC) }
    var priceSearchQuery by remember { mutableStateOf("") }
    var priceSort by remember { mutableStateOf(PriceHistorySort.RECENT) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(3000)
            toastMessage = null
        }
    }

    fun processReceiptUri(uri: Uri) {
        if (!GeminiLabelVisionService.isConfigured) {
            toastMessage = "Add your Gemini API key in Settings to scan receipts with AI."
            return
        }
        coroutineScope.launch {
            isScanning = true
            toastMessage = "Scanning receipt with Gemini 3.8 Flash..."
            val bitmap = decodeReceiptBitmap(context, uri)
            if (bitmap != null) {
                val parsed = ReceiptScannerAndSheetsService.scanReceiptWithGemini(bitmap)
                if (parsed != null) {
                    draftReceipt = parsed
                    draftReceiptBitmap = bitmap
                    toastMessage = "Parsed ${parsed.items.size} items from ${parsed.store}!"
                } else {
                    toastMessage = "Could not read receipt. Try a clearer, well-lit photo."
                }
            } else {
                toastMessage = "Could not load receipt photo."
            }
            isScanning = false
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) processReceiptUri(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            processReceiptUri(uri)
        }
    }

    fun launchCameraCapture() {
        try {
            val dir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val photoFile = File(dir, "receipt_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            toastMessage = "Could not open camera: ${e.localizedMessage ?: "error"}"
        }
    }

    LaunchedEffect(autoLaunchReceiptScan) {
        if (autoLaunchReceiptScan) {
            onAutoLaunchReceiptScanConsumed()
            launchCameraCapture()
        }
    }

    fun pinReceiptScannerShortcut() {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            toastMessage = "Long-press the NutriTrack app icon to drag 'Scan Receipt' to your home screen."
            return
        }
        val shortcutIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_SCAN_RECEIPT
        }
        val shortcut = ShortcutInfoCompat.Builder(context, "pin_scan_receipt")
            .setShortLabel("Scan Receipt")
            .setLongLabel("Scan Grocery Receipt")
            .setIcon(IconCompat.createWithResource(context, R.mipmap.ic_launcher_round))
            .setIntent(shortcutIntent)
            .build()
        val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
        toastMessage = if (requested) {
            "Confirm on your home screen to pin the 'Scan Receipt' shortcut."
        } else {
            "Long-press the NutriTrack icon to drag 'Scan Receipt' to your home screen."
        }
    }

    val activeDriveFolderId = driveFolderId.ifBlank { ReceiptScannerAndSheetsService.DEFAULT_DRIVE_FOLDER_ID }

    fun syncReceipt(receipt: GroceryReceipt) {
        if (webhookUrl.isBlank()) {
            showSheetSetupDialog = true
            toastMessage = "Add your Google Sheets Web App URL to sync directly."
            return
        }
        coroutineScope.launch {
            isSyncingId = receipt.id
            val result = ReceiptScannerAndSheetsService.appendReceiptToGoogleSheet(
                webhookUrl = webhookUrl,
                spreadsheetId = spreadsheetId,
                receipt = receipt,
                driveFolderId = activeDriveFolderId
            )
            isSyncingId = null
            result.onSuccess { syncRes ->
                onMarkReceiptSynced(receipt.id, syncRes.driveFileUrl)
                toastMessage = syncRes.message
            }.onFailure { err ->
                toastMessage = "Sync failed: ${err.localizedMessage ?: "check Web App URL"}"
            }
        }
    }

    fun importHistoryFromSheet() {
        if (webhookUrl.isBlank()) {
            showSheetSetupDialog = true
            toastMessage = "Add your Google Sheets Web App URL to import history."
            return
        }
        coroutineScope.launch {
            isImportingHistory = true
            val result = ReceiptScannerAndSheetsService.fetchHistoryFromGoogleSheet(
                webhookUrl = webhookUrl,
                spreadsheetId = spreadsheetId
            )
            isImportingHistory = false
            result.onSuccess { imported ->
                val added = onMergeImportedReceipts(imported)
                toastMessage = when {
                    imported.isEmpty() -> "No rows found in 'Itemized Purchases' yet."
                    added > 0 -> "Imported $added historical receipt${if (added == 1) "" else "s"} from Google Sheet!"
                    else -> "Already up to date (all ${imported.size} Sheet receipts imported)."
                }
            }.onFailure { err ->
                toastMessage = err.localizedMessage ?: "Could not import history from Sheet."
            }
        }
    }

    val activeSpreadsheetId = spreadsheetId.ifBlank { ReceiptScannerAndSheetsService.DEFAULT_SPREADSHEET_ID }
    val brlReceipts = remember(receipts) { receipts.filter { it.currency.equals("BRL", true) } }
    val eurReceipts = remember(receipts) { receipts.filter { it.currency.equals("EUR", true) } }
    val totalBrlNet = remember(brlReceipts) { brlReceipts.sumOf { it.netPaid } }
    val totalBrlDisc = remember(brlReceipts) { brlReceipts.sumOf { it.discounts } }
    val totalEurNet = remember(eurReceipts) { eurReceipts.sumOf { it.netPaid } }
    val totalEurDisc = remember(eurReceipts) { eurReceipts.sumOf { it.discounts } }

    val currencyFilteredReceipts = remember(receipts, selectedCurrencyFilter) {
        if (selectedCurrencyFilter == "ALL") receipts
        else receipts.filter { it.currency.equals(selectedCurrencyFilter, true) }
    }

    val availableStores = remember(currencyFilteredReceipts) {
        currencyFilteredReceipts
            .map { it.shortStore.ifBlank { it.store }.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sortedBy { it.lowercase(Locale.US) }
    }

    val activeStoreFilter = if (selectedStoreFilter == "ALL" || selectedStoreFilter in availableStores) {
        selectedStoreFilter
    } else {
        "ALL"
    }

    val filteredReceipts = remember(currencyFilteredReceipts, activeStoreFilter, receiptSort) {
        val byStore = if (activeStoreFilter == "ALL") {
            currencyFilteredReceipts
        } else {
            currencyFilteredReceipts.filter {
                it.shortStore.ifBlank { it.store }.trim().equals(activeStoreFilter, ignoreCase = true)
            }
        }
        when (receiptSort) {
            ReceiptSortOption.DATE_DESC -> byStore.sortedWith(
                compareByDescending<GroceryReceipt> {
                    ReceiptScannerAndSheetsService.parseReceiptDateEpochDay(it.dateIso) ?: Long.MIN_VALUE
                }.thenByDescending { it.id }
            )
            ReceiptSortOption.DATE_ASC -> byStore.sortedWith(
                compareBy<GroceryReceipt> {
                    ReceiptScannerAndSheetsService.parseReceiptDateEpochDay(it.dateIso) ?: Long.MAX_VALUE
                }.thenBy { it.id }
            )
            ReceiptSortOption.STORE_ASC -> byStore.sortedWith(
                compareBy<GroceryReceipt> { it.shortStore.ifBlank { it.store }.trim().lowercase(Locale.US) }
                    .thenByDescending {
                        ReceiptScannerAndSheetsService.parseReceiptDateEpochDay(it.dateIso) ?: Long.MIN_VALUE
                    }
            )
        }
    }

    val allPriceHistories = remember(receipts) {
        PriceHistoryAnalyzer.buildHistories(receipts = receipts)
    }
    val filteredPriceHistories = remember(receipts, selectedCurrencyFilter, priceSearchQuery, priceSort) {
        PriceHistoryAnalyzer.buildHistories(
            receipts = receipts,
            currencyFilter = selectedCurrencyFilter,
            query = priceSearchQuery,
            sort = priceSort
        )
    }

    val categoryBreakdown = remember(filteredReceipts) {
        val map = mutableMapOf<String, Double>()
        filteredReceipts.forEach { rcpt ->
            rcpt.items.forEach { item ->
                map[item.category] = (map[item.category] ?: 0.0) + item.netTotal
            }
        }
        map.entries.sortedByDescending { it.value }.take(6)
    }
    val breakdownTotal = remember(categoryBreakdown) { categoryBreakdown.sumOf { it.value }.coerceAtLeast(0.01) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Scan Receipt & Spreadsheet Controls Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = PrimaryFixedMint
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = OnPrimaryFixedDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Grocery Spending Tracker",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (webhookUrl.isNotBlank()) {
                                            "Google Sheet connected • ${receipts.size} receipts"
                                        } else {
                                            "Scan receipts with Gemini AI • Tap gear for 1-tap Sheet sync"
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { pinReceiptScannerShortcut() }) {
                                Icon(
                                    imageVector = Icons.Default.AddToHomeScreen,
                                    contentDescription = "Pin Scan Receipt Shortcut to Home Screen",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { showSheetSetupDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Configure Google Sheet Sync",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { launchCameraCapture() },
                                enabled = !isScanning,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan Receipt", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                enabled = !isScanning,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("From Gallery", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val url = "https://docs.google.com/spreadsheets/d/$activeSpreadsheetId/edit"
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                } catch (_: Exception) {
                                    toastMessage = "Could not open Google Sheets."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Grocery Spending Tracker Sheet", fontSize = 12.sp)
                        }
                    }
                }
            }

            // 1b. Section Toggle: Receipts vs Price History
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            0 to "Receipts (${receipts.size})",
                            1 to "Price History (${allPriceHistories.size})"
                        ).forEach { (idx, label) ->
                            val active = selectedSection == idx
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedSection = idx },
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainer,
                                shadowElevation = if (active) 1.dp else 0.dp
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedSection == 0) {
                // 2. Spending Summary & Category Breakdown Card (mirrors Category & Monthly Summary tab)
                if (receipts.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Spending Summary",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("ALL", "BRL", "EUR").forEach { cur ->
                                            val selected = selectedCurrencyFilter == cur
                                            Surface(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable { selectedCurrencyFilter = cur },
                                                shape = CircleShape,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
                                            ) {
                                                Text(
                                                    text = cur,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (selectedCurrencyFilter == "ALL" || selectedCurrencyFilter == "BRL") {
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("BRL Net Paid", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(
                                                    text = ReceiptScannerAndSheetsService.formatCurrency(totalBrlNet, "BRL"),
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "Saved ${ReceiptScannerAndSheetsService.formatCurrency(totalBrlDisc, "BRL")}",
                                                    fontSize = 10.sp,
                                                    color = SecondaryAmber
                                                )
                                            }
                                        }
                                    }
                                    if (selectedCurrencyFilter == "ALL" || selectedCurrencyFilter == "EUR") {
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Text("EUR Net Paid", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(
                                                    text = ReceiptScannerAndSheetsService.formatCurrency(totalEurNet, "EUR"),
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "Saved ${ReceiptScannerAndSheetsService.formatCurrency(totalEurDisc, "EUR")}",
                                                    fontSize = 10.sp,
                                                    color = SecondaryAmber
                                                )
                                            }
                                        }
                                    }
                                }

                                if (categoryBreakdown.isNotEmpty() && selectedCurrencyFilter != "ALL") {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        categoryBreakdown.forEach { (cat, total) ->
                                            val frac = (total / breakdownTotal).toFloat().coerceIn(0f, 1f)
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                                    Text(
                                                        ReceiptScannerAndSheetsService.formatCurrency(total, selectedCurrencyFilter),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { frac },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(5.dp)
                                                        .clip(CircleShape)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2b. Sort & Filter by Store Card
                if (currencyFilteredReceipts.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sort:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    listOf(
                                        ReceiptSortOption.DATE_DESC to "Date (Newest)",
                                        ReceiptSortOption.DATE_ASC to "Date (Oldest)",
                                        ReceiptSortOption.STORE_ASC to "Store (A–Z)"
                                    ).forEach { (option, label) ->
                                        val selected = receiptSort == option
                                        Surface(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { receiptSort = option },
                                            shape = CircleShape,
                                            color = if (selected) PrimaryFixedMint else MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Text(
                                                text = label,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                fontSize = 11.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) OnPrimaryFixedDark else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                if (availableStores.isNotEmpty()) {
                                    var storeDropdownExpanded by remember { mutableStateOf(false) }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Store:",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Box(modifier = Modifier.weight(1f)) {
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { storeDropdownExpanded = true },
                                                shape = RoundedCornerShape(10.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerLow
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = if (activeStoreFilter == "ALL") "All Stores (${availableStores.size})" else activeStoreFilter,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (activeStoreFilter == "ALL") MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(
                                                        imageVector = if (storeDropdownExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                        contentDescription = "Select store",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            DropdownMenu(
                                                expanded = storeDropdownExpanded,
                                                onDismissRequest = { storeDropdownExpanded = false }
                                            ) {
                                                (listOf("ALL") + availableStores).forEach { storeOption ->
                                                    val selected = activeStoreFilter == storeOption
                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                text = if (storeOption == "ALL") "All Stores" else storeOption,
                                                                fontSize = 13.sp,
                                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                            )
                                                        },
                                                        trailingIcon = if (selected) {
                                                            {
                                                                Icon(
                                                                    imageVector = Icons.Default.CheckCircle,
                                                                    contentDescription = null,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                            }
                                                        } else null,
                                                        onClick = {
                                                            selectedStoreFilter = storeOption
                                                            storeDropdownExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Receipt History List
                if (filteredReceipts.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    text = "No Receipts Logged Yet",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Tap Scan Receipt or From Gallery to parse Zona Sul, Continente, Pingo Doce, or any grocery receipt straight into your Grocery Spending Tracker format.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredReceipts, key = { it.id }) { receipt ->
                        ReceiptCard(
                            receipt = receipt,
                            isSyncing = isSyncingId == receipt.id,
                            onSyncToSheet = { syncReceipt(receipt) },
                            onCopyTsv = {
                                val tsv = ReceiptScannerAndSheetsService.formatReceiptAsTsv(receipt)
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Receipt Rows", tsv))
                                toastMessage = "Copied TSV rows for Receipts Log & Itemized Purchases!"
                            },
                            onDelete = { onDeleteReceipt(receipt.id) }
                        )
                    }
                }
            } else {
                // PRICE HISTORY VIEW
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = priceSearchQuery,
                                onValueChange = { priceSearchQuery = it },
                                placeholder = { Text("Search item, store, or category...", fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                trailingIcon = {
                                    if (priceSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { priceSearchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("ALL", "BRL", "EUR").forEach { cur ->
                                        val selected = selectedCurrencyFilter == cur
                                        Surface(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { selectedCurrencyFilter = cur },
                                            shape = CircleShape,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer
                                        ) {
                                            Text(
                                                text = cur,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { importHistoryFromSheet() },
                                    enabled = !isImportingHistory,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    if (isImportingHistory) {
                                        CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(if (isImportingHistory) "Importing..." else "Import Sheet", fontSize = 11.sp)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    PriceHistorySort.RECENT to "Recent",
                                    PriceHistorySort.PRICE_CHANGE to "Price Δ",
                                    PriceHistorySort.MOST_BOUGHT to "Most Bought",
                                    PriceHistorySort.ALPHABETICAL to "A–Z"
                                ).forEach { (sortOption, label) ->
                                    val selected = priceSort == sortOption
                                    Surface(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable { priceSort = sortOption },
                                        shape = CircleShape,
                                        color = if (selected) PrimaryFixedMint else MaterialTheme.colorScheme.surfaceContainerLow
                                    ) {
                                        Text(
                                            text = label,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) OnPrimaryFixedDark else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (filteredPriceHistories.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (allPriceHistories.isEmpty()) "No Price History Yet" else "No Matching Items",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (allPriceHistories.isEmpty()) {
                                        "Scan a receipt or tap 'Import Sheet' to pull your past Itemized Purchases from Google Sheets."
                                    } else {
                                        "Try clearing your search or switching the currency filter."
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredPriceHistories, key = { it.key }) { history ->
                        PriceHistoryCard(history = history)
                    }
                }
            }
        }

        // Scanning progress overlay
        if (isScanning) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Reading receipt with Gemini 3.8 Flash...", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Toast Banner
        toastMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.inverseSurface,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.inverseOnSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }

    // Review & Save Scanned Receipt Dialog
    draftReceipt?.let { parsed ->
        ReviewReceiptDialog(
            initialReceipt = parsed,
            hasWebhook = webhookUrl.isNotBlank(),
            onDismiss = {
                draftReceipt = null
                draftReceiptBitmap = null
            },
            onSave = { acceptedReceipt, syncNow ->
                val bmp = draftReceiptBitmap
                val savedPath = if (bmp != null) {
                    ReceiptScannerAndSheetsService.saveReceiptBitmapLocally(context, acceptedReceipt.id, bmp)
                } else {
                    acceptedReceipt.localImagePath
                }
                val finalReceipt = acceptedReceipt.copy(localImagePath = savedPath)
                onAddReceipt(finalReceipt)
                draftReceipt = null
                draftReceiptBitmap = null
                if (syncNow && webhookUrl.isNotBlank()) {
                    syncReceipt(finalReceipt)
                } else {
                    toastMessage = "Saved ${finalReceipt.store} (${finalReceipt.items.size} items)!"
                }
            }
        )
    }

    // Google Sheet Sync Setup Dialog
    if (showSheetSetupDialog) {
        SheetSyncSetupDialog(
            initialSpreadsheetId = activeSpreadsheetId,
            initialWebhookUrl = webhookUrl,
            initialDriveFolderId = activeDriveFolderId,
            onDismiss = { showSheetSetupDialog = false },
            onCopyScript = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Apps Script", ReceiptScannerAndSheetsService.APPS_SCRIPT_TEMPLATE))
                toastMessage = "Copied Apps Script! Paste it in Google Sheets -> Extensions -> Apps Script."
            },
            onSave = { newId, newUrl, newDriveFolderId ->
                onUpdateSheetConfig(newId.trim(), newUrl.trim(), newDriveFolderId.trim())
                showSheetSetupDialog = false
                toastMessage = "Saved Google Sheet & Groceries Drive settings!"
            }
        )
    }
}

@Composable
private fun ReceiptCard(
    receipt: GroceryReceipt,
    isSyncing: Boolean,
    onSyncToSheet: () -> Unit,
    onCopyTsv: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember(receipt.id) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = receipt.store,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${receipt.dateIso} • ${receipt.items.size} items • ${receipt.paymentMethod}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = ReceiptScannerAndSheetsService.formatCurrency(receipt.netPaid, receipt.currency),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (receipt.discounts > 0.0) {
                            Text(
                                text = "-${ReceiptScannerAndSheetsService.formatCurrency(receipt.discounts, receipt.currency)}",
                                fontSize = 10.sp,
                                color = SecondaryAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (receipt.syncedToSheet) PrimaryFixedMint.copy(alpha = 0.35f) else SecondaryFixedPeach.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (receipt.syncedToSheet) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(12.dp), tint = OnPrimaryFixedDark)
                        }
                        Text(
                            text = if (receipt.syncedToSheet) "Synced to Sheet" else "Local Only",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (receipt.syncedToSheet) OnPrimaryFixedDark else SecondaryAmber
                        )
                    }
                }
                if (receipt.driveFileUrl.isNotBlank()) {
                    val cardContext = LocalContext.current
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                runCatching {
                                    cardContext.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(receipt.driveFileUrl)))
                                }
                            },
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(11.dp),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Drive Photo",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
                if (receipt.location.isNotBlank()) {
                    Text(
                        text = receipt.location,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)
                    receipt.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = item.itemName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.quantity} ${item.unit} • ${item.category} (${item.receiptDescription})",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = ReceiptScannerAndSheetsService.formatCurrency(item.netTotal, receipt.currency),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSyncToSheet,
                            enabled = !isSyncing,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(15.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (receipt.syncedToSheet) "Re-Sync Sheet" else "Sync to Sheet", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = onCopyTsv,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy TSV", modifier = Modifier.size(15.dp))
                        }
                        OutlinedButton(
                            onClick = onDelete,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete receipt", modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewReceiptDialog(
    initialReceipt: GroceryReceipt,
    hasWebhook: Boolean,
    onDismiss: () -> Unit,
    onSave: (GroceryReceipt, Boolean) -> Unit
) {
    var store by remember { mutableStateOf(initialReceipt.store) }
    var location by remember { mutableStateOf(initialReceipt.location) }
    var dateIso by remember { mutableStateOf(initialReceipt.dateIso) }
    var currency by remember { mutableStateOf(initialReceipt.currency) }
    var netPaidText by remember { mutableStateOf(String.format(java.util.Locale.US, "%.2f", initialReceipt.netPaid)) }
    var discountsText by remember { mutableStateOf(String.format(java.util.Locale.US, "%.2f", initialReceipt.discounts)) }
    var paymentMethod by remember { mutableStateOf(initialReceipt.paymentMethod) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review Scanned Receipt", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = store,
                    onValueChange = { store = it },
                    label = { Text("Store") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateIso,
                        onValueChange = { dateIso = it },
                        label = { Text("Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it.uppercase() },
                        label = { Text("Currency") },
                        singleLine = true,
                        modifier = Modifier.width(96.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = netPaidText,
                        onValueChange = { netPaidText = it },
                        label = { Text("Net Paid") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountsText,
                        onValueChange = { discountsText = it },
                        label = { Text("Discounts") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = paymentMethod,
                    onValueChange = { paymentMethod = it },
                    label = { Text("Payment Method") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Extracted ${initialReceipt.items.size} line items:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                initialReceipt.items.take(8).forEach { item ->
                    Text(
                        text = "• ${item.itemName} (${item.category}) — ${ReceiptScannerAndSheetsService.formatCurrency(item.netTotal, currency)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (initialReceipt.items.size > 8) {
                    Text(
                        text = "+ ${initialReceipt.items.size - 8} more items",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val net = netPaidText.toDoubleOrNull() ?: initialReceipt.netPaid
                    val disc = discountsText.toDoubleOrNull() ?: initialReceipt.discounts
                    val updated = initialReceipt.copy(
                        store = store.trim().ifBlank { initialReceipt.store },
                        location = location.trim(),
                        dateIso = dateIso.trim().ifBlank { initialReceipt.dateIso },
                        currency = currency.trim().ifBlank { "BRL" },
                        netPaid = net,
                        discounts = disc,
                        grossSubtotal = net + disc,
                        paymentMethod = paymentMethod.trim().ifBlank { "Card" }
                    )
                    onSave(updated, hasWebhook)
                }
            ) {
                Text(if (hasWebhook) "Save & Sync Sheet" else "Save Receipt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun SheetSyncSetupDialog(
    initialSpreadsheetId: String,
    initialWebhookUrl: String,
    initialDriveFolderId: String,
    onDismiss: () -> Unit,
    onCopyScript: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var sheetId by remember { mutableStateOf(initialSpreadsheetId) }
    var webhook by remember { mutableStateOf(initialWebhookUrl) }
    var driveFolder by remember { mutableStateOf(initialDriveFolderId) }
    var isTesting by remember { mutableStateOf(false) }
    var testResultText by remember { mutableStateOf<String?>(null) }
    var testResultSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Google Sheets & Drive Sync", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pre-linked to your Grocery Spending Tracker sheet and Groceries Drive folder. To enable 1-tap row appending & automatic receipt photo saving:\n1. Tap 'Copy Apps Script' below.\n2. Open your Sheet -> Extensions -> Apps Script, paste & Deploy -> Manage deployments -> Edit -> New version (approve Drive access if prompted).\n3. Paste your /exec URL below and tap Test Connection.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onCopyScript,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Apps Script", fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = sheetId,
                    onValueChange = { sheetId = it },
                    label = { Text("Spreadsheet ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = driveFolder,
                    onValueChange = { driveFolder = it },
                    label = { Text("Groceries Drive Folder ID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = webhook,
                    onValueChange = {
                        webhook = it
                        testResultText = null
                    },
                    label = { Text("Apps Script Web App URL") },
                    placeholder = { Text("https://script.google.com/macros/s/.../exec", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isTesting = true
                            testResultText = null
                            val normalized = ReceiptScannerAndSheetsService.normalizeAppsScriptUrl(webhook)
                            webhook = normalized
                            val res = ReceiptScannerAndSheetsService.testAppsScriptConnection(normalized)
                            testResultSuccess = res.isSuccess
                            testResultText = res.getOrElse { it.message ?: "Connection failed" }
                            isTesting = false
                        }
                    },
                    enabled = !isTesting && webhook.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Testing...", fontSize = 12.sp)
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Connection", fontSize = 12.sp)
                    }
                }
                testResultText?.let { msg ->
                    Text(
                        text = msg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (testResultSuccess) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val normalized = ReceiptScannerAndSheetsService.normalizeAppsScriptUrl(webhook)
                    onSave(sheetId.trim(), normalized, driveFolder.trim())
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun PriceHistoryCard(history: ItemPriceHistory) {
    var expanded by remember(history.key) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = history.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${history.category} • ${history.purchaseCount} ${if (history.purchaseCount == 1) "entry" else "entries"} • /${history.primaryUnit}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${ReceiptScannerAndSheetsService.formatCurrency(history.latestPrice, history.currency)}/${history.primaryUnit}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        history.percentChange?.let { pct ->
                            val isUp = pct > 0.05
                            val isDown = pct < -0.05
                            val badgeBg = when {
                                isUp -> MaterialTheme.colorScheme.errorContainer
                                isDown -> PrimaryFixedMint.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.surfaceContainer
                            }
                            val badgeFg = when {
                                isUp -> MaterialTheme.colorScheme.onErrorContainer
                                isDown -> OnPrimaryFixedDark
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            val arrow = when {
                                isUp -> "↑"
                                isDown -> "↓"
                                else -> "→"
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                                Text(
                                    text = String.format(Locale.US, "%s %.1f%%", arrow, kotlin.math.abs(pct)),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeFg
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Compact Low / Avg / High + Best Store strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Low ${ReceiptScannerAndSheetsService.formatCurrency(history.minPrice, history.currency)} • Avg ${ReceiptScannerAndSheetsService.formatCurrency(history.avgPrice, history.currency)} • High ${ReceiptScannerAndSheetsService.formatCurrency(history.maxPrice, history.currency)}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                history.cheapestStore?.let { best ->
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = PrimaryFixedMint.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = "Best: $best",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OnPrimaryFixedDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)

                    // Visual trend sparkline when there are 2+ data points
                    if (history.entries.size >= 2) {
                        val chronological = remember(history.entries) { history.entries.reversed() }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Price Trend (${chronological.first().dateIso} → ${chronological.last().dateIso})",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${history.entries.size} points",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            PriceSparkline(
                                prices = chronological.map { it.unitPrice },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                            )
                        }
                    }

                    // Per-store comparison when bought at 2+ stores
                    if (history.storeBreakdown.size >= 2) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Store Comparison (avg unit price)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            history.storeBreakdown.forEachIndexed { idx, stats ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${if (idx == 0) "★ " else ""}${stats.store} (${stats.purchaseCount}×)",
                                        fontSize = 11.sp,
                                        fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                                        color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "Avg ${ReceiptScannerAndSheetsService.formatCurrency(stats.avgPrice, history.currency)} • Last ${ReceiptScannerAndSheetsService.formatCurrency(stats.latestPrice, history.currency)}",
                                        fontSize = 11.sp,
                                        fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Full chronological purchase log (newest first)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Purchase History",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        history.entries.forEach { pt ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "${pt.dateIso} • ${pt.store}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${pt.quantity} ${pt.unit} • Paid ${ReceiptScannerAndSheetsService.formatCurrency(pt.netTotal, pt.currency)}" +
                                            if (pt.discount > 0.0) " (saved ${ReceiptScannerAndSheetsService.formatCurrency(pt.discount, pt.currency)})" else "",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${ReceiptScannerAndSheetsService.formatCurrency(pt.unitPrice, pt.currency)}/${pt.unit}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceSparkline(
    prices: List<Double>,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val dotColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val bgColor = MaterialTheme.colorScheme.surfaceContainerLow

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            if (prices.size < 2) return@Canvas
            val minVal = prices.min()
            val maxVal = prices.max()
            val span = (maxVal - minVal).takeIf { it > 0.0001 } ?: 1.0

            // Subtle horizontal guide lines
            drawLine(
                color = gridColor,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(0f, size.height),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx()
            )

            val stepX = size.width / (prices.size - 1).coerceAtLeast(1)
            val points = prices.mapIndexed { idx, price ->
                val x = idx * stepX
                val normY = if (maxVal - minVal <= 0.0001) 0.5f else ((price - minVal) / span).toFloat()
                val y = size.height * (1f - normY)
                Offset(x, y)
            }

            val path = Path().apply {
                points.forEachIndexed { idx, pt ->
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
            }

            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(
                    width = 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            points.forEach { pt ->
                drawCircle(
                    color = dotColor,
                    radius = 3.5.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun decodeReceiptBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (_: Exception) {
        null
    }
}
