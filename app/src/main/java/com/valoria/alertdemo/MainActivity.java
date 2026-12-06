package com.valoria.alertdemo;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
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
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
        getWindow().setStatusBarColor(Color.parseColor("#B71C1C"));
        getWindow().setNavigationBarColor(Color.parseColor("#0D0D0D"));

        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }

        float d = getResources().getDisplayMetrics().density;
        int pad = dp(d, 22);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0D0D0D"));

        // ---------- header ----------
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setBackgroundColor(Color.parseColor("#C62828"));
        header.setPadding(pad, dp(d, 30), pad, dp(d, 26));

        WarnIcon icon = new WarnIcon(this);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(d, 76), dp(d, 68));
        header.addView(icon, iconLp);

        TextView title = new TextView(this);
        title.setText("ЭКСТРЕННОЕ ОПОВЕЩЕНИЕ");
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
        title.setLetterSpacing(0.06f);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleLp.topMargin = dp(d, 16);
        header.addView(title, titleLp);

        root.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        // ---------- body ----------
        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        scroll.setFillViewport(true);

        TextView body = new TextView(this);
        body.setText("ВНИМАНИЕ!\n\nПроверка системы оповещения населения.\n\nПросьба сохранять спокойствие и следовать указаниям экстренных служб.");
        body.setTextColor(Color.parseColor("#F2F2F2"));
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        body.setLineSpacing(dp(d, 5), 1f);
        body.setPadding(pad, dp(d, 30), pad, dp(d, 20));
        scroll.addView(body);
        root.addView(scroll);

        // ---------- footer ----------
        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(pad, 0, pad, dp(d, 14));

        Button ok = new Button(this);
        ok.setText("ОК");
        ok.setAllCaps(false);
        ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        ok.setTypeface(Typeface.DEFAULT_BOLD);
        ok.setTextColor(Color.WHITE);
        ok.setBackgroundColor(Color.parseColor("#C62828"));
        ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopEverything();
                finish();
            }
        });
        footer.addView(ok, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(d, 58)));

        TextView note = new TextView(this);
        note.setText("демонстрация");
        note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        note.setTextColor(Color.parseColor("#555555"));
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(d, 10), 0, 0);
        footer.addView(note);

        root.addView(footer, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(root);

        startSiren();
        startVibration();
    }

    private int dp(float d, int v) {
        return (int) (v * d);
    }

    // ---------- warning triangle ----------
    static class WarnIcon extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        WarnIcon(Context c) {
            super(c);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float pad = w * 0.05f;
            path.reset();
            path.moveTo(w / 2f, pad);
            path.lineTo(w - pad, h - pad);
            path.lineTo(pad, h - pad);
            path.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            canvas.drawPath(path, paint);

            paint.setColor(Color.parseColor("#C62828"));
            float bw = w * 0.065f;
            canvas.drawRoundRect(w / 2f - bw, h * 0.33f, w / 2f + bw, h * 0.64f,
                    bw, bw, paint);
            canvas.drawCircle(w / 2f, h * 0.76f, w * 0.05f, paint);
        }
    }

    // ---------- siren ----------
    private void startSiren() {
        running = true;
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                int sr = 44100;
                int min = AudioTrack.getMinBufferSize(sr, AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT);
                int bufSize = Math.max(min, 4096);
                AudioTrack at;
                try {
                    at = new AudioTrack(AudioManager.STREAM_ALARM, sr,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                            bufSize, AudioTrack.MODE_STREAM);
                    track = at;
                    at.play();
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
                        at.write(buf, 0, buf.length);
                    } catch (Throwable e) {
                        break;
                    }
                    written += buf.length;
                }

                try { at.stop(); } catch (Throwable ignored) { }
                try { at.release(); } catch (Throwable ignored) { }
                track = null;
            }
        }, "siren");
        t.start();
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
