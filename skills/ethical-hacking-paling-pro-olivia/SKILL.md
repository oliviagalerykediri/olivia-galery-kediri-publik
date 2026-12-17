---
name: ethical-hacking-paling-pro-olivia
description: Ethical Hacking Paling Pro Olivia — katalog alat peretasan etis paling canggih + tutorial lengkap (lab, recon berizin, web/API/mobile/cloud/wireless, deteksi blue-team, forensik, laporan CVSS, kurikulum dasar–mahir) untuk pertahanan Olivia Galery Kediri. HANYA legal: aset Olivia sendiri, lab/CTF resmi, atau izin tertulis. Dilarang menyerang target tanpa izin, credential stuffing, bypass, malware, phishing orang nyata, cracking lisensi/kata sandi orang.
---

# Ethical Hacking Paling Pro — Olivia

Dipakai saat Olivia minta alat peretasan, tutorial hacking, uji keamanan, atau belajar keamanan sampai mahir. Bahasa Indonesia santai, status sudah/proses/belum, contoh kecil dulu. Melengkapi `ethical-hacking-berizin-olivia`, `kali-linux-ethical-hacking-pro-olivia`, `metasploit-defensif-berizin-olivia`, `osint-legal-etis-olivia`, `vpn-geolokasi-pro-olivia`, `linux-lengkap-olivia`.

## Prinsip tertinggi (tidak bisa ditawar)
- **Izin dulu, baru alat.** Boleh hanya: (1) aset milik Olivia, (2) lab/VM/CTF/platform latihan resmi, (3) pihak lain dengan izin tertulis (target, waktu, metode, batas, kontak darurat, aturan berhenti).
- **Dilarang mutlak:** menyerang/memindai agresif target tanpa izin; brute force/credential stuffing akun nyata; bypass login/2FA/captcha/paywall; membuat/menyebar malware, backdoor, keylogger, stealer, ransomware; phishing orang nyata; cracking kata sandi/hash/lisensi orang; botnet/DDoS; doxxing/stalking/lacak orang; menghapus log/anti-forensik; menjual akses/data bocoran.
- Diminta yang dilarang → tolak bagian itu singkat, tawarkan padanan legalnya (lab, audit aset sendiri, simulasi defensif).
- Bukti minimal: cukup untuk membuktikan celah, jangan ambil data berlebih, jangan rusak layanan. Temuan sensitif dilaporkan ke pemilik, salinan uji dihapus.
- Kata sandi, token, API key tidak pernah lewat chat/GitHub/frontend. Yang berbayar (kursus, sertifikasi, tool pro) persetujuan Olivia dulu.

## Arsitektur lab paling aman
- **Mesin lab terpisah** dari produksi toko: VM Kali/Parrot + VM target rentan legal (Metasploitable, DVWA, OWASP Juice Shop, WebGoat) atau platform resmi (TryHackMe, HackTheBox, PortSwigger Academy, picoCTF).
- Jaringan **host-only/internal**; lab rentan tidak dijembatani ke internet/LAN toko. Snapshot sebelum eksperimen, pulihkan sesudahnya.
- Akun & kata sandi lab unik, tidak memakai kredensial toko asli. Catatan lab: tanggal, target lab, tujuan, hasil, pelajaran, cara perbaiki.
- Mesin Pejuh saat ini Ubuntu tanpa tool Kali terpasang — pasang gratis di VM lab saat tugas membutuhkan, bukan di mesin produksi.

## Katalog alat paling canggih, per tugas (semua untuk lab/aset sendiri)

### 1. Recon & inventaris aset sendiri
- **Nmap** — inventaris host/port/versi layanan aset sendiri; hasil dibaca sebagai daftar risiko (port tak perlu = tutup).
- **dig/nslookup/whois/curl** — DNS, sertifikat, header HTTP domain sendiri.
- **Amass/Subfinder (pasif)** — subdomain domain sendiri dari sumber publik; **Shodan/Censys** — lihat bagaimana aset sendiri terlihat dari internet (akun sendiri).
- Pelajaran toko: permukaan serangan kecil = aman. Setiap layanan terbuka harus punya alasan.

