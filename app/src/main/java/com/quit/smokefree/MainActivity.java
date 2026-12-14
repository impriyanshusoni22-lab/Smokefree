package com.quit.smokefree;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.AlarmClock;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import java.util.ArrayList;
import java.util.Arrays;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class MainActivity extends Activity {
  private WebView w;
  private ValueCallback<Uri[]> pick;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.getSettings().setMediaPlaybackRequiresUserGesture(false);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.setBackgroundColor(0xFF0F1720);
    setVolumeControlStream(AudioManager.STREAM_MUSIC);
    w.addJavascriptInterface(this, "Native");
    w.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (pick != null) pick.onReceiveValue(null);
        pick = cb;
        startActivityForResult(p.createIntent(), 1);
        return true;
      }
    });
    setContentView(w);
    w.loadUrl("file:///android_asset/index.html");
  }

  @JavascriptInterface public void buzz(int ms) {
    Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
    if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, 255));
    else v.vibrate(ms);
  }

  private ToneGenerator tone;

  @JavascriptInterface public synchronized void sound(int notes) {
    if (tone == null) tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 100);
    tone.startTone(notes > 2 ? ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD
        : notes == 2 ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_BEEP, notes > 2 ? 800 : 250);
  }

  @JavascriptInterface public boolean isDark() {
    return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
  }

  @Override public void onConfigurationChanged(Configuration c) {
    super.onConfigurationChanged(c);
    w.evaluateJavascript("theme()", null);
  }

  @Override protected void onPause() { super.onPause(); w.evaluateJavascript("pause(true)", null); }

  @Override protected void onResume() { super.onResume(); w.evaluateJavascript("window.pause&&(pause(false),theme())", null); }

  @Override protected void onActivityResult(int req, int res, Intent data) {
    if (req == 1 && pick != null) {
      pick.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, data));
      pick = null;
    }
  }

  @JavascriptInterface public void alarm(int h, int m, String msg) {
    startActivity(new Intent(AlarmClock.ACTION_SET_ALARM)
        .putExtra(AlarmClock.EXTRA_HOUR, h).putExtra(AlarmClock.EXTRA_MINUTES, m)
        .putExtra(AlarmClock.EXTRA_MESSAGE, msg)
        .putExtra(AlarmClock.EXTRA_DAYS, new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5, 6, 7))));
  }
}
