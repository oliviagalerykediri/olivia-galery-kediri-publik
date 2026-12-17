---
name: ambil-alih-open-source-ai-olivia
description: Registry dan playbook ambil alih 17 AI open-source/open-weight dari daftar 50 AI untuk Olivia Galery Kediri — Whisper, WhisperX, Qwen3, Qwen Coder, Qwen VL, DeepSeek distilasi, Gemma kecil, Ministral/Mistral Small, SDXL, plus runner Ollama/ComfyUI, dan antrean GPU/API (Devstral, FLUX schnell, Wan2.2, Llama). Audit isi repo, lisensi kode vs bobot, dependensi, secret, dan sumber daya dulu; uji kecil lama vs baru rubric 100 (lulus ≥80, menang dari lama, Olivia suka), rollback bila kalah. Dilarang pasang kode berat/GPU tanpa uji, bobot non-komersial untuk jualan, secret lewat chat/GitHub, dan top-up/GPU berbayar tanpa persetujuan Olivia.
---

# Ambil Alih Open-Source AI — Olivia

Dipakai saat Olivia meminta: "ambil alih yang open-source", "pasang Whisper/Qwen/SDXL",
"model lokal mana yang bisa jalan", "uji model open-source ini", atau saat produksi
Kerajaan/Horor/podcast/Shopee Video butuh subtitle, draft teks, QA visual, latar gambar,
atau skrip otomasi tanpa API berbayar.

Sumber kebenaran daftar: `~/workspace/proactivity/model-ai-olivia/cek-open-source-50-ai-2026-12-16.md`
dan registry mesin `registry-17-open-source-ai.json` di folder yang sama.
Skill ini adalah pola/registry-nya; bobot model dan kode berat **belum** dipasang sampai
uji kecil tahapnya lulus.

## Batas jujur sumber daya (cek ulang tiap mau pasang)

- Mesin Pejuh saat registry dibuat (16 Des 2026): 4 CPU, RAM ±7,8 GB (sebagian besar
  terpakai proses lain), tanpa GPU terverifikasi, disk longgar. Ollama belum terpasang,
  ffmpeg dan Python 3.12 tersedia.
- Artinya realistis sekarang: Whisper tiny/base/small CPU, WhisperX CPU int8 (lambat,
  klip pendek), model teks kecil terkuantisasi (≤4B) untuk uji, bukan produksi massal.
- SDXL, Qwen VL 7B, FLUX schnell, Wan2.2, Llama Scout/Maverick = GPU menengah/besar
  atau API resmi; jangan dipaksakan lokal, jangan sewa GPU tanpa persetujuan Olivia.
- "Ambil alih" = pola, registry, lisensi, dan rencana uji masuk ke Pejuh sekarang;
  bobot menyusul per tahap setelah audit isi + uji kecil lulus. Jangan klaim model
  sudah jalan sebelum output uji nyata ada.

## Registry 17 (ringkas; detail di JSON)

### Siap ambil — audit isi → uji kecil
| Model | Lisensi bobot | Peran untuk Olivia | Uji pertama |
|---|---|---|---|
| Whisper | MIT | Transkripsi/subtitle bawah | 1 klip 30–60 dtk Kerajaan/Horor |
| WhisperX | Whisper MIT; diarization pyannote CC-BY gated | Timestamp kata-per-kata, sinkron mulut | Klip sama, bandingkan timing |
| Qwen3 kecil | Apache-2.0 | Draft caption/hook, ringkasan, klasifikasi | 10 hook Bahasa Indonesia |
| Qwen Coder ≥7B | Apache-2.0 | Skrip FFmpeg/Remotion/otomasi katalog | 1 skrip kecil + test |
| Qwen VL 7B | Apache-2.0 | QA frame, OCR poster, baca screenshot | 5 crop wajah/mulut |
| DeepSeek R1 distilasi kecil | MIT (cek model dasar) | Penalaran hemat | 5 soal hitungan toko |
| Gemma kecil | Gemma Terms / Apache-2.0 varian baru | Asisten lokal ringan | 10 caption, banding Qwen3 |
| Ministral/Mistral Small | Apache-2.0 | SOP, dokumen, produk digital | 1 SOP packing |
| SDXL (+ComfyUI) | OpenRAIL++-M | Pose/latar karakter malam hujan | 1 frame latar, bukan foto produk |

Runner: **Ollama** (MIT) untuk model teks lokal; **ComfyUI** (GPL-3.0) untuk SDXL/FLUX/Wan —
jalankan sebagai layanan terpisah, jangan bundel modifikasi ke produk tertutup.
Lisensi runner tidak menular ke bobot; label lisensi paket runner pernah salah — cek model card resmi.

