package org.getscol.gscol.feature.common_media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.readValue
import platform.CoreGraphics.CGRectZero
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.WebKit.WKNavigation
import platform.WebKit.WKNavigationDelegateProtocol
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
@Composable
actual fun PlatformWebView(
    url: String,
    modifier: Modifier,
    htmlContent: String?,
    onUrlChanged: (String) -> Unit,
    onLoadingChanged: (Boolean) -> Unit,
) {
    val currentOnLoadingChanged by rememberUpdatedState(onLoadingChanged)

    // Tracks what was handed to the web view last, so recompositions (the loading
    // flag flipping, for one) don't restart the load and spin forever.
    val loadedContent = remember { arrayOfNulls<String>(1) }
    val loadingDelegate = remember {
        LoadingNavigationDelegate { isLoading -> currentOnLoadingChanged(isLoading) }
    }

    UIKitView(
        modifier = modifier,
        factory = {
            val config = WKWebViewConfiguration()
            WKWebView(frame = CGRectZero.readValue(), configuration = config).apply {
                navigationDelegate = loadingDelegate
            }
        },
        update = { webView ->
            val content = htmlContent?.takeIf { it.isNotBlank() } ?: url
            if (loadedContent[0] != content) {
                loadedContent[0] = content
                when {
                    !htmlContent.isNullOrBlank() -> webView.loadHTMLString(htmlContent, null)
                    else -> NSURL(string = url)?.let { webView.loadRequest(NSURLRequest(it)) }
                }
                onUrlChanged(url)
            }
        },
    )
}

private class LoadingNavigationDelegate(
    private val onLoadingChanged: (Boolean) -> Unit,
) : NSObject(), WKNavigationDelegateProtocol {

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didStartProvisionalNavigation: WKNavigation?) {
        onLoadingChanged(true)
    }

    @ObjCSignatureOverride
    override fun webView(webView: WKWebView, didFinishNavigation: WKNavigation?) {
        onLoadingChanged(false)
    }

    @ObjCSignatureOverride
    override fun webView(
        webView: WKWebView,
        didFailNavigation: WKNavigation?,
        withError: NSError,
    ) {
        onLoadingChanged(false)
    }

    @ObjCSignatureOverride
    override fun webView(
        webView: WKWebView,
        didFailProvisionalNavigation: WKNavigation?,
        withError: NSError,
    ) {
        onLoadingChanged(false)
    }
}