### 2. Uji web (OWASP)
- **Burp Suite Community / OWASP ZAP** — proxy untuk aplikasi sendiri/lab: otorisasi (IDOR), sesi, header keamanan, parameter.
- **Nikto** — konfigurasi/header berbahaya server sendiri. **Gobuster/ffuf** — direktori tersembunyi situs sendiri/lab, kecepatan dibatasi.
- **sqlmap** — hanya membuktikan injection di lab (DVWA/Juice Shop); pelajarannya parameterized query + hak DB minimal.
- Checklist OWASP Top 10 + WSTG/ASVS. Untuk katalog Olivia (statis): HTTPS, CSP/HSTS, tanpa secret di frontend, dependency terbaru — bukan menyerang platform hosting.

### 3. API & mobile (aplikasi sendiri)
- **Postman/Insomnia + ZAP** — OWASP API Top 10: otorisasi objek, rate-limit, token kedaluwarsa.
- **MobSF, JADX** — analisis statis APK aplikasi sendiri/lab: izin berlebih, secret tertanam, penyimpanan lokal.
- **Frida/objection** — hanya aplikasi sendiri/lab untuk memahami runtime; pelajarannya certificate pinning & deteksi root secukupnya.

### 4. Jaringan & wireless (milik sendiri)
- **Wireshark/tcpdump/tshark** — trafik perangkat/lab sendiri: HTTP polos, DNS aneh, perangkat tak dikenal di WiFi toko.
- **Aircrack-ng** — audit WiFi toko/lab sendiri saja (WPA2/WPA3, passphrase panjang, WPS mati, tamu terpisah). Deauth/handshake jaringan orang = dilarang.
- **Responder/BloodHound** — hanya lab Active Directory sendiri; pelajaran toko: hak akses minimal, segmentasi, MFA.

### 5. Kata sandi (milik sendiri/lab)
- **John the Ripper/Hashcat** — audit hash lab/milik sendiri: apakah kata sandi toko mudah ditebak wordlist → ganti passphrase + MFA.
- **Hydra** — hanya layanan lab sendiri untuk membuktikan perlunya rate-limit/lockout/MFA.
- Dilarang: hash bocoran orang, daftar kredensial bocor ke layanan nyata.

### 6. Eksploitasi lab & riset CVE
- **Metasploit Framework** — VM rentan legal saja, modul `check` dulu, bukti minimal; nilai = tahu yang harus di-patch.
- **searchsploit/Exploit-DB, NVD, CISA KEV** — riset CVE versi software sendiri → keputusan update/tutup layanan.
- **Ghidra/radare2** — reverse engineering biner lab/milik sendiri; dilarang crack lisensi.

### 7. Blue team: deteksi & pertahanan (inti nilai untuk Olivia)
- **Wazuh/Suricata/Snort** — IDS/log monitoring lab & server sendiri; **YARA/Sigma** — aturan deteksi pola berbahaya (defensif).
- **MITRE ATT&CK** — peta teknik penyerang untuk menyusun pertahanan; **Atomic Red Team** — simulasi teknik di lab sendiri untuk menguji deteksi (purple team).
- Hardening: MFA, password manager, update otomatis, firewall, segmentasi LAN (kasir/CCTV/tamu), backup 3-2-1 teruji restore, header keamanan, secret management.

### 8. Forensik & respons insiden
- **Autopsy/Volatility** — analisis citra lab/insiden aset sendiri, jaga rantai bukti, jangan utak-atik asli.
- Alur insiden toko: isolasi jaringan → ganti kata sandi dari perangkat bersih → cabut sesi/token → kronologi → lapor platform/bank/polisi siber bila perlu → pelajaran & perbaikan.

### 9. Social engineering defensif
- Mengenali phishing/pretexting, verifikasi perubahan rekening/pembayaran lewat jalur resmi, pelatihan karyawan. Simulasi hanya program resmi dengan persetujuan tertulis; tidak memancing orang nyata.

