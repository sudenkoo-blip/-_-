package media.vshn.fm;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;
    private TextView playButton;
    private boolean playing = false;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            String state = intent.getStringExtra("state");
            if (state != null) {
                status.setText(state);
                playing = state.contains("Пауза") || state.contains("відтвор");
                playButton.setText(playing ? "Ⅱ" : "▶");
                playButton.setTextSize(playing ? 29 : 40);
                playButton.setTranslationX(dp(playing ? 0 : 2));
                playButton.setTranslationY(dp(playing ? 0 : 0));
            }
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(35, 8, 7));
        getWindow().setNavigationBarColor(Color.rgb(35, 8, 7));
        getWindow().getDecorView().setSystemUiVisibility(0);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setPadding(dp(22), dp(18), dp(22), dp(12));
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
        LinearLayout.LayoutParams artP = new LinearLayout.LayoutParams(dp(252), 0, 1f);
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
        LinearLayout.LayoutParams controlsP = new LinearLayout.LayoutParams(-1, dp(92));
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
        LinearLayout.LayoutParams telegramP = new LinearLayout.LayoutParams(dp(58), dp(58));
        telegramP.rightMargin = dp(22);
        controls.addView(telegram, telegramP);
        telegram.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/vshn_media"))));

        playButton = new TextView(this);
        playButton.setText("▶");
        playButton.setTextColor(Color.WHITE);
        playButton.setTextSize(40);
        playButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        playButton.setIncludeFontPadding(false);
        playButton.setGravity(Gravity.CENTER);
        playButton.setTextAlignment(TextView.TEXT_ALIGNMENT_CENTER);
        playButton.setPadding(0, 0, 0, 0);
        // Optical centering: the right-facing play glyph is visually balanced with a tiny shift.
        playButton.setTranslationX(dp(2));
        playButton.setShadowLayer(dp(2), 0, dp(1), 0x66000000);
        GradientDrawable playBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(255, 151, 92), Color.rgb(244, 67, 54), Color.rgb(174, 12, 35)});
        playBg.setShape(GradientDrawable.OVAL);
        playBg.setStroke(dp(3), 0x55FFFFFF);
        playButton.setBackground(playBg);
        playButton.setElevation(dp(9));
        LinearLayout.LayoutParams playP = new LinearLayout.LayoutParams(dp(82), dp(82));
        playP.leftMargin = dp(1);
        playP.rightMargin = dp(22);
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
        LinearLayout.LayoutParams shareP = new LinearLayout.LayoutParams(dp(54), dp(54));
        controls.addView(share, shareP);
        share.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, "Вишня FM 97.2 — JUICY HITS https://www.vshn.media/");
            startActivity(Intent.createChooser(send, "Поділитися Вишня FM"));
        });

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

        setContentView(page);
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
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(receiver, f);
    }
    @Override protected void onStop() {
        super.onStop();
        try { unregisterReceiver(receiver); } catch (Exception ignored) {}
    }
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
}