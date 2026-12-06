package com.valoria.alertdemo;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private volatile boolean running = false;
    private AudioTrack track;
    private Thread audioThread;
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }

        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (18 * d);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#F2F2F2"));

        // ---------------- banner ----------------
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setBackgroundColor(Color.parseColor("#D32F2F"));
        banner.setPadding(pad, (int) (20 * d), pad, (int) (20 * d));

        TextView icon = new TextView(this);
        icon.setText("\u26A0");
        icon.setTextColor(Color.WHITE);
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 26);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        iconLp.rightMargin = (int) (14 * d);
        banner.addView(icon, iconLp);

        TextView bannerText = new TextView(this);
        bannerText.setText("ЭКСТРЕННОЕ ОПОВЕЩЕНИЕ");
        bannerText.setTextColor(Color.WHITE);
        bannerText.setTypeface(Typeface.DEFAULT_BOLD);
        bannerText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        banner.addView(bannerText);

        root.addView(banner, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // ---------------- body ----------------
        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setPadding(pad, (int) (24 * d), pad, (int) (8 * d));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);

        TextView head = new TextView(this);
        head.setText("Проверка системы оповещения населения");
        head.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        head.setTextColor(Color.parseColor("#111111"));
        head.setLineSpacing(0, 1.22f);
        body.addView(head, bottomMargin(d, 16));

        body.addView(paragraph(
                "Это демонстрационный экран. Настоящее оповещение приходит от оператора сотовой связи через Cell Broadcast, и обычное приложение не может его подделать.",
                d), bottomMargin(d, 14));

        body.addView(paragraph(
                "Экран показывает, как выглядит и звучит тревога: полноэкранное предупреждение, прерывистая сирена и вибрация.",
                d), bottomMargin(d, 14));

        TextView meta = new TextView(this);
        meta.setText("Источник: демонстрация\nУровень: тестовый\nКанал: Cell Broadcast (эмуляция)");
        meta.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        meta.setTextColor(Color.parseColor("#777777"));
        meta.setLineSpacing(0, 1.35f);
        meta.setPadding(0, (int) (16 * d), 0, 0);
        body.addView(meta);

        scroll.addView(body);
        root.addView(scroll);

        // ---------------- footer ----------------
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setBackgroundColor(Color.parseColor("#EAEAEA"));
        footer.setPadding(pad, (int) (12 * d), pad, (int) (16 * d));

        Button ok = new Button(this);
        ok.setText("ОК");
        ok.setAllCaps(false);
        ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        ok.setTypeface(Typeface.DEFAULT_BOLD);
        ok.setTextColor(Color.WHITE);
        ok.setBackgroundColor(Color.parseColor("#1565C0"));
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopEverything();
                finish();
            }
        });
        footer.addView(ok, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (52 * d)));

        TextView note = new TextView(this);
        note.setText("Демонстрация. Не является настоящим экстренным оповещением.");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        note.setTextColor(Color.parseColor("#8A8A8A"));
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, (int) (10 * d), 0, 0);
        footer.addView(note);

        root.addView(footer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);

        startSiren();
        startVibration();
    }

    private TextView paragraph(String text, float d) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setTextColor(Color.parseColor("#333333"));
        tv.setLineSpacing(0, 1.45f);
        return tv;
    }

    private LinearLayout.LayoutParams bottomMargin(float d, int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (dp * d);
        return lp;
    }

    // ---------------- siren ----------------

    private void startSiren() {
        running = true;
        audioThread = new Thread(new Runnable() {
            @Override
            public void run() {
                int sr = 44100;
                int min = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT);
                int bufSize = Math.max(min, 4096);
                AudioTrack t = null;
                try {
                    t = new AudioTrack(AudioManager.STREAM_ALARM, sr,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                            bufSize, AudioTrack.MODE_STREAM);
                    track = t;
                    t.play();
                } catch (Throwable e) {
                    return;
                }

                short[] buf = new short[1024];
                double phase = 0;
                long written = 0;
                while (running) {
                    for (int i = 0; i < buf.length; i++) {
                        double time = (written + i) / (double) sr;
                        double x = (time % 1.2) / 1.2;
                        double tri = x < 0.5 ? (x * 2) : (2 - x * 2);
                        double freq = 620 + 560 * tri;
                        phase += 2 * Math.PI * freq / sr;
                        if (phase > 2 * Math.PI) phase -= 2 * Math.PI;
                        buf[i] = (short) (Math.sin(phase) * 9000);
                    }
                    try {
                        t.write(buf, 0, buf.length);
                    } catch (Throwable e) {
                        break;
                    }
                    written += buf.length;
                }

                try {
                    t.stop();
                } catch (Throwable ignored) {
                }
                try {
                    t.release();
                } catch (Throwable ignored) {
                }
                track = null;
            }
        }, "siren");
        audioThread.start();
    }

    private void startVibration() {
        try {
            vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vibrator == null || !vibrator.hasVibrator()) return;
            long[] pattern = {0, 600, 250, 600, 250};
            if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0));
            } else {
                vibrator.vibrate(pattern, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private void stopEverything() {
        running = false;
        try {
            if (vibrator != null) vibrator.cancel();
        } catch (Throwable ignored) {
        }
        try {
            if (track != null) track.pause();
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onDestroy() {
        stopEverything();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        stopEverything();
        finish();
    }
}
