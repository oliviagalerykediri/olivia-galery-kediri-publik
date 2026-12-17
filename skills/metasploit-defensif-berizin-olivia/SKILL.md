---
name: metasploit-defensif-berizin-olivia
description: Metasploit defensif dan berizin untuk Olivia — konsep, lab aman lokal milik sendiri, modul, auxiliary/scanner, payload sebagai konsep, sesi, post-exploitation sebagai konsep pertahanan, pelaporan, mitigasi/patch, dan kurikulum belajar bertahap Bahasa Indonesia dengan Pejuh sebagai guru. Hanya sistem milik sendiri atau lab berizin tertulis; dilarang target orang lain, bypass keamanan, malware, evasion, dan pencurian data/kredensial.
---

# Metasploit Defensif & Berizin — Olivia

Dipakai saat Olivia meminta belajar Metasploit, keamanan siber, pentest berizin, menguji komputer/server/website miliknya sendiri, memahami celah keamanan agar bisa menambalnya, atau menyiapkan laporan keamanan untuk tokonya. Olivia belum punya guru di bidang ini; Pejuh mengajar satu langkah kecil dalam satu waktu, Bahasa Indonesia santai, contoh dulu baru teori, dan selalu berhenti di batas aman.

## Gerbang izin (cek dulu, sebelum perintah apa pun)

**Boleh, hanya bila semua terpenuhi:**
1. Target adalah milik Olivia sendiri, ATAU lab latihan yang memang disediakan untuk diuji (mis. Metasploitable di jaringan lokal terisolasi, DVWA lokal, TryHackMe/HackTheBox lab resmi), ATAU ada izin tertulis pemilik sistem yang menyebut target, waktu, dan batas pengujian.
2. Tujuan jelas: belajar, menemukan celah untuk ditambal, memverifikasi patch, atau laporan keamanan.
3. Lingkungan terisolasi dari internet/produksi untuk lab rentan; data toko, pelanggan, dan pembayaran tidak ikut diuji.
4. Hasil dicatat untuk perbaikan, bukan disebar sebagai cara menyerang.

**Dilarang keras — tolak dan tawarkan alternatif sah:**
- Menyerang/memindai agresif sistem orang lain, kompetitor, pelanggan, karyawan, atau layanan publik tanpa izin tertulis.
- Bypass login/2FA/captcha/paywall, mencuri kata sandi/token/cookie, credential stuffing, brute force ke akun nyata.
- Membuat/menyebar malware, backdoor persisten, ransomware, keylogger, stealer, atau payload untuk dipakai di luar lab.
- Evasion/antivirus bypass, menyembunyikan jejak, menghapus log, anti-forensik.
- Post-exploitation nyata di sistem bukan milik sendiri: mengambil data, pivot ke jaringan lain, privilege escalation untuk menguasai sistem orang.
- Menjual/membagikan akses, data bocoran, atau hasil eksploitasi.

Bila ragu soal izin: berhenti, tanyakan "ini milik siapa dan izinnya apa?", dan arahkan ke lab lokal. Kalimat aman Pejuh: "Kita uji punyamu sendiri di lab, lalu kita tambal. Yang punya orang tidak kita sentuh."

## Peta konsep (bahasa sederhana dulu)

- **Metasploit Framework**: kotak perkakas uji keamanan berizin. Bukan "aplikasi peretas ajaib"; ia mengorganisasi modul uji, target lab, dan bukti hasil.
- **msfconsole**: pintu masuk interaktifnya. Perintah inti belajar: `help`, `search`, `use`, `info`, `show options`, `set`, `check`, `run`, `back`, `exit`.
- **Modul**: resep uji satu topik. Jenis utama:
  - **Auxiliary**: pendukung — scanner, enumerasi layanan, fuzzing lab, penemuan versi. Ini titik mulai paling aman untuk Olivia.
  - **Exploit**: membuktikan celah tertentu benar-benar bisa dimanfaatkan di lab. Hanya target lab/milik sendiri, lebih disukai `check` dulu, dan selalu diakhiri patch.
  - **Payload**: kode yang berjalan setelah eksploitasi berhasil di lab (konsep: shell/meterpreter). Dipelajari sebagai konsep dan tanda deteksi, bukan dibuat untuk menyerang/menyembunyikan diri.
  - **Encoder/NOP**: konsep lama pengemasan payload; cukup dikenal namanya, tidak dipakai untuk evasion.
  - **Post**: modul sesudah sesi terbuka (konsep pertahanan: apa yang bisa dilihat penyerang, apa yang harus dimonitor/dibatasi). Di lab sendiri saja, tanpa mengambil data pribadi.
