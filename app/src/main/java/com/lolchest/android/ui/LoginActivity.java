package com.lolchest.android.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.lolchest.android.R;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final String LOGIN_URL = "https://qzone.qq.com/";

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        webView = findViewById(R.id.webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);

        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        cookieManager.setAcceptThirdPartyCookies(webView, true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                checkLoginStatus(view);
            }
        });

        webView.loadUrl(LOGIN_URL);
    }

    private void checkLoginStatus(WebView view) {
        view.evaluateJavascript("document.cookie", value -> {
            if (value != null && !value.isEmpty()) {
                boolean hasSkey = value.contains("skey=");
                boolean hasUin = value.contains("uin=");

                if (hasSkey && hasUin) {
                    CookieManager cookieManager = CookieManager.getInstance();
                    String cookies = cookieManager.getCookie(".qq.com");

                    if (cookies != null) {
                        String uin = extractCookieValue(cookies, "uin");
                        Log.d(TAG, "Login success - UIN: " + uin + ", Cookies length: " + cookies.length());

                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        intent.putExtra("cookies", cookies);
                        intent.putExtra("uin", uin);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        });
    }

    private String extractCookieValue(String cookies, String name) {
        String[] parts = cookies.split(";");
        for (String part : parts) {
            part = part.trim();
            if (part.startsWith(name + "=")) {
                return part.substring(name.length() + 1);
            }
        }
        return "";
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
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}