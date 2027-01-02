package cz.topograf.hra;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Base64;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.window.OnBackInvokedDispatcher;

import androidx.core.content.FileProvider;
import androidx.webkit.WebViewAssetLoader;

import com.google.android.play.core.review.ReviewManager;
import com.google.android.play.core.review.ReviewManagerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Locale;

/** Jediné okno aplikace: na celou obrazovku ukazuje hru uloženou uvnitř aplikace. Nic nestahuje. */
public class Hra extends Activity {
    // Adresa se nesmí změnit, patří k ní uložený postup hráčů.
    private static final String DOMA = "https://appassets.androidplatform.net/";
    private WebView web;
    private int pady;
    private long posledniPad;
    private boolean setrne; // po pádu vykreslování se hra spustí s lehčí grafikou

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
            @Override public void onPageFinished(WebView v, String url) { posliVyrez(v.getRootWindowInsets()); }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                if (r.getUrl().toString().startsWith(DOMA)) return false;
                otevriVen(r.getUrl());
                return true;
            }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                // Systém uvolnil paměť: hra se načte znovu z uloženého postupu.
                boolean nase = v == web;
                if (nase) web = null;
                if (v.getParent() instanceof ViewGroup) ((ViewGroup) v.getParent()).removeView(v);
                v.destroy();
                if (nase && !isFinishing()) {
                    long ted = SystemClock.elapsedRealtime();
                    pady = ted - posledniPad < 180_000 ? pady + 1 : 1; posledniPad = ted;
                    if (pady > 3) nejde(); else { setrne = true; spust(); }
                }
                return true;
            }
        });
        web.addJavascriptInterface(new Most(), "TopografApp");
        web.setOnApplyWindowInsetsListener((v, i) -> { posliVyrez(i); return v.onApplyWindowInsets(i); });
        setContentView(web);
        celaObrazovka();
        web.loadUrl(DOMA + "index.html" + (setrne ? "#setrne" : ""));
    }

    /** Výřez displeje v bodech stránky. Starší WebView ho stránce samo neřekne, hra si vezme větší z obou hodnot. */
    private void posliVyrez(WindowInsets i) {
        if (web == null || i == null || Build.VERSION.SDK_INT < 28) return;
        DisplayCutout c = i.getDisplayCutout();
        float h = getResources().getDisplayMetrics().density;
        int l = c == null ? 0 : c.getSafeInsetLeft(), t = c == null ? 0 : c.getSafeInsetTop();
        int r = c == null ? 0 : c.getSafeInsetRight(), b = c == null ? 0 : c.getSafeInsetBottom();
        web.evaluateJavascript(String.format(Locale.US,
                "(s=>{s.setProperty('--al','%.1fpx');s.setProperty('--at','%.1fpx');s.setProperty('--ar','%.1fpx');s.setProperty('--ab','%.1fpx')})(document.documentElement.style)",
                l / h, t / h, r / h, b / h), null);
    }

    /** Co smí hra chtít po telefonu. Stránka je jen naše vlastní, z internetu se do okna nic nenačítá. */
    private final class Most {
        @JavascriptInterface public void cukni(int sila) {
            final int druh = sila < 2 ? HapticFeedbackConstants.VIRTUAL_KEY
                    : Build.VERSION.SDK_INT < 30 ? HapticFeedbackConstants.LONG_PRESS
                    : sila < 3 ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.LONG_PRESS;
            runOnUiThread(() -> getWindow().getDecorView().performHapticFeedback(druh));
        }

        /** Má hráč v telefonu nastavené zvětšené písmo? Hra si pak sama zapne větší. */
        @JavascriptInterface public boolean velkePismo() { return getResources().getConfiguration().fontScale >= 1.15f; }

        @JavascriptInterface public void nezhasni(boolean ano) {
            runOnUiThread(() -> {
                if (ano) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            });
        }

        /** Okno Google Play pro hodnocení. Jestli se ukáže, rozhoduje Google Play, hra se to nedozví. */
        @JavascriptInterface public void ohodnot() {
            runOnUiThread(() -> {
                ReviewManager m = ReviewManagerFactory.create(Hra.this);
                m.requestReviewFlow().addOnCompleteListener(u -> {
                    if (u.isSuccessful() && !isFinishing()) m.launchReviewFlow(Hra.this, u.getResult());
                });
            });
        }

        /** Stránka hry v Google Play. Když v telefonu obchod není, otevře se v prohlížeči. */
        @JavascriptInterface public void obchod() {
            runOnUiThread(() -> {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName())).setPackage("com.android.vending")); }
                catch (ActivityNotFoundException e) { otevriVen(Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())); }
            });
        }

        /** Pošle odkaz na hru aplikací, kterou si hráč vybere. */
        @JavascriptInterface public void posliText(String text) {
            Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text);
            runOnUiThread(() -> startActivity(Intent.createChooser(i, null)));
        }

        /** Nabídne obrázek hotové mapy k odeslání do jiné aplikace, kterou si hráč sám vybere. */
        @JavascriptInterface public void posli(String png, String text) {
            try {
                File slozka = new File(getCacheDir(), "poslat"), f = new File(slozka, "topograf.png");
                if (!slozka.isDirectory() && !slozka.mkdirs()) return;
                try (FileOutputStream o = new FileOutputStream(f)) { o.write(Base64.decode(png, Base64.DEFAULT)); }
                Uri u = FileProvider.getUriForFile(Hra.this, getPackageName() + ".poslat", f);
                Intent i = new Intent(Intent.ACTION_SEND).setType("image/png")
                        .putExtra(Intent.EXTRA_STREAM, u).putExtra(Intent.EXTRA_TEXT, text)
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.setClipData(ClipData.newRawUri("", u));
                runOnUiThread(() -> startActivity(Intent.createChooser(i, null)));
            } catch (IOException | IllegalArgumentException e) { /* obrázek se nepovedlo uložit, hra běží dál */ }
        }
    }

    /** Vykreslování padá pořád dokola: místo nekonečných pokusů se řekne, co s tím. */
    private void nejde() {
        TextView t = new TextView(this);
        t.setText(R.string.nejde);
        t.setTextSize(18);
        t.setTextColor(Color.rgb(41, 56, 107));
        t.setGravity(Gravity.CENTER);
        t.setPadding(60, 60, 60, 60);
        t.setOnClickListener(v -> { pady = 0; spust(); });
        setContentView(t);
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
    @Override protected void onPause() { if (web != null) { web.evaluateJavascript("window.ulozHru && window.ulozHru()", null); web.onPause(); } super.onPause(); }
    @Override protected void onResume() { super.onResume(); if (web != null) web.onResume(); }
    @Override protected void onDestroy() { if (web != null) { web.destroy(); web = null; } super.onDestroy(); }
}