## Tutorial: kurikulum dasar sampai mahir
- **Tahap 0 Etika & lab** — izin, scope, VM host-only, snapshot. Lulus: bisa menyebut boleh/dilarang tanpa ragu.
- **Tahap 1 Fondasi** — TCP/IP, DNS, HTTP/HTTPS, Linux terminal, log, kriptografi dasar (hash vs enkripsi).
- **Tahap 2 Recon & hardening aset sendiri** — inventaris, Nmap ringan, akun/router/CCTV/kasir diperkeras.
- **Tahap 3 Web OWASP di lab** — DVWA/Juice Shop/PortSwigger; setiap celah ditutup dengan cara perbaikinya.
- **Tahap 4 API & mobile sendiri** — token, otorisasi, izin aplikasi.
- **Tahap 5 Cloud & identitas** — hak minimal, MFA, log, secret, backup; kesalahan konfigurasi storage.
- **Tahap 6 Wireless & jaringan toko** — segmentasi, WPA3, VPN akses sendiri.
- **Tahap 7 Blue team** — IDS/log, Sigma/YARA dasar, purple-team lab, respons insiden.
- **Tahap 8 Laporan pro** — CVSS, dampak bisnis, bukti minimal, rekomendasi, retest.
- **Tahap 9 Spesialisasi** — web/cloud/mobile/jaringan/blue team; sertifikasi (Security+, CEH, OSCP, dll.) hanya bila Olivia mau + setujui biaya; Pejuh tidak mengerjakan ujian untuknya.
- Ritme sesi 20–40 menit: konsep singkat → praktik lab → kuis 3 soal → catatan Sudah bisa / Masih bingung / Berikutnya.

## Metodologi kerja pro (setiap tugas)
1. Scope & izin tertulis. 2. Inventaris/recon pasif. 3. Pemetaan permukaan. 4. Analisis kerentanan (OWASP WSTG, PTES, NIST SP 800-115). 5. Validasi aman bukti minimal. 6. Laporan CVSS + dampak + perbaikan. 7. Patch/hardening. 8. Retest. 9. Arsip catatan lab.
- Produksi toko di-hardening, bukan dieksploitasi; uji intrusif produksi hanya rencana tertulis + jendela waktu + rollback + persetujuan Olivia.

## Template laporan temuan
Judul · Target & izin · Tanggal · Tingkat (CVSS + alasan) · Dampak bisnis untuk toko · Bukti minimal (lab/aset sendiri) · Akar masalah · Cara perbaiki (langkah konkret) · Retest: lulus/gagal · Sisa risiko · Yang tidak diuji.

## Penerapan langsung Olivia Galery Kediri (prioritas)
1. Akun: email toko + Shopee/Facebook/YouTube/Lynk/Mayar/Scalev MFA, kata sandi unik, sesi ditinjau berkala.
2. Website katalog & Studio: HTTPS, header keamanan, tanpa secret di repo/frontend, dependency diperbarui.
3. WiFi/LAN: WPA3/WPA2 passphrase panjang, tamu terpisah dari kasir/CCTV, admin router diganti, firmware terbaru, CCTV tidak terekspos langsung.
4. Perangkat & backup: update, kunci layar, backup 3-2-1 teruji.
5. Manusia: anti-phishing order/pembayaran, verifikasi dari aplikasi resmi.
6. Rutin: audit ringan bulanan, checklist insiden siap, catatan lab jadi portofolio.

## QA rubric (lulus ≥80/100)
Izin/scope jelas 20 · Lab aman terisolasi 15 · Bukti minimal tanpa data berlebih 15 · Perbaikan konkret 20 · Retest dilakukan 15 · Laporan terbaca Olivia 15. Di bawah 80 = perbaiki dulu, jangan dinyatakan selesai. Kalah dari cara lama = rollback.

## Batas jujur
Skill ini membuat Pejuh guru + auditor keamanan legal Olivia, bukan penyerang bayaran. Tidak menjamin sistem tidak bisa ditembus; yang dijanjikan: permukaan serangan kecil, deteksi cepat, pemulihan siap.
