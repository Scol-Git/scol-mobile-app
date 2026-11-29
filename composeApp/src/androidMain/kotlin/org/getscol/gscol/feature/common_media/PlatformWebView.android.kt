package org.getscol.gscol.feature.common_media

import android.graphics.Bitmap
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.getscol.gscol.core.utils.AppLogger

@Composable
actual fun PlatformWebView(
    url: String,
    modifier: Modifier,
    htmlContent: String?,
    onUrlChanged: (String) -> Unit,
    onLoadingChanged: (Boolean) -> Unit,
) {
    val currentOnLoadingChanged by rememberUpdatedState(onLoadingChanged)

    // Tracks what was handed to the WebView last, so recompositions (the loading
    // flag flipping, for one) don't restart the load and spin forever.
    val loadedContent = remember { arrayOfNulls<String>(1) }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        currentOnLoadingChanged(true)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        currentOnLoadingChanged(false)
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?,
                    ) {
                        if (request?.isForMainFrame == true) currentOnLoadingChanged(false)
                    }
                }
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
            }
        },
        update = { webView ->
            val content = htmlContent?.takeIf { it.isNotBlank() } ?: url
            if (loadedContent[0] != content) {
                loadedContent[0] = content
                when {
                    !htmlContent.isNullOrBlank() -> {
                        AppLogger.d("PlatformWebViewAndroid", "Loading HTML content")
                        webView.loadDataWithBaseURL(
                            null,
                            htmlContent,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                    else -> {
                        AppLogger.d("PlatformWebViewAndroid", "Loading URL: $url")
                        webView.loadUrl(url)
                    }
                }
                onUrlChanged(url)
            }
        },
    )
}
