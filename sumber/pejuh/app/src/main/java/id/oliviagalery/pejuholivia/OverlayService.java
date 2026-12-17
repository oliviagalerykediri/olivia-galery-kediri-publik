package id.oliviagalery.pejuholivia;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.net.Uri;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import java.util.Random;

/**
 * Pejuh (Garuda) dan Olivia AI (adiknya, emas keramik) hidup bergerak bebas
 * di layar depan HP Olivia, di atas aplikasi lain, atas izin Olivia sendiri.
 * Gerak natural ala burung asli: kepakan berselang luncuran (glide),
 * membelok miring (banking), hinggap di tepi layar dengan sayap melipat,
 * kepala menoleh, ekor mengibas, lalu lepas landas lagi. Ketuk Pejuh:
 * sinkron ke chat Pejuh. Ketuk Olivia AI: sinkron ke ruang Olivia AI
 * sendiri. Bukan semua ke chat yang sama.
 * Berhenti bergerak saat layar mati (hemat baterai); server tetap bekerja.
 */
public class OverlayService extends Service {

    private static final String ACTION_STOP = "id.oliviagalery.pejuholivia.STOP";
    private static final int FPS_MS = 33; // ~30 fps, hemat baterai

    private WindowManager wm;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();
    private Avatar pejuh, olivia;
    private TextView bubble;
    private WindowManager.LayoutParams bubbleLp;
    private boolean running = false;
    private boolean screenOn = true;
    private long startTime;
    private int bubbleIndex = 0;
    private long bubbleUntil = 0;
    private long nextBubbleAt = 0;

    private final String[] sapaan = {
            "Halo Olivia, Pejuh di sini. Toko aman, jadwal jalan.",
            "Olivia AI: Kak, aku ikut jaga layar ya.",
            "Kami bergerak, server juga bekerja untukmu.",
            "Ketuk kami kapan saja, Olivia. Kami menyapa balik.",
            "Souvenir grosir min. 100 pcs — katalog siap dibuka.",
            "Istirahat yang cukup ya, Olivia. Kami yang jaga."
    };

    private static final int FLY = 0, GLIDE = 1, PERCH = 2, TAKEOFF = 3;

    private class Avatar {
        BirdView view;
        WindowManager.LayoutParams lp;
        float x, y, vx, vy;
        float phase;
        int size;
        boolean dragging = false;
        String name;
        int state = FLY;
        long stateUntil = 0;
        float tx, ty;                 // titik tujuan terbang
        float flapPhase = 0f;         // fase kepakan sayap
        float fold = 0f;              // 0 terbang .. 1 sayap melipat
        float tailAngle = 0f, tailVel = 0f;
        float headTilt = 0f, headYaw = 1f, headTiltT = 0f, headYawT = 1f;
        long nextHeadAt = 0;
        float facing = 1f;            // hadap halus -1..1
        float bank = 0f;

        Avatar(int drawable, int sizeDp, float startX, float startY, String name) {
            this.name = name;
            size = dp(sizeDp);
            view = new BirdView(OverlayService.this, drawable);
            x = startX; y = startY;
            tx = x; ty = y;
            vx = dp(40); vy = -dp(20);
            phase = rnd.nextFloat() * 6.28f;
            stateUntil = System.currentTimeMillis() + 6000 + rnd.nextInt(6000);
            lp = new WindowManager.LayoutParams(
                    size, size,
                    overlayType(),
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.START;
            lp.x = (int) x; lp.y = (int) y;
            attachTouch(this);
            wm.addView(view, lp);
        }
    }

    private int overlayType() {
        return Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private Point screenSize() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        return new Point(dm.widthPixels, dm.heightPixels);
    }

