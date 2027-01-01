package com.fencerace.game;

import android.app.Activity;
import android.webkit.ValueCallback;

/* Leaves the app when the page had nothing left to step back from. */
public class BackResult implements ValueCallback<String> {
    private final Activity a;
    public BackResult(Activity a) { this.a = a; }
    @Override public void onReceiveValue(String r) { if (!"true".equals(r)) a.finish(); }
}
