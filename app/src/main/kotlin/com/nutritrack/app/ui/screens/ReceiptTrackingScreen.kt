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
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.nutritrack.app.data.GeminiLabelVisionService
import com.nutritrack.app.data.GroceryReceipt
import com.nutritrack.app.data.ReceiptScannerAndSheetsService
import com.nutritrack.app.ui.theme.OnPrimaryFixedDark
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.SecondaryAmber
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ReceiptTrackingScreen(
    receipts: List<GroceryReceipt>,
    spreadsheetId: String,
    webhookUrl: String,
    onAddReceipt: (GroceryReceipt) -> Unit,
    onMarkReceiptSynced: (String) -> Unit,
    onDeleteReceipt: (String) -> Unit,
    onUpdateSheetConfig: (spreadsheetId: String, webhookUrl: String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isScanning by remember { mutableStateOf(false) }
    var isSyncingId by remember { mutableStateOf<String?>(null) }
    var draftReceipt by remember { mutableStateOf<GroceryReceipt?>(null) }
    var showSheetSetupDialog by remember { mutableStateOf(false) }
    var selectedCurrencyFilter by remember { mutableStateOf("ALL") }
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
                receipt = receipt
            )
            isSyncingId = null
            result.onSuccess { msg ->
                onMarkReceiptSynced(receipt.id)
                toastMessage = msg
            }.onFailure { err ->
                toastMessage = "Sync failed: ${err.localizedMessage ?: "check Web App URL"}"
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

    val filteredReceipts = remember(receipts, selectedCurrencyFilter) {
        if (selectedCurrencyFilter == "ALL") receipts
        else receipts.filter { it.currency.equals(selectedCurrencyFilter, true) }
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
            onDismiss = { draftReceipt = null },
            onSave = { finalReceipt, syncNow ->
                onAddReceipt(finalReceipt)
                draftReceipt = null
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
            onDismiss = { showSheetSetupDialog = false },
            onCopyScript = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Apps Script", ReceiptScannerAndSheetsService.APPS_SCRIPT_TEMPLATE))
                toastMessage = "Copied Apps Script! Paste it in Google Sheets -> Extensions -> Apps Script."
            },
            onSave = { newId, newUrl ->
                onUpdateSheetConfig(newId.trim(), newUrl.trim())
                showSheetSetupDialog = false
                toastMessage = "Saved Google Sheet sync settings!"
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
    onDismiss: () -> Unit,
    onCopyScript: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var sheetId by remember { mutableStateOf(initialSpreadsheetId) }
    var webhook by remember { mutableStateOf(initialWebhookUrl) }
    var isTesting by remember { mutableStateOf(false) }
    var testResultText by remember { mutableStateOf<String?>(null) }
    var testResultSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Google Sheets Direct Sync", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pre-linked to your Grocery Spending Tracker spreadsheet. To enable 1-tap automatic row appending to 'Receipts Log' and 'Itemized Purchases':\n1. Tap 'Copy Apps Script' below.\n2. Open your Sheet -> Extensions -> Apps Script, paste & Deploy -> New deployment -> Web app (Execute as: Me, Access: Anyone).\n3. Paste the deployed /exec URL below and tap Test Connection.",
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
                    onSave(sheetId.trim(), normalized)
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
