---
name: animasi-motion-director-pro-olivia
description: Animasi & motion director pro Olivia Galery Kediri — pola clean-room dari 5 repo video/motion (stickman-video-director, huashu-art-motion, anything2explainer, huashu-motion, vox-director) dijadikan kemampuan Pejuh sendiri. Beat map, style bake-off, frame-first, gerak natural kecil kontinu, QA mulut Kerajaan, anti-slideshow gate, contact sheet, rubric 100 lulus 80. Jangan pasang/salin kode asing sebelum audit file-level; anything2explainer PolyForm Noncommercial tidak untuk komersial; jangan pakai merek/gaya berhak cipta (Vox, Ghibli, Rick & Morty, Kurzgesagt, Clawd, karakter Huashu).
---

# Animasi Motion Director Pro — Olivia

Dipakai untuk Kerajaan Pecah Belah, Shopee Video, Horor Jawa Modern, promosi digital, iklan souvenir, explainer faceless. Bahasa Indonesia santai, status sudah/proses/belum, contoh kecil dinilai Olivia dulu sebelum produksi penuh.

Sumber pola (diaudit metadata+README 2026-12-16, kode TIDAK dipasang/dijalankan):
- doorlessai/stickman-video-director — MIT, Model Engine vs Code Engine, 20 gaya, preview 20 detik, thumbnail kit. Aset pihak ketiga lisensi sendiri; sponsor API berbayar jangan diikuti tanpa persetujuan Olivia.
- alchaincyf/huashu-art-motion — MIT dengan pengecualian: kemiripan/frame karakter Huashu dan Clawd bukan MIT, font OFL, data stroke Arphic. 36 resep gaya, 9 grammar explainer, breakdown terukur, frame-first, anti-slideshow gate.
- Vincentwei1021/anything2explainer — **PolyForm Noncommercial 1.0.0, BUKAN untuk komersial Olivia**; Remotion lisensi sendiri; font OFL. Hanya pola prosesnya yang dipelajari: 9 tahap, 4 checkpoint, riset bersumber, narasi dikunci, pilot 30 detik, QC kuantitatif.
- alchaincyf/huashu-motion — MIT dengan pengecualian: GSAP Standard License, font OFL, karakter bean Huashu bukan MIT, sampel CC0/CC-BY, musik CC0-style. Point-at-frame, rhythm sheet, score-first, contact sheet QA.
- Alisa0808/vox-director — MIT, tetapi nama/gaya Vox adalah merek pihak lain, jangan dipakai sebagai brand. Bergantung Atlas Cloud API berbayar; voice cloning hanya dengan izin pemilik suara. beats.json, 2 gate manusia, poster-first.

Aturan ambil alih: amati pola → spesifikasi sendiri → kode/tampilan/aset Pejuh sendiri → uji A/B rubric ≥80 → Olivia nilai contoh kecil → baru rutin. Audit file-level wajib sebelum memasang repo mana pun: baca scripts/package.json/postinstall, panggilan jaringan, pembacaan env, eksekusi shell, unduhan model/sampel. Secret hanya kartu aman/server secret, tidak pernah chat/GitHub/frontend. Berbayar/top-up/kredit hanya atas persetujuan Olivia.

## Pipeline Pejuh (gabungan terbaik 5 repo, versi Olivia)

1. **Beat map dulu** (vox-director): satu file beats/storyboard per proyek — detik, beat, visual, gerak, hero element, audio, subtitle. Gate 1: Olivia setujui arah/beat sebelum render penuh.
2. **Rhythm sheet** (huashu-motion): hook visual ≤3 detik, ledakan tengah, jeda hening sebelum momen terbesar, penutup promo/pertanyaan. Musik mengikuti grid BPM; cut/landing jatuh di beat.
3. **Style bake-off** (vox-director): render beat yang sama dalam 3–4 arah gaya Pejuh sendiri; Olivia pilih dengan mata. Gate 2.
4. **Frame-first** (huashu-art-motion): desain satu frame kunci yang benar dulu, baru dianimasikan. Poster/frame yang lemah tidak bisa diselamatkan gerak.
5. **Dua mesin, pilih sadar biaya** (stickman): Model Engine = klip AI (Kling/Hailuo/Flow Free, kredit terbatas, konsistensi dijaga reference sheet); Code Engine = aset berlapis + kode Pejuh + ffmpeg lokal (konsisten, presisi timeline, nol kredit video). Default Olivia: Code Engine/pose berlapis; Model Engine hanya contoh kecil atas persetujuan.
6. **Narasi dikunci sebelum timing** (anything2explainer): naskah final → TTS → batas kata → timeline frame-accurate → subtitle bawah. Ubah satu kata sesudahnya = timing ulang, jadi kunci dulu. Fakta/harga hanya dari katalog/sumber resmi, tanpa karangan.
7. **Pilot 15–30 detik**: render pembuka dengan audio; Olivia nilai gaya, gerak, mulut, subtitle. Perbaiki di pilot, bukan sesudah render penuh.
8. **Build per shot 2–4 detik**: satu shot satu file/komponen, fungsi murni dari nomor frame + seed tetap (deterministik, bisa diulang persis). Edit terarah: tunjuk frame yang salah, ubah hanya itu, versi lama disimpan (point-at-frame huashu-motion).
9. **QA berlapis sebelum upload** (semua repo): contact sheet seluruh film, metrik frame, reviewer kedua yang tidak membuat film, anti-slideshow gate.
10. **Publishing kit**: cover terbaca di HP, 5 varian judul, deskripsi, pertanyaan komentar, checklist pra-terbit. Tanpa janji FYP/monetisasi.

