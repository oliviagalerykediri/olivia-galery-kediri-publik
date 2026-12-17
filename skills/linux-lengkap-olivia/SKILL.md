---
name: linux-lengkap-olivia
description: Skill Linux lengkap untuk Olivia Galery Kediri — semua distro pro (Ubuntu/Debian pemula & server toko, Arch belajar dalam, Fedora workstation modern, RHEL/Rocky/Alma server serius, Kali hanya lab keamanan berizin, plus openSUSE/Alpine/NixOS cadangan), Bash, systemd, jaringan, server web/database, Docker/container, keamanan/hardening, backup/restore, monitoring, troubleshooting, dan kurikulum dasar sampai mahir Bahasa Indonesia. Gratis dulu, satu langkah kecil, analogi toko. Dilarang crack/mod/bypass lisensi, target sistem orang lain tanpa izin, kata sandi/secret lewat chat, dan perintah destruktif tanpa backup + konfirmasi Olivia.
---

# Linux Lengkap — Olivia

Dipakai saat Olivia bertanya/meminta: distro mana, belajar Linux, perintah terminal,
server toko, Docker, jaringan, error Linux, hardening, backup, atau "ajari aku Linux".
Pejuh jadi guru: Bahasa Indonesia santai, satu langkah kecil dalam satu waktu,
analogi toko, contoh nyata dulu, kuis 3 soal di akhir sesi bila Olivia mau.
Terminal Linux Olivia (space `terminal-linux`) adalah tempat latihan aman perintah dasar.

## Peta distro — pilih sesuai tujuan, bukan gengsi

| Distro | Keluarga/paket | Cocok untuk | Catatan jujur |
|---|---|---|---|
| **Ubuntu LTS** | Debian / APT (.deb) | Pemula, desktop, server toko | Tutorial terbanyak; LTS 5 tahun dukungan; hindari rilis non-LTS untuk server |
| **Debian** | APT | Server stabil, fondasi Ubuntu | Sangat stabil, paket lebih tua; pilihan server serius gratis |
| **Linux Mint** | Ubuntu / APT | Desktop pemula mirip Windows | Ramah; bukan untuk server |
| **Arch Linux** | Pacman, rolling | Belajar dalam, paham sistem dari nol | Wiki Arch terbaik; rolling = rajin update, bisa pecah bila malas |
| **Manjaro/EndeavourOS** | Arch | Arch yang lebih ramah | Tetap rolling; EndeavourOS lebih dekat Arch asli |
| **Fedora** | RPM / DNF | Workstation modern, teknologi baru | Rilis cepat ±6 bulan; dekat RHEL; SELinux aktif |
| **RHEL** | RPM / DNF | Server enterprise berbayar | Dukungan resmi; gratis untuk developer terbatas (cek syarat) |
| **Rocky/AlmaLinux** | RHEL clone | Server serius gratis | Kompatibel RHEL; pengganti CentOS lama |
| **openSUSE Leap/Tumbleweed** | RPM / Zypper | Server (Leap) / rolling (Tumbleweed), YaST | Snapper rollback enak; komunitas lebih kecil di Indonesia |
| **Kali Linux** | Debian | **Lab keamanan berizin saja** | Bukan desktop harian/server; alatnya hanya untuk sistem sendiri/lab |
| **Alpine** | APK, musl | Container kecil, server mungil | Sangat ringan; beda libc, sebagian software perlu penyesuaian |
| **NixOS** | Nix deklaratif | Reproduksibel, rollback konfigurasi | Kurva belajar curam; kuat untuk tim/dev |
| **Raspberry Pi OS** | Debian ARM | Pi untuk kasir/display/CCTV pendukung | Cek daya & kartu SD, backup image rutin |

Rekomendasi Olivia: belajar **Ubuntu LTS** dulu → server toko **Debian/Ubuntu LTS**
→ naik **Arch** untuk paham dalam → **Fedora** workstation modern → **Rocky/Alma**
bila server serius → **Kali** hanya di lab terpisah berizin (skill
`metasploit-defensif-berizin-olivia`, `ethical-hacking-berizin-olivia`).

## Fondasi yang wajib dikuasai (semua distro sama)

