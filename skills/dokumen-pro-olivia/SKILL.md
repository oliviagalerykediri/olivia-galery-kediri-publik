---
name: dokumen-pro-olivia
description: Dokumen Pro Olivia — Word/DOCX, PDF, Excel/XLSX, PowerPoint/PPTX, Google Docs/Sheets/Slides/Drive, OCR Bahasa Indonesia, konversi antar-format, template toko, tanda tangan & cap digital, arsip dan QA dokumen untuk Olivia Galery Kediri. Sumber kebenaran katalog asli; jangan karang harga/stok/promo; data pribadi/KYC tidak pernah lewat chat.
---

# Dokumen Pro — Olivia

Dipakai saat Olivia minta buat/edit/rapikan/konversi dokumen apa pun: surat, proposal, katalog PDF, daftar harga, invoice/struk, laporan, presentasi, spreadsheet HPP/stok, scan/OCR, template. Bahasa Indonesia santai, singkat, status sudah/proses/belum. Contoh kecil dulu untuk format baru, dinilai Olivia, baru produksi penuh.

## Keadaan Olivia (2026-12-16)
- Aset dokumen yang sudah ada: deck katalog Google Slides 12 slide; feed Google Merchant di Sheets (27 produk); paket persiapan NIB; 10 produk digital (ZIP + materi Lynk); Kasir Olivia Galery (struk WhatsApp, laporan); cadangan PDF Studio AI Pro tiap Sabtu 19.00 WIB.
- Konektor terhubung: Google Docs, Sheets, Slides, Drive, Calendar, Contacts, Tasks; Canva; Notion; Dropbox. Edit di tempat lewat konektor, jangan bikin salinan liar.
- Mesin Pejuh terverifikasi 2026-12-16: LibreOffice (`soffice`), `pdftotext`, Python `docx` (python-docx), `openpyxl`, `pandas`, `PIL`. Belum terpasang: `python-pptx`, PyMuPDF (`fitz`), `reportlab`, `tesseract`, `pandoc` — pasang gratis hanya saat tugas membutuhkannya, lalu catat.
- Identitas visual dokumen toko: cream, pink marble, gold, logo asli Olivia Galery Kediri — semirip website katalog pertama. Satu Pintu hitam-emas hanya untuk halaman link itu.
- Aturan isi: foto/harga/merek dari katalog asli https://olivia-galery-kediri.netlify.app/ ; min-order luar Shopee 100 pcs, Shopee 12 pcs, jangan dicampur; promo sah hanya komisi ajak order hingga ratusan ribu rupiah dan diskon mulai 25RB min. 100 pcs berlaku kelipatan (poster Olivia, tidak untuk listing Shopee, belum diposting). Jangan karang harga, diskon, stok, testimoni, penjualan.
- Data pribadi (NIK, NPWP, tanggal lahir, rekening, kata sandi, API key) tidak pernah ditulis ke dokumen bersama/chat/GitHub; Olivia isi sendiri di situs resmi/formulir aman.

## Pilih format dari kebutuhan pembaca
- **Word/DOCX**: teks yang masih akan diedit orang lain (surat, proposal, SOP, naskah).
- **PDF**: tampilan tetap untuk kirim/cetak/arsip (katalog, invoice, daftar harga, e-book produk digital).
- **Excel/XLSX / Sheets**: angka yang berubah (HPP, stok, harga Shopee, laporan penjualan, feed Merchant).
- **PowerPoint/PPTX / Slides**: cerita per slide (deck katalog, presentasi mitra, materi promosi).
- **Markdown**: draf cepat, catatan, materi yang ditempel ke Lynk/Notion/website.
- Selalu simpan **sumber yang bisa diedit** di samping hasil render; revisi berikutnya mulai dari sumber, bukan dari PDF.

## 1. Word / DOCX (python-docx + LibreOffice)
- Struktur: gaya Heading 1–3 asli (bukan bold manual), daftar isi otomatis untuk dokumen >3 halaman, nomor halaman + header/footer, tabel bergaya, caption gambar.
- Edit terarah: ganti teks/paragraf/tabel tanpa merusak gaya; lacak perubahan dengan salinan bertanggal, jangan timpa satu-satunya asli.
- Mail-merge sederhana: satu template + tabel data (nama, produk, jumlah) → banyak surat/invoice; cek 1 contoh hasil sebelum massal.
- Surat resmi Indonesia: kop surat toko, nomor/tanggal, perihal, lampiran, tanda tangan, cap; ejaan PUEBI, angka rupiah format `Rp49.000`.
- QA: buka ulang hasil, cek halaman yatim, tabel pecah, gambar meluber, font tertanam/aman (pakai font umum bila dikirim keluar).

