package com.rakaztech.pov

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.GeolocationPermissions
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebViewAssetLoader

/**
 * SAYYER: نسخة طبق الأصل من pov.rakaztech.com (نفس الأقسام والترتيب والشكل والخريطة وصفحة المكان واللايكات).
 * الصفحة تنقرا من الموقع مباشرة، فأي تحديث بالموقع يوصل التطبيق فوراً.
 * بدون نت: تفتح نسخة محفوظة داخل التطبيق من الدليل.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        const val SITE = "https://pov.rakaztech.com/"
        const val SITE_HOST = "pov.rakaztech.com"
        const val PRIVACY = "https://rakaztech.com/pov-privacy.html"
        private const val ASSET_HOST = "appassets.androidplatform.net"
        private const val OFFLINE = "https://$ASSET_HOST/assets/site/index.html"
    }

    lateinit var review: ReviewGate
    private lateinit var web: WebView
    private var ready = false
    private var showingOffline = false

    private var geoCallback: GeolocationPermissions.Callback? = null
    private var geoOrigin: String? = null
    private val askLocation = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        val ok = res.values.any { it }
        geoCallback?.invoke(geoOrigin, ok, false)
        geoCallback = null
    }

    private val assetLoader by lazy {
        WebViewAssetLoader.Builder()
            .setDomain(ASSET_HOST)
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        splash.setKeepOnScreenCondition { !ready }

        review = ReviewGate(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        // الشريط العلوي زيتوني مثل واجهة الموقع، والسفلي كريمي مثل خلفية الدليل
        val root = FrameLayout(this).apply { setBackgroundColor(ContextCompat.getColor(context, R.color.olive)) }
        val bottomBar = View(this).apply { setBackgroundColor(ContextCompat.getColor(context, R.color.cream)) }
        web = WebView(this).apply { setBackgroundColor(ContextCompat.getColor(context, R.color.olive)) }
        root.addView(web, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        root.addView(bottomBar, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, android.view.Gravity.BOTTOM))
        setContentView(root)

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            (web.layoutParams as FrameLayout.LayoutParams).setMargins(bars.left, bars.top, bars.right, maxOf(bars.bottom, ime.bottom))
            web.requestLayout()
            bottomBar.layoutParams = (bottomBar.layoutParams as FrameLayout.LayoutParams).apply { height = bars.bottom }
            WindowInsetsCompat.CONSUMED
        }

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true          // اللايكات تنحفظ مثل الموقع
            setGeolocationEnabled(true)       // «الأقرب لك» بالخريطة
            mediaPlaybackRequiresUserGesture = true
            cacheMode = WebSettings.LOAD_DEFAULT
            loadWithOverviewMode = true
            useWideViewPort = true
            setSupportMultipleWindows(false)
            allowFileAccess = false
            userAgentString = "$userAgentString SayyerApp/${BuildConfig.VERSION_NAME}"
        }
        web.addJavascriptInterface(AppBridge(this), "SayyerApp")
        web.webViewClient = Client()
        web.webChromeClient = Chrome()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // الموقع يسكّر صفحة المكان والخريطة بالرجوع، مثل زر الرجوع بالمتصفح
                if (web.canGoBack()) web.goBack() else finish()
            }
        })

        if (savedInstanceState != null) web.restoreState(savedInstanceState)
        else web.loadUrl(intent?.data?.takeIf { it.host == SITE_HOST }?.toString() ?: SITE)
        // لا تخلي الشاشة الافتتاحية تطوّل لو النت بطيء
        root.postDelayed({ ready = true }, 2500)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.data?.takeIf { it.host == SITE_HOST }?.let { web.loadUrl(it.toString()) }
    }

    override fun onResume() {
        super.onResume()
        review.sessionStarted()
        web.onResume()
    }

    override fun onPause() {
        web.onPause()
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    // ---------- أزرار القائمة ----------

    /** «قيّم التطبيق»: صفحة التطبيق بجوجل بلاي */
    fun openStoreListing() {
        val id = BuildConfig.APPLICATION_ID
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$id")).apply {
                setPackage("com.android.vending")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (_: ActivityNotFoundException) {
            openExternal("https://play.google.com/store/apps/details?id=$id")
        }
    }

    fun shareApp() {
        val text = "SAYYER: دليلك الكامل بالكويت\nhttps://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
        startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text)
        }, null))
    }

    fun openExternal(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) { }
    }

    private val appJs by lazy { resources.assets.open("app.js").bufferedReader().use { it.readText() } }

    private fun injectAppLayer(view: WebView) {
        view.evaluateJavascript(appJs, null)
    }

    // ---------- WebView ----------

    private inner class Client : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            if (!request.isForMainFrame) return false
            val uri = request.url
            if (uri.host == SITE_HOST || uri.host == ASSET_HOST) return false
            // انستقرام، قوقل ماب، المنيو، تيك توك… تفتح بتطبيقاتها
            when (uri.scheme) {
                "http", "https", "tel", "mailto", "geo", "intent" -> {
                    if (uri.scheme == "intent") {
                        try {
                            startActivity(Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME))
                        } catch (_: Exception) { }
                    } else openExternal(uri.toString())
                }
            }
            return true
        }

        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
            assetLoader.shouldInterceptRequest(request.url)

        override fun onPageFinished(view: WebView, url: String) {
            ready = true
            injectAppLayer(view)
        }

        override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
            if (request.isForMainFrame && !showingOffline && request.url.host == SITE_HOST) {
                // ما فيه نت: نفتح النسخة المحفوظة من الدليل
                showingOffline = true
                view.loadUrl(OFFLINE)
            }
        }
    }

    private inner class Chrome : WebChromeClient() {
        override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
            val granted = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (granted) { callback.invoke(origin, true, false); return }
            geoOrigin = origin; geoCallback = callback
            askLocation.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }
}
