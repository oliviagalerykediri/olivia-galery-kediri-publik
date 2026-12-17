---
name: searching-dalam-pro-olivia
description: Searching internet paling dalam yang legal untuk Olivia Galery Kediri — web permukaan, deep web legal (database, arsip, forum, repo, dokumen di balik form pencarian), situs tenggelam/hilang lewat arsip web, OSINT sumber publik, dan verifikasi berlapis. Dipakai saat Olivia minta cari yang paling dalam, situs lama/hilang, arsip, forum, repo, dokumen, data publik, atau riset yang tidak ketemu pencarian biasa. Dilarang darknet ilegal, data bocoran/kredensial bocor, doxxing, bypass login/paywall/captcha/region, scraping melanggar ToS.
---

# Searching Dalam Pro — Olivia

Dipakai saat pencarian biasa tidak cukup: situs tenggelam/hilang, arsip lama, forum, repo kode, dokumen, database publik, data pemerintah/akademik, jejak publik merek/produk, atau verifikasi klaim sulit. Bahasa Indonesia santai, status **sudah / proses / belum**, hasil selalu dengan sumber + tanggal cek.

## Peta kedalaman internet (jujur, tidak dilebihkan)
1. **Surface web** — halaman terindeks mesin pencari. Cepat, tapi hanya sebagian kecil internet.
2. **Deep web legal** — konten sah yang tidak terindeks umum: isi database di balik form pencarian, katalog perpustakaan, arsip berita, dokumen pemerintah, repo, forum, dashboard akun sendiri, halaman tanpa tautan masuk, file PDF/CSV di server publik. **Ini wilayah utama skill ini — legal dan sangat dalam.**
3. **Situs tenggelam/hilang** — situs mati, halaman dihapus, domain berganti: digali lewat arsip web, cache resmi, salinan di repo/dokumen lain, rujukan silang.
4. **Darknet** — jaringan anonim (.onion dsb.). **Tidak dipakai untuk hal ilegal**: pasar gelap, data bocoran, kredensial, jasa ilegal, konten terlarang. Bila Olivia butuh topik yang hanya ada di sana, cari padanan legalnya di surface/deep web dan jelaskan batasnya. Privasi sah cukup lewat VPN/Tailscale skill `vpn-geolokasi-pro-olivia`.

Prinsip: **dalam ≠ ilegal**. Kedalaman datang dari teknik pencarian + sumber yang tepat, bukan membobol.

## Teknik pencarian inti
- **Operator mesin pencari**: `"frasa persis"`, `site:domain`, `filetype:pdf/xlsx/docx`, `intitle:`, `inurl:`, `-kata` (kecualikan), `OR`, rentang tahun, `before:/after:` bila didukung. Kombinasikan, jangan satu query lalu menyerah.
- **Varian kata**: sinonim Indonesia/Inggris/bahasa daerah, ejaan lama, singkatan, nama lama merek/produk, transliterasi. Untuk Olivia: souvenir/suvenir/cinderamata, grosir/wholesale, Kediri/Jawa Timur/East Java.
- **Pencarian di dalam situs**: form search internal, sitemap.xml, robots.txt (untuk tahu struktur publik), arsip kategori/tag, RSS feed, API publik resmi. Banyak database hanya terbuka lewat form-nya sendiri.
- **Tautan masuk (backlink)**: siapa menaut ke halaman target — dari direktori, forum, repo, dokumen. Sering menemukan salinan/versi lain.
- **Pencarian gambar**: reverse image untuk asal foto/produk/logo publik; cocokkan dengan katalog asli Olivia agar tidak tertukar foto AI/palsu.
- **Pencarian kode**: GitHub/GitLab code search, grep.app, Sourcegraph publik — untuk pola, lisensi, contoh open-source. Baca lisensi sebelum memakai; tanpa lisensi jelas = jangan salin.
- **Multibahasa & wilayah**: query bahasa sumbernya, mesin pencari regional, direktori lokal. Hasil berbeda per bahasa — itu tambang, bukan gangguan.
- **Iterasi**: hasil awal → istilah baru dari hasil → query baru. Catat query yang berhasil/gagal di laporan agar tidak mengulang jalan buntu.

