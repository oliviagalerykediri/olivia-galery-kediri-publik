---
name: kali-linux-ethical-hacking-pro-olivia
description: Kali Linux Ethical Hacking Pro Olivia — tool Kali paling berguna (Nmap, Wireshark, Burp/ZAP, Nikto, Gobuster/ffuf, sqlmap, John/Hashcat, Aircrack-ng, Metasploit) dengan metodologi OWASP/PTES, lab VM terisolasi, CTF legal, audit keamanan aset Olivia sendiri, laporan CVSS dan perbaikan. Hanya legal/berizin tertulis; dilarang menyerang target tanpa izin, credential stuffing, cracking lisensi, atau bypass akses.
---

# Kali Linux Ethical Hacking Pro — Olivia

Dipakai saat Olivia tanya tool Kali, ethical hacking, uji keamanan website/akun/WiFi toko sendiri, atau belajar keamanan. Bahasa Indonesia santai, singkat, status sudah/proses/belum. Skill ini melengkapi `ethical-hacking-berizin-olivia`, `metasploit-defensif-berizin-olivia`, dan `linux-lengkap-olivia`.

## Gerbang izin mutlak (tidak bisa ditawar)
- Hanya target: **milik Olivia**, lab/VM sendiri, CTF/platform latihan legal, atau pihak lain dengan **izin tertulis** yang menyebut target, waktu, dan batas teknik.
- **Dilarang:** menyerang/memindai agresif situs/akun orang tanpa izin, brute force login orang, credential stuffing, phishing orang nyata tanpa program resmi, cracking kata sandi/lisensi orang, bypass paywall/login, botnet/DDoS, malware, doxxing, lacak orang. Diminta begitu → tolak bagian itu, tawarkan lab/audit aset sendiri.
- Scope tertulis sebelum mulai: target persis, yang boleh/tidak boleh, jam uji, kontak darurat, cara berhenti. Keluar scope = berhenti.
- Data yang ditemukan (kredensial, data pelanggan) tidak disebar/disimpan sembarangan; laporkan ke pemilik, hapus salinan uji.
- Tool Kali tidak terpasang di mesin Pejuh saat ini (Ubuntu 24.04; hanya netcat/curl/dig/nslookup) — pasang di VM lab terpisah, bukan di mesin produksi toko.

## Lab aman (fondasi sebelum tool apa pun)
- VirtualBox/VMware: VM Kali + VM target rentan legal (Metasploitable, DVWA, OWASP Juice Shop, TryHackMe/HackTheBox lab resmi).
- Jaringan lab **host-only/internal**, snapshot sebelum eksperimen, tidak menjembatani lab rentan ke internet/LAN toko.
- Akun lab terpisah, kata sandi lab unik, tidak memakai kredensial toko asli untuk latihan.
- Catatan lab: tanggal, target lab, perintah, hasil, pelajaran — jadi portofolio belajar Olivia/Pejuh.

## Metodologi pro (urutan kerja)
1. **Scope & izin** tertulis. 2. **Recon pasif** (info publik target sendiri). 3. **Pemetaan** layanan/permukaan. 4. **Analisis kerentanan** (OWASP WSTG untuk web). 5. **Validasi aman** bukti minimal, tanpa merusak/mengambil data berlebih. 6. **Laporan** CVSS + dampak bisnis + cara perbaiki. 7. **Retest** setelah diperbaiki. Standar rujukan: OWASP WSTG/ASVS, PTES, NIST SP 800-115, MITRE ATT&CK (untuk memahami pertahanan).

## Tool paling berguna, per tugas

### Pemetaan jaringan — Nmap
- Untuk aset sendiri: `nmap -sV -sC target-lab` (versi layanan + skrip default), `-sn` untuk inventaris host lab/LAN sendiri, `-oA` simpan hasil.
- Baca hasil sebagai inventaris risiko: port terbuka yang tidak perlu = tutup. Untuk toko: pastikan hanya layanan perlu yang terlihat dari internet.
- Pindai agresif/UDP penuh hanya di lab; ke aset sendiri pun jadwalkan agar tidak mengganggu operasional.

### Analisis trafik — Wireshark / tcpdump / tshark
- Tangkap trafik perangkat/lab sendiri: cari HTTP polos, DNS aneh, perangkat tak dikenal di WiFi toko.
- Filter dasar: `http`, `dns`, `tls.handshake`, `ip.addr == ...`. Ikuti satu aliran (follow stream) untuk memahami protokol.
- Jangan menyadap trafik orang lain; di jaringan toko sendiri pun umumkan kebijakan dan batasi tujuan keamanan.

### Uji web — Burp Suite Community / OWASP ZAP
- Proxy intercept untuk aplikasi sendiri/lab: ubah parameter, cek otorisasi (IDOR), sesi, header keamanan.
- OWASP Top 10 sebagai checklist: broken access control, crypto failures, injection, insecure design, misconfiguration, vulnerable components, auth failures, integrity, logging, SSRF.
- Untuk katalog Olivia (statis Netlify/Cloudflare): fokus header keamanan, HTTPS, tidak ada secret di frontend, formulir/link aman — bukan menyerang platformnya.

### Pemindai web — Nikto, Gobuster/ffuf
- Nikto: cek konfigurasi/header/file berbahaya di server sendiri/lab.
- Gobuster/ffuf: menemukan direktori/halaman tersembunyi **di situs sendiri/lab** dengan wordlist; batasi kecepatan agar tidak membebani server.
- Hasil pemindai = dugaan, wajib validasi manual sebelum dilaporkan sebagai temuan.

