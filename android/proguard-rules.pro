# The page calls these through window.AndroidAds: keep them and their names.
-keepclassmembers class com.fencerace.game.Ads { @android.webkit.JavascriptInterface <methods>; }
-keepattributes JavascriptInterface
-dontwarn android.media.LoudnessCodecController$OnLoudnessCodecUpdateListener
-dontwarn android.media.LoudnessCodecController