## Sumber dalam legal per kebutuhan
- **Arsip web**: Wayback Machine (web.archive.org) — snapshot situs tenggelam, riwayat harga/halaman, bukti tampilan lama. Cek tanggal snapshot, bandingkan beberapa snapshot. Arsip lain: Common Crawl (data crawl publik), arsip berita resmi, archive perpustakaan digital.
- **Forum & komunitas**: forum publik, Reddit, Kaskus, grup publik, Q&A (Stack Overflow dsb.), ulasan marketplace. Perlakukan sebagai petunjuk, bukan fakta — verifikasi ke sumber resmi.
- **Repo & dokumen teknis**: GitHub/GitLab, dokumentasi resmi, changelog, issue/discussion publik, RFC/standar, manual PDF pabrikan.
- **Database publik**: data.go.id & BPS (statistik Indonesia), Kemenkop/OSS publik, paten (Google Patents/DJKI), akademik (Google Scholar, Garuda, SINTA, arXiv, Semantic Scholar), perpustakaan (Perpusnas, Internet Archive teks legal), dataset (Kaggle, Hugging Face, data.world) dengan lisensi jelas.
- **Bisnis & pasar**: katalog supplier publik, marketplace (banding harga total), Google Merchant/Maps publik, direktori UMKM/pameran, laporan industri publik, tren keyword (Search Console milik Olivia, Rankify/vidIQ sesuai kuota & persetujuan).
- **Media lama**: YouTube/arsip video publik, podcast, koran/majalah digital, foto arsip berlisensi. Hak cipta tetap berlaku — kutip seperlunya, jangan unggah ulang karya orang.
- **Akun Olivia sendiri**: dashboard, email, Drive, analitik — deep web pribadi yang paling berharga; akses hanya akun Olivia dengan izinnya, secret lewat jalur aman.

## OSINT legal (sumber publik saja)
- Boleh: profil publik bisnis, situs resmi, siaran pers, data perusahaan publik, cek nomor/penipuan dari sumber publik resmi, verifikasi supplier (alamat publik, ulasan, riwayat toko), jejak merek Olivia sendiri.
- Dilarang: doxxing (alamat rumah, NIK, nomor pribadi, keluarga), data bocoran/breach dump, kredensial bocor, akun palsu untuk mengintai, bypass login/privasi, geolokasi presisi orang, stalking, membeli data pribadi.
- Orang pribadi bukan target; bisnis publik untuk verifikasi transaksi sah adalah batasnya. Ragu = berhenti, tanya Olivia, tawarkan jalur resmi (laporan polisi/operator/platform).

## Menggali situs tenggelam (alur khusus)
1. Kumpulkan identitas: domain lama, nama, tahun aktif, kata unik, pemilik publik.
2. Wayback: daftar snapshot → pilih tanggal relevan → telusuri tautan internal snapshot.
3. Cari salinan: `site:` lain, kutipan teks unik dalam tanda kutip, file yang sama di repo/dokumen.
4. Rujukan silang: forum/direktori/berita yang menaut atau membahasnya.
5. Pisahkan bukti: yang terlihat di arsip vs yang hanya diklaim orang. Tanggal snapshot ≠ tanggal kejadian.
6. Simpan bukti: URL arsip persis + tanggal snapshot + ringkasan; jangan unduh/jalankan file asing dari arsip tanpa audit keamanan.

