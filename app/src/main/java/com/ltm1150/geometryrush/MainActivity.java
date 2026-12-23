package com.ltm1150.geometryrush;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.webkit.JavascriptInterface;
import android.webkit.CookieManager;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class MainActivity extends Activity {
    private WebView game;

    public class GameBridge {
        @JavascriptInterface
        public void openSpotify(String target) {
            if (target == null) return;
            Uri uri = Uri.parse(target);
            String scheme = uri.getScheme();
            boolean spotifyLink = "https".equalsIgnoreCase(scheme)
                    && "open.spotify.com".equalsIgnoreCase(uri.getHost());
            boolean spotifyUri = "spotify".equalsIgnoreCase(scheme);
            if (!spotifyLink && !spotifyUri) return;
            runOnUiThread(() -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com")));
                }
            });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFF070A18);
        getWindow().setNavigationBarColor(0xFF070A18);
        game = new WebView(this);
        game.setBackgroundColor(0xFF070A18);
        WebSettings settings = game.getSettings();
        CookieManager cookies = CookieManager.getInstance();
        cookies.setAcceptCookie(true);
        cookies.setAcceptThirdPartyCookies(game, true);
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadsImagesAutomatically(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(false);
        game.addJavascriptInterface(new GameBridge(), "Android");
        game.setWebChromeClient(new WebChromeClient());
        game.setOverScrollMode(View.OVER_SCROLL_NEVER);
        // Force WebView canvas compositing through software: avoids blank HTML5 canvas on some Android GPUs.
        game.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        setContentView(game);
        game.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        if (game != null) {
            game.evaluateJavascript("document.getElementById('pause')?.click()", null);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (game != null) game.destroy();
        super.onDestroy();
    }
}
