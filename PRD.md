# Sekat · PRD v1.4
16 Desember 2026 · Android publik · Spesifikasi untuk prototipe

## 1. Hasil yang diinginkan

Pengguna mengelola 5–50 profil di satu ponsel, mengenali akun yang sedang digunakan, mengecek progres tanpa menyentuh halaman, lalu kembali bekerja tanpa login ulang selama sesi situs masih berlaku. Muse.ai menjadi situs uji utama. Sekat tetap browser umum tanpa registrasi, backend, analitik bawaan, sinkronisasi, atau Rooms.

**Keputusan desain** — Kotlin, Jetpack Compose, Material 3 yang disesuaikan, tab hybrid, preview hanya-baca, tema sistem/terang/gelap dan bahasa Indonesia/Inggris. Utamakan kompatibilitas, isolasi, kelancaran animasi dan efisiensi RAM di atas ukuran APK.

**Belum teruji** — GeckoView kandidat pertama, Android System WebView pembanding. Android 10 sebagai usulan minimum. Isolasi data situs tidak mengubah IP, hardware atau identitas perangkat. Halaman hidup tidak menjamin tugas situs masih berjalan.

## 2. Fase 0 · Buktikan alur dua akun

Bangun prototipe Android kecil dengan dua profil A dan B, dua konteks persisten, pemilih profil, satu preview, tombol layar penuh dan hapus data per profil. Mulai dari GeckoView dengan contextId unik. Untuk pembanding WebView, cek MULTI_PROFILE dan tetapkan profil sebelum navigasi atau konfigurasi lain. Jika tidak tersedia, tampilkan status tidak didukung. Jangan gunakan profil default bersama.

| Uji | Prosedur | Kriteria lulus |
|---|---|---|
| Isolasi | Pada origin HTTPS uji yang sama, tulis nilai A dan B berbeda untuk cookie, localStorage, IndexedDB dan Cache Storage. Uji service worker dan izin lokasi. | Tiap profil hanya melihat nilai, registrasi dan izin sendiri. |
| Email | Login manual ke dua akun uji berbeda. Pindah 10 kali, tutup dan buka aplikasi. | Akun tidak tertukar. Sesi persisten yang masih valid dapat dipakai kembali. |
| Google | Uji jalur resmi situs bila tersedia dan diizinkan. Periksa akun tujuan sesudah kembali. | Sesi masuk ke profil asal. Jika diblokir atau hanya masuk ke browser eksternal, tandai tidak didukung. |
| Situs modern | Kirim permintaan uji, amati streaming, unggah dan unduh berkas contoh, uji popup dan tombol kembali. | Respons tampil, berkas benar, popup tetap di konteks asal dan tab utama utuh. |
| Preview | Buka A, pantau B, gulir dashboard, kembali ke A, lalu paksa sesi A dilepas. | Tidak ada sentuhan ke situs dari preview, tidak reload selama sesi hidup, snapshot bertanda waktu setelah dilepas. |
| Hapus | Hapus A setelah konfirmasi, restart, buat profil dengan nama A lagi. | Data A lama tidak muncul. B tetap utuh. |
| Pemulihan | Putar layar, matikan jaringan, pulihkan, simulasi proses mati dan RAM rendah. | Tidak crash, tidak ada konten silang atau pengiriman formulir ulang otomatis. |

Google membatasi OAuth dalam embedded user-agent. Jangan mengakali pembatasan, menyalin cookie, atau menganggap browser eksternal otomatis mengembalikan sesi. Jika hanya email lolos, catat cakupan email saja untuk evaluasi. Jangan menjanjikan Google sebelum terbukti. Kegagalan isolasi menggugurkan kandidat. Bandingkan kandidat yang lolos pada perangkat dan skenario yang sama. Dokumentasikan versi engine, OS, model, RAM, langkah, hasil dan kendala tanpa data akun. Bedakan belum diuji, gagal dan lulus.

## 3. Lima layar acuan

Gambar tersedia di folder mockups dalam paket. Halaman Muse dan datanya ilustratif. Render situs asli melalui engine. Jangan hardcode hasil percakapan, mengambil isi DOM untuk menebak progres, atau memakai screenshot sebagai UI produksi.

