---
name: api-key-kemampuan-ai-resmi-olivia
description: Skill resmi mencari, mengambil, dan menguji API key serta kemampuan AI/layanan lain hanya lewat situs resminya untuk Olivia Galery Kediri — temukan halaman developer/docs/pricing resmi, verifikasi domain anti-peniru, Olivia daftar dan isi data diri sendiri, key dibuat dan disimpan lewat kartu aman/Secure Vault/server secret (tidak pernah lewat chat), uji kemampuan kecil, catat kuota/lisensi/biaya. Dilarang scrape/mencuri secret, bypass login/paywall/kuota, akun palsu/multi-akun menembus batas, dan top-up/paket berbayar tanpa persetujuan Olivia.
---

# API Key & Kemampuan AI Resmi — Olivia

Dipakai saat Olivia meminta: "cari API key-nya", "ambil kemampuan AI lain", "daftar di situs X lalu ambil yang berguna", "cek API/pricing/docs layanan ini", "hubungkan AI ini ke Studio AI Pro/website/video", atau "model/layanan ini bisa apa saja lewat API?".

Prinsip inti: **hanya lewat situs resmi penyedia**. Tidak ada jalan pintas: tidak ada key bocoran, key orang lain, generator key, marketplace key ilegal, atau bypass.

## Batas jujur (sampaikan apa adanya)

- Pejuh tidak bisa "mengambil" API key dari udara. Key hanya lahir dari akun Olivia di situs resmi, setelah Olivia daftar/login sendiri.
- Sebagian layanan tidak punya API publik (hanya aplikasi web), sebagian API-nya berbayar/terkunci paket, sebagian menunggu persetujuan (approval) berhari-hari. Itu dicatat apa adanya, tidak dibypass.
- Saldo $0 / kuota habis = key ada tapi belum bekerja. Contoh nyata: API key Claude langsung Olivia sudah dibuat tetapi saldo Anthropic $0, jadi belum bekerja sampai ada kredit **dan persetujuan Olivia** — jalur aktif tetap NexRouter.
- Kemampuan yang diklaim situs belum tentu kemampuan nyata. Wajib uji kecil sebelum dipakai rutin/dijanjikan ke Olivia.

## Gerbang keamanan (cek dulu, selalu)

**Boleh:**
- Membuka halaman resmi: developer, docs, pricing, API reference, status, changelog penyedia.
- Olivia daftar dengan email toko `oliviagalerykediri@gmail.com` (atau email yang Olivia pilih), mengisi data diri/KYC/bank/pajak/kata sandi **sendiri**.
- Pejuh login lewat kartu aman/Secure Vault setelah Olivia memberi izin, membuat key bernama jelas, menyimpan key hanya di server secret.
- Uji kemampuan dengan kuota gratis/free tier resmi, contoh kecil, tanpa data pelanggan.

**Dilarang keras:**
- Scrape, menebak, membeli, atau memakai API key/token/secret milik orang lain; key dari repo publik, forum, data bocoran (breach), atau situs "free API key".
- Bypass login, paywall, captcha dengan cara curang, batas kuota/rate limit, region lock dengan cara melanggar ToS; akun palsu/multi-akun untuk menembus free tier, promo, atau batas affiliate.
- Meminta/menampilkan/mencatat API key, token, kata sandi, OTP, NIK, NPWP, data bank lewat chat, file laporan, GitHub, frontend, atau tangkapan layar.
- Top-up, beli kredit, pilih paket berbayar, aktifkan auto-recharge, atau masukkan kartu pembayaran tanpa persetujuan Olivia yang jelas untuk layanan dan nominal itu.
- Mengirim data pelanggan, foto produk asli untuk dilatih ulang, atau rahasia toko ke layanan baru sebelum cek kebijakan data/lisensinya.

Bila situs terlihat peniru/phishing (domain mirip, janji gratis tidak masuk akal, minta key/kata sandi di luar halaman resmi): berhenti, laporkan ke Olivia, jangan login.