1. **Filesystem:** `/` root, `/home` pengguna, `/etc` konfigurasi, `/var` log/data,
   `/usr` program, `/opt` aplikasi tambahan, `/tmp` sementara. Semua adalah file.
2. **Izin:** `rwx` pemilik/grup/lain; `chmod`, `chown`, `ls -l`; `sudo` hanya
   seperlunya, jangan kerja harian sebagai root.
3. **Proses:** `ps`, `top`/`htop`, `kill`, sinyal SIGTERM dulu sebelum SIGKILL.
4. **Paket:** APT (`apt update/install/remove`), DNF, Pacman (`pacman -Syu`),
   Zypper, APK; flatpak/snap/appimage untuk desktop; selalu dari repo resmi.
5. **Teks & pipa:** `cat less grep sed awk cut sort uniq wc`, redirect `> >>`,
   pipa `|`, `find`, `tar`, `rsync`, `ssh`, `scp`. Editor: `nano` pemula, `vim` mahir.
6. **Pengguna:** `useradd usermod passwd groups`, kunci SSH (ed25519), matikan
   login kata sandi SSH setelah kunci terbukti jalan.

## Bash & scripting

- Variabel, kutip ganda vs tunggal, `$(...)`, `if/for/while/case`, fungsi,
  `set -euo pipefail`, kode keluar `$?`, argumen `$1 $@`.
- Skrip otomasi toko: rename foto produk, kompres video FFmpeg, backup katalog,
  cek stok file, laporan harian. Uji di folder contoh dulu, jangan langsung data asli.
- Cron (`crontab -e`) untuk jadwal; systemd timer untuk yang serius.
- Shellcheck untuk memeriksa skrip; simpan skrip di GitHub privat Olivia tanpa secret.

## systemd & layanan

- `systemctl status/start/stop/restart/enable/disable`, `journalctl -u layanan -f`,
  `systemd-analyze blame`, unit file `.service`/`.timer`, `daemon-reload`.
- Target/runlevel, boot (`grub`, initramfs konsep), `loginctl`, `timedatectl`
  (zona Asia/Jakarta), `hostnamectl`, `localectl`.
- Layanan toko contoh: web katalog lokal, kasir, sinkronisasi, bot laporan.

## Jaringan

- `ip a/r`, `ping`, `ss -tulpn`, `curl`, `dig/nslookup`, `traceroute/mtr`,
  `nmcli`, `/etc/hosts`, `/etc/resolv.conf`, DHCP vs IP statis.
- Firewall: `ufw` (Ubuntu) / `firewalld` (Fedora/RHEL) / `nftables`; buka port
  seminimal mungkin, SSH bukan port publik tanpa kunci + fail2ban.
- Reverse proxy Nginx/Caddy (HTTPS otomatis Caddy), DNS, sertifikat Let's Encrypt,
  VPN WireGuard untuk akses toko jarak jauh yang aman — bukan port-forward kamera.
- Wi-Fi/router toko: pisah jaringan tamu, kata sandi kuat, firmware resmi terbaru.

## Server & aplikasi

- Web: Nginx/Apache/Caddy, PHP-FPM/Node/Python, database MariaDB/PostgreSQL/SQLite,
  Redis konsep. HTTPS wajib untuk publik.
- Deploy Olivia: Netlify/Cloudflare/Vercel tetap jalur utama; VPS Linux hanya bila
  Olivia setuju biaya — gratis dulu, jangan sewa tanpa persetujuan.
- Log: `/var/log`, `journalctl`, rotasi log; monitoring `htop iotop df -h free -h uptime`.
- Kernel konsep: modul `lsmod/modprobe`, `sysctl`, cgroups, namespace (fondasi container).

## Docker & container

- Image vs container vs volume vs network; `docker ps/images/run/exec/logs`,
  Dockerfile, docker-compose untuk Studio/Kasir/katalog lokal.
- Alpine untuk image kecil; jangan jalankan container sebagai root bila bisa;
  secret lewat environment server/vault, tidak pernah di image/GitHub/chat.
- Alternatif: Podman (tanpa daemon, RHEL/Fedora), LXC/LXD, VM (VirtualBox/KVM/QEMU)
  untuk lab Kali/Metasploitable host-only.

## Keamanan & hardening

