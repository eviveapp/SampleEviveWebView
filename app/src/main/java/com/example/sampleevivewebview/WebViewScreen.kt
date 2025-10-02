package com.example.sampleevivewebview

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebResourceRequest
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.sampleevivewebview.ui.theme.SampleEviveWebViewTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


class MainActivity : ComponentActivity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SampleEviveWebViewTheme {
                WebViewScreen()
            }
        }
    }
}

@Composable
fun WebViewScreen() {
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(start = 24.dp, end = 24.dp, bottom = 24.dp, top = 48.dp)) {

        // --- WebView without shouldOverrideUrlLoading ---
    val webViewNoOverride = remember { mutableStateOf<WebView?>(null) }

        Text(
            text = "https://www.getevive.com/draftkings/app",
            modifier = Modifier.padding(bottom = 4.dp),
            fontSize = 20.sp // Heading size
        )

        Text(
            "WebView without shouldOverrideUrlLoading to handle intent:// will result in 'Webpage not available'", 
            modifier = Modifier.padding(bottom = 4.dp),
            fontSize = 12.sp,
        )
        Button(
            onClick = { webViewNoOverride.value?.loadUrl("https://www.getevive.com/draftkings/app") },
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Text("Open in WebView")
        }
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                    loadUrl("about:blank")
                    webViewNoOverride.value = this
                }
            },
            modifier = Modifier
                .weight(1f)
                .border(2.dp, Color.Gray)
                .padding(4.dp)
        )

        // --- WebView with shouldOverrideUrlLoading ---
    val webViewWithOverride = remember { mutableStateOf<WebView?>(null) }
        Text(
            "WebView with shouldOverrideUrlLoading to handle intent:// will open Play Store", 
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),    
            fontSize = 12.sp,
        )
        Button(
            onClick = { webViewWithOverride.value?.loadUrl("https://www.getevive.com/draftkings/app") },
            modifier = Modifier.padding(bottom = 4.dp)
        ) {
            Text("Open in WebView")
        }
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val url = request?.url?.toString() ?: ""
                            if (!url.startsWith("intent://play.google.com/")) {
                                return false
                            }
                            
                            try {
                                val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                                if (intent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(intent)
                                } else {
                                    val fallbackUrl = intent.getStringExtra("browser_fallback_url")
                                    if (fallbackUrl != null) {
                                        view?.loadUrl(fallbackUrl)
                                    }
                                }
                            } catch (_: Exception) { }
                            return true
                        }
                    }
                    settings.javaScriptEnabled = true
                    settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                    loadUrl("about:blank")
                    webViewWithOverride.value = this
                }
            },
            modifier = Modifier
                .weight(1f)
                .border(2.dp, Color.Gray)
                .padding(4.dp)
        )
        val context = LocalContext.current
        Text(
            "Alternatively, open in an external browser", 
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
            fontSize = 12.sp,
        )
        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.getevive.com/draftkings/app"))
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open in Browser")
        }
    }
}