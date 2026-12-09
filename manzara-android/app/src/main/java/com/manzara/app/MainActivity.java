package com.manzara.app;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;

/**
 * Manzara — offline fon rasmlari ilovasi.
 * UI assets/index.html ichida; fon native WallpaperManager orqali o'rnatiladi.
 */
public class MainActivity extends Activity {

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) { web.destroy(); web = null; }
        super.onDestroy();
    }

    private class Bridge {

        @JavascriptInterface
        public boolean isAndroid() { return true; }

        /** target: 1 = bosh ekran, 2 = qulf ekrani, 3 = ikkalasi */
        @JavascriptInterface
        public String setWallpaper(String assetPath, int target) {
            try {
                InputStream in = getAssets().open(assetPath);
                Bitmap b = BitmapFactory.decodeStream(in);
                in.close();
                if (b == null) return "rasm o'qilmadi";
                WallpaperManager wm = WallpaperManager.getInstance(getApplicationContext());
                int flags = 0;
                if (target == 1 || target == 3) flags |= WallpaperManager.FLAG_SYSTEM;
                if (target == 2 || target == 3) flags |= WallpaperManager.FLAG_LOCK;
                wm.setBitmap(b, null, true, flags);
                b.recycle();
                return "ok";
            } catch (Exception e) {
                String m = e.getMessage();
                return m == null ? "noma'lum xato" : m;
            }
        }

        /** Rasmni galereyaga (Pictures/<ilova nomi>) saqlaydi — Android 10+ MediaStore */
        @JavascriptInterface
        public String saveImage(String assetPath, String displayName) {
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, displayName);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/" + getString(R.string.app_name));
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) return "MediaStore rad etdi";
                OutputStream out = getContentResolver().openOutputStream(uri);
                InputStream in = getAssets().open(assetPath);
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.close();
                in.close();
                return "ok";
            } catch (Exception e) {
                String m = e.getMessage();
                return m == null ? "noma'lum xato" : m;
            }
        }

        @JavascriptInterface
        public void toast(final String msg) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            });
        }

        /** Status/navigation bar rangini ilova mavzusiga moslaydi */
        @JavascriptInterface
        @SuppressWarnings("deprecation")
        public void setBars(final String hex, final boolean lightIcons) {
            runOnUiThread(new Runnable() {
                @Override public void run() {
                    try {
                        int c = Color.parseColor(hex);
                        getWindow().setStatusBarColor(c);
                        getWindow().setNavigationBarColor(c);
                        View decor = getWindow().getDecorView();
                        int f = decor.getSystemUiVisibility();
                        if (lightIcons) f &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                        else f |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                        decor.setSystemUiVisibility(f);
                    } catch (Exception ignored) { }
                }
            });
        }
    }
}
