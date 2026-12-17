# Panduan Instal Satu Pintu Olivia

Satu aplikasi untuk semua pintu Olivia Galery Kediri: katalog, toko resmi,
WhatsApp, produk digital, promo, dan Pembukuan & Nota.

## Versi 1.3 — Facebook + tampilan hitam-emas Netlify awal
- Tab **Facebook** baru di menu atas: membuka Halaman Facebook resmi
  Olivia Galery Kediri di aplikasi Facebook/browser.
- Tampilan cangkang APK, PWA, dan halaman offline diubah hitam-emas
  serif seperti website awal Netlify/pembukuan: latar hitam, garis dan
  kartu emas, judul Olivia Galery.
- Facebook juga ada sebagai kartu tautan di PWA dan halaman offline.

## Sinkron otomatis dengan versi web (sejak versi 1.2)
APK ini sekarang **cangkang web live**: isinya dimuat langsung dari versi
web Satu Pintu Olivia, bukan salinan beku di dalam APK.

- Web Satu Pintu berubah → APK ikut berubah sendiri. **Tidak perlu instal
  ulang** untuk perubahan isi/tampilan web.
- Setiap aplikasi dibuka kembali, halaman dicek ulang ke server.
- Tombol **Segarkan** mengambil versi web paling baru saat itu juga.
- Tab **Katalog** memuat katalog live; tab **Nota** langsung membuka aplikasi
  pembukuan live https://nota-oliviagalery.netlify.app/ (link terpasang
  permanen, tidak perlu tempel link lagi).
  Data keuangan tetap di aplikasi pembukuan, tidak diubah dan tidak
  ditampilkan di Satu Pintu publik.
- Instal ulang APK hanya perlu bila ada fitur baru di cangkangnya
  (menu/izin/ikon), bukan untuk perubahan isi web.

### Batas offline (jujur)
- Sinkron butuh internet. Tanpa internet, APK menampilkan halaman
  cadangan bawaan (tautan penting + promo ajak order), bukan isi web
  terbaru.
- Begitu online lagi, ketuk **Segarkan** dan isi terbaru langsung tampil.
- Versi PWA (`pwa/`) juga network-first: perubahan web langsung tampil,
  cache hanya cadangan offline.

## Cara pasang APK (Android)
1. Ketuk **Satu-Pintu-Olivia.apk** → **Instal/Update** (izinkan instal dari
   sumber ini bila ditanya). Update menimpa versi lama.
2. Buka aplikasi **Satu Pintu Olivia** dari layar utama.
3. Menu di atas: **Satu Pintu • Katalog • Facebook • Nota • ↻ Segarkan**.
4. Tombol hijau **Chat WhatsApp Toko** selalu ada di bawah; tautan
   WhatsApp/Maps dibuka di aplikasinya masing-masing.

## Versi PWA
Folder `pwa/` berisi versi web yang bisa dipasang ke layar utama
(Chrome → menu ⋮ → "Tambah ke layar utama" / "Instal aplikasi")
setelah diunggah ke hosting gratis (Netlify/Cloudflare/Vercel).

## Catatan jujur
- Katalog, pembayaran, dan chat tetap di layanan resminya masing-masing.
- Harga dan promo tidak dikarang: promo yang ditampilkan hanya komisi
  ajak order hingga ratusan ribu rupiah.
- Android 8 ke atas. Tidak ada iklan, pelacakan, atau permintaan kata sandi.
- Belum teruji di HP Olivia sendiri — bukti akhir tangkapan layarnya
  setelah instal/update.

## Versi 1.4 — kelinci banner WhatsApp + komisi sinkron video
- Chat WhatsApp toko diganti **animasi kelinci melompat membawa banner**
  "Chat WhatsApp Toko • 0856-4852-3748" (APK, PWA, halaman offline);
  ketuk kelinci/banner langsung membuka WhatsApp toko.
- **Komisi ajak order tersinkron ke video ajakan order**: seksi komisi
  menautkan Reels & YouTube Shorts Kerajaan Pecah Belah Episode 3 dan 2
  (tiap episode berisi ajakan order + promo komisi hingga ratusan ribu
  rupiah untuk order min. 100 pcs).
