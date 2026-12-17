# Tutorial Panggil Skill — Olivia Galery Kediri

Repository privat ini menyimpan directory skill di folder `skills/`.
Lihat daftarnya di `skills/INDEX.md` dan `skills/README.md`.
Setiap skill ada di `skills/<nama-skill>/` (biasanya berisi `SKILL.md`).

> Aturan: repository ini privat. Jangan masukkan secret (kata sandi, token, API key) ke file mana pun. Secret hanya lewat kartu aman/vault.

## Cara umum memanggil skill

1. Buka `skills/INDEX.md`, cari nama skill yang cocok dengan tugas.
2. Sebut nama skill dan path-nya secara eksplisit di prompt.
3. Minta asisten membaca `skills/<nama-skill>/SKILL.md` dulu sebelum bekerja.
4. Tulis hasil yang diinginkan, batasan, dan siapa yang menyetujui (Olivia = keputusan akhir).

## 1. Pejuh (asisten utama Olivia)

Pejuh adalah lead assistant Olivia Galery Kediri. Cukup sebut skill-nya:

```text
Pejuh, pakai skill <nama-skill> dari skills/<nama-skill>/SKILL.md.
Tugas: <tulis tugasnya>.
Batasan: <mis. jangan bayar/top-up, sampel pendek dinilai Olivia dulu>.
Laporkan hasilnya sebelum lanjut ke tahap besar.
```

Contoh:

```text
Pejuh, pakai skill whatsapp dari skills/whatsapp/SKILL.md untuk
menyusun balasan pelanggan soal minimum order 100 pcs (luar Shopee)
dan 12 pcs (Shopee). Tunjukkan drafnya dulu, jangan kirim.
```

## 2. Emergent (karyawan studio digital)

Emergent terhubung ke repository ini lewat GitHub (hanya repository ini).
Di chat proyek Emergent, tempel prompt seperti:

```text
Baca folder skills/ di repository oliviagalerykediri/olivia-galery-kediri,
terutama skills/<nama-skill>/SKILL.md dan skills/INDEX.md.
Ikuti skill itu untuk tugas berikut: <tulis tugasnya>.
Olivia adalah pemilik/keputusan akhir. Jangan bangun aplikasi besar dan
jangan memakai kredit besar sebelum ada persetujuan Olivia.
Laporkan rencana dan estimasi kredit dulu.
```

## 3. Claude

- Claude Code / Claude dengan akses file: buka/clone repository ini, lalu:

```text
Baca skills/<nama-skill>/SKILL.md dan ikuti instruksinya untuk: <tugas>.
```

- Claude.ai tanpa akses repository: buka file skill di GitHub, salin isi
  `SKILL.md`, tempel di chat, lalu tulis tugasnya di bawahnya.

## 4. Copilot (GitHub / VS Code)

- Di GitHub: buka repository ini, klik Chat with Copilot, lalu sebut path file:

```text
Berdasarkan skills/<nama-skill>/SKILL.md, bantu saya: <tugas>.
```

- Di VS Code: clone repository ini, buka Copilot Chat, dan lampirkan file
  dengan `#file:skills/<nama-skill>/SKILL.md`, lalu tulis tugasnya.

## Contoh prompt siap pakai

```text
Pakai skill <nama-skill> (skills/<nama-skill>/SKILL.md).
Tujuan: <hasil yang diinginkan>
Data: <foto/harga katalog asli, jangan mengarang>
Aturan Olivia Galery: minimum luar Shopee 100 pcs, Shopee 12 pcs,
gaya cream pink marble gold, ikon + nickname sosial.
Output: <format hasil>. Berhenti dan laporkan sebelum tindakan besar/berbayar.
```

## Menambah skill baru

1. Buat folder `skills/<nama-skill-baru>/` berisi `SKILL.md`.
2. Tambahkan barisnya ke `skills/INDEX.md`.
3. Commit ke branch `main` dengan pesan yang jelas.
4. Pastikan tidak ada secret di dalam file.