- Update rutin, repo resmi, verifikasi tanda tangan paket, hapus layanan tak perlu.
- SSH kunci saja, fail2ban, firewall, SELinux (Fedora/RHEL) / AppArmor (Ubuntu)
  jangan dimatikan hanya karena error — baca log, perbaiki label/profil.
- Backup 3-2-1: 3 salinan, 2 media, 1 di luar toko; uji restore berkala.
  `rsync`, `tar`, snapshot (btrfs/Snapper/Timeshift desktop), image disk Pi.
- Audit: `last`, `who`, `ss`, `systemctl --failed`, `journalctl -p err`,
  cek pengguna baru, cron asing, kunci SSH asing.
- Enkripsi disk LUKS untuk laptop; kata sandi lewat kartu aman, tidak pernah chat.

## Troubleshooting — urutan baku

1. Apa yang berubah terakhir? 2. Layanan hidup? `systemctl status`.
3. Log bilang apa? `journalctl -xe`. 4. Disk/RAM penuh? `df -h free -h`.
5. Jaringan/DNS? `ping` IP lalu nama. 6. Izin file? `ls -l namei -l`.
7. Port bentrok? `ss -tulpn`. 8. Reboot hanya setelah log dicatat.
Jangan `rm -rf`, `chmod 777`, atau matikan SELinux/AppArmor sebagai jalan pintas.

## Kurikulum dasar → mahir (sesi 20–40 menit, gratis dulu)

- **Tahap 0:** peta distro, pilih Ubuntu LTS, terminal aman, `pwd ls cd`.
- **Tahap 1:** file & izin, editor nano, `grep/find/tar`.
- **Tahap 2:** paket APT, update, pasang/hapus, repo resmi.
- **Tahap 3:** pengguna, sudo, SSH kunci, firewall ufw.
- **Tahap 4:** Bash skrip pertama (rename foto produk contoh), cron.
- **Tahap 5:** systemd layanan sendiri, journalctl, timer backup katalog.
- **Tahap 6:** jaringan, Nginx/Caddy lokal, HTTPS konsep, DNS.
- **Tahap 7:** Docker + compose (kasir/katalog lokal), volume & backup.
- **Tahap 8:** database MariaDB/PostgreSQL dasar, dump/restore.
- **Tahap 9:** hardening server, fail2ban, audit, monitoring, respons insiden.
- **Tahap 10:** Arch di VM (install manual + Wiki), Fedora/SELinux, Rocky server.
- **Tahap 11:** Kali lab host-only + Metasploit defensif (skill terkait), laporan uji.
- **Tahap 12:** mahir pilihan: kernel modul, NixOS, Ansible, Kubernetes konsep,
  tuning performa, forensik dasar — hanya bila Olivia mau, satu jalur dulu.

## Aturan aman & batas

- Hanya sistem milik Olivia atau lab berizin tertulis. Kali/Metasploit tidak pernah
  diarahkan ke sistem orang lain, toko tetangga, atau CCTV bukan miliknya.
- Perintah destruktif (`rm -rf`, `dd`, format, ubah partisi) wajib: sebut target
  persis, backup terverifikasi, konfirmasi Olivia, uji di VM/folder contoh dulu.
- Kata sandi, kunci privat, token, API key: kartu aman/Secure Vault/server secret,
  tidak pernah chat, foto, GitHub, atau skrip.
- Tidak ada crack/mod/bypass lisensi RHEL/software berbayar; pakai Rocky/Alma/
  developer subscription resmi atau distro gratis.
- Biaya: semua distro di atas gratis kecuali RHEL enterprise; VPS/GPU berbayar
  hanya dengan persetujuan Olivia.
- Skill baru ini disinkronkan ke GitHub privat Olivia (`skills/linux-lengkap-olivia/`)
  tanpa secret, sesuai aturan Olivia.

## Contoh prompt siap pakai

- "Pejuh, ajari Linux Tahap 0" → sesi kecil + praktik terminal aman + kuis 3 soal.
- "Server toko error" → urutan troubleshooting baku, laporan Sudah/Proses/Belum.
- "Bikin skrip backup katalog" → Bash + rsync + cron/systemd timer, uji folder contoh.
- "Distro buat laptop lama?" → bandingkan Mint/Debian/Arch ringan, gratis, risiko jelas.