- **DOKU Store tidak ditampilkan** di APK, PWA, dan halaman offline.
- Facebook tetap ada; tampilan hitam-emas seperti website awal Netlify;
  APK tetap cangkang web live sehingga perubahan versi web Satu Pintu
  otomatis tampil tanpa instal ulang.

## Versi 1.5 — Kerajaan Pecah Belah menggantikan label YouTube toko
- Label **YouTube Olivia Galery Kediri dihilangkan** dari APK (halaman
  offline) dan PWA, diganti kartu **Kerajaan Pecah Belah**.
- Ketuk kartu **Kerajaan Pecah Belah** → membuka channel YouTube-nya
  (https://www.youtube.com/@OliviaGaleryKediri) di aplikasi YouTube.
- Permintaan yang sama diteruskan ke versi web Satu Pintu Olivia Publik
  yang sedang diedit, agar isi live di dalam APK ikut berubah.

## Versi 1.5 — ukuran kelinci banner disesuaikan (revisi nomor 3)
- Wadah kelinci banner diperkecil proporsional dari 96dp menjadi **88dp**
  dan kelincinya diskala pas: telinga muat penuh tidak kepotong saat
  melompat, kaki tetap di dalam wadah.
- Banner tinggi 44dp selebar layar, teks dua baris "Chat WhatsApp Toko"
  dan "0856-4852-3748" ukurannya menyesuaikan otomatis ruang sesudah
  kelinci sehingga tidak meluber di HP kecil dan tetap besar terbaca.
- PWA dan halaman offline ikut disesuaikan: kelinci 58x67px, banner
  padding kiri 60px, font clamp(13px, 4vw, 16px) dua baris.
- Ketuk kelinci/banner tetap membuka WhatsApp toko 0856-4852-3748.

## Versi 1.6 — kelinci sama seperti web Netlify
- Kelinci promo melayang dengan **banner papan promo** "KELINCI PROMO"
  berisi ajakan order + komisi hingga ratusan ribu rupiah, sama seperti
  web katalog Netlify.
- **Suara kelinci**: ketuk kelinci atau tombol "Dengarkan promo" —
  kelinci berbicara Bahasa Indonesia (suara perangkat, pitch lucu);
  musik otomatis mengecil saat kelinci bicara.
- **Musik Canon Rock**: tombol 🎸 ketuk untuk putar/jeda, berputar
  terus (loop) sampai dijeda.
- **Bisa digeser**: tahan dan geser kelinci+banner ke posisi mana pun;
  tombol musik juga bisa digeser. Tombol ✕ menyembunyikan banner,
  tombol "🐰 Kelinci promo" memunculkannya lagi.
- Tombol "Daftar reseller" membuka WhatsApp toko. PWA dan halaman
  offline ikut mendapat kelinci, banner, suara, musik, dan geser.

## Versi 1.7 — Nota online terpasang permanen
- Link pembukuan dari Olivia **https://nota-oliviagalery.netlify.app/** terpasang
  permanen di APK, PWA, dan halaman offline.
- Tab **Nota** langsung membuka Pembukuan & Nota live (ringkasan bulan
  ini, piutang, Buat Nota Baru) — tidak perlu tempel/simpan link lagi.
- Data keuangan tetap hidup di aplikasi nota Olivia sendiri; Satu Pintu
  hanya pintunya dan tidak mengubah datanya.

## Versi 1.7 — perbaiki klik pertama media sosial + katalog cadangan
- Klik pertama YouTube/Facebook/Instagram/TikTok tidak lagi mental
  kembali ke Satu Pintu: tautan target=_blank ditangkap, Instagram &
  TikTok kini dibuka di aplikasi resminya (sebelumnya dimuat di dalam
  WebView lalu mental), tautan intent:// diurai dengan fallback browser,
  klik ganda dicegah, dan halaman tidak lagi reload tiap kembali dari
  aplikasi luar (reload sinkron hanya bila basi >10 menit; tombol
  Segarkan tetap bisa kapan pun).
- Katalog cadangan Cloudflare (https://olivia-galery-kediri.pages.dev/)
  diperbaiki: foto produk p01–p27 yang sebelumnya tidak ikut terunggah
  kini lengkap, gambar otomatis fallback ke katalog utama Netlify bila
  file cadangan hilang, dan DOKU Store tidak ditampilkan.
