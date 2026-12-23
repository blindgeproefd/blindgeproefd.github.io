package be.eitjekoken.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

public class MainActivity extends Activity {
    static volatile boolean zichtbaar;
    private WebView web;
    private MediaPlayer speler;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Wekker.maakKanaal(this);
        web = new WebView(this);
        web.setBackgroundColor(getColor(R.color.grond));
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setTextZoom(100);
        web.addJavascriptInterface(new Brug(), "Toestel");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html"); // enkel eigen, meegeleverde inhoud
    }

    @Override
    protected void onResume() {
        super.onResume();
        zichtbaar = true;
        getSystemService(NotificationManager.class).cancel(1);
    }

    @Override
    protected void onPause() {
        zichtbaar = false;
        stil();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    private void rinkel() {
        if (!zichtbaar || speler != null) return;
        MediaPlayer m = new MediaPlayer();
        try {
            m.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
            m.setDataSource(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM));
            m.setLooping(true);
            m.prepare();
            m.start();
            speler = m;
        } catch (Exception e) {
            m.release();
        }
    }

    private void stil() {
        if (speler == null) return;
        speler.release();
        speler = null;
    }

    class Brug {
        /** eind = tijdstip in ms waarop het eitje klaar is, 0 = geen timer. */
        @JavascriptInterface
        public void plan(double eind) {
            runOnUiThread(() -> {
                if (eind <= 0) {
                    Wekker.wis(MainActivity.this);
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    return;
                }
                Wekker.zet(MainActivity.this, (long) eind);
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                if (Build.VERSION.SDK_INT >= 33
                        && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
                }
            });
        }

        @JavascriptInterface
        public boolean magMelden() {
            return getSystemService(NotificationManager.class).areNotificationsEnabled();
        }

        /** Start of stopt het alarmgeluid terwijl de app open is. */
        @JavascriptInterface
        public void rinkelen(boolean aan) {
            runOnUiThread(() -> { if (aan) rinkel(); else stil(); });
        }
    }
}
