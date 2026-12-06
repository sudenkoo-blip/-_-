package media.vshn.fm;

import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.*;

public class RadioService extends Service {
    public static final String ACTION_TOGGLE = "media.vshn.fm.TOGGLE";
    public static final String ACTION_PAUSE = "media.vshn.fm.PAUSE";
    public static final String ACTION_RESUME = "media.vshn.fm.RESUME";
    public static final String ACTION_STATE = "media.vshn.fm.STATE";
    private static final String CHANNEL = "vshn_radio";
    private static final int NOTIFICATION_ID = 972;
    private static final String STREAM_URL = "https://stream.vshn.media/source";

    private MediaPlayer player;
    private boolean preparing = false;
    private boolean playing = false;
    // Invalidates callbacks from an earlier connection attempt.
    private int connectionGeneration = 0;

    @Override public void onCreate() {
        super.onCreate();
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "VSHN FM", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent == null ? ACTION_TOGGLE : intent.getAction();
        if (ACTION_PAUSE.equals(action)) pause();
        else if (ACTION_RESUME.equals(action)) resume();
        else if (ACTION_TOGGLE.equals(action)) {
            if (playing || preparing) pause(); else resume();
        }
        return START_STICKY;
    }

    private void resume() {
        // Always reconnect instead of resuming an old buffered position.
        if (player != null || preparing) releasePlayer();
        startForeground(NOTIFICATION_ID, notification("Підключення до ефіру…", false));

        final int generation = ++connectionGeneration;
        final MediaPlayer newPlayer = new MediaPlayer();
        player = newPlayer;
        preparing = true;
        playing = false;

        newPlayer.setAudioAttributes(new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build());

        newPlayer.setOnPreparedListener(mp -> {
            if (mp != player || generation != connectionGeneration) {
                mp.release();
                return;
            }
            preparing = false;
            try {
                mp.start();
                playing = true;
                publish("▶ В ефірі");
                updateNotification();
            } catch (Exception e) {
                playing = false;
                releasePlayer();
                publish("Помилка запуску ефіру");
                updateNotification();
            }
        });

        newPlayer.setOnErrorListener((mp, what, extra) -> {
            if (mp == player && generation == connectionGeneration) {
                preparing = false;
                playing = false;
                releasePlayer();
                publish("Помилка потоку. Спробуйте ще раз");
                updateNotification();
            }
            return true;
        });

        try {
            newPlayer.setDataSource(STREAM_URL);
            newPlayer.prepareAsync();
        } catch (Exception e) {
            if (newPlayer == player && generation == connectionGeneration) {
                preparing = false;
                playing = false;
                releasePlayer();
                publish("Не вдалося підключитися до потоку");
                updateNotification();
            }
        }
    }

    private void pause() {
        // Stop the connection completely so Play starts at the current live point.
        releasePlayer();
        preparing = false;
        playing = false;
        publish("Пауза");
        updateNotification();
    }

    private void publish(String state) {
        Intent i = new Intent(ACTION_STATE);
        i.setPackage(getPackageName());
        i.putExtra("state", state);
        sendBroadcast(i);
    }

    private Notification notification(String text, boolean isPlaying) {
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent content = PendingIntent.getActivity(this, 1, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent control = new Intent(this, RadioService.class);
        control.setAction(isPlaying ? ACTION_PAUSE : ACTION_RESUME);
        PendingIntent action = PendingIntent.getService(this, 2, control, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        b.setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("VSHN FM").setContentText(text)
            .setContentIntent(content).setOngoing(isPlaying || preparing)
            .addAction(isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play,
                isPlaying ? "Пауза" : "Слухати", action);
        return b.build();
    }

    private void updateNotification() {
        ((NotificationManager)getSystemService(NOTIFICATION_SERVICE))
            .notify(NOTIFICATION_ID, notification(playing ? "▶ В ефірі" : "Пауза", playing));
    }

    private void releasePlayer() {
        // Invalidate any pending onPrepared/onError callback before releasing.
        connectionGeneration++;
        MediaPlayer oldPlayer = player;
        player = null;
        preparing = false;
        playing = false;
        if (oldPlayer != null) {
            try {
                oldPlayer.setOnPreparedListener(null);
                oldPlayer.setOnErrorListener(null);
                oldPlayer.setOnCompletionListener(null);
                oldPlayer.reset();
                oldPlayer.release();
            } catch (Exception ignored) {}
        }
    }

    @Override public void onDestroy() {
        releasePlayer();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