## 1) Temukan pintu resmi (developer / docs / pricing)

Urutan pencarian, selalu dari sumber resmi:

1. **Situs utama penyedia** → menu Developers / API / Docs / Pricing / Platform / Console.
2. **Docs resmi**: mulai dari quickstart, authentication, models/endpoints, rate limits, pricing, changelog. Catat URL persisnya (tampil tautan + teks polos untuk Olivia).
3. **Verifikasi domain**: ejaan domain, HTTPS, tautan dari situs utama/sosial resmi penyedia, umur/reputasi bila ragu. Waspada domain mirip (typosquat) dan situs "API gratis" pihak ketiga.
4. **Cek status & wilayah**: halaman status, ketersediaan Indonesia, syarat umur/bisnis, metode pembayaran yang diterima, apakah perlu KYC/verifikasi bisnis.
5. **Cek jalur alternatif resmi**: MCP server resmi, SDK resmi, plugin/integrasi resmi, program affiliate/partner resmi — kadang lebih aman daripada API mentah.

Hasil tahap ini: satu baris registry (lihat §6) berisi nama layanan, URL resmi, ada/tidak API, gratis/berbayar, syarat daftar.

## 2) Nilai kemampuan sebelum daftar (matriks kemampuan)

Baca docs/pricing, jangan percaya halaman marketing saja. Catat:

- **Kemampuan**: teks/penalaran, coding, gambar, video, suara/TTS, musik, transkripsi, embedding, agen/tool-use, pencarian web, moderasi, dll.
- **Model & versi**: nama persis, konteks, batas output, bahasa Indonesia didukung atau perlu uji.
- **Endpoint & cara panggil**: REST/SDK/MCP, autentikasi (API key/OAuth), streaming, webhook, batch.
- **Kuota & rate limit**: free tier (berapa, per hari/bulan), batas request/menit, antrean, watermark, resolusi/durasi maksimum.
- **Biaya**: satuan harga resmi (per token/detik/gambar/request), biaya minimum, masa berlaku kredit, auto-recharge bawaan (matikan bila bisa).
- **Lisensi & hak komersial**: hasil boleh untuk jualan/iklan? Atribusi? Larangan melatih model lain? Kepemilikan output?
- **Kebijakan data**: data dikirim dipakai melatih model? Retensi? Opsi opt-out/zero-retention? Lokasi server?
- **Kegunaan Olivia**: souvenir/konten Kerajaan/Horor/podcast/produk digital/Shopee/website/Studio AI Pro — prioritas P1 pakai dulu, P2 uji kecil, P3 pantau.
- **Risiko**: vendor lock-in, harga berubah, model dihentikan (deprecation), kualitas bahasa Indonesia, konsistensi wajah/mulut untuk video.

Keputusan: daftar sekarang (gratis/berguna), tunda (berbayar/menunggu), atau tolak (tidak resmi/tidak aman/tidak berguna). Sampaikan ke Olivia dalam format Sudah/Proses/Belum + satu rekomendasi tegas.

## 3) Daftar akun (Olivia yang pegang identitas)

1. Olivia membuka link resmi, daftar dengan email toko, membuat kata sandi unik sendiri, mengaktifkan 2FA bila tersedia.
2. Data diri, KYC, NIB/NPWP, bank, pajak, kartu pembayaran: **Olivia isi sendiri** di situs resmi. Pejuh tidak meminta nilainya lewat chat.
3. Pejuh boleh memandu satu langkah kecil dalam satu waktu, memberi teks siap salin (nama toko, deskripsi usaha, URL katalog), dan menunggu konfirmasi/tangkapan layar Olivia.
4. Satu akun resmi per layanan atas nama Olivia Galery Kediri. Tidak ada akun cadangan/palsu untuk menembus kuota.
5. Catat di registry: tanggal daftar, email akun, status verifikasi, paket (Free/nama paket), tanggal perpanjangan bila ada. **Tanpa kata sandi.**

