package com.weather.app;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.weather.app.utils.ThemeManager;

/**
 * WebViewActivity - Display web content within the app
 * 
 * Section 7: WebView Integration
 * - 7.1: Integrate WebView to display web content
 * - 7.2: Load URL related to fetched data
 * - 7.3: Enable JavaScript and handle page loading states
 * - 7.4: Provide in-app browsing without external browser
 */
public class WebViewActivity extends AppCompatActivity {
    
    // UI Components
    private Toolbar toolbar;
    private WebView webView;
    private ProgressBar progressBar;
    
    // Data
    private String url;
    private String title;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme
        ThemeManager.applyTheme(this);
        
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);
        
        // Get data from intent
        url = getIntent().getStringExtra("url");
        title = getIntent().getStringExtra("title");
        
        if (url == null || url.isEmpty()) {
            url = "https://openweathermap.org";
        }
        
        if (title == null || title.isEmpty()) {
            title = "Weather Map";
        }
        
        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Section 7.1 & 7.3: Setup WebView
        setupWebView();
        
        // Section 7.2: Load URL
        loadUrl();
    }
    
    /**
     * Initialize UI components
     */
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
    }
    
    /**
     * Setup toolbar with back navigation
     */
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(title);
        }
    }
    
    /**
     * Section 7.3: Setup WebView with JavaScript enabled
     */
    private void setupWebView() {
        // Get WebSettings
        WebSettings webSettings = webView.getSettings();
        
        // Enable JavaScript
        webSettings.setJavaScriptEnabled(true);
        
        // Enable DOM storage
        webSettings.setDomStorageEnabled(true);
        
        // Enable zoom controls
        webSettings.setBuiltInZoomControls(true);
        webSettings.setDisplayZoomControls(false);
        
        // Enable loading images
        webSettings.setLoadsImagesAutomatically(true);
        
        // Enable responsive layout
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);
        
        // Section 7.4: Use WebViewClient to stay in-app
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                progressBar.setVisibility(View.VISIBLE);
            }
            
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
            }
            
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Section 7.4: Load URL in WebView instead of external browser
                view.loadUrl(url);
                return true;
            }
        });
        
        // Section 7.3: Handle page loading states with WebChromeClient
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress == 100) {
                    progressBar.setVisibility(View.GONE);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                }
            }
            
            @Override
            public void onReceivedTitle(WebView view, String pageTitle) {
                super.onReceivedTitle(view, pageTitle);
                // Optionally update toolbar title with page title
            }
        });
    }
    
    /**
     * Section 7.2: Load URL related to weather data
     */
    private void loadUrl() {
        webView.loadUrl(url);
    }
    
    /**
     * Handle back button to navigate within WebView
     */
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        webView.onPause();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webView != null) {
            webView.destroy();
        }
    }
}
