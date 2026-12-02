package com.nutritrack.app.ui.components

import android.graphics.BitmapFactory
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.nutritrack.app.data.FoodItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private val bitmapMemoryCache = mutableMapOf<String, ImageBitmap>()

/**
 * Downloads, decodes, and renders remote or base64 food images.
 * Gracefully falls back to initials avatar if unavailable.
 */
@Composable
fun RemoteFoodImage(
    url: String?,
    fallbackText: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp)
) {
    var bitmap by remember(url) {
        mutableStateOf(if (!url.isNullOrBlank()) bitmapMemoryCache[url] else null)
    }

    LaunchedEffect(url) {
        if (!url.isNullOrBlank() && bitmap == null) {
            withContext(Dispatchers.IO) {
                try {
                    if (url.startsWith("data:image") && url.contains("base64,")) {
                        val base64Data = url.substringAfter("base64,")
                        val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        if (decoded != null) {
                            val imageBmp = decoded.asImageBitmap()
                            bitmapMemoryCache[url] = imageBmp
                            bitmap = imageBmp
                        }
                    } else if (url.startsWith("http://") || url.startsWith("https://")) {
                        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 4000
                            readTimeout = 4000
                            setRequestProperty(
                                "User-Agent",
                                "Mozilla/5.0 (Linux; Android 15; Pixel 9) NutriTrack/2.10"
                            )
                        }
                        if (conn.responseCode == 200) {
                            conn.inputStream.use { stream ->
                                val decoded = BitmapFactory.decodeStream(stream)
                                if (decoded != null) {
                                    val imageBmp = decoded.asImageBitmap()
                                    bitmapMemoryCache[url] = imageBmp
                                    bitmap = imageBmp
                                }
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Fall back to initials emblem gracefully
                }
            }
        }
    }

    Surface(
        modifier = modifier,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        val currentBitmap = bitmap
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap,
                contentDescription = fallbackText,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = fallbackText.take(2).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

/**
 * Service to search high-resolution public domain food images from Wikimedia Commons & public food libraries.
 */
object FoodImageSearchService {
    suspend fun searchFoodPhotos(query: String): List<String> = withContext(Dispatchers.IO) {
        val clean = query.trim()
        if (clean.isBlank()) return@withContext emptyList()
        val results = mutableListOf<String>()

        try {
            val encoded = URLEncoder.encode("$clean food", "UTF-8")
            val url = URL(
                "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$encoded&gsrnamespace=6&prop=imageinfo&iiprop=url|thumburl&iiurlwidth=500&format=json"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("User-Agent", "NutriTrackApp/2.1 (Android)")
            }
            if (conn.responseCode == 200) {
                val jsonStr = conn.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(jsonStr)
                val pages = root.optJSONObject("query")?.optJSONObject("pages")
                if (pages != null) {
                    val keys = pages.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val page = pages.optJSONObject(key)
                        val imageInfo = page?.optJSONArray("imageinfo")
                        if (imageInfo != null && imageInfo.length() > 0) {
                            val firstInfo = imageInfo.getJSONObject(0)
                            val thumb = firstInfo.optString("thumburl").ifBlank { firstInfo.optString("url") }
                            if (thumb.isNotBlank() && (thumb.endsWith(".jpg", ignoreCase = true) ||
                                        thumb.endsWith(".png", ignoreCase = true) ||
                                        thumb.endsWith(".jpeg", ignoreCase = true) ||
                                        thumb.contains("/thumb/"))
                            ) {
                                results.add(thumb)
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        results
    }
}

/**
 * In-App Food Image Searcher:
 * Keeps the entire search workflow inside NutriTrack without jumping to an external browser.
 * Enables clicking and extracting images directly from web image search or curated gallery.
 */
@Composable
fun AddFoodPhotoDialog(
    food: FoodItem,
    onDismiss: () -> Unit,
    onSavePhotoUrl: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf(food.name) }
    var activeSearchQuery by remember { mutableStateOf(food.name) }
    var selectedUrl by remember { mutableStateOf(food.imageUrl ?: "") }
    var extractedNotice by remember { mutableStateOf<String?>(null) }
    var selectedTab by remember { mutableIntStateOf(0) }

    // Instant Gallery state
    var galleryPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var isGalleryLoading by remember { mutableStateOf(false) }

    // Search Engine choice for in-app web search
    var searchEngine by remember { mutableStateOf("Google") }

    // Presets
    val presetImages = remember {
        listOf(
            "Salmon" to "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=500&q=80",
            "Avocado" to "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=500&q=80",
            "Salad" to "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=500&q=80",
            "Berries" to "https://images.unsplash.com/photo-1498557850523-fd3d118b962e?w=500&q=80",
            "Oats" to "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=500&q=80",
            "Yogurt" to "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=500&q=80",
            "Chicken" to "https://images.unsplash.com/photo-1532550907401-a500c9a57435?w=500&q=80",
            "Pasta" to "https://images.unsplash.com/photo-1621996346565-e3d5d6281290?w=500&q=80",
            "Rice" to "https://images.unsplash.com/photo-1516684732162-798a0062be99?w=500&q=80",
            "Eggs" to "https://images.unsplash.com/photo-1582722872445-44dc5f7e3c8f?w=500&q=80"
        )
    }

    // Load gallery photos when query changes or on initial render
    LaunchedEffect(activeSearchQuery) {
        if (activeSearchQuery.isNotBlank()) {
            isGalleryLoading = true
            galleryPhotos = FoodImageSearchService.searchFoodPhotos(activeSearchQuery)
            isGalleryLoading = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Food Photo Search",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = food.name,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // In-App Search Bar Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Search food photo...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Button(
                        onClick = {
                            activeSearchQuery = searchQuery.trim()
                            extractedNotice = null
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Search", fontSize = 12.sp)
                    }
                }

                // Tab Switcher
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("In-App Web Search", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Instant Gallery", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Paste URL / Presets", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }

                // Extracted Notification Banner (when an image is clicked in the search)
                AnimatedVisibility(
                    visible = extractedNotice != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = extractedNotice ?: "",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Ready to Apply",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Main Content Body based on Selected Tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                ) {
                    when (selectedTab) {
                        0 -> {
                            // TAB 0: In-App Web Image Search with Click-to-Extract
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Sub-toolbar for In-App Search Engine
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "👉 Tap any image to extract & attach",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = searchEngine == "Google",
                                            onClick = { searchEngine = "Google" },
                                            label = { Text("Google", fontSize = 10.sp) }
                                        )
                                        FilterChip(
                                            selected = searchEngine == "Bing",
                                            onClick = { searchEngine = "Bing" },
                                            label = { Text("Bing", fontSize = 10.sp) }
                                        )
                                    }
                                }

                                val webUrl = remember(activeSearchQuery, searchEngine) {
                                    val encoded = URLEncoder.encode(activeSearchQuery, "UTF-8")
                                    if (searchEngine == "Bing") {
                                        "https://www.bing.com/images/search?q=$encoded"
                                    } else {
                                        "https://www.google.com/search?tbm=isch&q=$encoded"
                                    }
                                }

                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = { ctx ->
                                        WebView(ctx).apply {
                                            layoutParams = ViewGroup.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT
                                            )
                                            settings.javaScriptEnabled = true
                                            settings.domStorageEnabled = true
                                            settings.setSupportZoom(true)
                                            settings.builtInZoomControls = true
                                            settings.displayZoomControls = false
                                            settings.userAgentString =
                                                "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

                                            addJavascriptInterface(object {
                                                @JavascriptInterface
                                                fun onImageExtracted(url: String?) {
                                                    if (!url.isNullOrBlank()) {
                                                        post {
                                                            selectedUrl = url
                                                            extractedNotice = "Extracted photo from web search!"
                                                        }
                                                    }
                                                }
                                            }, "NutriTrackBridge")

                                            setOnTouchListener { _, event ->
                                                if (event.action == MotionEvent.ACTION_UP) {
                                                    val hit = hitTestResult
                                                    if (hit.type == WebView.HitTestResult.IMAGE_TYPE ||
                                                        hit.type == WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE
                                                    ) {
                                                        val extra = hit.extra
                                                        if (!extra.isNullOrBlank()) {
                                                            selectedUrl = extra
                                                            extractedNotice = "Extracted photo from web search!"
                                                        }
                                                    }
                                                }
                                                false
                                            }

                                            webViewClient = object : WebViewClient() {
                                                override fun shouldOverrideUrlLoading(
                                                    view: WebView?,
                                                    request: WebResourceRequest?
                                                ): Boolean {
                                                    // Remain within this in-app WebView
                                                    return false
                                                }

                                                override fun onPageFinished(view: WebView?, url: String?) {
                                                    super.onPageFinished(view, url)
                                                    val js = """
                                                        javascript:(function() {
                                                            function bindImgs() {
                                                                var images = document.getElementsByTagName('img');
                                                                for (var i = 0; i < images.length; i++) {
                                                                    var img = images[i];
                                                                    if (!img.getAttribute('data-nt-bound')) {
                                                                        img.setAttribute('data-nt-bound', 'true');
                                                                        img.style.cursor = 'pointer';
                                                                        img.addEventListener('click', function(e) {
                                                                            var src = this.currentSrc || this.src || this.getAttribute('data-src') || this.getAttribute('src');
                                                                            if (src) {
                                                                                window.NutriTrackBridge.onImageExtracted(src);
                                                                            }
                                                                        }, true);
                                                                    }
                                                                }
                                                            }
                                                            bindImgs();
                                                            setInterval(bindImgs, 600);
                                                        })()
                                                    """.trimIndent()
                                                    view?.evaluateJavascript(js, null)
                                                }
                                            }

                                            loadUrl(webUrl)
                                        }
                                    },
                                    update = { view ->
                                        if (view.url != webUrl) {
                                            view.loadUrl(webUrl)
                                        }
                                    }
                                )
                            }
                        }

                        1 -> {
                            // TAB 1: Instant Food Photo Gallery
                            if (isGalleryLoading) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(32.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Searching high-res food library for \"$activeSearchQuery\"...",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else if (galleryPhotos.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoLibrary,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Text(
                                            text = "No direct gallery matches for \"$activeSearchQuery\"",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Switch to 'In-App Web Search' above to search live web photos.",
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(
                                            onClick = { selectedTab = 0 },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Go to In-App Web Search", fontSize = 12.sp)
                                        }
                                    }
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(3),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(galleryPhotos) { photoUrl ->
                                        val isSelected = selectedUrl == photoUrl
                                        Box(
                                            modifier = Modifier
                                                .height(110.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .border(
                                                    width = if (isSelected) 3.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    selectedUrl = photoUrl
                                                    extractedNotice = "Selected gallery photo!"
                                                }
                                        ) {
                                            RemoteFoodImage(
                                                url = photoUrl,
                                                fallbackText = food.name,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .align(Alignment.TopEnd)
                                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(bottomStart = 8.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // TAB 2: Custom URL & Quick Presets
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Paste Direct Image Link:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                OutlinedTextField(
                                    value = selectedUrl,
                                    onValueChange = {
                                        selectedUrl = it
                                        extractedNotice = if (it.isNotBlank()) "Custom URL entered" else null
                                    },
                                    placeholder = { Text("https://example.com/photo.jpg") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Text(
                                    text = "Quick Food Category Presets:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    presetImages.forEach { (label, presetUrl) ->
                                        FilterChip(
                                            selected = selectedUrl == presetUrl,
                                            onClick = {
                                                selectedUrl = presetUrl
                                                extractedNotice = "Selected $label preset"
                                            },
                                            label = { Text(label, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Floating Control & Confirm Bar
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Thumbnail Preview
                        RemoteFoodImage(
                            url = selectedUrl.ifBlank { food.imageUrl },
                            fallbackText = food.name,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    1.dp,
                                    if (selectedUrl.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(10.dp)
                                )
                        )

                        // Info text
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedUrl.isNotBlank()) "Photo Ready" else "No Photo Chosen",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedUrl.isNotBlank()) "Tap 'Apply Photo' to attach" else "Select any image above",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Action Buttons
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                onSavePhotoUrl(selectedUrl.trim())
                                onDismiss()
                            },
                            enabled = selectedUrl.isNotBlank(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Apply Photo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