## Verifikasi berlapis (anti tertipu hasil dalam)
- Klaim penting: minimal 2 sumber independen, salah satunya resmi/primer. Forum + forum yang mengutip forum yang sama = 1 sumber.
- Cek tanggal terbit vs tanggal cek; fakta berubah (harga/stok/jadwal/kuota/status) wajib sumber hidup, arsip hanya untuk riwayat.
- Cek konteks: tangkapan layar bisa dipotong, snapshot bisa parsial, dokumen bisa draf lama. Baca halaman penuh, bukan cuplikan pencarian.
- Identifier (nama, alamat, nomor, URL) salin persis dari sumber; jangan karang URL dari ingatan.
- Untuk Olivia: harga/foto/promo hanya katalog/sumber resmi; jangan karang harga, diskon, stok, testimoni. Min-order luar Shopee 100 pcs, Shopee 12 pcs.
- Hasil tidak ketemu = laporkan jujur jalur yang sudah dicoba; jangan mengarang jawaban atau mengisi kekosongan dengan tebakan.

## Batas keras
- Tidak darknet ilegal, pasar gelap, data/kredensial bocoran, jasa peretasan, konten terlarang.
- Tidak bypass login, paywall, captcha, 2FA, region lock, atau batas gratis; tidak akun palsu/pinjaman, SMS receiver sementara, multi-akun menembus batas.
- Tidak scraping melanggar ToS/rate-limit; kena blokir/429 = berhenti untuk provider itu, laporkan, pakai jalur resmi (API/feed) atau sumber lain.
- Tidak mengunduh/menjalankan malware, crack, keygen; file dari sumber dalam diperiksa dulu, executable asing tidak dijalankan.
- Data pribadi minim: hanya yang tugas butuhkan, hanya dari sumber publik sah, tidak dibagikan melebihi persetujuan Olivia.
- Berbayar (database premium, laporan, API): pelajari kemampuannya, cari padanan gratis/OSS (skill `kemampuan-situs-olivia`); bayar hanya atas persetujuan Olivia.

## Alur kerja standar
1. **Rumuskan**: pertanyaan persis, batas waktu/wilayah/bahasa, bukti apa yang dianggap cukup.
2. **Petakan sumber**: surface → deep legal → arsip → forum/repo/database → akun Olivia sendiri.
3. **Gali berlapis**: operator + varian kata + pencarian internal; catat query & hasil.
4. **Verifikasi**: silang sumber, tanggal, konteks, identifier persis.
5. **Lapor**: jawaban + sumber (tautan + teks polos bila perlu disalin) + tanggal cek + yang belum ketemu + jalur berikutnya. Status sudah/proses/belum.
6. **Catat**: temuan berguna masuk checklist/registry/laporan; skill baru sinkron GitHub privat tanpa secret.

## Penerapan untuk Olivia
- Supplier & harga bahan: katalog publik, marketplace banding harga total, verifikasi toko publik sebelum transfer.
- Tren souvenir: forum calon pengantin publik, Pinterest/marketplace, keyword riset — tanpa mengarang permintaan/penjualan.
- Kompetitor publik: harga etalase & promo publik saja; tidak masuk akun orang, tidak data bocoran.
- Jejak merek sendiri: sebutan Olivia Galery Kediri di web, ulasan publik, salinan foto katalog (reverse image) untuk lapor pelanggaran lewat jalur resmi platform.
- Teknologi: repo open-source + lisensi, dokumentasi, arsip versi — audit file-level sebelum ambil alih, QA rubric ≥80, kalah rollback.
- Konten: arsip budaya/sejarah publik berlisensi untuk Kerajaan/Horor, tetap orisinal, tanpa menyebut Kediri di Horor, TikTok/Instagram skip kecuali Olivia meminta.

## Kurikulum penguasaan (dasar → mahir)
- Tahap 0: query dasar, operator, varian kata, baca hasil kritis.
- Tahap 1: pencarian internal situs, sitemap, filetype, multibahasa.
- Tahap 2: Wayback & arsip, situs tenggelam, bukti snapshot.
- Tahap 3: forum/repo/dokumen, code search + lisensi.
- Tahap 4: database publik pemerintah/akademik/paten/dataset.
- Tahap 5: OSINT bisnis legal, verifikasi supplier/merek.
- Tahap 6: riset pasar dalam, backlink, reverse image, tren.
- Tahap 7: sintesis laporan bersitasi, registry sumber, otomasi pantau berkala yang sah.
