package com.example.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.ServiceWorkerClient
import android.webkit.ServiceWorkerController
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.live.AcasWebBridgeScripts
import com.example.live.LiveChessSite
import com.example.service.FloatingHudService
import com.example.ui.components.GlassCard
import com.example.ui.components.NeumorphicButton
import com.example.ui.components.NeumorphicIconButton
import com.example.ui.components.NeumorphicPill
import com.example.ui.components.NeumorphicWell
import com.example.ui.theme.AcasLocaleBundle
import com.example.ui.theme.LocalAcasTheme
import com.example.viewmodel.AcasMainViewModel
import kotlinx.coroutines.delay
import java.io.ByteArrayInputStream
import kotlin.math.roundToInt

/**
 * Blocks heavy ad-tech, video promos, telemetry trackers, social widgets, service workers,
 * and multi-megabyte browser-side .wasm / .nnue engine binaries so Chromium's sandboxed
 * renderer stays well below Android's low-memory killer threshold (preventing code -1 crashes).
 */
private val BLOCKED_HEAVY_PATTERNS = listOf(
    "doubleclick.net",
    "googlesyndication.com",
    "googletagservices.com",
    "googleadservices.com",
    "googletagmanager.com",
    "google-analytics.com",
    "adnxs.com",
    "amazon-adsystem.com",
    "taboola.com",
    "outbrain.com",
    "pubmatic.com",
    "rubiconproject.com",
    "criteo.com",
    "openx.net",
    "casalemedia.com",
    "scorecardresearch.com",
    "hotjar.com",
    "quantserve.com",
    "moatads.com",
    "adsafeprotected.com",
    "adsystem.com",
    "doubleverify.com",
    "indexww.com",
    "33across.com",
    "lijit.com",
    "sharethrough.com",
    "yieldmo.com",
    "triplelift.com",
    "smartadserver.com",
    "adform.net",
    "adsrvr.org",
    "facebook.net",
    "connect.facebook",
    "fbcdn.net",
    "tiktok.com",
    "snapchat.com",
    "redditstatic.com",
    "pinterest.com",
    "bing.com",
    "sentry.io",
    "intercom.io",
    "intercomcdn.com",
    "branch.io",
    "datadoghq.com",
    "amplitude.com",
    "segment.io",
    "segment.com",
    "fullstory.com",
    "clarity.ms",
    "onetrust.com",
    "cookielaw.org",
    "braze.com",
    "launchdarkly.com",
    "onesignal.com",
    "newrelic.com",
    "nr-data.net",
    "bugsnag.com",
    "cloudflareinsights.com",
    "mixpanel.com",
    "mxpnl.com",
    "heap.io",
    "pendo.io",
    "optimizely.com",
    "logrocket.com",
    "appsflyer.com",
    "adjust.com",
    "app-measurement.com",
    "youtube.com",
    "ytimg.com",
    "googlevideo.com",
    "vimeo.com",
    "twitch.tv",
    "giphy.com",
    "tenor.com",
    "prebid",
    "/service-worker",
    "/sw.js",
    ".nnue",
    ".wasm",
    ".mp4",
    ".webm",
    ".m3u8",
    ".mov",
    ".lottie",
    ".riv"
)

/**
 * Additional heavy non-board media paths blocked when Lite Memory Shield is enabled.
 * Preserves /chess-themes/ (board & piece artwork) while stripping large promo/news/avatar media.
 */
private val BLOCKED_LITE_MEDIA_PATTERNS = listOf(
    ".gif",
    ".mp3",
    ".wav",
    ".ogg",
    "/uploads/v1/news",
    "/uploads/v1/blog",
    "/uploads/v1/article",
    "/uploads/v1/video",
    "/uploads/v1/event",
    "/uploads/v1/promo",
    "/uploads/v1/user",
    "/bundles/web/sounds"
)