### GPU/API saja (antrean, bukan pasang lokal)
Devstral Small (±16–17GB), FLUX.1 schnell kuantisasi (Apache-2.0), Wan2.2 TI2V-5B (≥24GB)/
A14B (≥80GB, Apache-2.0), Llama Scout/Maverick (Community License, atribusi, gerbang 700M MAU),
DeepSeek/Qwen/Mistral ukuran besar, SD 3.5 Large.

### Ditolak untuk jualan Olivia
FLUX dev/Kontext/Krea/Fill/Redux (bobot non-komersial), Codestral (non-produksi),
Qwen/Qwen Coder/Qwen VL 3B Research (non-komersial), Cohere Embed/Rerank (proprietari,
API saja), Aya (CC-BY-NC), Parakeet (tidak dukung Bahasa Indonesia), Grok-1/2 (raksasa/usang).
33 AI lain dari daftar 50 tertutup — hanya API/web resmi (skill `api-key-kemampuan-ai-resmi-olivia`).

## Gerbang audit isi (wajib sebelum pasang apa pun)

1. **Repo resmi**: organisasi pemilik model, bukan fork acak; cek commit terakhir, isu keamanan.
2. **Lisensi ganda**: file LICENSE kode **dan** model card bobot; catat syarat komersial,
   atribusi, notice redistribusi, batas penggunaan. Ragu = tunda, jangan salin.
3. **Dependensi**: daftar paket, ukuran unduhan, skrip install yang menjalankan kode asing
   (postinstall), kebutuhan token (mis. Hugging Face gated) — token hanya kartu aman.
4. **Secret & data**: tidak ada key/token di repo/konfigurasi; model tidak mengirim data
   pelanggan/foto produk asli ke server tak dikenal; matikan telemetri bila ada.
5. **Sumber daya**: RAM/VRAM/disk/waktu per output di mesin nyata; bila melebihi, turun
   ukuran/kuantisasi atau pindah antrean GPU/API — bukan memaksa sampai mesin tumbang.
6. **Pin versi**: catat nama model persis, versi/commit, hash bobot bila tersedia, tanggal audit
   di registry JSON; update = audit ulang ringkas + uji ulang.

## Uji kecil lama vs baru (rubric 100)

Satu variabel per uji, contoh sama persis untuk cara lama dan baru:

- Kualitas output 40 (subtitle: akurasi kata + timing; teks: Bahasa Indonesia + aturan Olivia;
  gambar: konsistensi Gaya 2 malam hujan, mulut kecil natural; kode: lulus test).
- Kecepatan/biaya 20 (detik per output, gratis lokal vs kuota API).
- Keandalan 20 (gagal berapa kali, error jelas atau diam-diam salah).
- Keamanan/lisensi 10 (komersial bersih, tanpa secret, tanpa data bocor).
- Kemudahan ulang 10 (satu perintah/skrip, terdokumentasi di skill ini).

Lulus: skor ≥80 **dan** menang dari cara lama **dan** Olivia suka contohnya.
Kalah: rollback ke cara lama, catat alasan di registry, jangan unggah hasil gagal.
Aturan Olivia tetap: subtitle bawah saja, foto produk asli tidak diganti AI,
min order luar Shopee 100 pcs / Shopee 12 pcs, TikTok/Instagram skip kecuali diminta.

## Urutan tahap ambil alih

1. **Tahap A (CPU, sekarang)**: Whisper small/turbo kecil + WhisperX int8 — satu klip uji.
2. **Tahap B (CPU kecil)**: Ollama + Qwen3 kecil vs Gemma kecil vs DeepSeek distilasi —
   pemenang jadi asisten lokal draft; yang kalah tetap registry, tidak dipasang semua.
3. **Tahap C (GPU menengah/API resmi)**: Qwen VL 7B QA visual, SDXL/FLUX schnell latar,
   Qwen Coder ≥7B, Ministral — hanya bila ada GPU/API yang Olivia setujui.
4. **Tahap D (GPU besar/API)**: Wan2.2 image-to-video 5 detik karakter nomor 2 misteri,
   Devstral, Llama — uji contoh dulu, nilai mulut/wajah zoom sebelum produksi.

Setiap tahap selesai: update registry JSON (status, skor, tanggal), sinkronkan skill ini
ke directory GitHub privat Olivia (`skills/ambil-alih-open-source-ai-olivia/`) tanpa secret,
laporkan Sudah/Proses/Belum ke Olivia.

## Larangan

- Pasang bobot non-komersial untuk workflow jualan, atau menyamarkan lisensinya.
- Unduh bobot dari sumber tak resmi/cermin acak; jalankan skrip install tanpa dibaca.
- Token Hugging Face/API key lewat chat, file, GitHub, atau frontend.
- Sewa GPU, top-up API, paket berbayar tanpa persetujuan Olivia untuk layanan+nominal itu.
- Klaim "sudah ambil alih/jalan" untuk model yang baru registry/pola — sebut tahapnya jujur.
