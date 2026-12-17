# Sekat · Roadmap pengembangan

[PRD.md](PRD.md) menetapkan produk, desain, privasi dan kriteria penerimaan. Dokumen ini mengurutkan pekerjaan. Gunakan kode tahap di bawah untuk memperbarui satu checklist di [PROGRESS.md](PROGRESS.md). Alasan keputusan dan kandidat versi ada di [DECISIONS.md](DECISIONS.md).

## Alur satu sesi

1. Baca [AGENTS.md](AGENTS.md) dan [PROGRESS.md](PROGRESS.md). Cocokkan permintaan dengan tahap aktif, bukti yang sudah ada dan berkas yang akan disentuh.
2. Gunakan semua skill yang relevan. Periksa API publik pada versi yang dituju melalui `sekat_context7` jika tersedia, lalu gunakan dokumentasi resmi bila diperlukan. Ikuti [SETUP.md](SETUP.md) untuk batas akses.
3. Kerjakan lingkup yang diminta. Laptop hanya untuk pemeriksaan teks, penyuntingan dan Git. Seluruh kompilasi, resolusi dependensi Android, lint, tes otomatis dan benchmark otomatis berjalan di runner GitHub Actions. Jangan memasang atau menjalankan toolchain Android, emulator atau Docker di laptop.
4. Ikuti [alur CI](README.md) setelah proyek siap. Jangan push atau menjalankan ulang workflow tanpa otorisasi. Cocokkan commit dengan run. Pisahkan hasil CI dari pengamatan manual pada HP.
5. Perbarui checklist, bukti dan catatan sesi. Simpan keputusan teknis serta [riwayat perubahan](CHANGELOG.md) bila relevan. Jangan mencatat kredensial, data akun, sesi, isi halaman atau URL sensitif.

## Pemilihan skill

| Saat pekerjaan mencakup | Skill yang dibaca dan diterapkan |
|---|---|
| Konteks, login, tab, popup, TLS dan hapus data | [sekat-browser](.agents/skills/sekat-browser/SKILL.md) |
| Retensi, frame, kapasitas RAM, hibernasi dan pemulihan | [sekat-session-manager](.agents/skills/sekat-session-manager/SKILL.md) |
| Mockup, token UI, logo, avatar dan transisi | [sekat-design-system](.agents/skills/sekat-design-system/SKILL.md) |
| Activity, intent masuk, tautan eksternal dan penerusan intent | [android-intent-security](.agents/skills/android-intent-security/SKILL.md) |
| Manifest, izin OS, akses berkas dan komponen yang diekspor | [android-permissions-security](.agents/skills/android-permissions-security/SKILL.md) |
| TalkBack, urutan fokus, label, kontras dan area sentuh | [android-accessibility](.agents/skills/android-accessibility/SKILL.md) |
| Evaluasi UI Compose yang tersedia, animasi, daftar dan alokasi | [jetpack-compose-performance](.agents/skills/jetpack-compose-performance/SKILL.md) beserta referensi terkait sebelum melaporkan masalah |

## Fase 0 · Eksperimen dua akun

Gunakan [MULAI.md](MULAI.md) ketika implementasi fase 0 diminta. Batasi UI pada kebutuhan eksperimen. Buat `PHASE0.md` saat memulai eksperimen untuk mencatat matriks PRD bagian 2.

| Tahap | Pekerjaan dan bukti selesai |
|---|---|
| 0A · Fondasi | Siapkan proyek Kotlin Compose `:app`, namespace `id.sekat.app`, manifest, tema dan unit test nyata. Pertahankan ikon, tampilkan `SekatLogo()` dan dua `ProfileAvatar`. Cocokkan versi dengan [workflow](.github/workflows/android.yml). Verifikasi tes benar-benar dijalankan, lint lulus dan satu APK debug universal dapat dibuka di HP. |
| 0B · Isolasi | Mulai dengan GeckoView. Buat dua UUID persisten dan konteks berbeda sebelum navigasi. Pada satu origin HTTPS periksa cookie, localStorage, IndexedDB, Cache Storage, service worker dan izin lokasi. Pastikan perubahan nama, sepuluh kali pindah akun email dan restart mempertahankan pemilik sesi yang masih valid. |
| 0C · Preview | Buka A, pantau B, gulir daftar, lalu kembali ke A tanpa reload selama sesi hidup. Uji fullscreen, pelepasan sesi, Snapshot bertanda waktu dan kondisi tanpa frame. Pastikan sentuhan preview tidak masuk ke halaman dan frame kedaluwarsa tidak tampil. |
| 0D · Hapus dan pulihkan | Uji pembatalan, konfirmasi, penghapusan saat capture, kegagalan dan restart. Periksa pembersihan konteks lama, buat ulang nama A dengan UUID baru, pastikan B utuh. Uji rotasi, offline, pemulihan jaringan, proses mati dan RAM rendah tanpa mengirim ulang formulir. |
| 0E · Evaluasi | Uji Muse.ai, streaming, unggah, unduh, popup dan Back. Uji Google hanya melalui jalur resmi yang diizinkan. Catat dukungan email secara terpisah. Ulangi matriks untuk WebView bila `MULTI_PROFILE` tersedia, pada perangkat dan skenario yang sama. Catat keterbatasan dan keputusan engine. |

