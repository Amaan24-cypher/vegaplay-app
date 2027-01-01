package com.vegaplay.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private SwipeRefreshLayout swipeRefresh;
    private static final String OFFLINE_HTML =
            "<html><body style='background:#0b0f19;color:#f3f4f6;font-family:sans-serif;" +
            "display:flex;align-items:center;justify-content:center;height:100vh;margin:0;text-align:center;padding:24px;'>" +
            "<div><h2>Offline</h2><p style='color:#9ca3af;'>Could not load vegaplay.im. Check your connection.</p>" +
            "<button onclick=\"location.href='https://vegaplay.im'\" " +
            "style='background:#6366f1;color:#fff;border:none;padding:12px 20px;border-radius:10px;font-weight:600;'>Retry</button>" +
            "</div></body></html>";

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        swipeRefresh = findViewById(R.id.swipe_refresh);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUserAgentString(settings.getUserAgentString() + " VegaPlayAndroid/" + BuildConfig.VERSION_NAME);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                swipeRefresh.setRefreshing(true);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                swipeRefresh.setRefreshing(false);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    swipeRefresh.setRefreshing(false);
                    view.loadDataWithBaseURL(null, OFFLINE_HTML, "text/html", "UTF-8", null);
                }
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();
                if (host != null && (host.equals("vegaplay.im") || host.endsWith(".vegaplay.im"))) {
                    return false;
                }
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                return true;
            }
        });

        swipeRefresh.setOnRefreshListener(() -> webView.reload());

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(BuildConfig.TARGET_URL);
        }

        checkForOtaUpdate();
    }

    private void checkForOtaUpdate() {
        Executors.newSingleThreadExecutor().execute(() -> {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(BuildConfig.OTA_VERSION_URL + "?t=" + System.currentTimeMillis());
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(6000);
                conn.setUseCaches(false);

                if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();

                    JSONObject json = new JSONObject(sb.toString());
                    int remoteCode = json.getInt("versionCode");
                    String remoteName = json.optString("versionName", "latest");
                    String apkUrl = json.optString("apkUrl", "");
                    String releaseNotes = json.optString("releaseNotes", "Bug fixes and improvements.");
                    boolean forceUpdate = json.optBoolean("forceUpdate", false);

                    if (remoteCode > BuildConfig.VERSION_CODE && !apkUrl.isEmpty()) {
                        runOnUiThread(() -> showUpdateDialog(remoteName, releaseNotes, apkUrl, forceUpdate));
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    private void showUpdateDialog(String versionName, String notes, String apkUrl, boolean forceUpdate) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle("Update Available (v" + versionName + ")")
                .setMessage(notes + "\n\nAndroid will ask for your approval to install the downloaded APK.")
                .setCancelable(!forceUpdate)
                .setPositiveButton("Download APK", (dialog, which) -> {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl));
                    startActivity(intent);
                });

        if (!forceUpdate) {
            builder.setNegativeButton("Later", null);
        }
        builder.show();
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }
}
