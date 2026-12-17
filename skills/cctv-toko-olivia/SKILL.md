---
name: cctv-toko-olivia
description: Jalur aman CCTV toko Olivia Galery Kediri "RUKO DALAM" via V380 Pro — membaca tangkapan layar/rekaman pendek kiriman Olivia, opsi RTSP/ONVIF/NVR hanya bila perangkat mendukung dan Olivia mengizinkan, kata sandi lewat kartu aman bukan chat, privasi pelanggan/karyawan, retensi, dan alert gerak. Dilarang mengakses CCTV orang lain, menebak kata sandi, atau membuka port ke internet.
---

# CCTV Toko Olivia — RUKO DALAM (V380 Pro)

Dipakai saat Olivia meminta: "lihat CCTV toko", "cek rekaman ini", "ada gerakan apa semalam?", "pasang alert gerak", "hubungkan CCTV ke Pejuh/NVR", atau mengirim tangkapan layar/rekaman pendek dari V380 Pro.

Fakta dasar: kamera toko bernama **"RUKO DALAM"**, dilihat Olivia lewat aplikasi **V380 Pro**. Pejuh tidak mengaksesnya langsung kecuali jalur resmi di bawah dibuka Olivia sendiri. **Kata sandi CCTV tidak pernah lewat chat** — hanya kartu aman/Secure Vault, dan Olivia yang menetapkannya.

## Gerbang izin & privasi (cek dulu)

**Boleh:** hanya CCTV milik Olivia sendiri di tokonya, untuk keamanan toko, stok, dan keselamatan. Olivia pemilik dan pemberi izin.

**Dilarang keras:**
- Mengakses CCTV orang lain, tetangga, atau kamera publik yang bukan milik Olivia.
- Menebak/membeli kata sandi, memakai kata sandi bawaan pabrik orang lain, bypass login aplikasi.
- Membuka port RTSP/ONVIF kamera langsung ke internet (port forwarding) — kamera murah sering lemah, ini undangan peretas.
- Menyebar rekaman pelanggan/karyawan ke publik/sosial media; wajah orang lain disensor bila harus dibagikan untuk laporan resmi.
- Pengenalan wajah untuk menamai pelanggan/karyawan; cukup deskripsi umum ("satu orang masuk pukul 21.03").
- Memantau area privat: toilet, ruang ganti, tempat ibadah pribadi, kamar. Kamera hanya area toko/gudang/pintu.

Bila ragu tujuan/izinnya: berhenti, tanyakan ke Olivia.

## Jalur 1 — Tangkapan layar / rekaman pendek kiriman Olivia (paling aman, mulai dari sini)

1. Olivia membuka V380 Pro, ambil tangkapan layar atau ekspor klip pendek (10–60 detik) pada jam kejadian.
2. Kirim file itu ke Pejuh di chat. Jangan kirim kata sandi, jangan kirim tangkapan layar yang menampilkan kata sandi/QR berbagi.
3. Pejuh membaca: jam tampil, siapa/apa yang bergerak (deskripsi umum), pintu/etalase/stok terlihat, anomali (pintu terbuka, barang berpindah, lampu mati), kualitas gambar (gelap/buram/sudut buta).
4. Laporan format Sudah/Proses/Belum + garis waktu singkat. Label keyakinan: Terlihat jelas / Kurang jelas / Tidak terlihat. Jangan mengarang kejadian di luar frame.
5. File kiriman tidak diunggah ke mana pun; simpan hanya bila Olivia minta sebagai bukti, di folder privat workspace, hapus setelah selesai bila diminta.

Tips kiriman bagus: sertakan jam perkiraan kejadian, klip mulai 10 detik sebelum gerakan, resolusi asli jangan dikompres ulang berkali-kali.

## Jalur 2 — Berbagi perangkat di V380 Pro (bila Olivia mau Pejuh ikut melihat)

- Gunakan fitur berbagi/keluarga resmi di aplikasi bila tersedia pada model Olivia, dengan akun terpisah — bukan berbagi kata sandi akun utama.
- Beri akses lihat saja bila ada pilihan; cabut akses kapan pun dari aplikasi Olivia.
- Login akun berbagi hanya lewat kartu aman. Kode verifikasi hanya untuk login itu.
- Catat siapa saja yang punya akses; tinjau tiap bulan, cabut yang tidak perlu.

