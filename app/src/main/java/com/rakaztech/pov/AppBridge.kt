package com.rakaztech.pov

import android.webkit.JavascriptInterface

/** الجسر بين صفحة الدليل والتطبيق: window.SayyerApp */
class AppBridge(private val a: MainActivity) {
    @JavascriptInterface fun placeOpened() = a.runOnUiThread { a.review.placeOpened() }
    @JavascriptInterface fun placeClosed() = a.runOnUiThread { a.review.placeClosed(a) }
    @JavascriptInterface fun placeLiked() = a.runOnUiThread { a.review.placeLiked(a) }
    @JavascriptInterface fun rate() = a.runOnUiThread { a.openStoreListing() }
    @JavascriptInterface fun share() = a.runOnUiThread { a.shareApp() }
    @JavascriptInterface fun privacy() = a.runOnUiThread { a.openExternal(MainActivity.PRIVACY) }
    @JavascriptInterface fun version(): String = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
}