private val LITE_REQUEST_HEADERS = mapOf(
    "Save-Data" to "on",
    "DNT" to "1"
)

private fun isBlockedHeavyAsset(url: String, liteShieldEnabled: Boolean): Boolean {
    val lower = url.lowercase()
    if (lower.contains("/chess-themes/")) return false
    if (BLOCKED_HEAVY_PATTERNS.any { lower.contains(it) }) return true
    if (liteShieldEnabled && BLOCKED_LITE_MEDIA_PATTERNS.any { lower.contains(it) }) return true
    return false
}

private fun blockedEmptyResponse(url: String): WebResourceResponse {
    val lower = url.lowercase().substringBefore('?')
    val mime = when {
        lower.endsWith(".js") || lower.endsWith(".mjs") -> "application/javascript"
        lower.endsWith(".css") -> "text/css"
        lower.endsWith(".json") -> "application/json"
        lower.endsWith(".svg") -> "image/svg+xml"
        lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
            lower.endsWith(".webp") || lower.endsWith(".gif") -> "image/gif"
        lower.endsWith(".wasm") -> "application/wasm"
        else -> "text/plain"
    }
    return WebResourceResponse(mime, "utf-8", ByteArrayInputStream(ByteArray(0)))
}

private class AcasCommLinkJsBridge(
    private val mainHandler: Handler,
    private val onState: (fen: String, orientation: String, host: String) -> Unit,
    private val onStatus: (detected: Boolean, host: String, orientation: String) -> Unit
) {
    @JavascriptInterface
    fun onBoardState(fen: String, orientation: String, host: String) {
        mainHandler.post { onState(fen, orientation, host) }
    }

    @JavascriptInterface
    fun onBoardStatus(detected: Boolean, host: String, orientation: String) {
        mainHandler.post { onStatus(detected, host, orientation) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveArenaScreen(
    viewModel: AcasMainViewModel,
    locale: AcasLocaleBundle,
    onOpenInStudio: () -> Unit
) {
    val context = LocalContext.current
    val live by viewModel.liveState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isFullscreen by viewModel.isFullscreen.collectAsStateWithLifecycle()
    val coachAlert by viewModel.latestCoachAlert.collectAsStateWithLifecycle()
    val isMuted by viewModel.isVoiceMuted.collectAsStateWithLifecycle()
    val overlaySnap by viewModel.overlayHudSnapshot.collectAsStateWithLifecycle()
    val theme = LocalAcasTheme.current
    val persona = viewModel.currentPersona()

    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var liteShieldEnabled by remember { mutableStateOf(true) }
    var showLiveEvalBar by remember { mutableStateOf(true) }
    var lastLoadedUrl by remember { mutableStateOf("") }
    var pageLoaded by remember { mutableStateOf(false) }
    var pageProgress by remember { mutableIntStateOf(0) }
    var pillOffsetX by remember { mutableFloatStateOf(16f) }
    var pillOffsetY by remember { mutableFloatStateOf(14f) }

    BackHandler(enabled = isFullscreen) {
        viewModel.setFullscreen(false)
    }

    // Configure Chromium ServiceWorker interception once to stop background SW memory spikes
    LaunchedEffect(liteShieldEnabled) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            runCatching {
                val swController = ServiceWorkerController.getInstance()
                swController.serviceWorkerWebSettings.apply {
                    allowContentAccess = false
                    allowFileAccess = false
                }
                swController.setServiceWorkerClient(object : ServiceWorkerClient() {
                    override fun shouldInterceptRequest(request: WebResourceRequest?): WebResourceResponse? {
                        val reqUrl = request?.url?.toString() ?: return null
                        return if (isBlockedHeavyAsset(reqUrl, liteShieldEnabled)) {
                            blockedEmptyResponse(reqUrl)
                        } else {
                            null
                        }
                    }
                })
            }
        }
    }

    // Pause/resume WebView cleanly with Activity lifecycle
    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            val wv = webViewRef ?: return@LifecycleEventObserver
            when (event) {
                Lifecycle.Event.ON_PAUSE -> runCatching {
                    wv.onPause()
                    wv.pauseTimers()
                }
                Lifecycle.Event.ON_RESUME -> runCatching {
                    wv.onResume()
                    wv.resumeTimers()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(
        live.evaluation,
        live.detectedFen,
        live.orientationWhite,
        live.boardDetected,
        settings.ghostMode,
        settings.showSquareHeatmap,
        settings.showMaiaArrow,
        settings.showPremoveArrow,
        settings.showOpponentMoveGuess,
        settings.renderMoveAsSquare,
        settings.showArrowEvalLabels,
        settings.selectedArrowPaletteId,
        settings.selectedArrowStyleId,
        settings.arrowOpacity,
        settings.arrowThicknessScale,
        settings.maxPvArrows,
        settings.curvedKnightArrows,
        settings.showArrowRankBadges,
        rendererCrashed,
        pageLoaded
    ) {
        if (rendererCrashed || !pageLoaded) return@LaunchedEffect
        val js = AcasWebBridgeScripts.buildRenderJsCall(
            evaluation = live.evaluation,
            expectedFen = live.detectedFen,
            orientationWhite = live.orientationWhite,
            ghostMode = settings.ghostMode,
            showHeatmap = settings.showSquareHeatmap,
            showMaiaArrow = settings.showMaiaArrow,
            showPremoveArrow = settings.showPremoveArrow,
            showOpponentMoveGuess = settings.showOpponentMoveGuess,
            renderMoveAsSquare = settings.renderMoveAsSquare,
            showArrowEvalLabels = settings.showArrowEvalLabels,
            arrowPaletteId = settings.selectedArrowPaletteId,
            arrowStyleId = settings.selectedArrowStyleId,
            arrowOpacity = settings.arrowOpacity,
            arrowThicknessScale = settings.arrowThicknessScale,
            maxPvArrows = settings.maxPvArrows,
            curvedKnightArrows = settings.curvedKnightArrows,
            showArrowRankBadges = settings.showArrowRankBadges
        )
        runCatching { webViewRef?.evaluateJavascript(js, null) }
    }

    // Single source of truth for URL loading: avoids double-load race on 302 redirects & staggers cold start
    LaunchedEffect(webViewRef, live.currentUrl, rendererCrashed) {
        if (rendererCrashed) return@LaunchedEffect
        val wv = webViewRef ?: return@LaunchedEffect
        if (live.currentUrl != lastLoadedUrl) {
            if (lastLoadedUrl.isEmpty()) {
                delay(240L)
            }
            lastLoadedUrl = live.currentUrl
            pageLoaded = false
            runCatching { wv.loadUrl(live.currentUrl, LITE_REQUEST_HEADERS) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isFullscreen) {
                    Modifier.navigationBarsPadding()
                } else {
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                }
            ),
        verticalArrangement = Arrangement.spacedBy(if (isFullscreen) 0.dp else 8.dp)
    ) {
        // Frosted Glass Top Bar (hidden in Full-Screen Mode)
        if (!isFullscreen) {
            GlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiveChessSite.entries.forEach { site ->
                            val selected = live.activeSite == site
                            NeumorphicPill(
                                label = site.displayName,
                                selected = selected,
                                onClick = {
                                    if (rendererCrashed) {
                                        rendererCrashed = false
                                        webViewGeneration++
                                    }
                                    viewModel.selectLiveSite(site)
                                },
                                accent = theme.accentBright,
                                modifier = Modifier.testTag("live_site_chip_${site.id}")
                            )
                        }
                    }

                    NeumorphicIconButton(
                        icon = Icons.Filled.BarChart,
                        contentDescription = "Toggle Live Eval Bar",
                        active = showLiveEvalBar,
                        activeAccent = theme.accentBright,
                        tint = theme.textSecondary,
                        size = 44.dp,
                        onClick = { showLiveEvalBar = !showLiveEvalBar },
                        modifier = Modifier.testTag("live_eval_bar_toggle")
                    )

                    NeumorphicIconButton(
                        icon = Icons.Filled.Shield,
                        contentDescription = "Memory & Ad Shield",
                        active = liteShieldEnabled,
                        activeAccent = theme.accentBright,
                        tint = theme.textSecondary,
                        size = 44.dp,
                        onClick = {
                            liteShieldEnabled = !liteShieldEnabled
                            if (!rendererCrashed) {
                                pageLoaded = false
                                webViewRef?.reload()
                            }
                        },
                        modifier = Modifier.testTag("live_memory_shield_toggle")
                    )

                    NeumorphicIconButton(
                        icon = Icons.Filled.Fullscreen,
                        contentDescription = "Full Screen Live Board",
                        tint = theme.textPrimary,
                        size = 44.dp,
                        onClick = { viewModel.setFullscreen(true) },
                        modifier = Modifier.testTag("live_fullscreen_button")
                    )

                    NeumorphicIconButton(
                        icon = Icons.Filled.Layers,
                        contentDescription = locale.floatingHud,
                        active = overlaySnap.isRunning,
                        activeAccent = theme.accentBright,
                        tint = theme.secondary,
                        size = 44.dp,
                        onClick = {
                            if (overlaySnap.isRunning) {
                                FloatingHudService.stop(context)
                            } else if (Settings.canDrawOverlays(context)) {
                                FloatingHudService.start(context)
                            } else {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                context.startActivity(intent)
                            }
                        },
                        modifier = Modifier.testTag("live_overlay_service_toggle")
                    )

                    NeumorphicIconButton(
                        icon = Icons.Filled.Refresh,
                        contentDescription = "Reload Live Site",
                        tint = theme.textSecondary,
                        size = 44.dp,
                        onClick = {
                            if (rendererCrashed) {
                                rendererCrashed = false
                                lastLoadedUrl = ""
                                webViewGeneration++
                            } else {
                                pageLoaded = false
                                webViewRef?.reload()
                            }
                        },
                        modifier = Modifier.testTag("live_webview_reload")
                    )
                }

                if (pageProgress in 1..99 && !rendererCrashed) {
                    LinearProgressIndicator(
                        progress = { pageProgress / 100f },
                        color = theme.accentPrimary,
                        trackColor = theme.neuWellFill,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        // WebView Viewport + Live Vertical Eval Bar (No rounded RenderNode clip directly over WebView)
        val viewportContent: @Composable () -> Unit = {
            val isFreshEvalForBar = live.evaluation != null && live.evaluation?.fen == live.detectedFen
            Row(modifier = Modifier.fillMaxSize()) {
                if (showLiveEvalBar && !rendererCrashed) {
                    VerticalEvalBar(
                        scoreCpWhite = if (isFreshEvalForBar) (live.evaluation?.scoreCpWhite ?: 0) else (live.evaluation?.scoreCpWhite ?: 0),
                        mateIn = if (isFreshEvalForBar) live.evaluation?.mateIn else null,
                        orientationWhite = live.orientationWhite,
                        isLiveActive = live.boardDetected && isFreshEvalForBar,
                        modifier = Modifier.padding(end = 3.dp, top = 2.dp, bottom = 2.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                if (rendererCrashed) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        GlassCard(
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Crash Shield Active",
                                    tint = theme.tertiary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "WebView Renderer Shielded",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = theme.textPrimary
                                )
                            }
                            Text(
                                text = "The browser renderer for ${live.activeSite.displayName} hit device memory limits, so A.C.A.S isolated it cleanly without closing the app.",
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.textSecondary
                            )
                            NeumorphicButton(
                                onClick = {
                                    rendererCrashed = false
                                    pageLoaded = false
                                    lastLoadedUrl = ""
                                    liteShieldEnabled = true
                                    webViewGeneration++
                                },
                                isPrimary = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("webview_recover_reload")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = theme.onAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Reload ${live.activeSite.displayName}", color = theme.onAccent, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                NeumorphicButton(
                                    onClick = {
                                        rendererCrashed = false
                                        pageLoaded = false
                                        lastLoadedUrl = ""
                                        viewModel.selectLiveSite(LiveChessSite.LICHESS)
                                        webViewGeneration++
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Try Lichess", style = MaterialTheme.typography.labelMedium, color = theme.secondary)
                                }
                                NeumorphicButton(
                                    onClick = {
                                        viewModel.setFullscreen(false)
                                        viewModel.syncLiveBoardToStudio()
                                        onOpenInStudio()
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.GridView, contentDescription = null, tint = theme.accentBright, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Offline Board", style = MaterialTheme.typography.labelMedium, color = theme.accentBright)
                                }
                            }
                        }
                    }
                } else {
                    key(webViewGeneration) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("live_arena_webview"),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    setBackgroundColor(android.graphics.Color.parseColor("#161512"))
                                    // Keep renderer IMPORTANT and never waived so Android LMK doesn't SIGKILL (code -1)
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                                    }
                                    this.settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        databaseEnabled = false
                                        setGeolocationEnabled(false)
                                        useWideViewPort = true
                                        loadWithOverviewMode = true
                                        mediaPlaybackRequiresUserGesture = true
                                        allowFileAccess = false
                                        allowContentAccess = false
                                        setSupportZoom(false)
                                        builtInZoomControls = false
                                        displayZoomControls = false
                                        setSupportMultipleWindows(false)
                                        javaScriptCanOpenWindowsAutomatically = false
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                            offscreenPreRaster = false
                                        }
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                        userAgentString = userAgentString.replace("; wv", "")
                                    }

                                    addJavascriptInterface(
                                        AcasCommLinkJsBridge(
                                            mainHandler = mainHandler,
                                            onState = { fen, orient, host ->
                                                viewModel.onWebViewBoardState(fen, orient, host)
                                            },
                                            onStatus = { detected, host, orient ->
                                                viewModel.onWebViewBoardStatus(detected, host, orient)
                                            }
                                        ),
                                        "AcasCommLink"
                                    )

                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            pageProgress = newProgress
                                        }
                                    }

                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean = false

                                        override fun shouldInterceptRequest(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): WebResourceResponse? {
                                            val reqUrl = request?.url?.toString() ?: return null
                                            if (isBlockedHeavyAsset(reqUrl, liteShieldEnabled)) {
                                                return blockedEmptyResponse(reqUrl)
                                            }
                                            return super.shouldInterceptRequest(view, request)
                                        }

                                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                            super.onPageStarted(view, url, favicon)
                                            runCatching {
                                                view?.evaluateJavascript(AcasWebBridgeScripts.RENDERER_STABILITY_SHIM, null)
                                            }
                                        }

                                        override fun onPageCommitVisible(view: WebView?, url: String?) {
                                            super.onPageCommitVisible(view, url)
                                            runCatching {
                                                view?.evaluateJavascript(AcasWebBridgeScripts.RENDERER_STABILITY_SHIM, null)
                                            }
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            super.onPageFinished(view, url)
                                            pageLoaded = true
                                            runCatching {
                                                view?.evaluateJavascript(AcasWebBridgeScripts.RENDERER_STABILITY_SHIM, null)
                                                view?.evaluateJavascript(AcasWebBridgeScripts.INJECTION_SCRIPT, null)
                                            }
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: RenderProcessGoneDetail?
                                        ): Boolean {
                                            mainHandler.post {
                                                pageLoaded = false
                                                lastLoadedUrl = ""
                                                rendererCrashed = true
                                                view?.let { dead ->
                                                    runCatching {
                                                        dead.stopLoading()
                                                        dead.removeJavascriptInterface("AcasCommLink")
                                                        (dead.parent as? ViewGroup)?.removeView(dead)
                                                        dead.destroy()
                                                    }
                                                }
                                                if (webViewRef == view) webViewRef = null
                                            }
                                            return true
                                        }
                                    }

                                    webViewRef = this
                                }
                            },
                            onRelease = { wv ->
                                runCatching {
                                    wv.onPause()
                                    wv.stopLoading()
                                    wv.removeJavascriptInterface("AcasCommLink")
                                    (wv.parent as? ViewGroup)?.removeView(wv)
                                    wv.removeAllViews()
                                    wv.destroy()
                                }
                                if (webViewRef == wv) {
                                    webViewRef = null
                                }
                                lastLoadedUrl = ""
                            }
                        )
                    }

                    // Draggable Smoked Glass Floating Tactical Pill (strictly verified against fresh FEN)
                    val isFreshLiveEval = live.evaluation != null && live.evaluation?.fen == live.detectedFen
                    val topPv = if (isFreshLiveEval) live.evaluation?.pvLines?.firstOrNull() else null
                    val livePremoveSan = if (isFreshLiveEval && settings.showPremoveArrow) live.evaluation?.premoveSan else null
                    val pillShape = RoundedCornerShape(99.dp)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(pillOffsetX.roundToInt(), pillOffsetY.roundToInt()) }
                            .clip(pillShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        theme.glassDockTop.copy(alpha = if (settings.ghostMode) 0.45f else 0.90f),
                                        theme.glassDockBottom.copy(alpha = if (settings.ghostMode) 0.55f else 0.95f)
                                    )
                                )
                            )
                            .border(
                                width = 0.9.dp,
                                brush = Brush.linearGradient(listOf(theme.glassSpecularTop, theme.glassSpecularBottom)),
                                shape = pillShape
                            )
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    pillOffsetX = (pillOffsetX + dragAmount.x).coerceIn(0f, 680f)
                                    pillOffsetY = (pillOffsetY + dragAmount.y).coerceIn(0f, 900f)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("live_floating_hud_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (live.boardDetected && isFreshLiveEval) theme.accentBright else theme.tertiary)
                            )
                            Text(
                                text = when {
                                    !live.boardDetected -> "Waiting for board..."
                                    live.isEvaluating || !isFreshLiveEval -> "Analyzing..."
                                    settings.ghostMode -> "${locale.ghostMode} • ${topPv?.formattedScore ?: "+0.00"}"
                                    else -> "${topPv?.formattedScore ?: "+0.00"} • ${topPv?.movesSan?.firstOrNull() ?: "—"}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = theme.textPrimary
                            )
                            if (!settings.ghostMode && !livePremoveSan.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(Color(0x38D500F9))
                                        .border(0.7.dp, Color(0x99E040FB), RoundedCornerShape(99.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "⚡ $livePremoveSan",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF3B3FF)
                                    )
                                }
                            }
                        }
                    }

                    // Exit Fullscreen Floating Glass Button when in Fullscreen Mode
                    if (isFullscreen) {
                        NeumorphicIconButton(
                            icon = Icons.Filled.FullscreenExit,
                            contentDescription = "Exit Full Screen",
                            tint = theme.textPrimary,
                            size = 44.dp,
                            onClick = { viewModel.setFullscreen(false) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .testTag("live_exit_fullscreen_button")
                        )
                    }
                }
                }
            }
        }

        if (isFullscreen) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                viewportContent()
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(theme.neuWellFill)
                    .border(1.dp, theme.glassSpecularBottom)
                    .padding(2.dp)
            ) {
                viewportContent()
            }

            // Collapsible Smoked Glass Tactical HUD & LFM3 Coach Drawer
            GlassCard(
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val isFresh = live.evaluation != null && live.evaluation?.fen == live.detectedFen
                        val top = if (isFresh) live.evaluation?.pvLines?.firstOrNull() else null
                        Text(
                            text = when {
                                !live.boardDetected -> "Ad-Shielded • ${live.activeSite.displayName}"
                                !isFresh -> "Syncing live position..."
                                else -> "${locale.bestMove}: ${top?.movesSan?.firstOrNull() ?: "—"} (${top?.formattedScore ?: "+0.00"})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (live.boardDetected && isFresh) theme.accentBright else theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val maiaSan = if (isFresh) (live.evaluation?.opponentReplySan ?: live.evaluation?.maiaPredictionSan) else null
                        val premoveSan = if (isFresh && settings.showPremoveArrow) live.evaluation?.premoveSan else null
                        val premoveSafeTag = if (live.evaluation?.premoveIsSafe == true) "Safe" else "Spec"
                        Text(
                            text = when {
                                !premoveSan.isNullOrBlank() && !maiaSan.isNullOrBlank() ->
                                    "Opp: $maiaSan  •  ⚡ Premove: $premoveSan ($premoveSafeTag)"
                                !premoveSan.isNullOrBlank() ->
                                    "⚡ Premove: $premoveSan ($premoveSafeTag)  •  ${persona.name}"
                                !maiaSan.isNullOrBlank() ->
                                    "${locale.humanReply}: $maiaSan  •  ${persona.name} (${persona.titleBadge})"
                                else ->
                                    "${persona.name} (${persona.titleBadge} ${persona.rating})"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!premoveSan.isNullOrBlank()) Color(0xFFE58FFF) else theme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    NeumorphicIconButton(
                        icon = if (settings.ghostMode) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = locale.ghostMode,
                        active = settings.ghostMode,
                        activeAccent = theme.tertiary,
                        tint = theme.textSecondary,
                        size = 44.dp,
                        onClick = { viewModel.toggleGhostMode() },
                        modifier = Modifier.testTag("live_ghost_mode_button")
                    )

                    NeumorphicIconButton(
                        icon = Icons.Filled.RecordVoiceOver,
                        contentDescription = "Speak Coach Alert",
                        tint = theme.accentBright,
                        size = 44.dp,
                        onClick = { viewModel.triggerCoachAlert(forceSpeak = true) },
                        modifier = Modifier.testTag("live_speak_coach_button")
                    )

                    NeumorphicIconButton(
                        icon = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Mute Voice",
                        active = isMuted,
                        activeAccent = theme.danger,
                        tint = theme.textSecondary,
                        size = 44.dp,
                        onClick = { viewModel.toggleVoiceMute() }
                    )

                    NeumorphicIconButton(
                        icon = if (live.isHudExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                        contentDescription = "Toggle HUD",
                        tint = theme.textPrimary,
                        size = 44.dp,
                        onClick = { viewModel.setLiveHudExpanded(!live.isHudExpanded) },
                        modifier = Modifier.testTag("live_hud_collapse_button")
                    )
                }

                AnimatedVisibility(visible = live.isHudExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        HorizontalEvalBar(
                            scoreCpWhite = live.evaluation?.scoreCpWhite ?: 25,
                            mateIn = live.evaluation?.mateIn
                        )

                        NeumorphicWell(
                            cornerRadius = 16.dp,
                            contentPadding = PaddingValues(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = persona.avatarRes),
                                    contentDescription = persona.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(0.9.dp, theme.glassSpecularTop, CircleShape)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = coachAlert,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = theme.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                NeumorphicPill(
                                    label = "Studio",
                                    selected = false,
                                    leadingIcon = Icons.Filled.OpenInNew,
                                    accent = theme.secondary,
                                    onClick = {
                                        viewModel.syncLiveBoardToStudio()
                                        onOpenInStudio()
                                    },
                                    modifier = Modifier.testTag("live_open_in_studio_button")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