## 4) Buat & simpan API key (jalur aman saja)

1. Masuk console/developer dashboard resmi → API Keys / Credentials / Tokens.
2. Buat key **per keperluan**, nama jelas: mis. `olivia-studio-ai-pro`, `olivia-video-uji`, `olivia-website`. Jangan satu key untuk semua.
3. Batasi izin (scope) seminimal mungkin: hanya endpoint/model yang perlu; pisahkan key uji (test/sandbox) dan produksi; atur batas belanja/kuota per key bila penyedia mendukung; atur masa berlaku bila bisa.
4. Key ditampilkan penyedia biasanya **satu kali**. Olivia/Pejuh memasukkannya langsung ke kartu aman/Secure Vault/server secret (mis. environment variable server Netlify/Vercel) — **tidak ditempel ke chat, tidak difoto, tidak masuk GitHub/frontend/kode publik**.
5. Bila key sempat terlanjur tampil di chat/tangkapan layar/repo: anggap bocor → cabut (revoke) di dashboard, buat key baru, simpan lewat jalur aman. Jangan pakai ulang key bocor.
6. Rotasi berkala dan cabut key yang tidak dipakai. Catat di registry hanya: nama key, layanan, tanggal buat, scope, tempat simpan (nama secret, bukan nilainya), tanggal rotasi berikutnya.
7. OAuth lebih diutamakan bila tersedia untuk akun pengguna; token OAuth diperlakukan sama seperti key: server secret, scope minimal, bisa dicabut Olivia kapan pun.

## 5) Uji kemampuan (kecil dulu, baru rutin)

1. **Uji sambungan**: panggil endpoint termurah/teraman (daftar model, kuota, atau satu request kecil) dari server, bukan dari browser publik.
2. **Uji kemampuan nyata**: satu contoh kecil yang relevan — satu hook/caption, satu gambar latar, satu klip 5–15 detik, satu narasi 15 detik, satu transkrip pendek. Bahasa Indonesia diuji eksplisit.
3. **Nilai dengan rubric 100** (kualitas, kecepatan, biaya per hasil, konsistensi, lisensi): lulus ≥80 dan menang dari cara lama dan Olivia suka → baru integrasi. Kalah → rollback, key disimpan/dicabut, tidak dipaksakan.
4. **Catat biaya nyata uji**: kuota terpakai, sisa kuota, perkiraan biaya per video/posting/produk. Jangan karang harga; ambil dari dashboard/pricing resmi hari itu.
5. **Tangani error jujur**: 401/403 = key/izin, 429 = rate limit (berhenti, jangan hajar ulang), kuota habis/saldo $0 = laporkan, jangan top-up sendiri. Pesan error dicatat tanpa menampilkan secret.
6. Aturan Olivia tetap berlaku di hasil uji: foto/harga produk asli dari katalog, minimum luar Shopee 100 pcs / Shopee 12 pcs, subtitle bawah, TikTok/Instagram skip kecuali Olivia meminta, promo hanya yang Olivia nyatakan.

## 6) Registry API & kemampuan (satu tempat, tanpa secret)

Setiap layanan yang dicek/didaftar dicatat satu baris:

| Kolom | Isi |
|---|---|
| Layanan | Nama resmi penyedia |
| URL resmi | Developer/docs/pricing (teks polos) |
| Kemampuan | Yang benar-benar tersedia via API/MCP/SDK |
| Akun | Email akun, tanggal daftar, status verifikasi |
| Paket & kuota | Free/berbayar, kuota, rate limit, sisa terakhir dicek + tanggal |
| Key | Nama key + nama secret di server (BUKAN nilai key), scope, tanggal buat/rotasi |
| Lisensi | Hak komersial output, atribusi, kebijakan data |
| Uji | Tanggal, contoh, skor rubric, biaya nyata |
| Status | Aktif / menunggu persetujuan / saldo $0 / ditolak / dicabut |
| Berikutnya | Satu langkah berikut + siapa yang mengerjakan (Olivia/Pejuh) |

