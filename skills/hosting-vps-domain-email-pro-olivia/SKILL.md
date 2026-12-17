---
name: hosting-vps-domain-email-pro-olivia
description: Skill paling pro web hosting, VPS, RDP aman, SSH kunci, domain/DNS, SSL, dan email bisnis (SPF/DKIM/DMARC) untuk Olivia Galery Kediri — memilih hosting gratis dulu (Netlify/Cloudflare Pages/Vercel), naik VPS hanya bila perlu, RDP tidak pernah terbuka publik, SSH ed25519, DNS Cloudflare, HTTPS Let's Encrypt, email domain sendiri, backup 3-2-1, keamanan, hitungan biaya, migrasi katalog, dan kurikulum dasar sampai mahir Bahasa Indonesia. Dilarang mining di VPS/RDP gratisan, multi-akun menembus batas gratis, crack lisensi Windows Server, secret lewat chat/GitHub, dan beli domain/VPS/paket berbayar tanpa persetujuan Olivia.
---

# Hosting, VPS, RDP, SSH, Domain & Email Bisnis Pro — Olivia

Dipakai saat Olivia bertanya/meminta: hosting, VPS, RDP, SSH, domain, DNS, SSL,
email bisnis/domain sendiri, website lambat/down, pindah hosting, server toko,
atau "ajari aku hosting/server". Pejuh jadi guru sekaligus operator: Bahasa
Indonesia santai, satu langkah kecil, analogi toko, contoh nyata katalog Olivia,
gratis dulu, berbayar hanya atas persetujuan Olivia dengan hitungan biaya jelas.

Keadaan Olivia (cek ulang sebelum bertindak): katalog utama di Netlify
(`olivia-galery-kediri.netlify.app`), cadangan Cloudflare Pages, Studio AI Pro
di Netlify + cadangan Vercel, **belum punya domain/email domain sendiri**, email
toko Gmail. Jadi urutan naik kelas yang benar: domain sendiri dulu (paling
murah, paling berdampak) → email bisnis → VPS hanya bila ada kebutuhan nyata.

## Analogi toko (pakai untuk mengajar)

- **Domain** = nama toko + alamat jalan (`oliviagalerykediri.com`).
- **DNS** = papan penunjuk arah: pengunjung diarahkan ke gedung yang benar.
- **Hosting** = sewa tempat: etalase gratis (Netlify), kios bersama (shared),
  ruko sendiri (VPS), gedung sendiri (dedicated).
- **SSL/HTTPS** = segel + amplop tertutup: isi surat tidak dibaca di jalan.
- **SSH** = kunci pintu belakang gudang untuk karyawan tepercaya.
- **RDP** = masuk toko lewat layar jarak jauh (desktop Windows).
- **Email bisnis** = kop surat resmi toko, bukan kertas polos.
- **Backup** = fotokopi buku kas disimpan di tempat lain.

## Peta hosting — pilih sesuai kebutuhan, bukan gengsi

| Jenis | Contoh | Cocok untuk | Catatan jujur |
|---|---|---|---|
| Static/PaaS gratis | Netlify, Cloudflare Pages, Vercel, GitHub Pages | Katalog, landing, Studio frontend | **Pilihan Olivia sekarang.** Cepat, HTTPS otomatis, tanpa urus server. Cek batas bandwidth/build & syarat komersial tiap platform sebelum mengandalkan |
| Shared hosting | cPanel/Plesk provider lokal/global | WordPress kecil | Murah tapi berbagi tetangga; lambat & terbatas; sering upsell |
| VPS | Hetzner, DigitalOcean, Vultr, Linode/Akamai, Lightsail, provider Indonesia | Aplikasi backend, database, bot legal toko, n8n, kasir online | Kontrol penuh = tanggung jawab penuh: update, keamanan, backup sendiri |
| Dedicated | Server fisik sewa | Beban sangat besar | Mahal, jarang perlu untuk toko |
| Cloud besar | AWS/GCP/Azure | Skala besar, layanan khusus | Kuat tapi tagihan bisa meledak; wajib alarm biaya |
| Serverless/functions | Netlify/Vercel Functions, Cloudflare Workers | API kecil, webhook, proxy aman | Bayar per pakai; jaga secret di server, bukan frontend |

Aturan naik kelas: tetap di gratis selama cukup → domain sendiri → email bisnis
→ VPS terkecil yang cukup (mulai 1–2 vCPU / 2–4 GB RAM untuk beban ringan,
sesuaikan data nyata) → naik spek dari metrik, bukan tebakan. Setiap langkah
berbayar: tampilkan harga resmi saat itu (jangan karang), biaya tahunan total,
biaya perpanjangan (sering lebih mahal dari promo tahun pertama), dan jalan
keluar (ekspor data, pindah provider).