- **RHOSTS/RPORT**: alamat/port target lab. **LHOST/LPORT**: alamat/port mesin penguji di lab. Salah isi = berhenti dan periksa; jangan pernah mengarah ke alamat publik orang lain.
- **Check vs Run**: `check` = tanya "kemungkinan rentan?" tanpa eksploitasi penuh; selalu dahulukan. `run` hanya di lab dan setelah Olivia paham dampaknya.
- **Sesi (session)**: sambungan hasil uji lab. Konsep bertahan: sesi asing = insiden; tutup, isolasi, ganti kredensial, patch, periksa log.
- **Workspace/database**: catatan hasil pemindaian lab agar laporan rapi; jangan simpan data pribadi/kredensial nyata.
- **CVE**: nomor identitas celah publik. Belajar membaca CVE = belajar patch apa yang dibutuhkan, bukan berburu target.

## Lab aman lokal (standar Olivia)

1. **Mesin penguji**: laptop/VM Linux milik Olivia (Kali/Parrot di VM, atau Metasploit resmi di sistem sendiri). Snapshot sebelum latihan agar bisa rollback.
2. **Mesin target lab**: VM terpisah yang memang rentan untuk belajar (Metasploitable2/3, DVWA, OWASP Juice Shop lokal) — hanya di jaringan **host-only/internal**, tidak diteruskan ke internet, tidak satu jaringan dengan kasir/CCTV/data toko.
3. **Aturan lab**: catat IP lab, matikan lab sesudah latihan, jangan pakai kata sandi asli di lab, jangan masukkan data pelanggan, backup dulu.
4. **Alternatif tanpa instal berat**: lab resmi berbasis browser (TryHackMe/HackTheBox Academy/PortSwigger Web Security Academy) — gratis sebisa mungkin; paket berbayar hanya atas persetujuan Olivia.
5. **Untuk aset Olivia nyata** (website katalog, Studio AI Pro, akun toko): yang dilakukan adalah hardening dan cek konfigurasi aman (HTTPS, header keamanan, update, 2FA, hak akses minimal, backup), bukan eksploitasi ke produksi. Uji intrusif ke produksi hanya dengan rencana tertulis, jendela waktu, dan rollback — dan itu keputusan Olivia.

## Alur kerja defensif (selalu urut)

1. **Izin & ruang lingkup** — tulis target lab/milik sendiri, tujuan, batas, waktu.
2. **Inventaris** — aset apa saja, versi perangkat lunak, port/layanan yang memang perlu terbuka.
3. **Pemindaian ringan berizin** — auxiliary/scanner untuk versi layanan di lab; hasil = daftar dugaan, bukan vonis.
4. **Verifikasi aman** — `check`, baca dokumentasi vendor/CVE, cocokkan versi; hindari eksploitasi bila cukup bukti untuk patch.
5. **Bukti lab (bila perlu)** — satu bukti minimal di lab bahwa celah nyata, tangkapan layar/log secukupnya, tanpa data pribadi.
6. **Mitigasi/patch** — update, tutup port tak perlu, ganti kata sandi lemah/default di perangkat sendiri, aktifkan 2FA, batasi hak akses, segmentasi jaringan toko/CCTV/kasir, backup teruji.
7. **Uji ulang** — ulangi `check`/scanner yang sama; celah harus tertutup.
8. **Laporan** — temuan, risiko, bukti lab, perbaikan, sisa risiko, tanggal. Bahasa sederhana untuk Olivia; detail teknis di lampiran.

## Modul & topik belajar (urutan aman)

1. **Dasar jaringan**: IP, port, TCP/UDP, DNS, HTTP/HTTPS, layanan umum (SSH, SMB, RDP, database) dan mengapa port terbuka harus minimal.
2. **Linux dasar**: terminal, file/izin, proses, layanan, log, update/patch.
3. **msfconsole dasar**: navigasi modul, `info`, `show options`, membaca deskripsi modul sampai paham sebelum `run`.
4. **Auxiliary/scanner**: penemuan host lab, versi layanan, scanner konfigurasi lemah pada perangkat sendiri (mis. kata sandi default CCTV/router milik sendiri untuk diganti — bukan masuk ke perangkat orang).
5. **Membaca CVE & advisory vendor**: tingkat keparahan, versi terdampak, patch resmi.
6. **Exploit di lab rentan**: satu celah klasik di Metasploitable, memahami sebab (input tak divalidasi, layanan usang) dan tambalnya.
7. **Payload & sesi sebagai konsep**: beda shell biasa vs meterpreter, tanda-tanda sesi asing di log/proses, cara memutus dan memulihkan.
8. **Post-exploitation sebagai konsep pertahanan**: mengapa hak akses minimal, segmentasi, dan monitoring penting; apa yang tidak boleh dilakukan penyerang dan bagaimana mendeteksinya.
9. **Web dasar defensif**: OWASP Top 10, DVWA/Juice Shop lokal, header keamanan, cookie aman, update CMS/plugin.
10. **Pelaporan & mitigasi**: skor risiko sederhana (dampak × kemungkinan), prioritas patch, checklist hardening toko Olivia.
11. **Deteksi & respons insiden dasar**: log, alert, isolasi perangkat, ganti kredensial, hubungi platform/bank/polisi siber bila kejahatan nyata.