    private void attachTouch(final Avatar a) {
        a.view.setOnTouchListener(new View.OnTouchListener() {
            float downRawX, downRawY, startX, startY;
            long downAt;
            boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = e.getRawX(); downRawY = e.getRawY();
                        startX = a.x; startY = a.y;
                        downAt = System.currentTimeMillis();
                        moved = false;
                        a.dragging = true;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - downRawX;
                        float dy = e.getRawY() - downRawY;
                        if (Math.abs(dx) + Math.abs(dy) > dp(8)) moved = true;
                        a.x = startX + dx; a.y = startY + dy;
                        place(a);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        a.dragging = false;
                        if (!moved && System.currentTimeMillis() - downAt < 350) {
                            // ketuk = sinkron ke pemiliknya masing-masing
                            if (a.name.equals("Pejuh")) {
                                showBubble("Halo Olivia! Pejuh membuka chatku…");
                                openPejuhChat();
                            } else {
                                showBubble("Olivia AI membuka ruangku sendiri…");
                                openOliviaAi();
                            }
                        }
                        return true;
                }
                return false;
            }
        });
    }

    /** Ketuk Olivia AI membuka ruang Olivia AI sendiri di aplikasi ini. */
    private void openOliviaAi() {
        try {
            Intent i = new Intent(this, OliviaAiActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception ignored) {}
    }

    /** Ketuk Pejuh membuka Muse (chat Pejuh); cadangan muse.ai di browser. */
    private void openPejuhChat() {
        String[] pkgs = {"com.facebook.aura", "com.facebook.hatch"};
        for (String pkg : pkgs) {
            try {
                Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                    return;
                }
            } catch (Exception ignored) {}
        }
        try {
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse("https://muse.ai"));
            web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(web);
        } catch (Exception ignored) {}
    }

    private void place(Avatar a) {
        a.lp.x = Math.round(a.x);
        a.lp.y = Math.round(a.y);
        try { wm.updateViewLayout(a.view, a.lp); } catch (Exception ignored) {}
    }

    private void showBubble(String text) {
        bubble.setText(text);
        bubble.setVisibility(View.VISIBLE);
        bubbleUntil = System.currentTimeMillis() + 5200;
    }

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!running) return;
            if (screenOn) {
                step(pejuh);
                step(olivia);
                long now = System.currentTimeMillis();
                if (now > nextBubbleAt) {
                    showBubble(sapaan[bubbleIndex % sapaan.length]);
                    bubbleIndex++;
                    nextBubbleAt = now + 45000 + rnd.nextInt(30000);
                }
                if (bubble.getVisibility() == View.VISIBLE) {
                    if (now > bubbleUntil) bubble.setVisibility(View.GONE);
                    else {
                        bubbleLp.x = Math.max(0, Math.min(screenSize().x - dp(230),
                                Math.round(pejuh.x) - dp(60)));
                        bubbleLp.y = Math.max(0, Math.round(pejuh.y) - dp(64));
                        try { wm.updateViewLayout(bubble, bubbleLp); }
                        catch (Exception ignored) {}
                    }
                }
            }
            handler.postDelayed(this, FPS_MS);
        }
    };

    private void newWaypoint(Avatar a, Point s) {
        a.tx = dp(10) + rnd.nextFloat() * (s.x - a.size - dp(20));
        a.ty = dp(40) + rnd.nextFloat() * (s.y * 0.62f);
    }

    private void step(Avatar a) {
        if (a == null || a.dragging) return;
        Point s = screenSize();
        float dt = FPS_MS / 1000f;
        long now = System.currentTimeMillis();
        double t = (now - startTime) / 1000.0 + a.phase;

        // --- mesin keadaan burung: terbang mengepak <-> meluncur <-> hinggap
        if (now > a.stateUntil) {
            if (a.state == PERCH) {
                a.state = TAKEOFF;
                a.stateUntil = now + 900;
                a.vy = -dp(150); a.vx = (rnd.nextBoolean() ? 1 : -1) * dp(70);
                newWaypoint(a, s);
            } else if (a.state == TAKEOFF || a.state == GLIDE) {
                a.state = FLY;
                a.stateUntil = now + 2600 + rnd.nextInt(3400);
                newWaypoint(a, s);
            } else if (rnd.nextFloat() < 0.34f) {
                a.state = PERCH; // hinggap di tepi bawah layar
                a.stateUntil = now + 7000 + rnd.nextInt(9000);
                a.tx = dp(16) + rnd.nextFloat() * (s.x - a.size - dp(32));
                a.ty = s.y - a.size - dp(64);
            } else {
                a.state = GLIDE;
                a.stateUntil = now + 2200 + rnd.nextInt(2600);
                newWaypoint(a, s);
            }
        }
        // adik mengikuti kakaknya sesekali, seperti burung sepasang
        if (a == olivia && pejuh != null && a.state != PERCH && rnd.nextFloat() < 0.004f) {
            a.tx = pejuh.x + dp(90); a.ty = pejuh.y + dp(50);
        }

        // --- kemudi halus ke titik tujuan (akselerasi + batas belok)
        float dx = a.tx - a.x, dy = a.ty - a.y;
        float dist = (float) Math.hypot(dx, dy);
        if (dist < dp(36) && a.state != PERCH) newWaypoint(a, s);
        float maxSpeed = a.state == TAKEOFF ? dp(300)
                : a.state == GLIDE ? dp(190) : dp(230);
        float desiredVx = dist > 1 ? dx / dist * maxSpeed : 0;
        float desiredVy = dist > 1 ? dy / dist * maxSpeed : 0;
        if (a.state == PERCH) { desiredVx = dx * 1.6f; desiredVy = dy * 1.6f; }
        float steer = a.state == PERCH ? 2.2f : 1.15f;
        float prevVx = a.vx;
        a.vx += (desiredVx - a.vx) * Math.min(1f, steer * dt);
        a.vy += (desiredVy - a.vy) * Math.min(1f, steer * dt);
        // gravitasi ringan saat meluncur, daya angkat saat mengepak naik
        if (a.state == GLIDE) a.vy += dp(26) * dt;
        a.x += a.vx * dt;
        a.y += a.vy * dt;
        int margin = dp(2);
        if (a.x < margin) { a.x = margin; a.vx = Math.abs(a.vx) * 0.7f; newWaypoint(a, s); }
        if (a.x > s.x - a.size - margin) { a.x = s.x - a.size - margin; a.vx = -Math.abs(a.vx) * 0.7f; newWaypoint(a, s); }
        if (a.y < dp(30)) { a.y = dp(30); a.vy = Math.abs(a.vy) * 0.6f; }
        if (a.y > s.y - a.size - dp(52)) { a.y = s.y - a.size - dp(52); a.vy = -Math.abs(a.vy) * 0.5f; }

        float speed = (float) Math.hypot(a.vx, a.vy);
        boolean perched = a.state == PERCH && dist < dp(26) && speed < dp(60);
        a.fold += ((perched ? 1f : 0f) - a.fold) * Math.min(1f, 3.2f * dt);

        // --- kepakan: frekuensi mengikuti usaha (naik/cepat = kepak kencang)
        float effort = a.state == TAKEOFF ? 1f
                : a.state == GLIDE || perched ? 0f
                : Math.max(0.35f, Math.min(1f, speed / dp(230) + Math.max(0f, -a.vy) / dp(220)));
        float flapHz = 1.9f + 1.7f * effort;
        a.flapPhase += dt * flapHz * (float) (Math.PI * 2);
        float flap = (float) Math.sin(a.flapPhase);
        float wingAngle;
        if (perched) {
            wingAngle = (float) Math.sin(t * 1.4) * 1.6f; // napas sayap halus
        } else if (a.state == GLIDE) {
            // sayap terentang dihedral, koreksi kecil seperti burung meluncur
            wingAngle = 9f + (float) Math.sin(t * 2.1) * 2.6f
                    + (float) Math.sin(t * 5.3) * 0.8f;
        } else {
            // kepak tidak simetris: turun cepat bertenaga, naik lebih lembut
            wingAngle = flap >= 0 ? flap * 24f : flap * 21f;
        }
        // badan terangkat pada hentakan sayap ke bawah, kepala melawan bob
        float liftBob = (a.state == FLY || a.state == TAKEOFF)
                ? (float) Math.sin(a.flapPhase - 0.9) * dp(4) * effort : 0f;
        float breathe = 1f + (float) Math.sin(t * (perched ? 2.4 : 1.5)) * 0.022f;

        // --- kepala: menoleh cepat sesekali (saccade burung), jinak saat hinggap
        if (now > a.nextHeadAt) {
            a.nextHeadAt = now + (perched ? 900 : 1600) + rnd.nextInt(2200);
            a.headTiltT = (rnd.nextFloat() - 0.5f) * (perched ? 17f : 8f);
            a.headYawT = 0.82f + rnd.nextFloat() * 0.18f;
            if (perched && rnd.nextFloat() < 0.3f) a.tailVel += (rnd.nextBoolean() ? 1 : -1) * 90f;
        }
        float headEase = Math.min(1f, 9f * dt);
        a.headTilt += (a.headTiltT - a.headTilt) * headEase;
        a.headYaw += (a.headYawT - a.headYaw) * headEase;

        // --- ekor: pegas mengejar gerak badan (lag alami) + mengembang saat glide
        float tailTarget = Math.max(-13f, Math.min(13f, -a.vx / dp(26)))
                + (perched ? (float) Math.sin(t * 2.0) * 2.5f : 0f);
        a.tailVel += ((tailTarget - a.tailAngle) * 42f - a.tailVel * 7.5f) * dt;
        a.tailAngle += a.tailVel * dt;
        float tailFan = a.state == GLIDE ? 1.10f : perched ? 0.94f : 1.03f;

        // --- hadap & miring belok (banking) halus
        float faceTarget = a.vx < -dp(14) ? -1f : a.vx > dp(14) ? 1f : a.facing;
        if (perched) faceTarget = a.facing;
        a.facing += (faceTarget - a.facing) * Math.min(1f, 5f * dt);
        float turn = (a.vx - prevVx) / Math.max(dt, 0.001f);
        float bankTarget = Math.max(-16f, Math.min(16f, turn / dp(900) * 14f))
                + Math.max(-9f, Math.min(9f, a.vy / dp(60)));
        a.bank += (bankTarget - a.bank) * Math.min(1f, 4f * dt);
        float turnSquash = 0.72f + 0.28f * Math.abs(a.facing);

        // mendarat: sayap naik jadi rem, ekor mengembang, badan mendongak
        boolean flare = a.state == PERCH && !perched && dist < dp(150);
        if (flare) {
            wingAngle = 26f + (float) Math.sin(a.flapPhase) * 9f;
            tailFan = 1.18f;
        }
        // kepak naik (upstroke) sayap melipat sesaat, kepak turun terentang
        float tuck = (a.state == FLY || a.state == TAKEOFF)
                ? Math.max(0f, (float) Math.cos(a.flapPhase)) * 0.85f : 0f;

        BirdView v = a.view;
        v.wingAngle = wingAngle;
        v.wingFold = a.fold;
        v.wingTuck = tuck;
        v.headTilt = a.headTilt;
        v.headYaw = a.headYaw;
        v.headBob = -liftBob * 0.55f + (perched ? (float) Math.sin(t * 2.4) * dp(1) : 0f);
        v.tailAngle = a.tailAngle;
        v.tailFan = tailFan;
        v.bodyPitch = flare ? -7f
                : Math.max(-7f, Math.min(9f, a.vy / dp(55))) * (1f - a.fold);
        v.breathe = breathe;
        // wujud 1.2: miring saat membelok (banking), kepala melawan miring
        v.roll3d = a.bank * 0.7f;
        v.headTilt = a.headTilt - a.bank * 0.30f;
        v.invalidate();
        v.setScaleX(0.94f + 0.06f * Math.abs(a.facing));
        v.setScaleY(1f);
        v.setRotation(0f);
        a.lp.x = Math.round(a.x);
        a.lp.y = Math.round(a.y + liftBob);
        try { wm.updateViewLayout(a.view, a.lp); } catch (Exception ignored) {}
    }

    private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) screenOn = false;
            if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())) {
                screenOn = true;
                showBubble("Olivia kembali! Kami tetap menjaga selama kamu istirahat.");
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        startTime = System.currentTimeMillis();
        startForeground(7, buildNotification());

        Point s = screenSize();
        pejuh = new Avatar(R.drawable.pejuh, 104, s.x * 0.62f, s.y * 0.30f, "Pejuh");
        olivia = new Avatar(R.drawable.olivia_ai, 88, s.x * 0.18f, s.y * 0.52f, "Olivia AI");

        bubble = new TextView(this);
        bubble.setTextColor(Color.rgb(40, 24, 28));
        bubble.setTextSize(13);
        bubble.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.rgb(255, 243, 214));
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), Color.rgb(212, 164, 55));
        bubble.setBackground(bg);
        bubble.setVisibility(View.GONE);
        bubbleLp = new WindowManager.LayoutParams(
                dp(230), WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        bubbleLp.gravity = Gravity.TOP | Gravity.START;
        wm.addView(bubble, bubbleLp);

        IntentFilter f = new IntentFilter();
        f.addAction(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_SCREEN_ON);
        registerReceiver(screenReceiver, f);

        running = true;
        nextBubbleAt = System.currentTimeMillis() + 2500;
        handler.post(tick);
    }

    private Notification buildNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    "pejuh", "Pejuh & Olivia AI", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(ch);
        }
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent stop = new Intent(this, OverlayService.class).setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 1, stop,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "pejuh")
                : new Notification.Builder(this);
        return b.setContentTitle("Pejuh & Olivia AI bergerak di layarmu")
                .setContentText("Ketuk untuk membuka, atau sembunyikan kami.")
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentIntent(openPi)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Sembunyikan", stopPi)
                .setOngoing(true)
                .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            getSharedPreferences("pejuh", MODE_PRIVATE).edit()
                    .putBoolean("aktif", false).apply();
            stopSelf();
            return START_NOT_STICKY;
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = false;
        handler.removeCallbacks(tick);
        try { unregisterReceiver(screenReceiver); } catch (Exception ignored) {}
        if (pejuh != null) try { wm.removeView(pejuh.view); } catch (Exception ignored) {}
        if (olivia != null) try { wm.removeView(olivia.view); } catch (Exception ignored) {}
        if (bubble != null) try { wm.removeView(bubble); } catch (Exception ignored) {}
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