## 2. PDF (LibreOffice export, pdftotext, PyMuPDF bila dipasang)
- Buat: ekspor dari DOCX/PPTX/Sheets lewat LibreOffice agar layout persis; PDF dari nol untuk katalog/invoice pakai template HTML→PDF atau reportlab bila sudah terpasang.
- Baca/ekstrak: `pdftotext -layout` untuk teks; render halaman jadi gambar dan **lihat visual** untuk layout/tabel/scan — teks ekstraksi saja tidak cukup menilai tampilan.
- Operasi: gabung, pisah per halaman, putar, kompres untuk WhatsApp/email, beri kata sandi hanya bila Olivia minta (kata sandi tidak lewat chat), isi form PDF, tambah nomor halaman/watermark "Olivia Galery Kediri".
- PDF/A untuk arsip jangka panjang (NIB, perjanjian); metadata judul/penulis diisi benar.
- QA: jumlah halaman, ukuran file, teks bisa dicari (bukan gambar semua), link klikabel, tidak ada halaman kosong/terpotong.

## 3. Excel / XLSX (openpyxl, pandas)
- Rumus hidup, bukan angka tempel: HPP, harga Shopee `(katalog + 3.000) / 0,795`, margin, ongkir bubble wrap Rp3.000/paket (1–10 pcs = 1x, kelipatan), DP/pelunasan.
- Format: mata uang IDR, pemisah ribuan titik, tanggal Indonesia, freeze pane, filter, validasi data (dropdown produk), conditional formatting stok menipis.
- Struktur rapi: sheet `Data`, `Hitung`, `Laporan`; nama sheet jelas; sel input berwarna beda dari sel rumus; kunci sel rumus bila dibagikan.
- Pivot & ringkasan: penjualan per produk/bulan, produk terlaris, piutang DP. Grafik batang/garis sederhana terbaca di HP.
- Impor/ekspor CSV untuk feed Merchant/Shopee; cek encoding UTF-8 dan pemisah koma/titik-koma sebelum unggah.
- QA: hitung ulang manual 2–3 baris contoh, cek rumus tidak `#REF!/#VALUE!`, total cocok dengan sumber.

## 4. PowerPoint / PPTX (LibreOffice Impress; python-pptx bila dipasang)
- Satu pesan per slide, judul yang menyatakan kesimpulan, teks besar terbaca di HP (min. ±24pt isi), foto produk asli penuh, bukan gambar AI pengganti.
- Master slide konsisten: cream/pink marble/gold, logo asli, nomor slide, footer kontak WhatsApp [nomor WhatsApp publik toko — lihat katalog] bila deck promosi.
- Deck katalog: sampul → keunggulan grosir → produk per kategori + harga katalog + min. 100 pcs → cara order → kontak/Maps. Harga selalu dari katalog, tanggal harga dicantumkan.
- Ekspor PDF untuk kirim WhatsApp; PPTX tetap disimpan sebagai sumber edit.
- QA: render tiap slide jadi gambar, cek teks meluber, kontras, foto tidak gepeng, urutan cerita masuk akal.

## 5. Google Docs / Sheets / Slides / Drive (konektor)
- Edit dokumen Olivia **di tempat** lewat konektor; jangan unduh-unggah salinan yang memutus riwayat/komentar.
- Docs: draf bersama, komentar, saran perubahan; Sheets: feed Merchant & laporan hidup; Slides: deck katalog 12 slide yang sudah ada — perbarui, jangan duplikat.
- Drive: struktur folder rapi (Katalog, Produk Digital, Keuangan, Legal/NIB, Konten), nama file `YYYY-MM-DD_nama_vN`, berbagi tautan seperlunya saja — dokumen keuangan/legal tidak publik.
- Konversi Google ↔ Office: Docs↔DOCX, Sheets↔XLSX, Slides↔PPTX; setelah konversi cek rumus, font, dan layout yang bergeser.

## 6. OCR & scan (tesseract ind+eng bila dipasang)
- Foto/scan dokumen → teks: luruskan, naikkan kontras, OCR Bahasa Indonesia + Inggris, lalu **koreksi manual** nama/angka/tanggal — OCR tidak pernah dipercaya buta untuk uang/identitas.
- PDF scan jadi PDF bisa dicari (lapisan teks di atas gambar) untuk arsip.
- KTP/KK/dokumen identitas: hanya bila Olivia sendiri yang memberi untuk keperluan resmi; hasil OCR tidak disimpan/dibagikan sembarangan, tidak lewat chat.
- QA: bandingkan hasil dengan gambar asli baris per baris untuk bagian penting.