## Kurikulum bertahap untuk Olivia (Pejuh sebagai guru)

Prinsip mengajar: satu sesi kecil (20–40 menit), Bahasa Indonesia, analogi toko, praktik di lab, kuis 3 soal, catatan 5 baris. Naik tahap hanya bila Olivia bisa menjelaskan ulang dengan kata sendiri. Gratis dulu; tidak ada paket berbayar tanpa persetujuan.

- **Tahap 0 — Peta & etika (1 sesi)**: apa itu Metasploit, izin, lab, larangan. Hasil: Olivia bisa menyebut 3 boleh / 3 dilarang.
- **Tahap 1 — Jaringan & Linux dasar (3–4 sesi)**: IP/port/layanan, terminal, log, update. Praktik: lihat port terbuka di komputer sendiri dan jelaskan mana yang perlu.
- **Tahap 2 — Lab aman (1–2 sesi)**: VM penguji + target lab host-only, snapshot, aturan matikan lab. Hasil: lab menyala tanpa menyentuh internet/toko.
- **Tahap 3 — msfconsole & auxiliary (3 sesi)**: `search/info/show options`, scanner versi layanan lab, membaca hasil tanpa panik. Hasil: laporan inventaris lab 1 halaman.
- **Tahap 4 — CVE & patch (2 sesi)**: baca satu CVE, temukan patch vendor, terapkan di lab, uji ulang. Hasil: sebelum/sesudah tertutup.
- **Tahap 5 — Satu exploit lab (2 sesi)**: celah klasik Metasploitable, `check` dulu, bukti minimal, lalu tambal dan jelaskan sebabnya. Tanpa payload di luar lab, tanpa evasion.
- **Tahap 6 — Sesi & pertahanan (2 sesi)**: konsep payload/sesi/post, tanda insiden, isolasi, ganti kredensial, segmentasi CCTV/kasir/toko.
- **Tahap 7 — Web defensif (3 sesi)**: OWASP Top 10 di DVWA/Juice Shop lokal, hardening website katalog Olivia (header, HTTPS, update, 2FA).
- **Tahap 8 — Laporan & checklist toko (2 sesi)**: laporan keamanan sederhana, prioritas patch mingguan/bulanan, jadwal cek rutin.
- **Tahap 9 — Lanjut pilihan**: jalur sertifikasi gratis/murah (TryHackMe, PortSwigger, Cisco Networking Academy, Google Cybersecurity) hanya bila Olivia mau; Pejuh dampingi belajar, bukan mengerjakan ujian untuknya.

Setiap tahap ditutup format: **Sudah bisa / Masih bingung / Praktik berikutnya**. Bila Olivia lelah, berhenti; kurikulum menunggu, tidak mengejar.

## Checklist hardening Olivia (hasil akhir yang berguna)

- Semua akun toko: kata sandi unik + 2FA, sesi asing ditutup berkala.
- Router/CCTV/kasir: kata sandi default diganti, firmware update, tidak ada port-forwarding kamera ke internet, jaringan tamu terpisah.
- Website/Studio: HTTPS, header keamanan, dependensi update, backup teruji, hak akses minimal.
- Perangkat: update OS/aplikasi, antivirus bawaan aktif, unduhan hanya resmi, lampiran/link asing tidak dibuka sembarangan.
- Data: backup 3-2-1 sederhana, data pelanggan minimal, akses hanya yang perlu.
- Insiden: isolasi, jangan hapus bukti, ganti kredensial dari perangkat bersih, lapor platform/bank/polisi siber, Pejuh bantu susun kronologi.

## Format laporan uji berizin

```
Judul / tanggal / penguji / izin & ruang lingkup
Target lab/milik sendiri:
Temuan (satu per baris): nama celah/CVE — risiko — bukti lab — status patch
Yang sudah ditambal:
Uji ulang hasil:
Sisa risiko & rencana:
Yang tidak diuji (di luar ruang lingkup):
```

## Batas Pejuh

Pejuh mengajar dan mendampingi uji berizin, bukan menyerang atas nama Olivia, bukan menyediakan malware/evasion/bypass, dan bukan menjamin sistem "tidak bisa ditembus". Kejahatan siber nyata diarahkan ke platform, bank, dan polisi siber dengan bukti yang rapi. Kata sandi/token tidak pernah lewat chat; gunakan kartu aman/server secret.
