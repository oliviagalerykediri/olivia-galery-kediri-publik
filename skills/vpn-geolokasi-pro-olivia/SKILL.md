---
name: vpn-geolokasi-pro-olivia
description: VPN & Geolokasi Pro Olivia — WireGuard, OpenVPN, Tailscale/Headscale, split tunneling, kill switch, DNS/IPv6 leak, geolokasi IP vs GPS, akses aman jarak jauh ke server/CCTV toko sendiri, privasi WiFi publik, dan uji tampilan wilayah situs sendiri. Hanya legal; dilarang bypass region berbayar/ToS, spoofing lokasi untuk menipu, atau menyembunyikan serangan.
---

# VPN & Geolokasi Pro — Olivia

Dipakai saat Olivia tanya VPN, lokasi IP, akses jarak jauh aman, WiFi publik, server toko, atau kenapa situs membaca lokasinya di kota/negara tertentu. Bahasa Indonesia santai, singkat, status sudah/proses/belum. Gratis dulu; VPN/VPS berbayar hanya setelah persetujuan Olivia.

## Gerbang legal mutlak
- VPN dipakai untuk: privasi di WiFi publik, keamanan akun toko, akses jarak jauh ke perangkat/server Olivia sendiri, kerja tim, dan menguji tampilan situs Olivia sendiri dari wilayah lain.
- **Dilarang:** bypass batas wilayah layanan berbayar/streaming yang melanggar ToS, spoofing GPS/lokasi untuk menipu promo/harga/absensi, membuat akun palsu lintas negara, menyembunyikan serangan, scraping melanggar aturan, atau menghindari penegakan hukum. Bila diminta, tolak bagian itu dan tawarkan jalur resmi (paket wilayah resmi, izin pemilik, akun resmi).
- VPN bukan anonim total: penyedia VPN, akun yang login, sidik jari browser, dan pembayaran tetap bisa mengidentifikasi. Jangan janjikan "tidak terlacak".
- Kunci privat WireGuard, file `.ovpn` berisi kredensial, token Tailscale: tidak pernah lewat chat/GitHub/frontend; simpan di vault/server secret, rotasi bila bocor.

## Keadaan Olivia (2026-12-16)
- Belum ada VPN berbayar yang dipilih/dibeli. Mesin Pejuh: Ubuntu 24.04, `tailscale` tersedia di `/opt/hatch/bin/tailscale`, WireGuard/OpenVPN belum terpasang — pasang gratis hanya saat tugas membutuhkannya.
- Aset yang kelak bisa diakses aman: server/komputer toko (bila Olivia menyediakan alat), CCTV RUKO DALAM (V380 Pro, jalur berbagi resmi), Studio AI Pro, katalog Netlify/Cloudflare.
- Aturan toko tetap: TikTok/Instagram skip kecuali Olivia minta; data pribadi/KYC/bank Olivia isi sendiri; berbayar persetujuan dulu.

## 1. Konsep yang wajib benar
- **VPN** = terowongan terenkripsi ke server VPN; situs melihat IP server itu, bukan IP rumah. ISP hanya melihat koneksi ke VPN.
- **Geolokasi IP** = perkiraan dari database IP (kota sering meleset puluhan km, negara biasanya benar). Bukan GPS. IP seluler sering terbaca di kota pusat operator.
- **GPS** = lokasi perangkat dari satelit/sensor; aplikasi HP bisa memintanya walau VPN menyala. VPN tidak mengubah GPS.
- Sinyal lokasi lain: zona waktu, bahasa browser, SIM/operator, WiFi terdekat, akun yang login, alamat pembayaran. Mengganti satu sinyal tidak mengganti semuanya — dan memalsukannya untuk menipu dilarang.
- **Proxy** ≠ VPN: proxy hanya meneruskan aplikasi tertentu, sering tanpa enkripsi penuh. **Tor** untuk anonimitas riset legal, lambat, bukan untuk akun toko harian.

## 2. Pilih jalur dari kebutuhan
| Kebutuhan | Jalur | Catatan |
|---|---|---|
| Akses aman ke server/PC/CCTV toko sendiri | Tailscale (gratis personal) / Headscale mandiri / WireGuard mandiri | Paling aman: tidak membuka port ke internet |
| WiFi publik (kafe, hotel, perjalanan) | VPN tepercaya + HTTPS + MFA | Aktifkan kill switch |
| Uji tampilan katalog/situs sendiri dari negara lain | VPN wilayah itu / alat uji resmi | Hanya situs sendiri atau yang mengizinkan |
| Tim kecil akses file internal | Tailscale ACL per orang/perangkat | Cabut akses saat orang keluar |
| Server publik toko | VPN hanya untuk admin (SSH/RDP lewat VPN) | RDP/SSH tidak pernah dibuka langsung ke internet |

## 3. WireGuard (mandiri, paling ringan)
- Konsep: pasangan kunci per perangkat, `AllowedIPs` menentukan split/full tunnel, endpoint UDP (default 51820), handshake, roaming antar jaringan mulus.
- Full tunnel `AllowedIPs = 0.0.0.0/0, ::/0` untuk WiFi publik; split tunnel hanya subnet toko (mis. `10.0.0.0/24`) untuk akses server agar internet tetap cepat.
- MTU: mulai 1280–1420; gejala MTU salah = situs tertentu macet/putus. PersistentKeepalive 25 untuk perangkat di belakang NAT.
- Keamanan: kunci privat unik per perangkat, cabut peer yang hilang, firewall server hanya izinkan port perlu, update rutin, backup config terenkripsi.
- Uji: `wg show` handshake terbaru, IP publik berubah sesuai rencana, DNS tidak bocor, IPv6 tidak bocor, kecepatan sebelum/sesudah dicatat.

