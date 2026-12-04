package media.vshn.fm;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String STREAM_URL = "https://stream.vshn.media/source";
    private TextView status;
    private Button playButton;
    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            String state = intent.getStringExtra("state");
            if (state != null) {
                status.setText(state);
                playButton.setText(state.contains("Пауза") ? "▶  Слухати" : "Ⅱ  Пауза");
            }
        }
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(15,18,24));
        getWindow().setNavigationBarColor(Color.rgb(15,18,24));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER);
        page.setPadding(dp(28), dp(36), dp(28), dp(28));
        page.setBackgroundColor(Color.rgb(15,18,24));

        TextView brand = new TextView(this);
        brand.setText("VSHN");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(48);
        brand.setGravity(Gravity.CENTER);
        brand.setTypeface(null, 1);
        page.addView(brand);

        TextView fm = new TextView(this);
        fm.setText("FM  •  97.2");
        fm.setTextColor(Color.rgb(255,91,67));
        fm.setTextSize(18);
        fm.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fmParams = new LinearLayout.LayoutParams(-1,-2);
        fmParams.bottomMargin = dp(48);
        page.addView(fm, fmParams);

        TextView live = new TextView(this);
        live.setText("РАДІО ЗІНЬКІВЩИНИ");
        live.setTextColor(Color.LTGRAY);
        live.setTextSize(13);
        live.setGravity(Gravity.CENTER);
        page.addView(live);

        playButton = new Button(this);
        playButton.setText("▶  Слухати");
        playButton.setTextSize(16);
        LinearLayout.LayoutParams btn = new LinearLayout.LayoutParams(-1,dp(58));
        btn.topMargin = dp(24);
        btn.bottomMargin = dp(18);
        page.addView(playButton, btn);
        playButton.setOnClickListener(v -> {
            Intent i = new Intent(this, RadioService.class);
            i.setAction(RadioService.ACTION_TOGGLE);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
        });

        status = new TextView(this);
        status.setText("Готово до відтворення");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        page.addView(status);

        Button onlineButton = new Button(this);
        onlineButton.setText("↗  Слухати онлайн");
        onlineButton.setTextSize(15);
        LinearLayout.LayoutParams onlineParams = new LinearLayout.LayoutParams(-1,dp(52));
        onlineParams.topMargin = dp(22);
        page.addView(onlineButton, onlineParams);
        onlineButton.setOnClickListener(v -> {
            Intent openStream = new Intent(Intent.ACTION_VIEW, Uri.parse(STREAM_URL));
            startActivity(openStream);
        });

        TextView footer = new TextView(this);
        footer.setText("vshn.media");
        footer.setTextColor(Color.rgb(130,136,148));
        footer.setTextSize(13);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams foot = new LinearLayout.LayoutParams(-1,-2);
        foot.topMargin = dp(42);
        page.addView(footer, foot);
        setContentView(page);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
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
