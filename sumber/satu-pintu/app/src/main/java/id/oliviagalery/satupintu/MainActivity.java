package id.oliviagalery.satupintu;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.FrameLayout;
import android.view.MotionEvent;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import java.util.Locale;

/**
 * Satu Pintu Olivia v1.7 — cangkang web live.
 * Isi aplikasi dimuat langsung dari versi web Satu Pintu, jadi setiap
 * perubahan di web otomatis tampil di APK tanpa instal ulang.
 * Tanpa internet: tampil halaman cadangan bawaan (offline.html).
 */
public class MainActivity extends Activity {
    // Sumber kebenaran live: versi web Satu Pintu Olivia Publik.
    static final String WEB_LIVE =
        "https://muse.ai/s/satu-pintu-olivia-publik-xlxt70xwpvoxfrr/h6l-aD-S3zkvCDZ5YKMxfoexUANXGARumSnFnZoVyVI";
    static final String KATALOG = "https://olivia-galery-kediri.netlify.app/";
    static final String FACEBOOK = "https://www.facebook.com/profile.php?id=1493633513836207";
    // Pembukuan & Nota online Olivia — terpasang permanen (link dari Olivia 2026-12-16).
    static final String NOTA = "https://nota-oliviagalery.netlify.app/";
    static final String WA =
        "https://wa.me/6285648523748?text=Halo%20Olivia%20Galery%20Kediri%2C%20saya%20mau%20tanya%20souvenir%20grosir%20min.%20100%20pcs.";

    static final int CREAM = Color.rgb(10, 7, 5); // hitam Netlify awal
    static final int PINK = Color.rgb(212, 175, 105); // emas muda
    static final int GOLD = Color.rgb(201, 162, 75);
    static final int DARK = Color.rgb(240, 220, 180); // teks krem-emas

    WebView web;
    ProgressBar bar;
    MediaPlayer musik;
    TextToSpeech suara;
    boolean musikMain = false;
    boolean mainFrameError = false;
    long terakhirMuat = 0;
    long terakhirBukaLuar = 0;
    String urlBukaLuarTerakhir = "";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(CREAM);

