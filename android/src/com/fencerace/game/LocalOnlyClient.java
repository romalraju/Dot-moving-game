package com.fencerace.game;

import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/* Keeps the app on its own page: no link can send the WebView to another site. */
public class LocalOnlyClient extends WebViewClient {
    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
        String scheme = req.getUrl().getScheme();
        return scheme == null || !scheme.equals("file");
    }
}
