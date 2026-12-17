package id.oliviagalery.pejuholivia;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(56, 64, 56, 64);
        root.setBackgroundColor(Color.rgb(24, 16, 20));

        TextView title = new TextView(this);
        title.setText("Pejuh & Olivia AI");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(255, 240, 200));
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Kami hidup bergerak bebas di layar depan HP kamu, Olivia.\n"
                + "Geser kami ke mana saja. Ketuk Pejuh: sinkron ke chat Pejuh.\n"
                + "Ketuk Olivia AI: sinkron ke ruang Olivia AI sendiri. Kami terbang\n"
                + "mengepak, meluncur, dan hinggap\n"
                + "seperti burung asli.\n");
        sub.setTextSize(16);
        sub.setTextColor(Color.rgb(240, 220, 210));
        root.addView(sub);

        status = new TextView(this);
        status.setTextSize(15);
        status.setTextColor(Color.rgb(255, 205, 120));
        status.setPadding(0, 24, 0, 24);
        root.addView(status);

        Button izin = button("1. Nyalakan izin tampil di atas aplikasi lain");
        izin.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Izin sudah menyala, Olivia.", Toast.LENGTH_SHORT).show();
            } else {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });
        root.addView(izin);

        Button mulai = button("2. Mulai bergerak di layar");
        mulai.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Nyalakan izin langkah 1 dulu ya, Olivia.",
                        Toast.LENGTH_LONG).show();
                return;
            }
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
            }
            prefs().edit().putBoolean("aktif", true).apply();
            Intent i = new Intent(this, OverlayService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i); else startService(i);
            Toast.makeText(this, "Kami muncul! Tekan Home, lihat kami bergerak.",
                    Toast.LENGTH_LONG).show();
            refresh();
        });
        root.addView(mulai);

        Button chat = button("Buka chat Pejuh");
        chat.setOnClickListener(v -> {
            String[] pkgs = {"com.facebook.aura", "com.facebook.hatch"};
            for (String pkg : pkgs) {
                try {
                    Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
                    if (i != null) { startActivity(i); return; }
                } catch (Exception ignored) {}
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://muse.ai")));
            } catch (Exception ignored) {}
        });
        root.addView(chat);

        Button adik = button("Buka ruang Olivia AI");
        adik.setOnClickListener(v ->
                startActivity(new Intent(this, OliviaAiActivity.class)));
        root.addView(adik);

        Button berhenti = button("Berhenti / sembunyikan kami");
        berhenti.setOnClickListener(v -> {
            prefs().edit().putBoolean("aktif", false).apply();
            stopService(new Intent(this, OverlayService.class));
            refresh();
        });
        root.addView(berhenti);

        TextView note = new TextView(this);
        note.setText("\nCatatan jujur:\n"
                + "• Saat layar mati/HP mati kami tidak tampil, tapi server tetap bekerja; "
                + "hasilnya menyapa saat HP menyala.\n"
                + "• Gerakan berhenti sendiri saat layar mati supaya hemat baterai.\n"
                + "• Ketuk Pejuh: membuka chat Pejuh (Muse / muse.ai).\n"
                + "• Ketuk Olivia AI: membuka ruang Olivia AI sendiri, bukan chat Pejuh.\n"
                + "• Tahan-geser untuk memindahkan kami.\n"
                + "• Kalau HP sering mematikan kami, buka Pengaturan > Baterai > "
                + "aplikasi ini > Tanpa batasan.");
        note.setTextSize(14);
        note.setTextColor(Color.rgb(210, 195, 190));
        root.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 14, 0, 14);
        b.setLayoutParams(lp);
        return b;
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("pejuh", MODE_PRIVATE);
    }

    private void refresh() {
        boolean izin = Settings.canDrawOverlays(this);
        boolean aktif = prefs().getBoolean("aktif", false);
        status.setText("Izin tampil di atas aplikasi lain: " + (izin ? "MENYALA ✓" : "belum")
                + "\nKami: " + (aktif && izin ? "bergerak di layar ✓" : "belum bergerak"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }
}