| Acuan | Perilaku wajib |
|---|---|
| [01 · Profiles](mockups/01-profiles.png) | Beranda berupa daftar. Cari nama atau domain, filter grup, pin, ganti daftar/grid. Ketuk baris untuk membuka, chevron untuk preview, tahan untuk multi-select. Menu memuat edit, kunci, bersihkan data dan hapus. Pertahankan posisi gulir saat kembali. |
| [02 · Expanded](mockups/02-expanded.png) | Kartu membuka preview main tab. Gulir tetap milik daftar. Ketuk preview untuk masuk fullscreen. Pin memprioritaskan retensi. Saat tidak ada frame, tampilkan placeholder dan tombol muat. |
| [03 · Monitor](mockups/03-monitor.png) | Tambahkan profil dari multi-select. Focus menampilkan satu kartu besar dan thumbnail. Ketuk thumbnail untuk bertukar fokus, ikon fullscreen untuk masuk. Sediakan Stack dan Grid. Hitung Live dan Snapshot dari seluruh anggota. Pause atau keluarkan tanpa logout. |
| [04 · Browser](mockups/04-browser.png) | Toolbar bawah menampilkan avatar, nama, domain aktual, reload, tab dan menu. Ketuk avatar untuk mencari atau berpindah profil. Satu tab utama dan usulan dua tab sementara per profil. Popup mewarisi konteks pembuka. Jika penuh minta pilih tab untuk ditutup. Back menelusuri riwayat, menutup tab sementara lalu kembali ke layar asal. |
| [05 · New profile](mockups/05-create.png) | Tombol plus membuka bottom sheet Single/Multiple. Nama, avatar, grup, homepage. Mode massal menambah jumlah dan nomor awal. Tampilkan contoh rentang sebelum simpan. Cegah nama kosong, bentrok dalam grup, URL berbahaya dan submit ganda. Buat UUID baru tiap profil tanpa menyalin sesi. |

Navigasi kapsul Profiles / plus / Monitor. Settings melalui roda gigi. Daftar kosong menawarkan buat profil pertama. Monitor kosong menawarkan pilih profil. Pencarian kosong menawarkan reset filter. Tampilkan tindakan coba lagi jika jaringan gagal. Jangan otomatis membuang draf saat berpindah profil tanpa memperingatkan risiko reload.

## 4. Sistem visual dan gerak

Gunakan Plus Jakarta Sans, ikon garis konsisten dan avatar kucing pastel. Gunakan aset dengan izin distribusi. Ukuran judul 28 sp bold, nama 16 sp semibold, isi 14 sp, metadata 12–13 sp. Margin 20 dp, gap 12 dp, padding kartu 16 dp, radius 20 dp, avatar 48 dp, sasaran sentuh minimal 48 dp. Uji teks besar, TalkBack, kontras dan inset keyboard. Status selalu punya teks.

| Token | Terang | Gelap |
|---|---|---|
| Canvas | #F5F5F7 | #0D0D0F |
| Surface | #FFFFFF | #19191C |
| Text | #161618 | #F5F5F7 |
| Accent | #4361EE | #8296FF |

- Tekan tombol 90 ms hingga skala 0,96. Chevron berputar 180° sambil kartu mengembang sekitar 280 ms.
- Saat fullscreen, animasikan frame sementara dari batas kartu ke layar selama 350 ms. Tampilkan renderer yang sama setelah siap. Back membalik transisi. Jangan memperlihatkan frame profil lain.
- Bottom sheet 320 ms, perubahan layout 300 ms, fade 180 ms. Hentikan animasi di luar layar. Ikuti pengaturan pengurangan gerak dan sediakan transisi instan.

## 5. Arsitektur dan privasi

Satu Activity, Compose Navigation, ViewModel dan StateFlow. Room menyimpan Profile, Group, Tab dan MonitorEntry dengan profileId stabil. DataStore untuk preferensi. BrowserEngine mengelola buka, tampilkan, lepaskan, ambil frame dan hapus konteks. SessionManager mengelola kapasitas. UI mengamati state, tidak membuat sesi baru setiap recomposition.

- Pisahkan status sesi, status kunci dan keanggotaan Monitor. Setiap frame bertanda profileId, tabId, generasi sesi dan waktu. Buang hasil asinkron yang sudah kedaluwarsa.
- Adaptive dimulai dari tiga halaman hidup termasuk tab sementara. Prioritaskan fullscreen, pin, preview terlihat, lalu sesi terakhir digunakan. Lepas yang paling lama tidak dipakai setelah sekitar tiga menit atau lebih awal saat RAM menipis. Profil tersimpan tidak memuat halaman saat startup.
- Preview Live hanya saat render aktif. Bila update berhenti, tampilkan Snapshot dan waktu terakhir. Simpan thumbnail di RAM dengan batas awal 24 MiB. Hapus saat dikunci, logout terdeteksi atau data dihapus. Sembunyikan konten sensitif di recent apps.
- Izin per profil dan origin, selalu cek izin OS. Tampilkan domain saat autentikasi. Tolak kesalahan TLS. Hindari pencatatan cookie, token, isi chat dan URL sensitif. Jangan simpan password sendiri. Kecualikan data sesi dari backup.
- Saat menghapus, hentikan sesi dan callback, bersihkan konteks engine dan data lokal. Jika gagal, blokir pembukaan kembali sampai pembersihan berhasil. Jangan pernah memakai ulang UUID. Kunci biometrik melindungi akses aplikasi, bukan sandbox OS independen.