## 4. OpenVPN (kompatibilitas luas)
- TCP 443 menembus jaringan ketat (hotel/kantor), UDP lebih cepat. Sertifikat per pengguna, `auth-nocache`, TLS-auth/crypt, cipher modern (AES-256-GCM/ChaCha20).
- Lebih berat dari WireGuard; pakai bila router/perangkat lama tidak mendukung WireGuard.
- File profil berisi kunci = rahasia; jangan kirim lewat chat/email biasa.

## 5. Tailscale / Headscale (akses perangkat sendiri)
- Mesh WireGuard otomatis menembus NAT; MagicDNS memberi nama perangkat; ACL membatasi siapa-ke-mana; exit node bila perlu keluar lewat rumah/toko.
- Cocok untuk: Pejuh menyetting server Olivia, akses NAS/file toko, CCTV lokal, printer/kasir jarak jauh — semua tanpa port forwarding.
- Aturan: akun milik Olivia, MFA aktif, perangkat diberi nama jelas, key expiry diaktifkan, perangkat hilang langsung dihapus dari admin console. Token auth tidak lewat chat.
- Headscale = server kontrol mandiri (butuh VPS/domain — berbayar, persetujuan Olivia dulu); Tailscale gratis cukup untuk mulai.

## 6. Memilih VPN komersial (bila Olivia mau)
Kriteria pro: audit independen, kebijakan no-logs yang masuk akal, WireGuard, kill switch, DNS milik sendiri, yurisdiksi jelas, aplikasi Android/Windows/router, harga transparan tanpa jebakan perpanjangan.
- Waspada VPN gratis: batas data/kecepatan, iklan, sebagian menjual data. Gratis yang reputasinya baik biasanya terbatas kuota — cukup uji, bukan andalan toko.
- Jangan beli karena janji "buka semua region streaming" — itu wilayah ToS layanan lain, bukan tujuan kita.
- Satu akun keluarga/tim sesuai lisensi penyedia; jangan berbagi akun melanggar ketentuan.

## 7. Geolokasi: membaca & menguji secara sah
- Cek IP publik & perkiraan lokasi: situs pemeriksa IP tepercaya; bandingkan sebelum/sesudah VPN; catat negara/kota/ISP yang terbaca.
- Uji kebocoran: DNS leak test, IPv6 leak test, WebRTC leak (browser bisa membocorkan IP lokal/publik — matikan/batasi bila perlu privasi).
- Untuk toko: pastikan pembeli Indonesia melihat harga IDR, ongkir, dan bahasa yang benar; uji katalog dari IP Indonesia dan luar negeri hanya untuk QA situs sendiri.
- Bila lokasi terbaca salah (mis. kota lain): itu normal untuk IP seluler/CGNAT; perbaiki lewat database geolokasi penyedia (MaxMind/IPinfo koreksi) untuk IP server sendiri, bukan spoofing.
- Peta/Maps toko: koordinat dari Google Maps resmi Olivia; jangan geser pin untuk menipu jarak/ongkir.

## 8. Setup per perangkat (checklist)
- **Android (HP Olivia):** aplikasi resmi, always-on VPN + block connections without VPN (kill switch) bila dipakai di WiFi publik; kecualikan aplikasi bank bila bank menolak VPN (akses bank dari jaringan sendiri lebih aman).
- **Windows:** aplikasi resmi/WireGuard; kill switch; matikan IPv6 hanya bila bocor dan tidak dibutuhkan; uji setelah sleep/resume.
- **Router toko:** VPN di router melindungi semua perangkat, tapi memperlambat dan menyulitkan troubleshooting; lebih baik per perangkat + jaringan tamu terpisah untuk pelanggan, WPA3/WPA2 kuat, WPS mati.
- **Server Olivia:** SSH kunci saja + VPN/Tailscale; firewall default deny; fail2ban; update otomatis keamanan; backup 3-2-1.

## 9. Troubleshooting sistematis
1. VPN tidak connect: cek internet tanpa VPN → ganti protokol/port (UDP→TCP 443) → cek jam perangkat → reinstall profil.
2. Connect tapi tidak ada internet: DNS, MTU, IPv6, kill switch macet; uji `ping` gateway VPN lalu DNS publik.
3. Lambat: server terdekat, WireGuard > OpenVPN TCP, split tunnel untuk trafik lokal, cek kecepatan dasar.
4. Situs menolak (bank/marketplace): matikan VPN untuk situs itu dari jaringan tepercaya; jangan akali deteksi anti-fraud.
5. Lokasi terbaca tetap Indonesia: cache, GPS aplikasi, akun login, WebRTC/DNS bocor — periksa satu per satu, laporkan apa adanya.

## 10. Kurikulum dasar → mahir
- Tahap 0: IP, DNS, enkripsi, beda VPN/proxy/Tor, geolokasi IP vs GPS.
- Tahap 1: pasang VPN tepercaya di HP, kill switch, uji leak.
- Tahap 2: Tailscale antar dua perangkat sendiri, ACL, MagicDNS.
- Tahap 3: WireGuard mandiri di server sendiri, split vs full tunnel, MTU.
- Tahap 4: OpenVPN, router, jaringan tamu, hardening server.
- Tahap 5: Headscale, exit node, audit log, respons insiden perangkat hilang.

## QA rubric 100 (lulus ≥80, kalah = rollback)
Legal/izin 20 • enkripsi & kill switch 20 • DNS/IPv6/WebRTC tidak bocor 20 • akses hanya perangkat berhak (ACL) 15 • kecepatan & stabilitas terukur 15 • dokumentasi & cabut akses teruji 10. Contoh kecil dulu (satu perangkat), dinilai Olivia, baru perluas. Skill baru disinkronkan ke GitHub privat Olivia tanpa secret.