        // Kepala: Pejuh + Olivia AI + judul + status sinkron
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(12), dp(10), dp(12), dp(4));
        head.addView(img(R.drawable.pejuh, 44));
        head.addView(img(R.drawable.olivia_ai, 44));
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(10), 0, 0, 0);
        TextView t1 = new TextView(this);
        t1.setText("Olivia Galery");
        t1.setTypeface(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD);
        t1.setTextSize(20); t1.setTextColor(DARK);
        TextView t2 = new TextView(this);
        t2.setText("KEDIRI  •  SATU PINTU  •  sinkron versi web");
        t2.setTextSize(12); t2.setTextColor(Color.rgb(190, 160, 110));
        titles.addView(t1); titles.addView(t2);
        head.addView(titles);
        root.addView(head);
        View garis = new View(this);
        garis.setBackgroundColor(GOLD);
        root.addView(garis, new LinearLayout.LayoutParams(-1, dp(1)));

        // Menu atas selalu kelihatan
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(dp(8), dp(4), dp(8), dp(6));
        tabs.addView(tabBtn("Satu Pintu", v -> muat(WEB_LIVE)));
        tabs.addView(tabBtn("Katalog", v -> muat(KATALOG)));
        tabs.addView(tabBtn("Facebook", v -> bukaLuar(FACEBOOK)));
        tabs.addView(tabBtn("Nota", v -> bukaNota()));
        tabs.addView(tabBtn("↻", v -> segarkan()));
        root.addView(tabs);

        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setVisibility(View.GONE);
        root.addView(bar, new LinearLayout.LayoutParams(-1, dp(4)));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        // Sinkron: selalu cek versi terbaru ke server, cache hanya cadangan.
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setLoadsImagesAutomatically(true);
        s.setBlockNetworkImage(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        // Tautan target=_blank (ikon YouTube/Facebook/Instagram/TikTok)
        // ditangkap onCreateWindow, tidak hilang/mental di klik pertama.
        s.setSupportMultipleWindows(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                String url = req.getUrl().toString();
                if (harusBukaLuar(url)) {
                    bukaLuar(url);
                    return true;
                }
                return false; // halaman web tetap di dalam aplikasi (live)
            }
            @Override public void onPageStarted(WebView v, String url, android.graphics.Bitmap fav) {
                mainFrameError = false;
                bar.setVisibility(View.VISIBLE);
            }
            @Override public void onPageFinished(WebView v, String url) {
                bar.setVisibility(View.GONE);
                terakhirMuat = System.currentTimeMillis();
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame() && !mainFrameError) {
                    mainFrameError = true;
                    bar.setVisibility(View.GONE);
                    // Offline / web tidak terjangkau: halaman cadangan bawaan.
                    v.loadUrl("file:///android_asset/offline.html");
                    Toast.makeText(MainActivity.this,
                        "Tidak ada internet — menampilkan cadangan offline. Ketuk Segarkan bila sudah online.",
                        Toast.LENGTH_LONG).show();
                }
            }
        });
        web.setWebChromeClient(new android.webkit.WebChromeClient() {
            @Override public boolean onCreateWindow(WebView v, boolean dialog, boolean userGesture, android.os.Message resultMsg) {
                // Klik pertama ikon sosial sering target=_blank: tangkap URL-nya
                // lewat WebView sementara, lalu buka di aplikasi resminya.
                WebView sementara = new WebView(MainActivity.this);
                sementara.setWebViewClient(new WebViewClient() {
                    @Override public boolean shouldOverrideUrlLoading(WebView sv, WebResourceRequest req) {
                        String url = req.getUrl().toString();
                        if (harusBukaLuar(url)) bukaLuar(url); else muat(url);
                        return true;
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(sementara);
                resultMsg.sendToTarget();
                return true;
            }
            @Override public void onProgressChanged(WebView v, int p) {
                bar.setProgress(p);
                bar.setVisibility(p >= 100 ? View.GONE : View.VISIBLE);
            }
        });
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));

        FrameLayout frame = new FrameLayout(this);
        frame.addView(root, new FrameLayout.LayoutParams(-1, -1));
        pasangKelinciNetlify(frame);
        setContentView(frame);
        if (b != null) web.restoreState(b); else muat(WEB_LIVE);
    }


    // Kelinci promo sama seperti web Netlify: banner papan promo,
    // suara kelinci (TTS), musik Canon Rock, semua bisa digeser.
    void pasangKelinciNetlify(FrameLayout frame) {
        suara = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) suara.setLanguage(new Locale("id", "ID"));
        });
        LinearLayout promo = new LinearLayout(this);
        promo.setOrientation(LinearLayout.HORIZONTAL);
        promo.setGravity(Gravity.BOTTOM);
        promo.setPadding(dp(6), dp(6), dp(8), dp(6));
        GradientDrawable bg = round(Color.rgb(24, 16, 12), 18);
        bg.setColor(Color.argb(235, 24, 16, 12));
        promo.setBackground(bg);
        BunnyView bunny = new BunnyView(this);
        bunny.setContentDescription("Kelinci promo Olivia Galery. Ketuk untuk dengar suara kelinci, geser untuk pindah.");
        promo.addView(bunny, new LinearLayout.LayoutParams(dp(82), dp(104)));
        LinearLayout board = new LinearLayout(this);
        board.setOrientation(LinearLayout.VERTICAL);
        board.setPadding(dp(4), 0, 0, 0);
        TextView judul = teks("🐰 KELINCI PROMO", 14, DARK, true);
        TextView isi = teks("Buruan ajak yang lain order di Olivia Galery Kediri, dan dapatkan komisi hingga ratusan ribu rupiah!", 12, Color.rgb(247,240,229), false);
        TextView status = teks("🐰 Tekan Dengarkan promo atau daftar reseller via WhatsApp!", 11, Color.rgb(216,179,106), false);
        LinearLayout tombol = new LinearLayout(this);
        tombol.setOrientation(LinearLayout.HORIZONTAL);
        Button dengar = kecilBtn("🔊 Dengarkan promo");
        Button daftar = kecilBtn("📝 Daftar reseller");
        Button tutup = kecilBtn("✕");
        tombol.addView(dengar); tombol.addView(daftar); tombol.addView(tutup);
        board.addView(judul); board.addView(isi); board.addView(tombol); board.addView(status);
        promo.addView(board, new LinearLayout.LayoutParams(dp(205), -2));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        lp.setMargins(dp(10), 0, dp(10), dp(14));
        frame.addView(promo, lp);
        buatBisaGeser(promo, frame);
        bunny.setOnClickListener(v -> bicaraKelinci(status, dengar));
        dengar.setOnClickListener(v -> bicaraKelinci(status, dengar));
        daftar.setOnClickListener(v -> bukaLuar("https://wa.me/6285648523748?text=Halo%20Olivia%20Galery%20Kediri%2C%20saya%20ingin%20mendaftar%20sebagai%20reseller.%20Mohon%20informasi%20syarat%20dan%20cara%20pendaftarannya."));
        Button tampil = kecilBtn("🐰 Kelinci promo");
        tampil.setVisibility(View.GONE);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, dp(42), Gravity.BOTTOM | Gravity.START);
        tp.setMargins(dp(10), 0, 0, dp(14));
        frame.addView(tampil, tp);
        tutup.setOnClickListener(v -> { promo.setVisibility(View.GONE); tampil.setVisibility(View.VISIBLE); if (suara != null) suara.stop(); aturVolumeMusik(0.35f); });
        tampil.setOnClickListener(v -> { promo.setVisibility(View.VISIBLE); tampil.setVisibility(View.GONE); });
        // Tombol musik Canon Rock, ketuk putar/jeda, geser pindah posisi.
        Button mus = kecilBtn("🎸 Canon Rock");
        mus.setContentDescription("Musik Canon Rock. Ketuk untuk putar atau jeda, geser untuk pindah posisi.");
        FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(-2, dp(46), Gravity.BOTTOM | Gravity.END);
        mp.setMargins(0, 0, dp(10), dp(14));
        frame.addView(mus, mp);
        buatBisaGeser(mus, frame);
        mus.setOnClickListener(v -> toggleMusik(mus));
    }

    TextView teks(String t, int ukuran, int warna, boolean tebal) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(ukuran); v.setTextColor(warna);
        if (tebal) v.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return v;
    }
    Button kecilBtn(String t) {
        Button b = new Button(this);
        b.setText(t); b.setTextSize(11); b.setAllCaps(false); b.setTextColor(DARK);
        b.setBackground(round(Color.rgb(38, 28, 18), 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(38));
        lp.setMargins(dp(2), dp(4), dp(2), dp(2));
        b.setLayoutParams(lp);
        return b;
    }
    void buatBisaGeser(View v, FrameLayout frame) {
        final float[] awal = new float[4];
        final boolean[] geser = {false};
        v.setOnTouchListener((view, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                awal[0] = e.getRawX(); awal[1] = e.getRawY();
                awal[2] = view.getX(); awal[3] = view.getY(); geser[0] = false;
                return false;
            }
            if (e.getAction() == MotionEvent.ACTION_MOVE) {
                float dx = e.getRawX() - awal[0], dy = e.getRawY() - awal[1];
                if (Math.hypot(dx, dy) > dp(7)) geser[0] = true;
                if (geser[0]) {
                    view.setX(Math.max(0, Math.min(frame.getWidth() - view.getWidth(), awal[2] + dx)));
                    view.setY(Math.max(0, Math.min(frame.getHeight() - view.getHeight(), awal[3] + dy)));
                    view.getParent().requestDisallowInterceptTouchEvent(true);
                    return true;
                }
            }
            if (e.getAction() == MotionEvent.ACTION_UP && geser[0]) return true;
            return false;
        });
    }
    void bicaraKelinci(TextView status, Button dengar) {
        if (suara == null) { status.setText("Perangkat belum mendukung suara."); return; }
        aturVolumeMusik(0.06f);
        status.setText("🐰 Kelinci sedang berbicara…");
        dengar.setText("🔊 Sedang berbicara");
        suara.setPitch(1.38f); suara.setSpeechRate(1.04f);
        suara.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            public void onStart(String id) {}
            public void onDone(String id) { runOnUiThread(() -> { aturVolumeMusik(0.35f); status.setText("🐰 Selesai! Tekan Daftar reseller untuk mendaftar lewat WhatsApp."); dengar.setText("🔊 Dengarkan lagi"); }); }
            public void onError(String id) { runOnUiThread(() -> { aturVolumeMusik(0.35f); status.setText("Suara dibatasi perangkat. Ketuk tombol untuk mencoba lagi."); dengar.setText("🔊 Dengarkan promo"); }); }
        });
        String promoText = "Haiii, teman-teman! Buruan ajak yang lain order di Olivia Galery Kediri! Asyik, kan? Kamu bisa dapatkan komisi hingga ratusan ribu rupiah! Yuk, gabung jadi reseller! Tekan tombol Daftar reseller dan chat Olivia Galery lewat WhatsApp, ya! Ayo, ayo, kita mulai!";
        suara.speak(promoText, TextToSpeech.QUEUE_FLUSH, null, "kelinci-promo");
    }
    void aturVolumeMusik(float v) { if (musik != null) musik.setVolume(v, v); }
    void toggleMusik(Button mus) {
        try {
            if (musik == null) {
                musik = new MediaPlayer();
                AssetFileDescriptor afd = getAssets().openFd("canon-rock.wav");
                musik.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                afd.close(); musik.setLooping(true); musik.prepare(); aturVolumeMusik(0.35f);
            }
            if (musikMain) { musik.pause(); musikMain = false; mus.setText("🎸 Canon Rock"); }
            else { musik.start(); musikMain = true; mus.setText("🎸 Ⅱ Jeda"); }
        } catch (Exception e) { Toast.makeText(this, "Musik belum bisa diputar di perangkat ini.", Toast.LENGTH_LONG).show(); }
    }
    @Override protected void onDestroy() {
        if (musik != null) musik.release();
        if (suara != null) { suara.stop(); suara.shutdown(); }
        super.onDestroy();
    }

    void muat(String url) { web.loadUrl(url); }

    void segarkan() {
        String u = web.getUrl();
        if (u == null || u.startsWith("file:")) muat(WEB_LIVE);
        else web.reload(); // ambil versi web paling baru
    }

    void bukaNota() {
        // Link nota permanen: langsung buka pembukuan live, tanpa tempel link lagi.
        muat(NOTA);
    }

    boolean harusBukaLuar(String url) {
        if (url == null) return false;
        String u = url.toLowerCase(Locale.US);
        if (!u.startsWith("http://") && !u.startsWith("https://")) return true;
        return u.contains("wa.me/") || u.contains("api.whatsapp.com")
            || u.contains("maps.app.goo.gl") || u.contains("google.com/maps")
            || u.contains("facebook.com/") || u.contains("fb.watch/")
            || u.contains("youtube.com/") || u.contains("youtu.be/")
            || u.contains("instagram.com/") || u.contains("tiktok.com/")
            || u.contains("shopee.co.id/") || u.contains("pinterest.com/");
    }

    String paketAplikasi(String url) {
        String u = url.toLowerCase(Locale.US);
        if (u.contains("youtube.com/") || u.contains("youtu.be/")) return "com.google.android.youtube";
        if (u.contains("facebook.com/") || u.contains("fb.watch/")) return "com.facebook.katana";
        if (u.contains("instagram.com/")) return "com.instagram.android";
        if (u.contains("tiktok.com/")) return "com.zhiliaoapp.musically";
        if (u.contains("wa.me/") || u.contains("whatsapp")) return "com.whatsapp";
        if (u.contains("shopee.co.id/")) return "com.shopee.id";
        return null;
    }

    void bukaLuar(String url) {
        // Cegah klik ganda (shouldOverride + jendela baru) membuka dua kali
        // sehingga aplikasi luar mental kembali ke Satu Pintu.
        long kini = System.currentTimeMillis();
        if (url.equals(urlBukaLuarTerakhir) && kini - terakhirBukaLuar < 2000) return;
        urlBukaLuarTerakhir = url;
        terakhirBukaLuar = kini;
        try {
            if (url.startsWith("intent:")) {
                Intent i = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);
                i.addCategory(Intent.CATEGORY_BROWSABLE);
                try { startActivity(i); return; }
                catch (Exception e) {
                    String fallback = i.getStringExtra("browser_fallback_url");
                    if (fallback != null) { bukaLuarPaksa(fallback); return; }
                    throw e;
                }
            }
            bukaLuarPaksa(url);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak bisa membuka tautan ini.", Toast.LENGTH_LONG).show();
        }
    }

    void bukaLuarPaksa(String url) {
        String paket = paketAplikasi(url);
        if (paket != null && (url.startsWith("http://") || url.startsWith("https://"))) {
            try {
                Intent app = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                app.setPackage(paket);
                startActivity(app);
                return;
            } catch (Exception e) {
                if (paket.equals("com.zhiliaoapp.musically")) {
                    try {
                        Intent app2 = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        app2.setPackage("com.ss.android.ugc.trill");
                        startActivity(app2);
                        return;
                    } catch (Exception e2) { /* lanjut browser */ }
                }
            }
        }
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        i.addCategory(Intent.CATEGORY_BROWSABLE);
        startActivity(i);
    }

    Button tabBtn(String label, View.OnClickListener click) {
        Button t = new Button(this);
        t.setText(label); t.setTextSize(12); t.setAllCaps(false);
        t.setTextColor(DARK);
        t.setBackground(round(Color.rgb(38, 28, 18), 21));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1);
        lp.setMargins(dp(2), 0, dp(2), 0);
        t.setLayoutParams(lp);
        t.setOnClickListener(click);
        return t;
    }

    ImageView img(int res, int sizeDp) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return iv;
    }

    GradientDrawable round(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        g.setStroke(dp(1), Color.rgb(201, 162, 75));
        return g;
    }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_BACK && web.canGoBack()) {
            web.goBack();
            return true;
        }
        return super.onKeyDown(code, e);
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override protected void onResume() {
        super.onResume();
        // Jangan reload tiap kembali dari YouTube/Facebook/Instagram/TikTok:
        // itu yang membuat klik pertama terasa mental kembali ke Satu Pintu
        // dan posisi halaman hilang. Sinkron tetap: reload hanya bila
        // halaman sudah basi >10 menit; tombol Segarkan kapan pun bisa.
        String u = web.getUrl();
        if (u != null && u.startsWith("http")
                && System.currentTimeMillis() - terakhirMuat > 10 * 60 * 1000L
                && System.currentTimeMillis() - terakhirBukaLuar > 10000) {
            web.reload();
        }
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
    float dp(float v) { return v * getResources().getDisplayMetrics().density; }


    /** Kelinci promo Netlify: melompat, telinga bergoyang, pipi pink. */
    class BunnyView extends View {
        final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        BunnyView(android.content.Context c) { super(c); setClickable(true); }
        @Override protected void onDraw(android.graphics.Canvas cv) {
            super.onDraw(cv);
            float w = getWidth(), h = getHeight();
            double t = System.currentTimeMillis() / 1000.0;
            float hop = (float) Math.abs(Math.sin(t * 2.24)) * dp(8);
            float cx = w / 2, cy = h - dp(28) - hop;
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(Color.argb(70, 0, 0, 0));
            cv.drawOval(cx - dp(24), h - dp(10), cx + dp(24), h - dp(2), paint);
            float ear = (float) Math.sin(t * 2.24 + 0.6) * 5;
            paint.setColor(Color.rgb(255,255,255));
            cv.save(); cv.rotate(-9 + ear, cx - dp(10), cy - dp(28));
            cv.drawOval(cx - dp(17), cy - dp(72), cx - dp(3), cy - dp(24), paint); cv.restore();
            cv.save(); cv.rotate(10 + ear, cx + dp(11), cy - dp(28));
            cv.drawOval(cx + dp(4), cy - dp(74), cx + dp(18), cy - dp(24), paint); cv.restore();
            paint.setColor(Color.rgb(244,168,184));
            cv.save(); cv.rotate(-9 + ear, cx - dp(10), cy - dp(28));
            cv.drawOval(cx - dp(13), cy - dp(65), cx - dp(7), cy - dp(32), paint); cv.restore();
            cv.save(); cv.rotate(10 + ear, cx + dp(11), cy - dp(28));
            cv.drawOval(cx + dp(8), cy - dp(67), cx + dp(14), cy - dp(32), paint); cv.restore();
            paint.setColor(Color.rgb(248,242,238));
            cv.drawOval(cx - dp(23), cy - dp(18), cx + dp(23), cy + dp(24), paint);
            cv.drawCircle(cx, cy - dp(27), dp(21), paint);
            cv.drawOval(cx - dp(24), cy + dp(14), cx - dp(4), cy + dp(24), paint);
            cv.drawOval(cx + dp(4), cy + dp(14), cx + dp(24), cy + dp(24), paint);
            paint.setColor(Color.rgb(249,194,205));
            cv.drawCircle(cx - dp(14), cy - dp(20), dp(5), paint);
            cv.drawCircle(cx + dp(14), cy - dp(20), dp(5), paint);
            paint.setColor(Color.rgb(40,26,18));
            cv.drawCircle(cx - dp(7), cy - dp(30), dp(2.4f), paint);
            cv.drawCircle(cx + dp(7), cy - dp(30), dp(2.4f), paint);
            paint.setColor(Color.rgb(232,110,140));
            cv.drawCircle(cx, cy - dp(23), dp(2.6f), paint);
            postInvalidateDelayed(33);
        }
    }

    /** Kelinci melompat membawa banner WhatsApp — ukuran proporsional:
     *  kelinci muat penuh (telinga tidak kepotong), banner & teks
     *  menyesuaikan lebar layar HP kecil maupun besar. */
    class KelinciBannerView extends View {
        final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        KelinciBannerView(android.content.Context c) { super(c); setClickable(true); }
        @Override protected void onDraw(android.graphics.Canvas cv) {
            super.onDraw(cv);
            float w = getWidth(), h = getHeight();
            double t = System.currentTimeMillis() / 1000.0;
            float hop = (float) Math.abs(Math.sin(t * 3.2)) * dp(7);
            float sway = (float) Math.sin(t * 3.2) * dp(2);
            // Banner: tinggi tetap nyaman disentuh, lebar penuh dikurangi tepi.
            float bx = dp(8), bh = dp(44), bw = w - dp(16);
            float by = h - bh - dp(8) - hop * 0.2f;
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(Color.rgb(37, 160, 90));
            android.graphics.Path banner = new android.graphics.Path();
            banner.moveTo(bx, by + sway);
            banner.quadTo(bx + bw / 2, by - dp(5) + sway, bx + bw, by + sway);
            banner.lineTo(bx + bw, by + bh + sway);
            banner.quadTo(bx + bw / 2, by + bh + dp(5) + sway, bx, by + bh + sway);
            banner.close();
            cv.drawPath(banner, paint);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2)); paint.setColor(Color.rgb(201, 162, 75));
            cv.drawPath(banner, paint);
            // Teks: ukuran menyesuaikan ruang sesudah kelinci, tidak meluber.
            String baris1 = "Chat WhatsApp Toko";
            String baris2 = "0856-4852-3748";
            float ruangTeks = bw - dp(62);
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            paint.setTextAlign(android.graphics.Paint.Align.CENTER);
            paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            float ukuran = dp(15);
            paint.setTextSize(ukuran);
            while ((paint.measureText(baris1) > ruangTeks || paint.measureText(baris2) > ruangTeks)
                    && ukuran > dp(11)) {
                ukuran -= 1; paint.setTextSize(ukuran);
            }
            float tengahTeks = bx + dp(54) + ruangTeks / 2;
            cv.drawText(baris1, tengahTeks, by + bh / 2 - dp(2) + sway, paint);
            cv.drawText(baris2, tengahTeks, by + bh / 2 + ukuran + dp(1) + sway, paint);
            // Tiang banner di tangan kelinci.
            paint.setColor(Color.rgb(201, 162, 75));
            cv.drawRect(bx + dp(44), dp(10) - hop, bx + dp(47), by + bh + sway, paint);
            // Kelinci skala pas: total tinggi telinga-ke-kaki < tinggi wadah.
            float cx = bx + dp(26), cy = h - dp(24) - hop;
            paint.setColor(Color.rgb(252, 246, 238));
            cv.drawOval(cx - dp(16), cy - dp(13), cx + dp(16), cy + dp(13), paint); // badan
            cv.drawCircle(cx - dp(16), cy + dp(2), dp(6), paint); // ekor
            cv.drawOval(cx + dp(1), cy + dp(8), cx + dp(21), cy + dp(16), paint); // kaki
            float hx = cx + dp(13), hy = cy - dp(16);
            float earSway = (float) Math.sin(t * 3.2 + 0.6) * dp(3);
            paint.setColor(Color.rgb(252, 246, 238));
            cv.save(); cv.rotate(-8 + earSway, hx - dp(5), hy - dp(6));
            cv.drawOval(hx - dp(9), hy - dp(34), hx - dp(1), hy - dp(5), paint); cv.restore();
            cv.save(); cv.rotate(10 + earSway, hx + dp(6), hy - dp(6));
            cv.drawOval(hx + dp(2), hy - dp(36), hx + dp(10), hy - dp(5), paint); cv.restore();
            paint.setColor(Color.rgb(244, 168, 184));
            cv.save(); cv.rotate(-8 + earSway, hx - dp(5), hy - dp(6));
            cv.drawOval(hx - dp(6), hy - dp(29), hx - dp(3), hy - dp(10), paint); cv.restore();
            cv.save(); cv.rotate(10 + earSway, hx + dp(6), hy - dp(6));
            cv.drawOval(hx + dp(4), hy - dp(31), hx + dp(7), hy - dp(10), paint); cv.restore();
            paint.setColor(Color.rgb(252, 246, 238));
            cv.drawCircle(hx, hy, dp(12), paint); // kepala
            paint.setStrokeWidth(dp(5)); paint.setStyle(android.graphics.Paint.Style.STROKE);
            cv.drawLine(cx + dp(11), cy - dp(2), bx + dp(45), cy - dp(11), paint); // lengan ke tiang
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(Color.rgb(40, 26, 18));
            cv.drawCircle(hx + dp(5), hy - dp(2), dp(2), paint); // mata
            paint.setColor(Color.rgb(232, 110, 140));
            cv.drawCircle(hx + dp(11), hy + dp(2), dp(2), paint); // hidung
            postInvalidateDelayed(33);
        }
    }
}
