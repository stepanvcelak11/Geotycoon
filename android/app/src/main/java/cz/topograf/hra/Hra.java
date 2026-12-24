package cz.topograf.hra;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.window.OnBackInvokedDispatcher;

import androidx.webkit.WebViewAssetLoader;

/** Jediné okno aplikace: na celou obrazovku ukazuje hru uloženou uvnitř aplikace. Nic nestahuje. */
public class Hra extends Activity {
    // Adresa se nesmí změnit, patří k ní uložený postup hráčů.
    private static final String DOMA = "https://appassets.androidplatform.net/";
    private WebView web;

    @Override protected void onCreate(Bundle stav) {
        super.onCreate(stav);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams p = getWindow().getAttributes();
            p.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= 30
                    ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                    : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(p);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::zpet);
        }
        spust();
    }

    private void spust() {
        final WebViewAssetLoader soubory = new WebViewAssetLoader.Builder()
                .addPathHandler("/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web = new WebView(this);
        web.setBackgroundColor(Color.rgb(93, 188, 255));
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setLongClickable(false);
        web.setOnLongClickListener(v -> true);
        web.setHapticFeedbackEnabled(false);
        WebSettings n = web.getSettings();
        n.setJavaScriptEnabled(true);
        n.setDomStorageEnabled(true);
        n.setMediaPlaybackRequiresUserGesture(false);
        n.setAllowFileAccess(false);
        n.setAllowContentAccess(false);
        n.setTextZoom(100);
        n.setSupportZoom(false);
        n.setUserAgentString(n.getUserAgentString() + " TopografApp/1");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return soubory.shouldInterceptRequest(r.getUrl());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.getUrl().toString().startsWith(DOMA)) return false;
                otevriVen(r.getUrl());
                return true;
            }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                // Systém uvolnil paměť: hra se načte znovu z uloženého postupu.
                v.destroy();
                web = null;
                if (!isFinishing()) spust();
                return true;
            }
        });
        setContentView(web);
        celaObrazovka();
        web.loadUrl(DOMA + "index.html");
    }

    private void otevriVen(Uri kam) {
        try { startActivity(new Intent(Intent.ACTION_VIEW, kam)); } catch (ActivityNotFoundException e) { /* v zařízení není prohlížeč */ }
    }

    @SuppressWarnings("deprecation")
    private void celaObrazovka() {
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController c = getWindow().getInsetsController();
            if (c == null) return;
            c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            c.hide(WindowInsets.Type.systemBars());
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    /** Zpět nejdřív zavírá okna ve hře. Teprve když není co zavřít, aplikace se schová na pozadí. */
    private void zpet() {
        if (web == null) { moveTaskToBack(true); return; }
        web.evaluateJavascript("!!(window.zpet && window.zpet())", v -> { if (!"true".equals(v)) moveTaskToBack(true); });
    }

    // Od Androidu 13 volá zpět dispečer zaregistrovaný v onCreate, tohle je pro starší systémy.
    @SuppressLint("GestureBackNavigation") @SuppressWarnings("deprecation")
    @Override public void onBackPressed() { zpet(); }

    @Override public void onWindowFocusChanged(boolean ma) { super.onWindowFocusChanged(ma); if (ma) celaObrazovka(); }
    @Override protected void onPause() { if (web != null) web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); }
    @Override protected void onDestroy() { if (web != null) { web.destroy(); web = null; } super.onDestroy(); }
}
