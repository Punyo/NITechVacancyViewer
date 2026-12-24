package com.punyo.nitechvacancyviewer.core.data.room

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.punyo.nitechvacancyviewer.core.data.auth.AuthSession
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val BASE_URL = "https://rpxkyomu.ict.nitech.ac.jp"
private const val MAIN_MENU_URL =
    "https://rpxkyomu.ict.nitech.ac.jp/campusweb/campussmart.do?page=main"
private const val FLOWEXECUTIONKEY_URL =
    "https://rpxkyomu.ict.nitech.ac.jp/campusweb/campussquare.do?_flowId=KHW0001300-flow"

internal sealed interface CampusSquareWebFetchFailure {
    data object NetworkUnavailable : CampusSquareWebFetchFailure

    data class HttpError(
        val statusCode: Int,
    ) : CampusSquareWebFetchFailure
}

internal class CampusSquareWebFetchException(
    val failure: CampusSquareWebFetchFailure,
) : Exception()

internal class CampusSquareWebFetcher
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val authSession: AuthSession,
) {
    // WebViewはウィンドウに載せないため、View#postは載るまで実行されない。メインスレッドへの投入にはHandlerを使う
    private val mainHandler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    suspend fun fetchRoomsHtml(): String =
        withContext(Dispatchers.Main) {
            val sso4Cookie =
                checkNotNull(authSession.token) { "AuthSession has no token" }
            suspendCancellableCoroutine { continuation ->
                val finished = AtomicBoolean(false)
                val webView = WebView(context)

                fun finish(result: () -> Unit) {
                    if (finished.compareAndSet(false, true)) {
                        mainHandler.post {
                            webView.stopLoading()
                            webView.destroy()
                        }
                        result()
                    }
                }

                fun fail(failure: CampusSquareWebFetchFailure) {
                    finish {
                        if (continuation.isActive) {
                            continuation.resumeWithException(CampusSquareWebFetchException(failure))
                        }
                    }
                }

                continuation.invokeOnCancellation {
                    if (finished.compareAndSet(false, true)) {
                        mainHandler.post {
                            webView.stopLoading()
                            webView.destroy()
                        }
                    }
                }

                webView.apply {
                    webViewClient =
                        object : WebViewClient() {
                            override fun onPageFinished(
                                view: WebView?,
                                url: String?,
                            ) {
                                super.onPageFinished(view, url)
                                // URLにflowExecutionKeyが含まれている=日表示の「施設利用状況参照」ページが開かれている
                                // 週表示の「施設利用状況参照」ページへのURLを抽出する
                                url?.let {
                                    if (url == MAIN_MENU_URL) {
                                        view?.loadUrl(FLOWEXECUTIONKEY_URL)
                                    }
                                    if (url.contains("flowExecutionKey")) {
                                        view?.loadUrl("javascript:window.Extractor.reservationTableDayURLExtractor(document.getElementsByTagName('html')[0].outerHTML);")
                                    }
                                }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?,
                            ) {
                                if (shouldFailFetch(request)) {
                                    fail(CampusSquareWebFetchFailure.NetworkUnavailable)
                                }
                                super.onReceivedError(view, request, error)
                            }

                            override fun onReceivedHttpError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                errorResponse: WebResourceResponse?,
                            ) {
                                if (shouldFailFetch(request)) {
                                    errorResponse?.let {
                                        fail(CampusSquareWebFetchFailure.HttpError(it.statusCode))
                                    }
                                }
                                super.onReceivedHttpError(view, request, errorResponse)
                            }
                        }
                    settings.javaScriptEnabled = true
                    visibility = View.GONE
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun callbackHTML(html: String) {
                                finish {
                                    if (continuation.isActive) {
                                        continuation.resume(html)
                                    }
                                }
                            }
                        },
                        "callback",
                    )
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun reservationTableDayURLExtractor(html: String) {
                                val regex = """<a href=["']([^"']+)["']>週表示""".toRegex()
                                val matchResult = regex.find(html)
                                if (matchResult == null) {
                                    // 「週表示」のアンカーが見つからない＝もうすでに週表示になっている
                                    // HTMLをコールバック
                                    mainHandler.post {
                                        loadUrl("javascript:window.callback.callbackHTML(document.documentElement.outerHTML);")
                                    }
                                } else {
                                    // 「週表示」のアンカーが見つかった＝週表示に変更する
                                    val url = BASE_URL + matchResult.groupValues[1]
                                    mainHandler.post {
                                        loadUrl(Jsoup.parse(url).text())
                                    }
                                }
                            }
                        },
                        "Extractor",
                    )
                    CookieManager.getInstance().setAcceptCookie(true)
                    CookieManager.getInstance().setCookie(
                        "https://rpxkyomu.ict.nitech.ac.jp/",
                        "sso4cookie=$sso4Cookie",
                    )
                    // authorizationErrorを回避するためにメインページを開く
                    loadUrl(MAIN_MENU_URL)
                }
            }
        }
}

// 画像やJavaScriptなどのsubresourceの失敗では、取得全体を失敗にしない
private fun shouldFailFetch(request: WebResourceRequest?): Boolean =
    request != null && request.isForMainFrame && request.url.toString() != MAIN_MENU_URL
