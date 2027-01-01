package com.fencerace.game;

import android.app.Activity;
import android.util.DisplayMetrics;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.FrameLayout;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;

import java.util.concurrent.atomic.AtomicBoolean;

/* AdMob for the game: a banner under the home pages and a full-screen ad between games.
   The page calls it through window.AndroidAds. */
public class Ads {
    private final Activity act;
    private final WebView web;
    private final FrameLayout slot;
    private final AtomicBoolean started = new AtomicBoolean(false);
    private AdView banner;
    private volatile InterstitialAd inter;
    private volatile boolean wantBanner = false, bannerLoaded = false;

    public Ads(Activity act, WebView web, FrameLayout slot) { this.act = act; this.web = web; this.slot = slot; }

    /* Asks for consent where the law needs it (EEA, UK), then starts ads. */
    public void start() {
        ConsentInformation ci = UserMessagingPlatform.getConsentInformation(act);
        ci.requestConsentInfoUpdate(act, new ConsentRequestParameters.Builder().build(),
            () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(act, err -> { if (ci.canRequestAds()) init(); }),
            err -> { if (ci.canRequestAds()) init(); });
        if (ci.canRequestAds()) init();
    }

    private void init() {
        if (started.getAndSet(true)) return;
        MobileAds.initialize(act, status -> act.runOnUiThread(() -> { loadBanner(); loadInterstitial(); }));
    }

    private void loadBanner() {
        String unit = act.getString(R.string.admob_banner);
        if (unit.trim().isEmpty()) return;   /* no banner unit set up yet */
        DisplayMetrics dm = act.getResources().getDisplayMetrics();
        int widthDp = (int) (dm.widthPixels / dm.density);
        banner = new AdView(act);
        banner.setAdUnitId(unit);
        banner.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(act, widthDp));
        banner.setAdListener(new AdListener() {
            @Override public void onAdLoaded() { bannerLoaded = true; showSlot(); }
        });
        slot.removeAllViews();
        slot.addView(banner);
        banner.loadAd(new AdRequest.Builder().build());
    }

    private void showSlot() { slot.setVisibility(wantBanner && bannerLoaded ? View.VISIBLE : View.GONE); }

    private void loadInterstitial() {
        InterstitialAd.load(act, act.getString(R.string.admob_interstitial), new AdRequest.Builder().build(),
            new InterstitialAdLoadCallback() {
                @Override public void onAdLoaded(InterstitialAd ad) { inter = ad; }
                @Override public void onAdFailedToLoad(LoadAdError e) { inter = null; }
            });
    }

    private void closed() {
        act.runOnUiThread(() -> {
            web.evaluateJavascript("window.frAdClosed&&window.frAdClosed()", null);
            loadInterstitial();
        });
    }

    /* Show or hide the banner (the page hides it during games). */
    @JavascriptInterface
    public void setBanner(boolean on) { wantBanner = on; act.runOnUiThread(this::showSlot); }

    /* Shows the full-screen ad if one is ready; the page waits for frAdClosed() when this returns true. */
    @JavascriptInterface
    public boolean showInterstitial() {
        final InterstitialAd ad = inter;
        if (ad == null) return false;
        inter = null;
        act.runOnUiThread(() -> {
            ad.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override public void onAdDismissedFullScreenContent() { closed(); }
                @Override public void onAdFailedToShowFullScreenContent(AdError e) { closed(); }
            });
            ad.show(act);
        });
        return true;
    }

    public void pause() { if (banner != null) banner.pause(); }
    public void resume() { if (banner != null) banner.resume(); }
    public void destroy() { if (banner != null) banner.destroy(); }
}
