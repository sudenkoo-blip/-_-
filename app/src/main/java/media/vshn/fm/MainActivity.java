package media.vshn.fm;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.animation.ValueAnimator;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.ScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;
    private PlayPauseButton playButton;
    private WaveformView waveform;
    private boolean playing = false;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            String state = intent.getStringExtra("state");
            if (state != null) {
                status.setText(state);
                playing = state.contains("Пауза") || state.contains("відтвор");
                playButton.setPlaying(playing);
                if (waveform != null) waveform.setPlaying(playing);
            }
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(35, 8, 7));
        getWindow().setNavigationBarColor(Color.rgb(35, 8, 7));
        getWindow().getDecorView().setSystemUiVisibility(0);

        // Scrollable root keeps the layout usable on short screens; system-bar
        // insets are added below so controls never sit beneath navigation UI.
        ScrollView root = new ScrollView(this);
        root.setFillViewport(true);
        root.setClipToPadding(false);
        root.setVerticalScrollBarEnabled(false);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(22), dp(18), dp(22), dp(12));
        root.addView(page, new ScrollView.LayoutParams(-1, -2));

        final int baseLeft = dp(22), baseTop = dp(18), baseRight = dp(22), baseBottom = dp(12);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int left = 0, topInset = 0, right = 0, bottomInset = 0;
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                left = bars.left; topInset = bars.top; right = bars.right; bottomInset = bars.bottom;
            } else {
                topInset = insets.getSystemWindowInsetTop();
                bottomInset = insets.getSystemWindowInsetBottom();
                left = insets.getSystemWindowInsetLeft();
                right = insets.getSystemWindowInsetRight();
            }
            page.setPadding(baseLeft + left, baseTop + topInset,
                baseRight + right, baseBottom + bottomInset);
            return insets;
        });
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.rgb(48, 22, 22), Color.rgb(72, 15, 13), Color.rgb(27, 8, 8)});
        page.setBackground(bg);

        TextView top = new TextView(this);
        top.setText("VSHN.MEDIA  •  РАДІО ЗІНЬКІВЩИНИ");
        top.setTextColor(Color.rgb(225, 196, 185));
        top.setTextSize(11);
        top.setLetterSpacing(0.12f);
        top.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams topP = new LinearLayout.LayoutParams(-1, dp(28));
        topP.bottomMargin = dp(8);
        page.addView(top, topP);

        ImageView coverView = new ImageView(this);
        coverView.setImageResource(media.vshn.fm.R.drawable.vshn_cover);
        coverView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable coverFrame = new GradientDrawable();
        coverFrame.setColor(Color.TRANSPARENT);
        coverFrame.setCornerRadius(dp(24));
        coverView.setBackground(coverFrame);
        coverView.setClipToOutline(true);
        coverView.setElevation(dp(5));
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        float screenWidthDp = metrics.widthPixels / metrics.density;
        float screenHeightDp = metrics.heightPixels / metrics.density;
        int coverSize = dp(Math.max(132f, Math.min(252f,
            Math.min(screenWidthDp - 44f, screenHeightDp * 0.30f))));
        LinearLayout.LayoutParams artP = new LinearLayout.LayoutParams(coverSize, coverSize);
        artP.gravity = Gravity.CENTER_HORIZONTAL;
        artP.topMargin = dp(2);
        artP.bottomMargin = dp(8);
        page.addView(coverView, artP);

        TextView title = new TextView(this);
        title.setText("Вишня FM");
        title.setTextColor(Color.WHITE);
        title.setTextSize(19);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        page.addView(title, new LinearLayout.LayoutParams(-1, dp(27)));

        TextView subtitle = new TextView(this);
        subtitle.setText("JUICY HITS  •  97.2 FM");
        subtitle.setTextColor(Color.rgb(220, 190, 185));
        subtitle.setTextSize(12);
        subtitle.setLetterSpacing(0.10f);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subP = new LinearLayout.LayoutParams(-1, dp(24));
        subP.bottomMargin = dp(18);
        page.addView(subtitle, subP);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        float controlScale = Math.min(1f, Math.max(0.72f, (screenWidthDp - 44f) / 238f));
        int controlHeight = dp(92f * controlScale);
        LinearLayout.LayoutParams controlsP = new LinearLayout.LayoutParams(-1, controlHeight);
        controlsP.bottomMargin = dp(6);
        page.addView(controls, controlsP);

        ImageView telegram = new ImageView(this);
        telegram.setImageResource(R.drawable.ic_telegram_mark);
        telegram.setScaleType(ImageView.ScaleType.FIT_CENTER);
        telegram.setPadding(dp(13), dp(13), dp(13), dp(13));
        telegram.setContentDescription("Telegram — відкрити канал Вишня FM");
        GradientDrawable telegramBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(67, 183, 255), Color.rgb(0, 112, 218)});
        telegramBg.setShape(GradientDrawable.OVAL);
        telegramBg.setStroke(dp(2), 0xAAFFFFFF);
        telegram.setBackground(telegramBg);
        telegram.setElevation(dp(7));
        LinearLayout.LayoutParams telegramP = new LinearLayout.LayoutParams(dp(58f * controlScale), dp(58f * controlScale));
        telegramP.rightMargin = dp(22f * controlScale);
        controls.addView(telegram, telegramP);
        telegram.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/vshn_media"))));

        GradientDrawable playBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(255, 151, 92), Color.rgb(244, 67, 54), Color.rgb(174, 12, 35)});
        playBg.setShape(GradientDrawable.OVAL);
        playBg.setStroke(dp(3), 0x66FFFFFF);
        playButton = new PlayPauseButton(this);
        playButton.setBackground(playBg);
        playButton.setElevation(dp(9));
        playButton.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        playButton.setContentDescription("Відтворити або призупинити радіо");
        LinearLayout.LayoutParams playP = new LinearLayout.LayoutParams(dp(82f * controlScale), dp(82f * controlScale));
        playP.leftMargin = dp(1f * controlScale);
        playP.rightMargin = dp(22f * controlScale);
        controls.addView(playButton, playP);
        playButton.setOnClickListener(v -> toggleRadio());

        ImageView share = new ImageView(this);
        share.setImageResource(R.drawable.ic_share_mark);
        share.setScaleType(ImageView.ScaleType.FIT_CENTER);
        share.setContentDescription("Поділитися посиланням на Вишня FM");
        share.setPadding(dp(15), dp(15), dp(15), dp(15));
        GradientDrawable shareBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0x55FFFFFF, 0x18FFFFFF});
        shareBg.setShape(GradientDrawable.OVAL);
        shareBg.setStroke(dp(1), 0x88E7C9C2);
        share.setElevation(dp(4));
        share.setBackground(shareBg);
        LinearLayout.LayoutParams shareP = new LinearLayout.LayoutParams(dp(54f * controlScale), dp(54f * controlScale));
        controls.addView(share, shareP);
        share.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, "Вишня FM 97.2 — JUICY HITS https://www.vshn.media/");
            startActivity(Intent.createChooser(send, "Поділитися Вишня FM"));
        });

        waveform = new WaveformView(this);
        waveform.setContentDescription("Анімована звукова хвиля VSHN FM");
        LinearLayout.LayoutParams waveP = new LinearLayout.LayoutParams(-1, dp(38));
        waveP.bottomMargin = dp(5);
        page.addView(waveform, waveP);

        status = new TextView(this);
        status.setText("Натисни ▶, щоб слухати наживо");
        status.setTextColor(Color.rgb(218, 190, 185));
        status.setTextSize(12);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams statusP = new LinearLayout.LayoutParams(-1, dp(24));
        statusP.bottomMargin = dp(8);
        page.addView(status, statusP);

        TextView online = new TextView(this);
        online.setText("ВІДКРИТИ VSHN.MEDIA  ↗");
        online.setTextColor(Color.WHITE);
        online.setTextSize(12);
        online.setLetterSpacing(0.08f);
        online.setGravity(Gravity.CENTER);
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Color.rgb(48, 125, 40));
        pill.setCornerRadius(dp(22));
        online.setBackground(pill);
        LinearLayout.LayoutParams onlineP = new LinearLayout.LayoutParams(dp(220), dp(42));
        onlineP.gravity = Gravity.CENTER;
        onlineP.topMargin = dp(4);
        page.addView(online, onlineP);
        online.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.vshn.media/"))));

        setContentView(root);
        root.requestApplyInsets();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
    }

    private void toggleRadio() {
        Intent i = new Intent(this, RadioService.class);
        i.setAction(RadioService.ACTION_TOGGLE);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
    }

    @Override protected void onStart() {
        super.onStart();
        IntentFilter f = new IntentFilter(RadioService.ACTION_STATE);
        if (waveform != null && playing) waveform.setPlaying(true);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(receiver, f);
    }
    @Override protected void onStop() {
        super.onStop();
        try { unregisterReceiver(receiver); } catch (Exception ignored) {}
        if (waveform != null) waveform.setPlaying(false);
    }

    // Custom glossy 3D play/pause symbols, drawn independently of font glyphs.
    private class PlayPauseButton extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean isPlaying = false;

        PlayPauseButton(Context context) {
            super(context);
            setWillNotDraw(false);
        }

        void setPlaying(boolean value) {
            isPlaying = value;
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float unit = getResources().getDisplayMetrics().density;
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            paint.setShadowLayer(0, 0, 0, Color.TRANSPARENT);

            if (!isPlaying) {
                // Equilateral triangle with softly rounded corners, centered by its centroid.
                float halfSide = 13.5f * unit;
                float halfHeight = 11.691f * unit;
                float centerShift = 3.897f * unit;
                float ax = cx - halfHeight + centerShift;
                float ay = cy - halfSide;
                float bx = cx + halfHeight + centerShift;
                float by = cy;
                float cx3 = cx - halfHeight + centerShift;
                float cy3 = cy + halfSide;
                float cut = 0.12f;
                float abx = ax + (bx - ax) * cut, aby = ay + (by - ay) * cut;
                float acx = ax + (cx3 - ax) * cut, acy = ay + (cy3 - ay) * cut;
                float bcx = bx + (cx3 - bx) * cut, bcy = by + (cy3 - by) * cut;
                float bax = bx + (ax - bx) * cut, bay = by + (ay - by) * cut;
                float cax = cx3 + (ax - cx3) * cut, cay = cy3 + (ay - cy3) * cut;
                float cbx = cx3 + (bx - cx3) * cut, cby = cy3 + (by - cy3) * cut;
                Path triangle = new Path();
                triangle.moveTo(abx, aby);
                triangle.quadTo(ax, ay, acx, acy);
                triangle.lineTo(cax, cay);
                triangle.quadTo(cx3, cy3, cbx, cby);
                triangle.lineTo(bcx, bcy);
                triangle.quadTo(bx, by, bax, bay);
                triangle.close();

                paint.setColor(0x99000000);
                paint.setShadowLayer(3f * unit, 1.5f * unit, 2.5f * unit, 0x99000000);
                canvas.drawPath(triangle, paint);
                paint.clearShadowLayer();
                paint.setShader(new LinearGradient(cx - 12f * unit, cy - 20f * unit,
                    cx + 16f * unit, cy + 20f * unit,
                    new int[]{Color.WHITE, 0xFFFFF0E5, 0xFFFFC7B4}, null, Shader.TileMode.CLAMP));
                canvas.drawPath(triangle, paint);
                paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(1.35f * unit);
                paint.setColor(0xCCFFFFFF);
                canvas.drawPath(triangle, paint);
                paint.setStyle(Paint.Style.FILL);
            } else {
                // Two rounded, individually bevelled pause bars.
                float barW = 8f * unit;
                float barH = 31f * unit;
                float gap = 6f * unit;
                for (int i = 0; i < 2; i++) {
                    float left = cx - gap / 2f - barW + i * (barW + gap);
                    RectF bar = new RectF(left, cy - barH / 2f, left + barW, cy + barH / 2f);
                    paint.setShader(null);
                    paint.setColor(0x99000000);
                    paint.setShadowLayer(3f * unit, 1.2f * unit, 2f * unit, 0x99000000);
                    canvas.drawRoundRect(bar, 2.3f * unit, 2.3f * unit, paint);
                    paint.clearShadowLayer();
                    paint.setShader(new LinearGradient(bar.left, bar.top, bar.right, bar.bottom,
                        new int[]{Color.WHITE, 0xFFFFF0E5, 0xFFFFC7B4}, null, Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(bar, 2.3f * unit, 2.3f * unit, paint);
                    paint.setShader(null);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(1f * unit);
                    paint.setColor(0xCCFFFFFF);
                    canvas.drawRoundRect(bar, 2.3f * unit, 2.3f * unit, paint);
                    paint.setStyle(Paint.Style.FILL);
                }
            }
            paint.setShader(null);
            paint.clearShadowLayer();
        }
    }

    // Animated audio waveform shown beneath the playback controls.
    private class WaveformView extends View {
        private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ValueAnimator animator;
        private float phase = 0f;
        private boolean active = false;

        WaveformView(Context context) {
            super(context);
            wavePaint.setStyle(Paint.Style.FILL);
            animator = ValueAnimator.ofFloat(0f, (float)(Math.PI * 2));
            animator.setDuration(1150);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(a -> {
                phase = (float) a.getAnimatedValue();
                invalidate();
            });
        }

        void setPlaying(boolean value) {
            active = value;
            if (value && getWindowToken() != null) {
                if (!animator.isStarted()) animator.start();
            } else {
                animator.cancel();
                phase = 0f;
                invalidate();
            }
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (active && !animator.isStarted()) animator.start();
        }

        @Override protected void onDetachedFromWindow() {
            animator.cancel();
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float density = getResources().getDisplayMetrics().density;
            float centerY = getHeight() / 2f;
            int count =  thirtyBars();
            float barWidth = 3f * density;
            float gap = 3.2f * density;
            float total = count * barWidth + (count - 1) * gap;
            float startX = (getWidth() - total) / 2f;
            for (int i = 0; i < count; i++) {
                float envelope = 0.22f + 0.78f * (float)Math.pow(
                    Math.sin(Math.PI * (i + 1) / (count + 1)), 0.7);
                float pulse = active
                    ? 0.18f + 0.82f * (0.5f + 0.5f * (float)Math.sin(phase * 2.0f + i * 0.72f))
                    : 0.12f;
                float height = (active ? 25f : 4f) * density * envelope * (active ? pulse : 1f);
                float left = startX + i * (barWidth + gap);
                RectF bar = new RectF(left, centerY - height / 2f,
                    left + barWidth, centerY + height / 2f);
                int alpha = active ? 225 : 95;
                int color = i % 3 == 0 ? Color.rgb(255, 190, 145)
                    : (i % 3 == 1 ? Color.rgb(255, 111, 91) : Color.rgb(225, 74, 83));
                wavePaint.setColor((alpha << 24) | (color & 0x00FFFFFF));
                canvas.drawRoundRect(bar, barWidth, barWidth, wavePaint);
            }
        }

        private int thirtyBars() { return 31; }
    }

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}