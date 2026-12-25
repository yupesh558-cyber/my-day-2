package com.example.myday;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;

// Unofficial. The student signs in on the university page; no password is read or saved.
public class SyncActivity extends Activity {
    // Guesses the column names; adjust after seeing the real attendance table.
    private static final String READ =
        "(function(){var out=[];document.querySelectorAll('table').forEach(function(t){" +
        "var rows=Array.from(t.rows);if(rows.length<2)return;" +
        "var h=Array.from(rows[0].cells).map(function(c){return c.textContent.toLowerCase()});" +
        "function col(list){for(var k of list){var i=h.findIndex(function(x){return k.test(x)});if(i>=0)return i}return -1}" +
        "var n=col([/course name|subject name|title/,/course|subject/])," +
        "a=col([/eligible.*attended/,/attended/])," +
        "d=col([/eligible.*(deliver|held|conduct)/,/deliver|held|conduct|total class/]);" +
        "if(n<0||a<0||d<0)return;rows.slice(1).forEach(function(r){var c=r.cells;" +
        "if(c[n]&&c[a]&&c[d])out.push({name:c[n].textContent.trim()," +
        "att:parseFloat(c[a].textContent),total:parseFloat(c[d].textContent)})})});return out})()";

    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        Button button = new Button(this);
        button.setText("Unofficial: open Attendance, then tap to Import");
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String host = r.getUrl().getHost();
                boolean ok = "https".equals(r.getUrl().getScheme()) && host != null
                        && (host.equals("cuchd.in") || host.endsWith(".cuchd.in"));
                return !ok;
            }
        });
        button.setOnClickListener(x -> web.evaluateJavascript(READ, rows -> {
            setResult(RESULT_OK, new Intent().putExtra("rows", rows));
            finish();
        }));
        box.addView(button);
        box.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(box);
        web.loadUrl("https://uims.cuchd.in/");
    }

    @Override
    protected void onDestroy() {
        CookieManager.getInstance().removeAllCookies(null);
        web.destroy();
        super.onDestroy();
    }
}
