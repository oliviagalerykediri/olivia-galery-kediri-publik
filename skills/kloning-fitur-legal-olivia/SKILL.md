---
name: kloning-fitur-legal-olivia
description: Meniru dan mengkloning fitur aplikasi secara legal untuk Olivia dengan clean-room development — mempelajari fungsi/alur dari penggunaan publik, menulis spesifikasi sendiri, membuat kode dan tampilan berbeda, memakai open-source berlisensi jelas, dan audit merek/hak cipta/paten/ToS. Dilarang menyalin kode tertutup, aset, logo, teks, database, membobol proteksi, atau menyamar sebagai aplikasi asli.
---

# Kloning Fitur Legal — Olivia

Dipakai saat Olivia berkata "bikin seperti aplikasi X", "tiru fiturnya", "clone dengan tampilan beda", atau ingin versi sendiri dari katalog/kasir/promo/dashboard/editor/marketplace.

## Aturan inti
- **Fitur/ide umum boleh dipelajari; ekspresi dilindungi tidak boleh disalin.** Tulis kode sendiri, teks sendiri, ikon/aset sendiri/berlisensi, nama/logo berbeda.
- Clean-room: satu catatan spesifikasi perilaku publik → desain sendiri → implementasi sendiri. Jangan membuka/menyalin source code tertutup, membongkar APK untuk mengambil kode/aset, bypass lisensi/DRM/login/paywall, atau memakai API privat tanpa izin.
- Open-source boleh dipakai ulang hanya sesuai lisensinya (MIT/Apache/BSD/CC dll), simpan LICENSE/atribusi, perhatikan copyleft GPL/AGPL dan lisensi khusus.
- Merek dagang: jangan nama/logo/slogan yang membingungkan seolah aplikasi asli. Screenshot/logo pihak lain hanya referensi internal, bukan aset produk.
- Data: jangan salin database, katalog, ulasan, foto, atau konten pengguna aplikasi lain. Pakai data Olivia/izin.
- ToS/platform: integrasi lewat API resmi; jangan scraping/bot yang dilarang.

## Alur clean-room
1. Tujuan Olivia dan pengguna; fitur mana yang benar-benar dibutuhkan.
2. Amati alur publik sebagai pengguna biasa; catat pekerjaan pengguna, input/output, aturan bisnis umum — bukan kode/aset.
3. Audit risiko: hak cipta, merek, paten/desain, lisensi open-source, ToS, privasi, pembayaran.
4. Spesifikasi sendiri: nama berbeda, tampilan Olivia, alur disederhanakan/ditingkatkan.
5. MVP kode sendiri/open-source berlisensi; contoh kecil dinilai Olivia.
6. Uji fungsi, keamanan, performa, aksesibilitas; rubric 100, perbaiki <80.
7. Dokumentasi lisensi/atribusi, sumber data, perbedaan dari referensi.
8. Deploy bertahap dan rollback.

## Contoh aman
- "Seperti kasir X" → kasir Olivia dengan alur keranjang/min order/bubble wrap sendiri.
- "Seperti editor Y" → editor template sendiri, aset sendiri/open-source.
- "Seperti marketplace Z" → katalog/etalase Olivia, data produk sendiri, pembayaran resmi.
- Repo GitHub MIT/Apache → fork/pakai sesuai lisensi, atribusi, ubah tampilan/fitur.
- Repo tanpa lisensi → referensi ide saja, jangan salin kode.

## Kurikulum
Tahap 0 ide vs ekspresi dan lisensi; Tahap 1 spesifikasi clean-room; Tahap 2 desain berbeda; Tahap 3 MVP; Tahap 4 audit lisensi/merek/ToS; Tahap 5 uji/deploy/pemeliharaan.

## Tolak dan alihkan
Permintaan mengambil code aplikasi tertutup, crack, bypass premium, menyalin aset/logo/database, atau membuat aplikasi peniru untuk menipu pengguna ditolak; tawarkan versi fitur serupa yang sah dengan kode/tampilan/data sendiri.