**Syarat lanjut.** Tersedia prototipe, laporan CI dan hasil HP per SHA. Gugurkan kandidat yang gagal isolasi. Jika belum ada kandidat yang memenuhi persyaratan isolasi dan penghapusan, dokumentasikan penghambat dan lanjutkan eksperimen. Jangan menyimpulkan dukungan login dari keberhasilan kompilasi.

## Fase 1 · Alur inti

- **1A · Profil.** Implementasikan metadata Room, preferensi DataStore, grup, pencarian, filter, pin, daftar/grid, multi-select dan pemulihan posisi gulir. Ikuti [Profiles](mockups/01-profiles.png).
- **1B · Form.** Ikuti [New profile](mockups/05-create.png) dan PRD bagian 9 untuk buat/edit, Single/Multiple, validasi, contoh rentang dan pembatalan draf. Uji konsistensi avatar setelah restart.
- **1C · Browser.** Ikuti [Browser](mockups/04-browser.png). Tampilkan domain aktual dan identitas profil. Uji perpindahan, tab utama, tab sementara, batas tab, popup, Back dan risiko kehilangan draf.

**Syarat lanjut.** Kelola 50 profil tanpa membuka 50 renderer saat startup. Verifikasi perubahan nama, grup dan avatar mempertahankan konteks. Uji pemulihan serta hapus dan bersihkan data per profil.

## Fase 2 · Pemantauan

- **2A · Kartu dan Monitor.** Hubungkan [Expanded](mockups/02-expanded.png) dengan [Monitor](mockups/03-monitor.png). Uji Focus, Stack, Grid, pertukaran fokus, pause dan pengeluaran anggota tanpa logout. Hitung status seluruh anggota.
- **2B · Retensi.** Uji kapasitas 1 dan 3, pin penuh, timeout 180 detik dengan waktu monoton, tekanan RAM, lock, logout terdeteksi dan batas cache 24 MiB. Sertakan kasus A → B → A dengan callback terlambat di CI.
- **2C · Pengukuran.** Bandingkan 1, 3 dan 5 halaman hidup dengan durasi sama. Catat total memori proses aplikasi dan renderer, konsumsi baterai dan kondisi pengujian.

**Syarat lanjut.** Status Live dan Snapshot sesuai kondisi renderer. Tidak ada frame silang atau akses preview setelah dikunci atau dihapus. Hasil pengukuran mendasari evaluasi kapasitas.

## Fase 3 · Beta publik

- **3A · Desain dan aksesibilitas.** Validasi sistem/terang/gelap, Indonesia/Inggris, Plus Jakarta Sans, hak distribusi aset, ikon, gerak dan token PRD bagian 4. Uji teks besar, TalkBack, kontras, target sentuh minimal 48 dp, inset keyboard, pengurangan gerak serta keadaan kosong dan gagal. Periksa mask launcher dan tema aplikasi yang berlawanan dengan tema sistem.
- **3B · Privasi.** Periksa kunci biometrik, recent apps, backup dan transfer perangkat, izin, penghapusan, pembaruan keamanan engine dan deklarasi privasi pada build aktual. Siapkan signing terpisah tanpa menyimpan kunci di repo, log atau artifact.
- **3C · Performa.** Siapkan pengukuran release terpisah dari workflow debug. Pada perangkat kelas menengah ukur minimal 10 kali, laporkan median dan p95. Pisahkan waktu jaringan dan catat frame lambat saat expand serta fullscreen.

**Evaluasi beta.** Bandingkan dengan target awal dashboard dapat disentuh dalam <1,5 detik dan frame tujuan sesi hangat terlihat dalam <350 ms. Catat penyimpangan beserta tindakan perbaikan. Tidak ada publikasi otomatis.
