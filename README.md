# SampleEviveWebView

This is a sample Android app demonstrating how to handle Play Store links (and other `intent://` URLs) in an embedded WebView, specifically for the [Evive](https://www.getevive.com) app.

## Features

- **Two WebViews for Comparison**
  - **Default WebView:** Shows what happens when you do not handle `intent://` links (they fail to open).
  - **Custom WebView:** Demonstrates how to intercept and handle `intent://` links, allowing Play Store links (and other app intents) to open correctly.

- **Open in Browser Button**
  - Lets users open the Evive app link in their device's default browser.

## Why?

Many apps embed web content, but Play Store links (and other app links) often use the `intent://` scheme, which is not handled by default in Android's WebView. This sample shows how to intercept and handle those links so users get the expected experience.

## How it works

- The **first WebView** is a plain WebView. If you click a Play Store link, you'll see an error.
- The **second WebView** overrides `shouldOverrideUrlLoading` to detect `intent://` links and launch them using Android's `Intent` system. If the intent can't be handled, it falls back to a browser URL if provided.
- The **Open in Browser** button demonstrates opening the same link in the user's default browser.

## Usage

1. Clone this repo and open in Android Studio.
2. Run the app on a device or emulator.
3. Use the buttons to load the Evive app link in each WebView, or open it in your browser.
4. Try links that would open the Play Store or other apps to see the difference between the two WebViews.

## Key Code

```kotlin
override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
    val url = request?.url?.toString() ?: ""
    if (url.startsWith("intent://")) {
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
    return false
}
```