**Dilarang keras:** mining kripto di VPS/RDP gratisan atau trial, multi-akun
untuk menembus batas gratis/trial, jual-beli akun trial, dan memakai server
orang lain tanpa izin. Itu melanggar ToS provider dan bisa mematikan akun toko.

## Domain & DNS pro

1. **Pilih domain:** pendek, mudah dieja pelanggan Indonesia, sama dengan merek
   (mis. kandidat `oliviagalerykediri.com` — cek ketersediaan & harga resmi
   dulu, jangan klaim tersedia tanpa cek). Hindari tanda hubung/angka membingungkan.
   `.com` paling umum; `.id`/`.co.id` butuh dokumen sesuai aturan registrar.
2. **Registrar:** beli di registrar tepercaya, aktifkan **registrar lock**,
   **auto-renew**, 2FA, dan privasi WHOIS bila tersedia. Domain atas nama/email
   Olivia sendiri — jangan atas nama orang lain/agensi.
3. **DNS di Cloudflare** (gratis): pindahkan nameserver, kelola semua record di
   satu tempat, dapat CDN + perlindungan DDoS dasar + SSL fleksibel.
4. **Record wajib dipahami:**
   - `A`/`AAAA` domain → IP server; `CNAME` subdomain → nama lain
     (mis. `www` → Netlify).
   - `MX` → server email penerima; prioritas lebih kecil = utama.
   - `TXT` → verifikasi kepemilikan (Google, Merchant), SPF, DKIM, DMARC.
   - `CAA` → hanya CA tertentu boleh menerbitkan sertifikat domain kita.
   - `SRV`/`NS`/`SOA` → layanan khusus / delegasi / data zona.
5. **TTL:** kecil (300 detik) saat migrasi, normal (3600+) saat stabil.
   Propagasi bisa menit sampai jam — jangan panik, cek dengan `dig`/`nslookup`
   dari beberapa resolver.
6. **DNSSEC:** aktifkan di registrar + Cloudflare bila didukung; catat DS record.
7. **Subdomain rapi:** `www` katalog, `studio.` Studio AI Pro, `kasir.` kasir,
   `promo.` Promo Hari Ini — satu domain, banyak etalase, tetap satu merek.
8. Jangan pernah menaruh secret/API key di record DNS TXT.

## SSL/HTTPS

- **Let's Encrypt** gratis, otomatis, perpanjang otomatis (certbot/Caddy/
  platform). Cek tanggal kedaluwarsa dalam monitoring; sertifikat mati =
  pengunjung kabur.
- Di Cloudflare: mode **Full (Strict)** bila origin punya sertifikat valid;
  hindari Flexible untuk situs yang menangani data penting.
- **HSTS** setelah HTTPS terbukti stabil; redirect http→https dan
  non-www↔www satu arah konsisten (canonical untuk SEO/Merchant).
- Wildcard `*.domain` via DNS challenge untuk banyak subdomain.

## SSH pro (kunci, bukan kata sandi)

1. Buat kunci **ed25519** di perangkat Olivia/Pejuh: `ssh-keygen -t ed25519`.
   Kunci privat tidak pernah lewat chat/GitHub/email; passphrase kuat.
2. Pasang kunci publik ke server (`ssh-copy-id` / `~/.ssh/authorized_keys`),
   uji login kunci **sebelum** mematikan login kata sandi.
3. Hardening `/etc/ssh/sshd_config`: `PermitRootLogin no`,
   `PasswordAuthentication no` (setelah kunci terbukti), `AllowUsers` terbatas,
   `MaxAuthTries` kecil. Ganti port hanya mengurangi noise, bukan keamanan inti.
4. `~/.ssh/config`: alias host, user, IdentityFile, `ProxyJump` untuk server
   di belakang bastion. `ssh-agent` agar passphrase sekali per sesi.
5. Transfer file: `scp`/`rsync -avz` (rsync untuk backup/sinkron katalog).
   Port forwarding (`-L`) untuk akses database/admin tanpa membuka port publik.
6. fail2ban / rate-limit SSH, firewall hanya izinkan IP tepercaya bila bisa,
   atau akses SSH hanya lewat VPN (WireGuard/Tailscale).
7. Rotasi kunci saat perangkat hilang/karyawan keluar; catat sidik jari kunci
   (fingerprint) di registry tanpa nilai privatnya.

## VPS pro (bila Olivia setuju naik kelas)

1. **Pilih region dekat pelanggan** (Singapura/Jakarta bila tersedia) untuk latensi.
2. OS: **Debian/Ubuntu LTS** (skill `linux-lengkap-olivia`). Buat user non-root
   + sudo, kunci SSH, firewall `ufw` (hanya 22/80/443 seperlunya), update otomatis
   keamanan, zona waktu Asia/Jakarta, hostname rapi.
