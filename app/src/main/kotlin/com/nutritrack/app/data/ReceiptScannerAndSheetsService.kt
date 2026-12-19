package com.nutritrack.app.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class SheetSyncResult(
    val message: String,
    val driveFileUrl: String = ""
)

/**
 * AI Receipt Scanner & Google Sheets Sync service tailored to the user's
 * "Grocery Spending Tracker" spreadsheet schema:
 *   - Sheet 1: "Receipts Log" (Date, Store, Location, Currency, Gross Subtotal, Discounts, Net Paid, Payment Method, Notes)
 *   - Sheet 2: "Itemized Purchases" (Date, Store, Receipt Description, Item Name, Category, Qty / Weight, Unit, Unit Price, Gross Total, Discount, Net Total, Currency)
 *   - Sheet 3: "Category & Monthly Summary" (auto-calculated via SUMIFS / COUNTIFS)
 * Plus automatic receipt photo archiving into the user's Google Drive "Groceries" folder.
 */
object ReceiptScannerAndSheetsService {

    private const val MODEL_ID = "gemini-3.8-flash"

    const val DEFAULT_SPREADSHEET_ID = "1EeCXvFh7q-bvi3csbC6hz7K8Srzb45CbEfc4zU7BFxI"
    const val DEFAULT_DRIVE_FOLDER_ID = "1iQ0v7wpZUk0BHpo9VE-j-MIvbrsNIvdz"
    const val DEFAULT_WEBHOOK_URL = "https://script.google.com/macros/s/AKfycbxHfAkGpLIzfcJ3cUTNWiMXFDK5CDBYzQAp6JvxcpNxzrlEHUKdDVCC5V14KKpnXCP34A/exec"

    val RECEIPT_CATEGORIES = listOf(
        "Meat & Poultry",
        "Produce",
        "Seafood",
        "Coffee & Breakfast",
        "Pantry & Condiments",
        "Deli & Dairy",
        "Snacks & Bakery",
        "Dairy & Eggs",
        "Beverages",
        "Household & Other"
    )

    val APPS_SCRIPT_TEMPLATE = """
        // Paste in Google Sheets -> Extensions -> Apps Script -> Deploy -> Manage deployments -> Edit -> New version
        function doGet(e) {
          var action = (e && e.parameter && e.parameter.action) ? e.parameter.action : "";
          if (action === "history") {
            try {
              var sid = (e && e.parameter && e.parameter.spreadsheetId) ? e.parameter.spreadsheetId : "$DEFAULT_SPREADSHEET_ID";
              var ss = SpreadsheetApp.getActiveSpreadsheet() || SpreadsheetApp.openById(sid);
              var itemsSheet = ss.getSheetByName("Itemized Purchases");
              var rows = itemsSheet ? itemsSheet.getDataRange().getValues() : [];
              var items = [];
              for (var i = 1; i < rows.length; i++) {
                var r = rows[i];
                if (!r[0] && !r[3]) continue;
                var dateVal = (r[0] instanceof Date) ? Utilities.formatDate(r[0], Session.getScriptTimeZone(), "yyyy-MM-dd") : String(r[0] || "").trim();
                items.push({
                  dateIso: dateVal,
                  store: String(r[1] || "").trim(),
                  receiptDescription: String(r[2] || "").trim(),
                  itemName: String(r[3] || "").trim(),
                  category: String(r[4] || "Pantry & Condiments").trim(),
                  quantity: Number(r[5]) || 1,
                  unit: String(r[6] || "un").trim(),
                  unitPrice: Number(r[7]) || 0,
                  grossTotal: Number(r[8]) || 0,
                  discount: Number(r[9]) || 0,
                  netTotal: Number(r[10]) || 0,
                  currency: String(r[11] || "BRL").trim()
                });
              }
              return ContentService.createTextOutput(JSON.stringify({ status: "ok", items: items }))
                .setMimeType(ContentService.MimeType.JSON);
            } catch (err) {
              return ContentService.createTextOutput(JSON.stringify({ status: "error", message: String(err) }))
                .setMimeType(ContentService.MimeType.JSON);
            }
          }
          return ContentService.createTextOutput(JSON.stringify({ status: "ok", message: "NutriTrack Apps Script is ready" }))
            .setMimeType(ContentService.MimeType.JSON);
        }
        function doPost(e) {
          try {
            var raw = (e && e.postData && e.postData.contents) ? e.postData.contents : "{}";
            var data = JSON.parse(raw);
            var ss = SpreadsheetApp.getActiveSpreadsheet() || SpreadsheetApp.openById(data.spreadsheetId || "$DEFAULT_SPREADSHEET_ID");
            var logSheet = ss.getSheetByName("Receipts Log");
            var itemsSheet = ss.getSheetByName("Itemized Purchases");
            if (!logSheet || !itemsSheet) {
              throw new Error("Missing tab 'Receipts Log' or 'Itemized Purchases'");
            }
            if (data.receiptRow) {
              logSheet.appendRow(data.receiptRow);
            }
            if (data.itemRows) {
              data.itemRows.forEach(function(r) { itemsSheet.appendRow(r); });
            }
            var driveFileUrl = "";
            if (data.receiptImageBase64) {
              var folderId = data.driveFolderId || "$DEFAULT_DRIVE_FOLDER_ID";
              var folder = DriveApp.getFolderById(folderId);
              var bytes = Utilities.base64Decode(data.receiptImageBase64);
              var fileName = data.receiptImageFileName || ("receipt_" + new Date().getTime() + ".jpg");
              var blob = Utilities.newBlob(bytes, "image/jpeg", fileName);
              var file = folder.createFile(blob);
              driveFileUrl = file.getUrl();
            }
            return ContentService.createTextOutput(JSON.stringify({ status: "ok", rowsAdded: (data.itemRows || []).length, driveFileUrl: driveFileUrl }))
              .setMimeType(ContentService.MimeType.JSON);
          } catch (err) {
            return ContentService.createTextOutput(JSON.stringify({ status: "error", message: String(err) }))
              .setMimeType(ContentService.MimeType.JSON);
          }
        }
    """.trimIndent()

