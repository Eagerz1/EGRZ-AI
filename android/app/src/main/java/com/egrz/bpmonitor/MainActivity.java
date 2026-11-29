package com.egrz.bpmonitor;

import android.app.Activity;
import android.content.*;
import android.os.*;
import android.webkit.*;

public class MainActivity extends Activity {
    WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Alerts.ensureChannel(this);
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        web = new WebView(this);
        web.setBackgroundColor(0xFF000000);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override protected void onResume() {
        super.onResume();
        SharedPreferences p = getSharedPreferences("bp", 0);
        String fired = p.getString("fired", null);
        if (fired != null) {
            p.edit().remove("fired").apply();
            web.postDelayed(() -> web.evaluateJavascript("window.onNativeAlarm&&onNativeAlarm('" + fired + "')", null), 600);
        }
    }

    class Bridge {
        @JavascriptInterface public void schedule(int seconds, String kind) { Alerts.schedule(MainActivity.this, System.currentTimeMillis() + seconds * 1000L, kind); }
        @JavascriptInterface public void cancel() { Alerts.cancel(MainActivity.this); }
        @JavascriptInterface public long pendingAt() { return getSharedPreferences("bp", 0).getLong("at", 0); }
        @JavascriptInterface public String pendingKind() { return getSharedPreferences("bp", 0).getString("kind", "high"); }
        @JavascriptInterface public void alert(String title, String body) { Alerts.notify(MainActivity.this, title, body); }
        @JavascriptInterface public void stop() { Alerts.stop(MainActivity.this); }
    }
}