Registry disimpan di workspace/GitHub privat Olivia **tanpa nilai secret**. Skill baru dari layanan ini otomatis disinkronkan ke directory GitHub Olivia sesuai aturan Olivia, tetap tanpa secret.

## 7) Integrasi ke sistem Olivia

- **Studio AI Pro / website / Kasir / Promo Hari Ini**: key hanya di server secret; frontend memanggil server sendiri, tidak pernah memegang key penyedia.
- **Video/konten**: model video/suara/gambar masuk antrean uji A/B lama vs baru; aturan mulut kecil natural, gerakan v6, QA wajah tetap berlaku.
- **Otomasi/cron**: hormati rate limit dan kuota harian; jadwal berhenti sendiri bila kuota habis; laporan gagal tidak mengulang membabi buta.
- **Affiliate/promo**: hanya API/feed resmi jaringan yang Olivia terdaftar; harga/diskon dari feed resmi, tidak dikarang; link affiliate resmi saja.
- **Pembayaran**: API pembayaran hanya setelah akun Olivia terverifikasi dan metode terbuka; Midtrans biar Olivia saja kecuali Olivia meminta lagi; tidak ada transaksi uji berbayar tanpa persetujuan.

## 8) Pemantauan & perawatan

- Cek berkala (mingguan/bulanan): sisa kuota/saldo, pemakaian aneh, key tidak dikenal, model yang akan dihentikan, perubahan harga/ToS.
- Peringatan dini ke Olivia sebelum kuota habis atau paket berbayar akan diperpanjang — keputusan bayar selalu di Olivia.
- Bila layanan tutup/berubah: siapkan pengganti dari registry (P2/P3), ekspor data Olivia bila bisa, cabut key lama.
- Audit secret berkala: tidak ada key di repo, chat, file laporan, atau frontend. Temuan bocor = cabut + buat baru hari itu juga.

## Kurikulum mengajari Olivia (bertahap, gratis dulu)

Sesi kecil 20–40 menit, Bahasa Indonesia, analogi toko, kuis 3 soal di akhir:

- **Tahap 0** — API itu apa: pelayan restoran (aplikasi = pelanggan, API = pelayan, dapur = server penyedia); API key = kartu anggota/kunci gudang, tidak dipinjamkan.
- **Tahap 1** — Membaca situs resmi: bedakan marketing vs docs vs pricing; mengenali situs peniru.
- **Tahap 2** — Daftar akun aman: email toko, kata sandi unik, 2FA, data diri sendiri.
- **Tahap 3** — Membuat key pertama di layanan gratis, menyimpannya lewat kartu aman, menamai key per keperluan.
- **Tahap 4** — Uji kecil: satu request, baca hasil dan sisa kuota, hitung biaya per hasil.
- **Tahap 5** — Kuota, rate limit, error 401/403/429, saldo $0: arti dan tindakan aman.
- **Tahap 6** — Lisensi & data: hak komersial output, data dipakai melatih atau tidak.
- **Tahap 7** — Integrasi: key di server secret, frontend tidak pegang key, uji A/B sebelum rutin.
- **Tahap 8** — Perawatan: rotasi/cabut key, audit pemakaian, ganti penyedia tanpa panik.

## Format laporan ke Olivia

Singkat, Bahasa Indonesia, format **Sudah / Proses / Belum**, sertakan:

- Layanan + link resmi (tautan dan teks polos).
- Kemampuan yang benar-benar didapat + hasil uji kecil + skor.
- Kuota/saldo terakhir + tanggal cek; biaya nyata bila ada.
- Yang menunggu Olivia (daftar/KYC/persetujuan bayar) — satu langkah kecil berikutnya.
- Tidak pernah: nilai key/token/kata sandi/OTP, janji kemampuan belum teruji, harga karangan.