    /**
     * Persists a compressed JPEG copy of the accepted receipt photo locally so it can be uploaded
     * to the Google Drive Groceries folder immediately or during a later re-sync.
     */
    fun saveReceiptBitmapLocally(context: Context, receiptId: String, bitmap: Bitmap): String {
        return try {
            val dir = File(context.filesDir, "receipt_images").apply { mkdirs() }
            val outFile = File(dir, "$receiptId.jpg")
            val scaled = downscaleBitmap(bitmap, maxDim = 1800)
            outFile.outputStream().use { os ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 85, os)
            }
            outFile.absolutePath
        } catch (_: Exception) {
            ""
        }
    }

    fun buildReceiptImageFileName(receipt: GroceryReceipt): String {
        val safeDate = receipt.dateIso.trim().replace(Regex("[^0-9-]"), "").ifBlank { LocalDate.now().toString() }
        val safeStore = receipt.shortStore.ifBlank { receipt.store }
            .trim()
            .replace(Regex("[^A-Za-z0-9\\s-]"), "")
            .replace(Regex("\\s+"), "_")
            .take(32)
            .ifBlank { "Receipt" }
        val cur = receipt.currency.trim().uppercase(Locale.US).ifBlank { "BRL" }
        val amount = String.format(Locale.US, "%.2f", receipt.netPaid)
        return "${safeDate}_${safeStore}_${cur}_${amount}.jpg"
    }

    /**
     * Scans a grocery receipt photo (Brazilian NFC-e / Cupom Fiscal, Portuguese Continente / Pingo Doce,
     * or international supermarket receipts) using Gemini 3.8 Flash and returns a structured GroceryReceipt
     * matching the exact Grocery Spending Tracker spreadsheet columns.
     */
    suspend fun scanReceiptWithGemini(bitmap: Bitmap): GroceryReceipt? = withContext(Dispatchers.IO) {
        val key = GeminiLabelVisionService.apiKey?.trim()
        if (key.isNullOrBlank()) return@withContext null

        try {
            val scaled = downscaleBitmap(bitmap, maxDim = 1800)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 85, baos)
            val base64Jpeg = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)

            val todayIso = LocalDate.now().toString()
            val categoriesCsv = RECEIPT_CATEGORIES.joinToString(", ")

            val prompt = """
                You are an expert grocery receipt parser for Brazil (e.g. Zona Sul, Pão de Açúcar, Carrefour — BRL) and Portugal (e.g. Continente, Pingo Doce, Auchan, Lidl — EUR).
                Read every line item on this grocery receipt carefully and return ONLY a single valid JSON object with this exact schema:
                {
                  "dateIso": "YYYY-MM-DD (use $todayIso if not visible)",
                  "store": "Full store name & branch (e.g. Supermercado Zona Sul (Loja 12) or Continente (CBD Via Catarina))",
                  "shortStore": "Short store name for itemized tab (e.g. Zona Sul - Leme or Continente - Via Catarina)",
                  "location": "Neighborhood, City, Country (e.g. Leme, Rio de Janeiro, Brazil or Porto, Portugal)",
                  "currency": "BRL or EUR",
                  "grossSubtotal": 0.0,
                  "discounts": 0.0,
                  "netPaid": 0.0,
                  "paymentMethod": "e.g. Mastercard Debit, Credit Card, PIX, Card, Cash",
                  "notes": "Loyalty discount or receipt reference + item count",
                  "items": [
                    {
                      "receiptDescription": "Exact raw abbreviated text from receipt (e.g. CARNE MOI)",
                      "itemName": "Clean human-readable English product name (e.g. Ground Beef)",
                      "category": "MUST be exactly one of: $categoriesCsv",
                      "quantity": 1.0,
                      "unit": "un, kg, g, L, or ml",
                      "unitPrice": 0.0,
                      "grossTotal": 0.0,
                      "discount": 0.0,
                      "netTotal": 0.0
                    }
                  ]
                }
                Rules:
                - Every number must use dot decimals (no currency symbols).
                - Discounts should be positive numbers (e.g. 1.62, not -1.62), and netTotal = grossTotal - discount.
                - Verify that sum of item netTotals closely matches netPaid and grossSubtotal - discounts = netPaid.
                - Map every item category strictly to one of the listed categories so Google Sheets SUMIFS formulas match.
            """.trimIndent()

            val requestBody = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray()
                                .put(JSONObject().put("text", prompt))
                                .put(
                                    JSONObject().put(
                                        "inline_data",
                                        JSONObject()
                                            .put("mime_type", "image/jpeg")
                                            .put("data", base64Jpeg)
                                    )
                                )
                        )
                    )
                )
                put(
                    "generationConfig",
                    JSONObject()
                        .put("responseMimeType", "application/json")
                        .put(
                            "thinkingConfig",
                            JSONObject().put("thinkingLevel", "LOW")
                        )
                )
            }

            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL_ID:generateContent?key=$key")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 15_000
                readTimeout = 45_000
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            conn.outputStream.use { os ->
                os.write(requestBody.toString().toByteArray(Charsets.UTF_8))
            }

            if (conn.responseCode != 200) return@withContext null

            val responseText = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(responseText)
            val parts = root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?: return@withContext null

            var textContent: String? = null
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                if (part.optBoolean("thought", false)) continue
                val text = part.optString("text", "").trim()
                if (text.isNotEmpty()) {
                    textContent = text
                    break
                }
            }
            val cleaned = textContent
                ?.removePrefix("```json")
                ?.removePrefix("```")
                ?.removeSuffix("```")
                ?.trim()
                ?: return@withContext null

            val start = cleaned.indexOf('{')
            val end = cleaned.lastIndexOf('}')
            if (start == -1 || end == -1 || end <= start) return@withContext null

            val obj = JSONObject(cleaned.substring(start, end + 1))
            val nowMs = System.currentTimeMillis()
            val dateIso = obj.optString("dateIso", todayIso).trim().ifBlank { todayIso }
            val store = obj.optString("store", "").trim().ifBlank { "Grocery Store" }
            val shortStore = obj.optString("shortStore", "").trim().ifBlank { store }
            val location = obj.optString("location", "").trim()
            val currency = obj.optString("currency", "BRL").trim().uppercase(Locale.US).let {
                if (it in listOf("BRL", "EUR", "USD", "GBP")) it else "BRL"
            }

            val itemsArray = obj.optJSONArray("items") ?: JSONArray()
            val parsedItems = mutableListOf<ReceiptLineItem>()
            for (i in 0 until itemsArray.length()) {
                val itObj = itemsArray.optJSONObject(i) ?: continue
                val rawDesc = itObj.optString("receiptDescription", "").trim()
                val itemName = itObj.optString("itemName", "").trim().ifBlank { rawDesc }
                if (itemName.isBlank()) continue
                val rawCat = itObj.optString("category", "Pantry & Condiments").trim()
                val matchedCat = RECEIPT_CATEGORIES.firstOrNull { it.equals(rawCat, ignoreCase = true) }
                    ?: "Pantry & Condiments"
                val qty = round3(itObj.optDouble("quantity", 1.0).coerceAtLeast(0.001))
                val unit = itObj.optString("unit", "un").trim().ifBlank { "un" }
                val unitPrice = round2(itObj.optDouble("unitPrice", 0.0).coerceAtLeast(0.0))
                val gross = round2(itObj.optDouble("grossTotal", unitPrice * qty).coerceAtLeast(0.0))
                val disc = round2(itObj.optDouble("discount", 0.0).coerceAtLeast(0.0))
                val net = round2(itObj.optDouble("netTotal", (gross - disc).coerceAtLeast(0.0)).coerceAtLeast(0.0))

                parsedItems.add(
                    ReceiptLineItem(
                        id = "ri_${nowMs}_$i",
                        receiptDescription = rawDesc.ifBlank { itemName },
                        itemName = itemName,
                        category = matchedCat,
                        quantity = qty,
                        unit = unit,
                        unitPrice = unitPrice,
                        grossTotal = gross,
                        discount = disc,
                        netTotal = net
                    )
                )
            }

            val sumGross = round2(parsedItems.sumOf { it.grossTotal })
            val sumDisc = round2(parsedItems.sumOf { it.discount })
            val sumNet = round2(parsedItems.sumOf { it.netTotal })

            val grossSubtotal = round2(obj.optDouble("grossSubtotal", sumGross).let { if (it > 0.0) it else sumGross })
            val discounts = round2(obj.optDouble("discounts", sumDisc).coerceAtLeast(0.0))
            val netPaid = round2(
                obj.optDouble("netPaid", (grossSubtotal - discounts).coerceAtLeast(0.0))
                    .let { if (it > 0.0) it else sumNet }
            )
            val paymentMethod = obj.optString("paymentMethod", "Card").trim().ifBlank { "Card" }
            val notes = obj.optString("notes", "").trim().ifBlank { "${parsedItems.size} items scanned" }

            GroceryReceipt(
                id = "rcpt_$nowMs",
                dateIso = dateIso,
                store = store,
                shortStore = shortStore,
                location = location,
                currency = currency,
                grossSubtotal = grossSubtotal,
                discounts = discounts,
                netPaid = netPaid,
                paymentMethod = paymentMethod,
                notes = notes,
                items = parsedItems,
                syncedToSheet = false
            )
        } catch (_: Exception) {
            null
        }
    }

    fun normalizeAppsScriptUrl(rawUrl: String): String {
        var cleaned = rawUrl.trim().replace(Regex("\\s+"), "")
        if (cleaned.startsWith("http://", ignoreCase = true)) {
            cleaned = "https://" + cleaned.removePrefix("http://").removePrefix("HTTP://")
        }
        // Strip multi-account path segment (/u/0/, /u/1/, etc.) that causes redirects/auth prompts
        cleaned = cleaned.replace(Regex("/macros/u/\\d+/s/"), "/macros/s/")
        return cleaned
    }

    /**
     * Quick connectivity check for the user's Apps Script Web App URL.
     */
    suspend fun testAppsScriptConnection(webhookUrl: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = normalizeAppsScriptUrl(webhookUrl)
        if (cleanUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Paste your Apps Script /exec URL first."))
        }
        if (cleanUrl.contains("docs.google.com/spreadsheets", ignoreCase = true)) {
            return@withContext Result.failure(
                IllegalArgumentException("That is the Spreadsheet link — paste your Apps Script Web App URL (https://script.google.com/macros/s/.../exec).")
            )
        }
        if (cleanUrl.endsWith("/dev", ignoreCase = true)) {
            return@withContext Result.failure(
                IllegalArgumentException("Test (/dev) URLs require browser sign-in. Deploy as a Web App and use the /exec URL.")
            )
        }

        try {
            var currentUrl = cleanUrl
            var code = 0
            var body = ""
            var hops = 0
            while (hops < 5) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 20_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "NutriTrack/3.0")
                }
                code = conn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) break
                    if (location.contains("accounts.google.com", ignoreCase = true) ||
                        location.contains("ServiceLogin", ignoreCase = true)
                    ) {
                        return@withContext Result.failure(
                            RuntimeException("Access denied (Google Login). Set 'Who has access' to 'Anyone' in Apps Script.")
                        )
                    }
                    currentUrl = location
                    hops++
                    continue
                }
                body = try {
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    stream?.bufferedReader()?.use { it.readText() }?.trim().orEmpty()
                } catch (_: Exception) {
                    ""
                } finally {
                    conn.disconnect()
                }
                break
            }

            when {
                code in 200..299 && body.startsWith("{") -> {
                    val json = runCatching { JSONObject(body) }.getOrNull()
                    val msg = json?.optString("message").orEmpty().ifBlank { "Apps Script Web App is reachable!" }
                    Result.success("Connected: $msg")
                }
                code in 200..299 && (body.contains("doGet", ignoreCase = true)) -> {
                    Result.success("Reachable! Permissions are public (doGet not defined yet, which is OK for syncing).")
                }
                code in 200..299 && (body.startsWith("<!DOCTYPE", ignoreCase = true) || body.startsWith("<html", ignoreCase = true)) -> {
                    val snippet = extractHtmlErrorSummary(body)
                    Result.failure(RuntimeException("Apps Script returned HTML: $snippet"))
                }
                code == 401 || code == 403 -> {
                    Result.failure(RuntimeException("HTTP $code: Access denied. Set 'Execute as: Me' and 'Who has access: Anyone'."))
                }
                else -> Result.failure(RuntimeException("HTTP $code: ${extractHtmlErrorSummary(body).ifBlank { "Unexpected response" }}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetches historical rows from the 'Itemized Purchases' tab via Apps Script doGet(?action=history)
     * and groups them into synced GroceryReceipt objects for offline Price History analysis.
     */
    suspend fun fetchHistoryFromGoogleSheet(
        webhookUrl: String,
        spreadsheetId: String
    ): Result<List<GroceryReceipt>> = withContext(Dispatchers.IO) {
        val cleanUrl = normalizeAppsScriptUrl(webhookUrl)
        if (cleanUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Configure your Google Sheets Web App URL first."))
        }
        val sid = spreadsheetId.trim().ifBlank { DEFAULT_SPREADSHEET_ID }
        val separator = if (cleanUrl.contains("?")) "&" else "?"
        val historyUrl = "${cleanUrl}${separator}action=history&spreadsheetId=${java.net.URLEncoder.encode(sid, "UTF-8")}"

        try {
            var currentUrl = historyUrl
            var code = 0
            var body = ""
            var hops = 0
            while (hops < 6) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 25_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "NutriTrack/3.0")
                }
                code = conn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) break
                    if (location.contains("accounts.google.com", ignoreCase = true) ||
                        location.contains("ServiceLogin", ignoreCase = true)
                    ) {
                        return@withContext Result.failure(
                            RuntimeException("Access denied (Google Login). Set 'Who has access' to 'Anyone' in Apps Script.")
                        )
                    }
                    currentUrl = location
                    hops++
                    continue
                }
                body = try {
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    stream?.bufferedReader()?.use { it.readText() }?.trim().orEmpty()
                } catch (_: Exception) {
                    ""
                } finally {
                    conn.disconnect()
                }
                break
            }

            if (code !in 200..299) {
                return@withContext Result.failure(RuntimeException("Google Sheets returned HTTP $code"))
            }
            if (body.startsWith("<!DOCTYPE", ignoreCase = true) || body.startsWith("<html", ignoreCase = true)) {
                val summary = extractHtmlErrorSummary(body)
                return@withContext Result.failure(
                    RuntimeException(
                        if (summary.contains("doGet", ignoreCase = true)) {
                            "Update your Apps Script with the latest template (adds doGet history import) and deploy a New version."
                        } else {
                            "Apps Script error: ${summary.ifBlank { "Returned HTML instead of JSON" }}"
                        }
                    )
                )
            }

            val root = JSONObject(body)
            if (root.optString("status").equals("error", ignoreCase = true)) {
                return@withContext Result.failure(RuntimeException(root.optString("message", "Apps Script error")))
            }
            val arr = root.optJSONArray("items")
                ?: return@withContext Result.failure(
                    RuntimeException("Update your Apps Script with the latest template (adds doGet history import) and deploy a New version.")
                )

            // Group rows by (dateIso, store, currency) into synced GroceryReceipts
            val grouped = linkedMapOf<Triple<String, String, String>, MutableList<ReceiptLineItem>>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val rawDate = obj.optString("dateIso", "").trim()
                val parsedDate = parseReceiptDate(rawDate) ?: continue
                val dateIso = parsedDate.toString()
                val store = obj.optString("store", "").trim().ifBlank { "Grocery Store" }
                val rawDesc = obj.optString("receiptDescription", "").trim()
                val itemName = obj.optString("itemName", "").trim().ifBlank { rawDesc }
                if (itemName.isBlank()) continue
                val category = obj.optString("category", "Pantry & Condiments").trim().ifBlank { "Pantry & Condiments" }
                val qty = round3(obj.optDouble("quantity", 1.0).coerceAtLeast(0.001))
                val unit = obj.optString("unit", "un").trim().ifBlank { "un" }
                val unitPrice = round2(obj.optDouble("unitPrice", 0.0).coerceAtLeast(0.0))
                val gross = round2(obj.optDouble("grossTotal", unitPrice * qty).coerceAtLeast(0.0))
                val disc = round2(obj.optDouble("discount", 0.0).coerceAtLeast(0.0))
                val net = round2(obj.optDouble("netTotal", (gross - disc).coerceAtLeast(0.0)).coerceAtLeast(0.0))
                val cur = obj.optString("currency", "BRL").trim().uppercase(Locale.US).ifBlank { "BRL" }

                val key = Triple(dateIso, store, cur)
                val list = grouped.getOrPut(key) { mutableListOf() }
                list.add(
                    ReceiptLineItem(
                        id = "sheet_${dateIso}_${store.hashCode()}_$i",
                        receiptDescription = rawDesc.ifBlank { itemName },
                        itemName = itemName,
                        category = category,
                        quantity = qty,
                        unit = unit,
                        unitPrice = unitPrice,
                        grossTotal = gross,
                        discount = disc,
                        netTotal = net
                    )
                )
            }

            val receipts = grouped.entries.mapIndexed { idx, (key, items) ->
                val (dateIso, store, cur) = key
                val sumGross = round2(items.sumOf { it.grossTotal })
                val sumDisc = round2(items.sumOf { it.discount })
                val sumNet = round2(items.sumOf { it.netTotal })
                GroceryReceipt(
                    id = "sheet_rcpt_${dateIso}_${store.hashCode()}_$idx",
                    dateIso = dateIso,
                    store = store,
                    shortStore = store,
                    location = "",
                    currency = cur,
                    grossSubtotal = sumGross,
                    discounts = sumDisc,
                    netPaid = sumNet,
                    paymentMethod = "Sheet Import",
                    notes = "Imported ${items.size} items from Google Sheet",
                    items = items,
                    syncedToSheet = true
                )
            }.sortedByDescending { it.dateIso }

            Result.success(receipts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Appends the receipt summary row to 'Receipts Log' and all line items to 'Itemized Purchases'
     * via the user's Google Apps Script Web App URL, and optionally archives the receipt photo
     * into the user's Google Drive 'Groceries' folder.
     */
    suspend fun appendReceiptToGoogleSheet(
        webhookUrl: String,
        spreadsheetId: String,
        receipt: GroceryReceipt,
        driveFolderId: String = DEFAULT_DRIVE_FOLDER_ID
    ): Result<SheetSyncResult> = withContext(Dispatchers.IO) {
        val cleanUrl = normalizeAppsScriptUrl(webhookUrl)
        if (cleanUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("Google Sheets Web App URL is not configured."))
        }
        if (cleanUrl.contains("docs.google.com/spreadsheets", ignoreCase = true)) {
            return@withContext Result.failure(
                IllegalArgumentException("That is the Spreadsheet link — please paste your deployed Apps Script Web App URL (https://script.google.com/macros/s/.../exec).")
            )
        }
        if (cleanUrl.endsWith("/dev", ignoreCase = true)) {
            return@withContext Result.failure(
                IllegalArgumentException("Test (/dev) URLs require browser sign-in. Please deploy as a Web App and use the /exec URL.")
            )
        }

        try {
            val receiptRow = JSONArray().apply {
                put(receipt.dateIso)
                put(receipt.store)
                put(receipt.location)
                put(receipt.currency)
                put(round2(receipt.grossSubtotal))
                put(round2(receipt.discounts))
                put(round2(receipt.netPaid))
                put(receipt.paymentMethod)
                put(receipt.notes)
            }
            val itemRows = JSONArray().apply {
                receipt.items.forEach { item ->
                    put(
                        JSONArray().apply {
                            put(receipt.dateIso)
                            put(receipt.shortStore.ifBlank { receipt.store })
                            put(item.receiptDescription)
                            put(item.itemName)
                            put(item.category)
                            put(item.quantity)
                            put(item.unit)
                            put(round2(item.unitPrice))
                            put(round2(item.grossTotal))
                            put(round2(item.discount))
                            put(round2(item.netTotal))
                            put(receipt.currency)
                        }
                    )
                }
            }

            val imageBase64 = receipt.localImagePath.takeIf { it.isNotBlank() }?.let { path ->
                runCatching {
                    val file = File(path)
                    if (file.exists() && file.length() in 1L..8_000_000L) {
                        Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
                    } else null
                }.getOrNull()
            }

            val payloadBytes = JSONObject().apply {
                put("spreadsheetId", spreadsheetId.trim().ifBlank { DEFAULT_SPREADSHEET_ID })
                put("receiptRow", receiptRow)
                put("itemRows", itemRows)
                if (!imageBase64.isNullOrBlank()) {
                    put("driveFolderId", driveFolderId.trim().ifBlank { DEFAULT_DRIVE_FOLDER_ID })
                    put("receiptImageFileName", buildReceiptImageFileName(receipt))
                    put("receiptImageBase64", imageBase64)
                }
            }.toString().toByteArray(Charsets.UTF_8)

            // Execute POST to Apps Script with smart redirect handling:
            // - Redirects to script.googleusercontent.com are the post-execution result echo (use GET).
            // - Redirects still on script.google.com/macros/ (e.g. URL canonicalization) must keep POST.
            var currentUrl = cleanUrl
            var usePost = true
            var code = 0
            var body = ""
            var hops = 0

            while (hops < 6) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = if (usePost) "POST" else "GET"
                    doOutput = usePost
                    instanceFollowRedirects = false
                    connectTimeout = 15_000
                    readTimeout = 35_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "NutriTrack/3.0")
                    if (usePost) {
                        setRequestProperty("Content-Type", "text/plain; charset=UTF-8")
                        setFixedLengthStreamingMode(payloadBytes.size)
                    }
                }

                if (usePost) {
                    conn.outputStream.use { os -> os.write(payloadBytes) }
                }

                code = conn.responseCode
                if (code in listOf(301, 302, 303, 307, 308)) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) break
                    if (location.contains("accounts.google.com", ignoreCase = true) ||
                        location.contains("ServiceLogin", ignoreCase = true)
                    ) {
                        return@withContext Result.failure(
                            RuntimeException("Access denied (Google Login). In Apps Script -> Deploy -> Manage deployments -> set 'Who has access' to 'Anyone'.")
                        )
                    }
                    // Only switch POST -> GET when Google redirects to the execution echo host (googleusercontent.com)
                    // or explicitly uses 303 See Other.
                    val isEchoRedirect = location.contains("googleusercontent.com", ignoreCase = true) || code == 303
                    usePost = usePost && !isEchoRedirect && location.contains("script.google.com", ignoreCase = true)
                    currentUrl = location
                    hops++
                    continue
                }

                body = try {
                    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                    stream?.bufferedReader()?.use { it.readText() }?.trim().orEmpty()
                } catch (_: Exception) {
                    ""
                } finally {
                    conn.disconnect()
                }
                break
            }

            when {
                code in 200..299 -> {
                    if (body.startsWith("<!DOCTYPE", ignoreCase = true) || body.startsWith("<html", ignoreCase = true)) {
                        val details = extractHtmlErrorSummary(body)
                        Result.failure(
                            RuntimeException("Apps Script error: ${details.ifBlank { "Returned HTML instead of JSON. Re-paste the updated script and deploy a new version." }}")
                        )
                    } else if (body.startsWith("{")) {
                        val json = runCatching { JSONObject(body) }.getOrNull()
                        if (json?.optString("status").equals("error", ignoreCase = true)) {
                            Result.failure(
                                RuntimeException("Apps Script error: ${json?.optString("message").orEmpty().ifBlank { "Unknown script error" }}")
                            )
                        } else {
                            val driveUrl = json?.optString("driveFileUrl", "").orEmpty().trim()
                            val msg = when {
                                driveUrl.isNotBlank() ->
                                    "Synced ${receipt.items.size} items & saved receipt photo to Groceries folder!"
                                imageBase64.isNullOrBlank() ->
                                    "Synced ${receipt.items.size} items to Sheet (no local photo attached)."
                                else ->
                                    "Synced ${receipt.items.size} items to Sheet (Drive photo URL not returned by Apps Script)."
                            }
                            Result.success(SheetSyncResult(message = msg, driveFileUrl = driveUrl))
                        }
                    } else {
                        Result.success(
                            SheetSyncResult(message = "Synced 1 receipt & ${receipt.items.size} items to Grocery Spending Tracker!")
                        )
                    }
                }
                code == 401 || code == 403 -> {
                    Result.failure(
                        RuntimeException("HTTP $code: Access denied. In Apps Script -> Deploy -> Manage deployments -> Edit -> set 'Execute as: Me' and 'Who has access: Anyone'.")
                    )
                }
                else -> {
                    val snippet = extractHtmlErrorSummary(body)
                    Result.failure(
                        RuntimeException(
                            if (snippet.isNotBlank()) "Google Sheets HTTP $code: $snippet"
                            else "Google Sheets returned HTTP $code"
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractHtmlErrorSummary(rawBody: String): String {
        if (rawBody.isBlank()) return ""
        val withoutBlocks = rawBody
            .replace(Regex("(?is)<style[^>]*>.*?</style>"), " ")
            .replace(Regex("(?is)<script[^>]*>.*?</script>"), " ")
            .replace(Regex("(?is)<title[^>]*>.*?</title>"), " ")
        val text = withoutBlocks
            .replace(Regex("<[^>]+>"), " ")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace(Regex("\\s+"), " ")
            .trim()
        return text.take(180)
    }

    /**
     * Formats exact tab-separated rows ready to paste directly into 'Receipts Log' and 'Itemized Purchases'.
     */
    fun formatReceiptAsTsv(receipt: GroceryReceipt): String {
        val logLine = listOf(
            receipt.dateIso,
            receipt.store,
            receipt.location,
            receipt.currency,
            formatNum(receipt.grossSubtotal),
            formatNum(receipt.discounts),
            formatNum(receipt.netPaid),
            receipt.paymentMethod,
            receipt.notes
        ).joinToString("\t")

        val itemLines = receipt.items.joinToString("\n") { item ->
            listOf(
                receipt.dateIso,
                receipt.shortStore.ifBlank { receipt.store },
                item.receiptDescription,
                item.itemName,
                item.category,
                item.quantity.toString(),
                item.unit,
                formatNum(item.unitPrice),
                formatNum(item.grossTotal),
                formatNum(item.discount),
                formatNum(item.netTotal),
                receipt.currency
            ).joinToString("\t")
        }

        return buildString {
            appendLine("--- Receipts Log Row ---")
            appendLine(logLine)
            if (itemLines.isNotBlank()) {
                appendLine()
                appendLine("--- Itemized Purchases Rows ---")
                append(itemLines)
            }
        }
    }

    fun parseReceiptDate(raw: String): LocalDate? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val head = trimmed.take(10)
        // Standard ISO YYYY-MM-DD
        runCatching { return LocalDate.parse(head) }
        // Flexible YYYY-M-D or YYYY/M/D
        Regex("^(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})").find(trimmed)?.let { m ->
            val (y, mo, d) = m.destructured
            return runCatching { LocalDate.of(y.toInt(), mo.toInt(), d.toInt()) }.getOrNull()
        }
        // European/Brazilian DD/MM/YYYY or DD-MM-YYYY
        Regex("^(\\d{1,2})[-/](\\d{1,2})[-/](\\d{4})").find(trimmed)?.let { m ->
            val (d, mo, y) = m.destructured
            return runCatching { LocalDate.of(y.toInt(), mo.toInt(), d.toInt()) }.getOrNull()
        }
        return null
    }

    fun parseReceiptDateEpochDay(raw: String): Long? = parseReceiptDate(raw)?.toEpochDay()

    fun formatCurrency(amount: Double, currency: String): String {
        val symbol = when (currency.uppercase(Locale.US)) {
            "BRL" -> "R$"
            "EUR" -> "€"
            "GBP" -> "£"
            else -> "$"
        }
        return String.format(Locale.US, "%s %.2f", symbol, amount)
    }

    private fun formatNum(v: Double): String = String.format(Locale.US, "%.2f", v)

    private fun downscaleBitmap(bitmap: Bitmap, maxDim: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxDim) return bitmap
        val scale = maxDim.toFloat() / longest.toFloat()
        val w = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
        val h = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0
    private fun round3(v: Double): Double = (v * 1000.0).roundToInt() / 1000.0
}
