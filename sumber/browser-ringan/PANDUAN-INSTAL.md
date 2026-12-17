# Browser Ringan Olivia v2.1 — Panduan

APK browser **sedetail Chrome, tetap ringan**: 119 KB saja (termasuk AndroidX WebKit Apache-2.0 untuk proxy Tor), Android 8 ke atas. Mesinnya Chromium Android System WebView
(Blink + V8, mesin yang sama dengan Chrome). Tanda tangan sama dengan versi
sebelumnya, jadi tinggal instal menimpa versi sebelumnya — data tidak hilang.

## Instal
1. Ketuk `Browser-Ringan-Olivia.apk` → Instal (izinkan instal dari sumber ini bila diminta).
2. Buka **Browser Ringan Olivia**. Mode desktop langsung aktif, tab sesi
   sebelumnya dipulihkan (tab samaran tidak ikut tersimpan).

## Sedetail Chrome
- **Tab desktop**: strip tab dengan favicon + tombol ✕, ketuk lama tab =
  duplikat / sematkan (pin) / muat ulang / tutup tab lain / tutup semua.
  Tombol angka tab membuka **ikhtisar tab** bergambar mini. Tab tertutup bisa
  dibuka lagi. Tab latar dijeda (hemat baterai/RAM), thumbnail diperkecil.
- **Tab samaran** terpisah (ungu 🕶): tanpa riwayat, cookie sesi dibersihkan
  saat ditutup.
- **Omnibox**: ikon gembok/info situs, saran dari riwayat + bookmark saat
  mengetik, tombol ✕, **pencarian suara 🎤**, bintang bookmark ☆/★, tombol
  muat ulang berubah jadi ✕ berhenti saat memuat, maju/mundur meredup bila
  tidak bisa.
- **Beranda ala tab baru Chrome**: logo, kotak cari dengan pilihan mesin
  (Google/Bing/DuckDuckGo/Brave/Yandex), pintasan Satu Pintu, Katalog, Nota,
  Studio AI Pro, Google, YouTube, Facebook, Shopee, GitHub, plus pintasan
  buatan sendiri (ketuk lama untuk hapus).
- **Riwayat, bookmark, daftar baca, halaman offline**: bisa disaring/dicari,
  ketuk lama = buka tab baru / salin / bagikan / ubah nama / hapus.
- **Unduhan**: daftar unduhan + status + ukuran, termasuk unduhan blob/data
  yang biasanya gagal di WebView, cookie ikut terkirim.
- **Simpan halaman offline** (arsip .mht), **mode baca** bersih, **terjemah
  halaman** ke Indonesia, **tangkap layar halaman** ke folder Unduhan,
  **cetak / simpan PDF**, **tambah pintasan ke layar utama**.
- **Cari di halaman** dengan bar ↑ ↓ dan hitungan hasil.
- **Tekan lama tautan/gambar**: tab baru, tab samaran, salin, bagikan, unduh,
  buka gambar, cari gambar di Google Lens.
- **Keamanan**: Safe Browsing Google, peringatan sertifikat SSL, login HTTP
  Auth, halaman error offline, info situs (cookie, iklan diblokir, hapus data
  situs), izin kamera/mikrofon/lokasi per situs dengan dialog.
- **Blokir iklan & pelacak ringan** bawaan (daftar domain ringkas, tanpa
  library) — bisa dimatikan di Setelan.
- **Setelan ala Chrome**: mesin pencari, beranda sendiri, pulihkan tab, situs
  desktop, blokir pop-up, cookie & cookie pihak ketiga, JavaScript, gambar
  (hemat data), video otomatis, lokasi, mode gelap paksa, ukuran teks
  75–200%, hapus data penjelajahan per jenis.
- **Video layar penuh** imersif, upload file, autofill Android, pintasan
  keyboard Ctrl+T/W/R/L/F/D/N dan Ctrl+Shift+T bila ada keyboard.
- **Buka index.html / folder website** dari menu ⋮ — aset CSS/JS/gambar
  pendamping ikut terbaca.

## Mode Developer ala Kiwi (tetap ada)
Menu ⋮ → **🛠️ Mode Developer**: Elements, Console + jalankan JavaScript,
Network, Storage, Info, 🎯 Inspect elemen (ubah teks/style/hapus), 🧾 View
Source, 🧩 Userscript Manager (sekarang **banyak skrip** dengan pola alamat),
🐞 remote debugging USB `chrome://inspect`.

## Batas jujur
- Ekstensi Chrome (.crx / Chrome Web Store) **tidak bisa** dipasang di
  WebView Android — tidak ada API `chrome.*`. Penggantinya Userscript
  Manager. Ekstensi sungguhan: Kiwi/Lemur Browser.
- Kata sandi tersimpan Chrome tidak ikut pindah; isian memakai autofill
  Android.
- Blokir iklan adalah daftar ringkas, bukan sekuat uBlock Origin.
- Belum teruji di HP Olivia — bukti akhir tangkapan layar setelah instal.

## Tor, VPN & Ekstensi (v2.1)
Menu ⋮ → **🧅 Tor & VPN**:
- **Tor sungguhan lewat Orbot** (aplikasi Tor resmi Tor Project): pasang/buka
  Orbot dari menu, nyalakan Tor di Orbot, aktifkan Tor di browser, cek di
  check.torproject.org. Alamat **.onion** bisa dibuka saat Tor aktif.
- **Fail-closed**: bila Orbot mati/belum siap, halaman diblokir supaya IP asli
  tidak bocor.
- **VPN sistem Android**: status VPN terbaca otomatis, tombol ke setelan VPN,
  pintasan pasang WireGuard resmi / Proton VPN resmi. Browser tidak membuat
  VPN palsu — Android hanya mengizinkan satu VPN sistem, pakai VPN tepercaya
  pilihan Olivia. Pilih Tor ATAU VPN, jangan ditumpuk sembarangan.
- Cek IP publik dari menu.

Menu ⋮ → **🧩 Ekstensi bawaan (12)**: blokir iklan & tracker, sembunyikan
banner cookie, mode gelap semua situs, filter cahaya kuning, matikan autoplay
video, kecepatan video 1,5×, teks lebih besar, matikan animasi, mode baca
otomatis, link tab sama, gambar lazy-load, bersihkan parameter pelacak link.
Ditambah **Userscript Manager** sebagai ekstensi kustom buatan sendiri.
Ekstensi .crx Chrome tetap tidak bisa di WebView Android (batas Android).