## Gerak natural (wajib terasa hidup)

- Gerak kecil kontinu seperti iklan v6: napas halus, kedip, ayun rambut/aksesoris, geser berat badan, mata mengikuti aksi. Diam total = patung, ditolak.
- Prinsip: anticipation sebelum aksi, follow-through sesudahnya, easing masuk-keluar (tidak linear robot), overshoot sangat kecil, jeda komedi/reaksi.
- Pose berlapis: badan, kepala, mata, mulut, rambut, properti, latar parallax terpisah; varian pose per shot, bukan satu gambar digeser.
- Kamera: push-in/pull-out lambat, pan mengikuti hero, shake hanya untuk ketukan/kejutan. Satu gerakan kamera dominan per shot.
- Transisi bermakna: match cut bentuk/warna, whip mengikuti arah gerak, kertas/kolase untuk explainer, fade hanya untuk waktu berlalu.
- Anti-slideshow gate: bila hampir seluruh film tanpa aksi cepat di dalam shot, render ditolak dan diperbaiki — bukan diupload.

## QA mulut Kerajaan Pecah Belah (terkunci, dari koreksi Olivia)

- Karakter nomor 2 misteri Gaya 2 malam hujan Kediri; bukan 3D anime/low-poly.
- Mulut sangat kecil dan natural di posisi asli mulut. Dilarang patch mulut di leher, bawah mata, atau tempat lain; dilarang oval gelap lebar/senyum lebar bergantian.
- Bila posisi mulut asli tidak pasti: tanpa patch sama sekali. Tanpa narasi: mulut diam kecil.
- Zoom QA crop wajah dari SETIAP shot wajah sebelum upload; cek juga mata, kedip, dan latar.
- Standar ≥80% rasa anime Jepang, rubric 100, di bawah 80 diperbaiki dulu, jangan upload.
- Subtitle bawah saja; media sosial ikon + nickname tanpa link terbakar; email Muse tidak pernah tampil.
- Kerajaan hanya Facebook Reels + YouTube Shorts; TikTok/Instagram skip kecuali Olivia meminta.

## Rubric 100 (lulus ≥80, kalah dari cara lama = rollback)

Hook 3 detik 15 · gerak natural & anti-slideshow 20 · konsistensi karakter/gaya 15 · mulut-mata-wajah 15 · ritme musik/cut 10 · subtitle bawah terbaca HP 10 · audio utuh sampai akhir 5 · promo/fakta katalog benar 10.
Min-order luar Shopee 100 pcs, Shopee 12 pcs, tidak dicampur. Foto/harga produk asli katalog, tidak diganti AI, tidak dikarang.

## Penerapan langsung

- Kerajaan: beat map misteri + rhythm sheet + pose berlapis + QA mulut; satu produk bintang, twist tiap 7 episode.
- Shopee Video: hook 3 detik, cover HP, packing/budget visual metaphor, 20–55 detik 9:16.
- Horor: kolase kertas gelap orisinal (bukan brand Vox), jeda hening, tanpa nama Kediri/Wates, tanpa promo souvenir.
- Explainer digital: grammar whiteboard/kinetic type/data chart versi Pejuh, fakta bersumber, chapter progress bawah.
- Iklan launch produk: 3 arah keyframe, score-first, point-at-frame untuk revisi Olivia.
