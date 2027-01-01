package com.fencerace.game;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

/* Fence Race: the game page in a full-screen WebView. */
public class MainActivity extends Activity {
    private WebView web;
    private Ads ads;

    /* The phone's back button steps back inside the game before leaving the app. */
    private static final String BACK_JS =
        "(function(){var g=function(i){return document.getElementById(i)},v=function(i){var e=g(i);return !!e&&!e.hidden};" +
        "if(g('emoPick')&&!g('emoPick').hidden){g('emo').click();return true}" +
        "if(v('sheet')){g('shX').click();return true}" +
        "if(v('matchView')){g('mmCancel').click();return true}" +
        "if(v('gameView')){var l=g('leave');if(l&&g('wait').classList.contains('show')){l.click();return true}g('home').click();return true}" +
        "var p=document.querySelector('#bnav [data-tab=\"play\"]');if(p&&p.getAttribute('aria-current')!=='page'){p.click();return true}" +
        "return false})()";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        if (Build.VERSION.SDK_INT >= 26) {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        } else {
            w.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#F4F6FA"));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setTextZoom(100);
        s.setSupportZoom(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new LocalOnlyClient());
        /* the page fills the screen; the banner sits under it on the home pages */
        FrameLayout slot = new FrameLayout(this);
        slot.setBackgroundColor(Color.WHITE);
        slot.setVisibility(View.GONE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(web, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(slot, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        ads = new Ads(this, web, slot);
        web.addJavascriptInterface(ads, "AndroidAds");
        ads.start();
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript(BACK_JS, new BackResult(this));
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override protected void onPause() { super.onPause(); web.onPause(); ads.pause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); ads.resume(); }
    @Override protected void onDestroy() { ads.destroy(); web.destroy(); super.onDestroy(); }
}