3. Stack toko: Nginx/Caddy (reverse proxy + HTTPS otomatis di Caddy),
   aplikasi di Docker Compose (skill `devops-pro-olivia`), database hanya
   dengar localhost/jaringan privat, `.env` di server saja (chmod 600).
4. **Monitoring:** uptime check eksternal, disk/RAM/CPU, log terpusat sederhana,
   alarm ke Olivia hanya untuk hal penting (down, disk penuh, sertifikat mau mati).
5. **Snapshot ≠ backup.** Snapshot provider untuk rollback cepat; backup asli
   tetap 3-2-1 di luar provider (lihat bawah) dan **uji restore** berkala.
6. **Alarm biaya:** batas/alert tagihan, matikan resource tak terpakai,
   waspadai biaya bandwidth keluar & IP publik menganggur.
7. Dokumentasikan: provider, region, spek, IP, layanan, cara restore — di
   GitHub privat tanpa secret. Rencana pindah provider selalu ada (anti terkunci).

## RDP aman (Windows jarak jauh)

RDP adalah pintu yang paling sering diserang bot di internet. Aturan mutlak:

1. **Jangan pernah membuka port 3389 ke internet publik.** Akses hanya lewat
   VPN (WireGuard/Tailscale) atau RD Gateway dengan MFA.
2. Network Level Authentication (NLA) aktif, kata sandi kuat unik, akun admin
   dibatasi, lockout setelah gagal login berulang, update Windows rutin.
3. Lisensi Windows Server/RDS resmi — **dilarang crack/aktivator**. Bila hanya
   butuh desktop jarak jauh sesekali, pertimbangkan Linux + SSH/VNC lewat VPN
   yang gratis dan legal.
4. Matikan clipboard/drive redirection bila tidak perlu (jalur bocor data),
   catat log login, backup image sebelum perubahan besar.
5. RDP "gratisan" dari trial/multi-akun untuk mining/bot: dilarang (ToS +
   risiko akun toko). Kebutuhan komputasi berat → sewa resmi atas persetujuan
   Olivia atau pakai layanan AI resmi.

## Email bisnis pro (domain sendiri)

Urutan yang benar: domain → pilih penyedia → DNS email → uji kirim/terima.

1. **Penyedia:** Google Workspace / Microsoft 365 (matang, berbayar per user),
   Zoho Mail / Proton Mail (alternatif), atau self-hosted (Mailcow/mailserver)
   hanya bila siap merawat deliverability — untuk toko, penyedia jadi biasanya
   lebih murah daripada waktu yang habis. Harga cek resmi saat keputusan,
   jangan karang; mulai 1 user `halo@domain` + alias gratis (`order@`, `cs@`).
2. **SPF** (TXT): siapa boleh mengirim atas nama domain, akhiri `-all` setelah
   semua pengirim sah terdaftar (penyedia email, layanan transaksional).
3. **DKIM:** tanda tangan kriptografi 2048-bit dari penyedia; selector per
   layanan agar bisa dicabut satu-satu.
4. **DMARC** (TXT `_dmarc`): mulai `p=none` + laporan `rua=` → pantau →
   naik `p=quarantine` → `p=reject`. Ini yang menghentikan pemalsuan email toko.
5. **Pelengkap:** reverse DNS (PTR) untuk server kirim sendiri, BIMI (logo di
   inbox, syarat DMARC reject), MTA-STS/TLS-RPT bila penyedia mendukung.
6. **Deliverability:** pisahkan email transaksional (struk/notifikasi) dari
   marketing (newsletter) — subdomain & layanan berbeda; jangan kirim spam,
   daftar penerima harus izin (opt-in), ada unsubscribe, pantau bounce/blacklist.
7. **Keamanan akun email:** 2FA wajib, kata sandi unik di pengelola kata sandi,
   waspada phishing (skill `email-security`), aturan forward/filter diaudit.
8. Migrasi dari Gmail toko: alias/forward masa transisi, umumkan alamat baru di
   katalog/WhatsApp, jangan langsung matikan alamat lama.

## Backup, keamanan & keandalan (semua hosting)

- **3-2-1:** 3 salinan, 2 media berbeda, 1 di luar lokasi/provider. Termasuk
  file website, database, konfigurasi DNS (ekspor zona), dan daftar layanan.
- **Uji restore** minimal per kuartal: backup yang belum pernah direstore
  dianggap belum ada.
- Update rutin, prinsip hak akses terkecil, 2FA semua akun provider/registrar,
  secret hanya di server secret/kartu aman — tidak di chat, GitHub, frontend.
- WAF/rate-limit (Cloudflare) untuk katalog & formulir; proteksi bot secukupnya
  tanpa menghalangi pelanggan asli.
- Halaman status/komunikasi: bila down, Olivia tahu duluan dari monitoring,
  bukan dari pelanggan.

## Biaya — cara menghitung jujur