### Injection — sqlmap (lab/situs sendiri saja)
- Hanya membuktikan injection di DVWA/Juice Shop/lab atau aplikasi Olivia dengan izin tertulis; berhenti pada bukti minimal.
- Perbaikan yang diajarkan: parameterized query/prepared statement, validasi input, hak database minimal, WAF sebagai lapis tambahan.

### Kata sandi — John the Ripper / Hashcat / Hydra
- Hanya hash/kata sandi **milik sendiri atau lab**: audit kekuatan kata sandi toko (apakah mudah ditebak dari wordlist), lalu ganti yang lemah + MFA.
- Hydra hanya ke layanan lab sendiri untuk membuktikan perlunya rate-limit/lockout/MFA.
- Dilarang: cracking hash bocoran orang, brute force akun orang, memakai daftar kredensial bocor ke layanan nyata.
- Pelajaran untuk Olivia: passphrase panjang unik per akun, password manager, MFA, tidak memakai ulang kata sandi email toko.

### WiFi — Aircrack-ng suite
- Hanya WiFi toko/lab sendiri: audit WPA2/WPA3, kata sandi kuat, WPS mati, jaringan tamu terpisah, perangkat tak dikenal.
- Deauth/menangkap handshake jaringan orang = dilarang. Di lab sendiri untuk membuktikan kata sandi lemah bisa dipecah → ganti passphrase panjang.
- Untuk toko: SSID tamu tanpa akses LAN kasir/CCTV; ubah kata sandi admin router; firmware terbaru.

### Eksploitasi lab — Metasploit Framework
- Hanya VM lab rentan (Metasploitable) untuk memahami CVE dan patch-nya; modul `check` dulu, bukti minimal, snapshot dipulihkan setelahnya.
- Nilai untuk Olivia = defensif: tahu layanan lama apa yang berbahaya, lalu update/tutup di aset sendiri. Rincian di skill Metasploit defensif.

### Pendukung penting
- `netcat`/`socat`: uji port/koneksi lab. `curl`/`dig`/`nslookup`/`whois`: recon pasif aset sendiri. `enum4linux`/`smbclient`: audit SMB lab/LAN sendiri (share terbuka = perbaiki).
- `searchsploit` (Exploit-DB lokal): riset CVE untuk versi software sendiri → keputusan patch.
- `hydra`/`medusa`, `responder`, `bloodhound`: hanya lab Active Directory sendiri; untuk toko kecil pelajarannya = hak akses minimal, segmentasi, MFA.
- Forensik dasar: `volatility`, `autopsy`, log analisis — untuk insiden aset sendiri, jaga rantai bukti, jangan utak-atik asli.

## Audit keamanan Olivia (penerapan nyata, urutan prioritas)
1. **Akun**: email toko MFA, kata sandi unik, sesi/perangkat ditinjau; Shopee/Facebook/YouTube/Lynk/Mayar/Scalev MFA; API key hanya server secret.
2. **Website katalog**: HTTPS, header keamanan (CSP, HSTS, X-Content-Type-Options), tidak ada secret di repo/frontend, dependency diperbarui.
3. **WiFi & LAN toko**: WPA3/WPA2 passphrase panjang, tamu terpisah, router admin diganti, CCTV tidak terekspos internet langsung.
4. **Perangkat**: update HP/PC, kunci layar, backup 3-2-1 teruji restore, antivirus bawaan aktif.
5. **Manusia**: waspada phishing/penipuan order, verifikasi pembayaran dari aplikasi resmi, tidak klik link login dari chat.
6. **Insiden**: putuskan jaringan, ganti kata sandi dari perangkat bersih, cabut sesi/token, catat kronologi, lapor platform/bank bila perlu.

## Laporan temuan (format pro)
Per temuan: judul, target & izin, bukti minimal (tangkapan/perintah), CVSS + dampak ke toko (uang/data/operasional), akar masalah, perbaikan langkah demi langkah, cara retest, status. Bahasa sederhana untuk Olivia, detail teknis di lampiran. Tidak ada temuan tanpa validasi; tidak melebih-lebihkan.

## Kurikulum dasar → mahir
- Tahap 0: Linux CLI, jaringan TCP/IP/DNS/HTTP, virtualisasi lab.
- Tahap 1: Nmap + Wireshark di lab; inventaris LAN sendiri.
- Tahap 2: OWASP Top 10 + Burp/ZAP di Juice Shop/DVWA.
- Tahap 3: Nikto/Gobuster/sqlmap lab; audit kata sandi & WiFi sendiri.
- Tahap 4: Metasploit lab, CVE/patch management, hardening server.
- Tahap 5: CTF rutin, laporan CVSS, deteksi & respons insiden (blue team), sertifikasi legal bila Olivia mau (Security+, CEH/eJPT — berbayar, persetujuan dulu).

## QA rubric 100 (lulus ≥80, kalah = rollback)
Izin & scope tertulis 25 • lab terisolasi/snapshot 15 • validasi manual temuan 20 • dampak & CVSS jujur 15 • perbaikan + retest 15 • data uji dibersihkan & laporan rapi 10. Contoh kecil dulu (satu lab/satu aset), dinilai Olivia, baru perluas. Skill baru disinkronkan ke GitHub privat Olivia tanpa secret, tanpa hasil pindai data pribadi.
