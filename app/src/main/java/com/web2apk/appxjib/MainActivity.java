package com.web2apk.appxjib;

import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.PermissionRequest;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String START_URL = "https://alwosabydenta.lovable.app/";
    private static final int FILE_CHOOSER_CODE = 1001;
    private static final String BRANDING_JS = "(function () {\n  if (window.__w2aBranding) { return; }\n  window.__w2aBranding = true;\n  var keys = [\n    \"made with lovable\", \"built with lovable\", \"made in lovable\", \"lovable.dev\", \"lovable.app\",\n    \"built with base44\", \"made with base44\", \"powered by base44\", \"base44.com\", \"base44.app\",\n    \"made with bolt\", \"built with bolt\", \"bolt.new\", \"made with v0\", \"v0.dev\",\n    \"built with replit\", \"made with replit\", \"powered by wix\", \"made in wix\",\n    \"made in webflow\", \"built with webflow\", \"made with bubble\", \"powered by bubble\"\n  ];\n  function hide(el) {\n    el.style.setProperty(\"display\", \"none\", \"important\");\n    el.style.setProperty(\"visibility\", \"hidden\", \"important\");\n    el.style.setProperty(\"opacity\", \"0\", \"important\");\n    el.setAttribute(\"data-w2a\", \"hidden\");\n  }\n  function matches(text) {\n    for (var i = 0; i < keys.length; i++) { if (text.indexOf(keys[i]) > -1) { return true; } }\n    return false;\n  }\n  function clean() {\n    if (!document.body) { return; }\n    var nodes = document.querySelectorAll(\"a,div,span,p,footer,aside,section,button,img,iframe\");\n    for (var i = 0; i < nodes.length; i++) {\n      var el = nodes[i];\n      if (el.getAttribute(\"data-w2a\") === \"hidden\") { continue; }\n      if (el.childElementCount > 6) { continue; }\n      var text = (el.textContent || \"\").toLowerCase().replace(/\\s+/g, \" \").trim();\n      var hit = text.length <= 120 && text.length > 0 && matches(text);\n      if (!hit) {\n        var ref = ((el.getAttribute(\"src\") || \"\") + \" \" + (el.getAttribute(\"href\") || \"\")).toLowerCase();\n        hit = ref.length > 0 && matches(ref);\n      }\n      if (!hit) { continue; }\n      var box = el.getBoundingClientRect();\n      if (box.width > 340 || box.height > 160) { continue; }\n      hide(el);\n      var parent = el.parentElement;\n      var depth = 0;\n      while (parent && depth < 2 && parent !== document.body) {\n        if (parent.childElementCount === 1) { hide(parent); parent = parent.parentElement; depth++; } else { break; }\n      }\n    }\n  }\n  var scheduled = null;\n  function schedule() { clearTimeout(scheduled); scheduled = setTimeout(clean, 400); }\n  var style = document.createElement(\"style\");\n  style.setAttribute(\"data-w2a\", \"css\");\n  style.textContent = '[class*=\"lovable\"],[id*=\"lovable\"],[class*=\"base44\"],[id*=\"base44\"],#bolt-badge,[class*=\"bolt-badge\"],[data-lovable-badge],[data-base44-badge]{display:none!important;visibility:hidden!important}';\n  (document.head || document.documentElement).appendChild(style);\n  clean();\n  setTimeout(clean, 1200);\n  setTimeout(clean, 3000);\n  new MutationObserver(schedule).observe(document.documentElement, { childList: true, subtree: true });\n})();";

    private WebView webView;
    private ProgressBar progressBar;
    private LinearLayout offlineView;
    private ValueCallback<Uri[]> filePathCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        progressBar = findViewById(R.id.progress);
        offlineView = findViewById(R.id.offline);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme() == null ? "" : uri.getScheme();
                if (scheme.equals("http") || scheme.equals("https")) {
                    return false;
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                offlineView.setVisibility(View.GONE);
                webView.setVisibility(View.VISIBLE);
                if (!BRANDING_JS.isEmpty()) {
                    view.evaluateJavascript(BRANDING_JS, null);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    offlineView.setVisibility(View.VISIBLE);
                    webView.setVisibility(View.GONE);
                }
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                progressBar.setVisibility(newProgress >= 100 ? View.GONE : View.VISIBLE);
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                try {
                    startActivityForResult(params.createIntent(), FILE_CHOOSER_CODE);
                } catch (Exception error) {
                    filePathCallback = null;
                    return false;
                }
                return true;
            }

            @Override
            public void onPermissionRequest(final PermissionRequest request) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        request.grant(request.getResources());
                    }
                });
            }
        });

        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
                try {
                    DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                    request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                    request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                            URLUtil.guessFileName(url, contentDisposition, mimeType));
                    DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                    if (manager != null) {
                        manager.enqueue(request);
                    }
                    Toast.makeText(MainActivity.this, "جارٍ تنزيل الملف...", Toast.LENGTH_SHORT).show();
                } catch (Exception error) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                }
            }
        });

        View retry = findViewById(R.id.retry);
        if (retry != null) {
            retry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    offlineView.setVisibility(View.GONE);
                    webView.setVisibility(View.VISIBLE);
                    webView.loadUrl(START_URL);
                }
            });
        }

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(START_URL);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILE_CHOOSER_CODE) {
            if (filePathCallback != null) {
                filePathCallback.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data));
                filePathCallback = null;
            }
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }
}