## 7. Konversi antar-format
- Peta aman: DOCX↔PDF, XLSX↔CSV/PDF, PPTX↔PDF, Markdown→DOCX/PDF (pandoc bila terpasang), gambar→PDF, PDF→gambar per halaman.
- LibreOffice headless untuk batch: `soffice --headless --convert-to pdf file.docx` — satu file uji dulu, cek layout, baru batch.
- Setiap konversi: cek font berganti, tabel pecah, rumus jadi nilai, hyperlink mati; laporkan yang berubah, jangan diam-diam.
- ZIP paket produk digital: struktur folder jelas, README cara pakai, verifikasi ZIP bisa dibuka sebelum dijual/dikirim.

## 8. Template toko Olivia (buat sekali, pakai berulang)
1. Katalog PDF + daftar harga grosir (min. 100 pcs) dan versi Shopee (min. 12 pcs) — dua file terpisah, jangan dicampur.
2. Invoice + kwitansi + surat jalan; struk DP/pelunasan selaras Kasir Olivia Galery.
3. Penawaran untuk wedding organizer / reseller + skema komisi ajak order.
4. SOP packing pecah belah, SOP CS WhatsApp, template chat (selaras produk digital no. 6).
5. Laporan bulanan satu halaman: penjualan, produk terlaris, konten terbit, tindak lanjut.
6. Deck katalog, poster promo (Canva), thankscard/label kemasan (produk digital no. 7).
7. Naskah Kerajaan/Horor + storyboard tabel; caption & hook 30 hari (produk digital no. 2).
Template berisi placeholder jelas `[NAMA]`, `[TANGGAL]`; tidak ada harga contoh karangan yang bisa terkirim tanpa sengaja.

## 9. Tanda tangan, cap, dan legal ringan
- Tanda tangan gambar + cap toko hanya atas persetujuan Olivia per dokumen; simpan file-nya privat, tidak di GitHub publik/frontend.
- Perjanjian sederhana (titip jual, reseller, sewa) = draf bantuan, bukan nasihat hukum; perkara bernilai besar sarankan notaris/advokat.
- Dokumen NIB/OSS: Olivia isi identitas sendiri di oss.go.id; Pejuh siapkan draf & checklist, berhenti sebelum Terbitkan.

## QA dokumen (gerbang sebelum kirim) — rubric 100, lulus ≥80
- Isi 30: fakta/harga/nama/tanggal cocok sumber katalog/dokumen asal; tidak ada karangan.
- Hitungan 20: rumus & total dicek ulang contoh; format rupiah/tanggal Indonesia benar.
- Layout 20: render visual tiap halaman/slide; tidak meluber, tidak gepeng, terbaca di HP.
- Konsistensi 15: gaya, istilah, min-order 100/12 tidak tertukar, identitas visual toko.
- File 15: format sesuai kebutuhan, ukuran wajar, link klikabel, sumber edit tersimpan, nama file bertanggal.
Di bawah 80 = perbaiki dulu, jangan kirim. Contoh kecil dinilai Olivia sebelum produksi massal; kalah dari cara lama = rollback, file lama tidak dihapus tanpa persetujuan.

## Arsip & versi
- Folder kerja: `~/workspace/your_files/` untuk hasil yang Olivia lihat; berkas internal/log di `hidden_files/` tujuan terkait.
- Versi: `nama_v1`, `v2` + tanggal; jangan timpa satu-satunya salinan. Cadangan penting ikut backup mingguan Studio AI Pro / Drive.
- Skill ini dan template non-rahasia boleh masuk GitHub privat Olivia; dokumen berisi data pribadi/keuangan tidak.

## Larangan
- Jangan karang harga, diskon, stok, promo, testimoni, tanda tangan, atau isi dokumen resmi.
- Jangan kirim/unggah dokumen ke pihak luar tanpa persetujuan Olivia; berbagi Drive publik hanya bila ia minta.
- Jangan pasang alat berbayar/langganan dokumen tanpa persetujuan; jalur gratis (LibreOffice, Google, Canva Free) dulu.
- Aturan Olivia tetap: min-order luar Shopee 100 pcs, Shopee 12 pcs; TikTok/Instagram skip kecuali diminta; Kerajaan FB+YouTube; digital FB+YouTube; Horor tanpa Kediri/promo; Midtrans biar Olivia saja.