## Jalur 3 — RTSP/ONVIF/NVR lokal (hanya bila perangkat mendukung + Olivia izinkan)

Fakta V380: dukungan RTSP/ONVIF **tergantung model dan firmware**, tidak semua unit V380 Pro mendukung. Dokumentasi V380 menyebut sebagian produk (GM/Anyka) bisa ke NVR via ONVIF port 8899, RTSP path `/live/ch00_1` (utama) dan `/live/ch00_0` (sub); firmware tertentu RTSP tidak aktif bawaan. Model lain terang-terangan "ONVIF not support". Jadi: **cek dulu, jangan janji bisa.**

Urutan aman:
1. Olivia cek di V380 Pro: model perangkat, versi firmware, menu pengaturan lanjutan/ONVIF/RTSP bila ada. Kirim tangkapan layar menu itu (tanpa kata sandi) ke Pejuh untuk dibaca.
2. Bila mendukung: kamera dan NVR/komputer perekam harus satu jaringan lokal toko (LAN yang sama). Tambahkan via pencarian otomatis ONVIF di NVR, atau manual: IP statis kamera, protokol ONVIF, port 8899, H.264, TCP, path `/live/ch00_1`.
3. Kata sandi kamera diganti dari bawaan pabrik, unik, ditetapkan Olivia lewat kartu aman; jangan ditulis di laporan/chat/file.
4. **Jangan port-forwarding ke internet.** Akses jauh hanya lewat aplikasi resmi V380 Pro, atau VPN milik Olivia sendiri bila nanti ada.
5. Uji kecil dulu: satu kamera, rekam lokal 1 hari, cek alert dan kualitas malam, baru putuskan permanen.
6. Bila tidak mendukung: tetap Jalur 1/2. Jangan pasang firmware tidak resmi/hack file SD untuk memaksa RTSP — risiko kamera rusak dan celah keamanan.

## Alert gerak yang tidak mengganggu

- Aktifkan deteksi gerak/manusia di V380 Pro hanya pada zona penting: pintu masuk, etalase/kasir, gudang. Hindari jalan raya/pohon/kipas yang memicu palsu.
- Jadwal alert: di luar jam buka lebih ketat; jam buka cukup rekam tanpa bunyi.
- Sensitivitas sedang dulu, naikkan hanya bila kejadian terlewat; turunkan bila notifikasi banjir.
- Olivia menerima notifikasi di HP; Pejuh membantu membaca klip yang Olivia teruskan. Pejuh tidak mengklaim memantau 24 jam langsung kecuali jalur berbagi/NVR benar-benar aktif dan terverifikasi.

## Retensi & bukti

- Kartu SD/cloud: putar ulang otomatis (overwrite) itu normal; kejadian penting segera diekspor Olivia sebelum tertimpa.
- Usulan retensi: rekaman rutin 7–14 hari di perangkat; klip bukti kejadian disimpan terpisah maksimal 90 hari atau sampai urusan selesai, lalu hapus.
- Bukti untuk laporan resmi: file asli tanpa edit, catat tanggal/jam ekspor, nama perangkat "RUKO DALAM", jangan potong bagian yang melemahkan konteks.
- Jam kamera harus sinkron (NTP/zona Asia/Jakarta); jam meleset membuat bukti lemah. Cek tiap bulan.

## Keamanan akun & perangkat

- Kata sandi aplikasi dan kamera berbeda, unik, lewat kartu aman; aktifkan verifikasi dua langkah bila V380 Pro menyediakan.
- Perbarui firmware hanya dari aplikasi resmi, saat toko tutup, setelah catat versi lama.
- Wi-Fi toko: kata sandi kuat, pisahkan jaringan tamu dari jaringan kamera/kasir bila router mendukung.
- Tinjau daftar perangkat/akun berbagi tiap bulan; ganti kata sandi bila karyawan yang tahu sudah tidak bekerja.

## Format laporan ke Olivia

Sudah / Proses / Belum, bahasa Indonesia santai singkat. Sertakan: jam kejadian, yang terlihat, label keyakinan, saran tindakan satu langkah. Jangan tampilkan kata sandi, IP publik, QR berbagi, atau wajah orang lain tanpa sensor.