Selalu tampilkan tabel sebelum Olivia memutuskan: biaya tahun pertama, biaya
perpanjangan normal, biaya per bulan setara, yang gratis tetap gratis, dan
risiko biaya variabel (bandwidth, user email tambahan, snapshot). Domain
umumnya biaya tahunan kecil; email bisnis per user per bulan; VPS per bulan
sesuai spek/region — **angka persis wajib dari halaman harga resmi saat itu**,
bukan dari ingatan. Tidak ada pembelian/top-up/paket tanpa persetujuan Olivia.
Prioritas belanja pertama bila Olivia mau: **domain** (identitas + email +
kepercayaan Merchant/SEO), bukan VPS.

## Rencana migrasi Olivia (siap jalan saat Olivia bilang gas)

1. Cek & beli domain atas persetujuan Olivia (registrar lock + auto-renew + 2FA).
2. DNS ke Cloudflare; `www`/apex → Netlify katalog (custom domain + HTTPS),
   redirect `.netlify.app` lama, canonical diperbarui, sitemap/SEO dicek.
3. Subdomain Studio/Kasir/Promo diarahkan; Satu Pintu diperbarui tautannya.
4. Email bisnis 1 user + alias; SPF/DKIM/DMARC; uji kirim ke Gmail/Yahoo/Outlook.
5. Google Merchant/Search Console verifikasi domain, klaim website, feed diperbarui.
6. Monitoring uptime + sertifikat; ekspor zona DNS & dokumentasi ke GitHub privat.
7. VPS ditunda sampai ada kebutuhan backend nyata (bot legal, database kasir
   online, otomasi) — lalu mulai spek terkecil + alarm biaya.

## QA rubric 100 (lulus ≥80 sebelum dinyatakan beres)

| Aspek | Poin | Lulus bila |
|---|---|---|
| Akses & keamanan | 25 | HTTPS valid, SSH kunci/RDP via VPN, 2FA, firewall minimal |
| DNS & domain | 20 | Record benar, lock+auto-renew, propagasi terverifikasi `dig` |
| Email | 20 | SPF/DKIM/DMARC lolos uji, kirim/terima inbox (bukan spam) |
| Backup & restore | 15 | 3-2-1 jalan, restore pernah diuji |
| Biaya & kepemilikan | 10 | Atas nama Olivia, alarm biaya, harga perpanjangan jelas |
| Dokumentasi | 10 | Registry layanan tanpa secret, langkah rollback tertulis |

## Kurikulum dasar → mahir (sesi 20–40 menit, gratis dulu)

- **Tahap 0:** Peta analogi toko; beda domain/hosting/DNS/SSL/email.
- **Tahap 1:** Tur katalog Olivia di Netlify/Cloudflare; apa itu deploy & HTTPS.
- **Tahap 2:** Domain: memilih nama, registrar, lock, auto-renew, WHOIS.
- **Tahap 3:** DNS praktik: A/CNAME/MX/TXT, TTL, cek `dig`, subdomain etalase.
- **Tahap 4:** SSL Let's Encrypt, redirect, HSTS, cek kedaluwarsa.
- **Tahap 5:** Email bisnis: SPF/DKIM/DMARC dari `p=none` sampai `reject`.
- **Tahap 6:** SSH kunci ed25519, config, rsync, hardening (lab/Terminal Linux).
- **Tahap 7:** VPS pertama (bila disetujui): user, firewall, Caddy/Nginx, Docker.
- **Tahap 8:** RDP aman lewat VPN, lisensi resmi, kapan Linux lebih masuk akal.
- **Tahap 9:** Backup 3-2-1 + uji restore, monitoring, alarm biaya.
- **Tahap 10:** Mahir pilihan: Cloudflare Workers/WAF, IaC (Terraform), multi-region,
  migrasi provider tanpa downtime.

Tiap tahap: contoh nyata toko dulu → praktik kecil aman → kuis 3 soal bila Olivia
mau → catat hasil. Perintah destruktif wajib backup + konfirmasi Olivia.

## Batas aman (tidak bisa ditawar)

- Dilarang mining di VPS/RDP gratisan/trial, multi-akun menembus batas gratis,
  crack lisensi Windows/RDP/hosting, dan memakai server/akun orang lain.
- Kata sandi, kunci privat SSH, API key, token: tidak lewat chat/GitHub/frontend;
  kartu aman/server secret saja. Olivia mengisi data diri/pembayaran sendiri.
- Beli domain/VPS/email/paket berbayar/top-up hanya atas persetujuan Olivia
  dengan harga resmi ditampilkan dulu.
- Email hanya untuk penerima berizin; dilarang spam, beli daftar email, dan
  memalsukan pengirim.
- Skill terkait: `linux-lengkap-olivia`, `devops-pro-olivia`,
  `cloud-pro-olivia`, `email-security`, `ethical-hacking-berizin-olivia`.
