package org.sportfit.gym;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.webkit.WebViewAssetLoader;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;

/**
 * Sport&Fit GYM — the app's index.html is packed inside the APK (assets/www)
 * and served from https://appassets.androidplatform.net so localStorage
 * (favourites, progress) works like on the website.
 */
public class MainActivity extends Activity {

    private static final String HOST = "appassets.androidplatform.net";
    private static final String START_URL = "https://" + HOST + "/assets/www/index.html";

    private static final String RELEASES = "https://github.com/luka2pac-cyber/sportfit-app/releases/latest/download/";

    private WebView webView;
    private boolean pageReady = false;
    private String pendingUpdate = null; // version name of a newer APK, shown once the page is loaded

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        root.addView(webView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);

        // Keep content clear of the status bar and navigation bar (Android 15 draws edge-to-edge).
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int l, t, r, b;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                l = i.left; t = i.top; r = i.right; b = i.bottom;
            } else {
                l = insets.getSystemWindowInsetLeft();
                t = insets.getSystemWindowInsetTop();
                r = insets.getSystemWindowInsetRight();
                b = insets.getSystemWindowInsetBottom();
            }
            v.setPadding(l, t, r, b);
            // Consume the insets so the WebView does not add the status bar height a second time.
            return Build.VERSION.SDK_INT >= 30 ? WindowInsets.CONSUMED : insets.consumeSystemWindowInsets();
        });

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportMultipleWindows(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setTextZoom(100); // same text size as the web version, regardless of the phone's font-size setting

        final String tweaks = readAsset("apk-tweaks.js");
        final boolean docStart = WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT);
        if (docStart) {
            WebViewCompat.addDocumentStartJavaScript(webView, tweaks, Collections.singleton("https://" + HOST));
        }

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .setDomain(HOST)
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                // Google Fonts are bundled in the APK: instant and offline.
                if ("fonts.googleapis.com".equals(u.getHost())) {
                    try {
                        return new WebResourceResponse("text/css", "utf-8", getAssets().open("fonts/fonts.css"));
                    } catch (Exception ignored) {
                    }
                }
                return loader.shouldInterceptRequest(u);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!docStart) view.evaluateJavascript(tweaks, null); // fallback for old WebView versions
                pageReady = true;
                showUpdateIfReady();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if (HOST.equals(uri.getHost())) return false; // stay inside the app
                openExternal(uri);                             // links, mail, phone → other apps
                return true;
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(START_URL);
            checkForUpdate();
        }
    }

    /** Reads version.json from the latest GitHub release; if it is newer than this APK, shows the update dialog. */
    private void checkForUpdate() {
        new Thread(() -> {
            HttpURLConnection c = null;
            try {
                long installed = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
                c = (HttpURLConnection) new URL(RELEASES + "version.json").openConnection();
                c.setConnectTimeout(8000);
                c.setReadTimeout(8000);
                c.setInstanceFollowRedirects(true);
                c.setUseCaches(false);
                if (c.getResponseCode() != 200) return;
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                try (InputStream in = c.getInputStream()) {
                    byte[] buf = new byte[4096];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                }
                org.json.JSONObject j = new org.json.JSONObject(out.toString("UTF-8"));
                long latest = j.getLong("versionCode");
                final String name = j.optString("versionName", "");
                if (latest > installed) {
                    runOnUiThread(() -> {
                        pendingUpdate = name;
                        showUpdateIfReady();
                    });
                }
            } catch (Exception ignored) {
                // no internet or no release info: just skip the check
            } finally {
                if (c != null) c.disconnect();
            }
        }).start();
    }

    private void showUpdateIfReady() {
        if (!pageReady || pendingUpdate == null || isFinishing()) return;
        String v = pendingUpdate.replaceAll("[^0-9.]", "");
        pendingUpdate = null;
        webView.evaluateJavascript("window.sfApkUpdate&&sfApkUpdate('" + v + "','" + RELEASES + "SportFit-GYM.apk')", null);
    }

    private String readAsset(String name) {
        try (InputStream in = getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    private void openExternal(Uri uri) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception ignored) {
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
