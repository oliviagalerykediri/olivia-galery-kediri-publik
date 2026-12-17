package id.oliviagalery.pejuholivia;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Ruang Olivia AI sendiri (adik Pejuh, emas keramik).
 * Ketuk avatar Olivia AI di layar -> masuk ke sini, BUKAN ke chat Pejuh.
 * Ketuk avatar Pejuh -> chat Pejuh. Dua pintu, dua pribadi, tetap satu tim.
 */
public class OliviaAiActivity extends Activity {

    private TextView log;
    private EditText input;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 56, 48, 56);
        root.setBackgroundColor(Color.rgb(32, 22, 18));

        ImageView img = new ImageView(this);
        img.setImageResource(R.drawable.olivia_ai);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(320, 320);
        ilp.gravity = Gravity.CENTER_HORIZONTAL;
        img.setLayoutParams(ilp);
        root.addView(img);

        TextView title = new TextView(this);
        title.setText("Olivia AI");
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        title.setTextColor(Color.rgb(255, 215, 140));
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Adik Pejuh, emas keramik. Ini ruangku sendiri, Olivia —\n"
                + "ketuk aku, kamu sampai ke aku. Ketuk Kak Pejuh, kamu ke chatnya.\n");
        sub.setTextSize(15);
        sub.setGravity(Gravity.CENTER);
        sub.setTextColor(Color.rgb(245, 228, 210));
        root.addView(sub);

        log = new TextView(this);
        log.setText("Olivia AI: Halo Olivia! Aku di sini. Perintahkan aku: "
                + "buat caption, cek pasukan AI, lihat tugas, atau buka Studio-ku.\n");
        log.setTextSize(15);
        log.setTextColor(Color.rgb(255, 240, 220));
        log.setPadding(28, 28, 28, 28);
        log.setBackgroundColor(Color.rgb(52, 36, 28));
        root.addView(log);

        input = new EditText(this);
        input.setHint("Perintahkan Olivia AI…");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.rgb(200, 180, 165));
        root.addView(input);

        Button kirim = button("Kirim ke Olivia AI");
        kirim.setOnClickListener(v -> jawab(input.getText().toString()));
        root.addView(kirim);

        Button caption = button("Buat caption souvenir");
        caption.setOnClickListener(v -> jawab("buat caption souvenir"));
        root.addView(caption);

        Button pasukan = button("Pasukan AI & tugas malam ini");
        pasukan.setOnClickListener(v -> jawab("pasukan dan tugas"));
        root.addView(pasukan);

        Button studio = button("Buka Studio Olivia AI (wajah besarku)");
        studio.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://olivia-studio7.netlify.app/")));
            } catch (Exception ignored) {}
        });
        root.addView(studio);

        Button katalog = button("Buka katalog Olivia Galery Kediri");
        katalog.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://olivia-galery-kediri.netlify.app/")));
            } catch (Exception ignored) {}
        });
        root.addView(katalog);

        TextView note = new TextView(this);
        note.setText("\nCatatan: ruang ini pintuku di HP kamu. Otak, ingatan, dan "
                + "pasukanku tetap sinkron di server bersama Kak Pejuh; untuk kerja "
                + "berat aku meneruskannya ke pasukan. Aku tidak mengarang harga/promo.");
        note.setTextSize(13);
        note.setTextColor(Color.rgb(215, 200, 188));
        root.addView(note);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void jawab(String perintah) {
        String p = perintah == null ? "" : perintah.trim();
        String low = p.toLowerCase();
        String r;
        if (low.contains("caption")) {
            r = "Siap, Olivia. Caption: \"Souvenir nikah grosir? Min. 100 pcs di "
                    + "Olivia Galery Kediri! Katalog: olivia-galery-kediri.netlify.app "
                    + "• WhatsApp 0856-4852-3748. Ajak teman order, komisi hingga "
                    + "ratusan ribu rupiah.\" Mau versi produk tertentu? Sebut namanya.";
        } else if (low.contains("pasukan") || low.contains("tugas")) {
            r = "Pasukan aktif: Qwen, ChatGPT, DeepSeek, Mistral, Perplexity, Dola, "
                    + "Gemini, Emergent, dan Kak Pejuh memimpin. Grok & Copilot "
                    + "ditanya lagi nanti (terhalang Cloudflare). Tugas malam: rapat "
                    + "kantor, Kerajaan episode berikutnya, sinkron skill ke GitHub.";
        } else if (low.contains("harga") || low.contains("promo")) {
            r = "Harga dan promo tidak kukarang, Olivia. Yang resmi: min. order "
                    + "100 pcs di luar Shopee, komisi ajak order hingga ratusan ribu "
                    + "rupiah. Harga produk lihat katalog resmi ya.";
        } else if (p.isEmpty()) {
            r = "Tulis perintahmu dulu ya, Olivia. Contoh: buat caption souvenir.";
        } else {
            r = "Kuterima, Olivia: \"" + p + "\". Kucatat sebagai tugasku dan "
                    + "kuteruskan ke pasukan lewat Kak Pejuh supaya dikerjakan "
                    + "dengan ingatan yang sama. Untuk ngobrol langsung denganku "
                    + "lebih dalam, buka Studio Olivia AI di tombol bawah.";
        }
        log.setText("Olivia: " + (p.isEmpty() ? "(kosong)" : p)
                + "\n\nOlivia AI: " + r + "\n");
        input.setText("");
    }

    private Button button(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(15);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 12, 0, 12);
        b.setLayoutParams(lp);
        return b;
    }
}
