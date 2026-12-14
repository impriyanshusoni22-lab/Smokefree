package com.quit.smokefree;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.JavascriptInterface;
import android.content.Context;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;

public class MainActivity extends Activity {
  private WebView w;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.getSettings().setMediaPlaybackRequiresUserGesture(false);
    w.getSettings().setJavaScriptEnabled(true);
    w.getSettings().setDomStorageEnabled(true);
    w.setBackgroundColor(0xFF0F1720);
    setVolumeControlStream(AudioManager.STREAM_MUSIC);
    w.addJavascriptInterface(this, "Native");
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
}