## 6. Urutan rilis dan pengukuran

1. **Eksperimen** — jalankan matriks fase 0. Hasilnya berupa prototipe, laporan dan keputusan engine.
2. **Alur inti** — buat, edit, grup, hapus, cari, multi-create, browser hybrid dan pemulihan. Uji 50 profil tanpa membuat 50 renderer.
3. **Pemantauan** — preview, Monitor, pergantian fokus, snapshot dan hibernasi. Uji 1, 3 dan 5 halaman hidup. Ukur total memori proses aplikasi dan renderer serta konsumsi baterai pada durasi identik.
4. **Beta publik** — validasi dua tema, dua bahasa, kunci, aksesibilitas, animasi dan penghapusan data. Periksa izin dan deklarasi privasi sesuai build aktual.

Target awal build release pada perangkat kelas menengah, ukur minimal 10 kali dan laporkan median serta p95. Dashboard cold start <1,5 detik sampai bisa disentuh. Perpindahan sesi hangat <350 ms sampai frame tujuan terlihat. Catat frame lambat saat expand dan fullscreen. Pisahkan waktu jaringan dari transisi UI. Belum ada hasil benchmark.

## Referensi implementasi

- [GeckoSessionSettings.Builder](https://mozilla.github.io/geckoview/javadoc/mozilla-central/org/mozilla/geckoview/GeckoSessionSettings.Builder.html)
- [AndroidX WebKit](https://developer.android.com/jetpack/androidx/releases/webkit)
- [Google OAuth policies](https://developers.google.com/identity/protocols/oauth2/policies)
- [Compose shared elements](https://developer.android.com/develop/ui/compose/animation/shared-elements)

## 7. Build cloud wajib

Pengembangan lokal hanya untuk menyunting kode dan Git. Semua dependensi build, cache, JDK, Android SDK, Gradle, lint, tes unit dan kompilasi berada di runner GitHub Actions. Ikuti AGENTS.md dan README.md. Fase 0 menghasilkan APK debug dan laporan CI. Build hijau tidak membuktikan login, isolasi pada perangkat atau performa. Catat hasil uji HP per commit. Tidak ada distribusi publik otomatis.

## 8. Identitas Sekat v1.2

Glyph kucing dan jendela dari pemilik menggantikan simbol kepala kucing pada mockup terdahulu. Pertahankan tulisan sekat dan avatar profil. Launcher standar menggunakan glyph hitam di bidang putih dalam kedua tema. Launcher perangkat bisa menerapkan tema ikon tersendiri. Dalam aplikasi gunakan SekatLogo() di samping wordmark dan pada header Profiles serta Monitor. Untuk logo tanpa teks beri contentDescription = "Sekat". Komponen mengikuti warna permukaan tema Compose yang aktif termasuk pilihan manual. Latar tetap transparan. Untuk permukaan berbeda teruskan parameter background dengan warna latar aktual.

Uji pada HP dengan mask bulat dan persegi membulat. Pastikan telinga serta sudut bawah utuh. Ganti tema aplikasi saat tema sistem berlawanan. Periksa logo berubah seketika, avatar tetap berwarna dan launcher standar tetap putih.

## 9. Pilihan avatar

Sepuluh WebP bawaan menggantikan avatar contoh di mockup. Urutan dimulai dari kucing berkacamata lalu astronaut. Form buat dan edit menampilkan pratinjau 96 dp dan deretan horizontal dengan cincin pilihan. Avatar tampil bulat dan tetap berwarna pada semua tema. Simpan avatarKey per UUID profil hanya saat pengguna menyimpan. Batal memulihkan pilihan semula. Izinkan avatar sama untuk beberapa profil. Uji konsistensi setelah restart pada daftar, Monitor, pemilih profil dan browser. Perubahan avatar tidak boleh mengganti konteks browser.
