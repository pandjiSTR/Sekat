# Sekat · Progres pengembangan

- **Pembaruan terakhir** — 17 Desember 2026
- **Tahap saat ini** — Fase 0. Metadata GeckoView memerlukan SDK minor 37.2. Toolchain diperbarui sesuai D10.
- **Langkah berikutnya** — Cocokkan SHA perbaikan di `main` dengan run [Sekat Android](https://github.com/pandjiSTR/sekat/actions/workflows/android.yml). Periksa hasil tes, lint dan APK sesuai [petunjuk pengujian](PHASE0.md).

## Cara memperbarui

Baca dokumen ini pada awal setiap sesi. Setelah bekerja, perbarui ringkasan di atas, checklist terkait, bukti dan hambatan. Tambahkan catatan sesi terbaru di atas riwayat sebelumnya. Gunakan `[x]` hanya untuk hasil yang telah dibuktikan. Biarkan `[ ]` jika masih berjalan, terhambat atau belum diuji. Jelaskan alasannya pada catatan sesi.

## Status dan penghambat

| Area | Kondisi terakhir | Tindak lanjut |
|---|---|---|
| Git | Branch lokal `main` melacak `origin/main` di [pandjiSTR/sekat](https://github.com/pandjiSTR/sekat). Push pertama berhasil. Visibilitas tetap publik. | Cocokkan setiap run dengan SHA. |
| MCP | `context7` global berhasil mengambil dokumentasi. Alat `sekat_context7` dan `sekat_github` tidak muncul di sesi ini. GitHub CLI dapat membaca daftar run. | Gunakan [SETUP.md](SETUP.md) dan periksa sumber resmi bila versi yang diminta tidak terindeks. |
| Android | GeckoView 162 dipertahankan. SDK dan plugin Android diperbarui sesuai D10. | Validasi pada runner GitHub. |
| CI dan HP | Run pertama gagal sebelum APK tersedia. HP belum diuji. | Periksa run untuk commit perbaikan. |
| Engine | GeckoView 162 dipatok untuk eksperimen. Pembersihan lama belum memiliki sinyal selesai. WebView belum diintegrasikan. | Uji D03–D04 dan D07 sesuai matriks. Verifikasi cakupan pembaruan keamanan sebelum memakai data nyata. |

## Checklist

### Persiapan

- [x] Tinjau [PRD](PRD.md), instruksi, workflow, tujuh skill, kode awal dan resource.
- [x] Periksa lima mockup, glyph dan sepuluh avatar secara visual.
- [x] Periksa ketersediaan MCP dan tinjau kandidat toolchain melalui dokumentasi publik.
- [x] Siapkan roadmap, aturan sesi, keputusan teknis, checklist dan [riwayat perubahan](CHANGELOG.md).
- [x] Atur akhir baris salinan skill dan pengecualian Git untuk berkas lokal sensitif.
- [x] Pasang server OAuth `context7`, aturan dan skill di profil Codex pengguna. Periksa pendaftaran server.
- [x] Verifikasi akses dokumentasi Next.js melalui `resolve-library-id` dan `query-docs` di sesi baru.
- [ ] Konfirmasi status login OAuth secara terpisah. Hasil kueri tidak menunjukkan metode autentikasi.

### Fase 0 · Eksperimen

- [x] 0A — Lengkapi berkas proyek, patok versi, pertahankan ikon, logo dan dua avatar. Siapkan unit test dan matriks [PHASE0.md](PHASE0.md).
- [x] 0B — Tulis penyimpanan profil, pemetaan konteks, editor identitas, browser HTTPS dan pemilih profil.
- [x] 0C — Tulis pengelola sesi, preview hasil render, fullscreen tanpa perintah reload, batas cache dan penolakan callback kedaluwarsa.
- [x] 0D — Tulis konfirmasi hapus, pemblokiran UUID persisten, coba ulang dan pembuatan profil pengganti.
- [x] 0E — Hubungkan Muse.ai, popup, navigasi, izin lokasi dan pemilih berkas ke GeckoView.
- [x] 0A — Siapkan Git lokal dan pemeriksaan SHA, laporan JUnit dan satu APK dalam workflow. Pemeriksaan teks saja.
- [x] 0B–0E — Perbarui kode retensi tab pembuka, validitas frame, transfer berkas, pilihan HTML, editor profil pengganti dan matriks uji. Tersedia 16 metode tes JVM.
- [ ] 0A — Catat run GitHub Actions yang sesuai, hasil unit test, lint, APK universal dan hasil membuka APK di HP.
- [ ] 0B — Verifikasi pemetaan UUID dan isolasi semua kategori penyimpanan, service worker serta izin pada origin HTTPS yang sama.
- [ ] 0B — Uji dua akun email, sepuluh pergantian, ganti nama dan restart aplikasi.
- [ ] 0C — Uji preview hanya-baca, gulir, fullscreen, pelepasan sesi, Snapshot dan penolakan frame silang.
- [ ] 0D — Uji penghapusan saat capture, kegagalan dan coba ulang. Catat bukti pembersihan konteks lama secara terpisah.
- [ ] 0D — Buat ulang A dengan UUID baru setelah restart, periksa B tetap utuh dan uji seluruh skenario pemulihan PRD.
- [ ] 0E — Catat hasil Muse.ai, login resmi yang tersedia, streaming, berkas, popup dan Back.
- [ ] 0E — Bandingkan kandidat pada perangkat yang sama, catat yang tidak didukung dan putuskan engine atau dokumentasikan penghambat.

### Fase 1 · Alur inti

- [ ] 1A — Metadata, preferensi, grup, cari, filter, pin, multi-select, daftar/grid dan posisi gulir.
- [ ] 1B — Buat/edit, pembuatan massal, validasi dan avatar konsisten setelah simpan, batal serta restart.
- [ ] 1C — Browser hybrid, identitas aktif, popup, Back, draf dan pemulihan.
- [ ] Verifikasi 50 profil tersimpan tanpa membuat 50 renderer dan tanpa pertukaran konteks.

### Fase 2 · Pemantauan

- [ ] 2A — Kartu expanded, Focus, Stack, Grid, perubahan fokus, pause dan hitungan seluruh anggota.
- [ ] 2B — Tes deterministik kapasitas, pin, timeout, batas cache, callback terlambat, lock dan penghapusan.
- [ ] 2C — Bandingkan RAM total dan konsumsi baterai dengan 1, 3 dan 5 halaman hidup.

### Fase 3 · Beta publik

- [ ] 3A — Verifikasi tema, dua bahasa, gerak, font, aksesibilitas, launcher dan avatar pada HP.
- [ ] 3B — Periksa kunci, recent apps, backup, izin, pembersihan data, keamanan engine, privasi dan signing.
- [ ] 3C — Catat median, p95 dan frame lambat dari pengukuran release sesuai PRD bagian 6.
- [ ] Tinjau kesiapan beta dan dokumentasikan risiko tersisa. Distribusi memerlukan keputusan terpisah.

## Bukti verifikasi

Tambahkan baris per run atau pengujian. Bedakan **belum diuji**, **gagal**, **lulus** dan **tidak didukung**. Catat hasil per skenario di `PHASE0.md` saat tersedia. Jangan menyalin log mentah, kredensial, isi halaman, data akun atau sesi pengguna.

| Tanggal dan tahap | SHA sumber / SHA dibangun | Run CI atau perangkat, OS, RAM dan engine | Hasil dan rujukan |
|---|---|---|---|
| 17 Des 2026 · SDK 37.0 | `46fe61690ebe2ee3bd8285d4f511a7e9e12dee2c` / sama | [49974584162](https://github.com/pandjiSTR/sekat/actions/runs/49974584162), push main | Persiapan SDK lulus. Satu kegagalan metadata AAR tersisa. GeckoView mensyaratkan SDK minor 37.2. Tidak ada artifact. |
| 17 Des 2026 · Persiapan SDK | `a3476b478634c14f9585ece534ee06ee17576cc5` / sama | [49974394198](https://github.com/pandjiSTR/sekat/actions/runs/49974394198), push main | Gagal sebelum Gradle. Runner menggunakan direktori android-37.0 dan sdkmanager tidak ditemukan di PATH. Tidak ada artifact. Workflow diperbaiki untuk mengenali kedua nama direktori dan menggunakan jalur lengkap. |
| 17 Des 2026 · CI pertama | `fa4ce6bb8f3dbfa5452282334d82d2e0bf9c9d4e` / sama | [49973488485](https://github.com/pandjiSTR/sekat/actions/runs/49973488485), push main | Gagal di `:app:checkDebugAarMetadata`. Tujuh ketidakcocokan SDK dan AGP. Tes, lint dan APK belum terbukti. Tidak ada artifact. |
| 17 Des 2026 · Fase 0 | Belum ada SHA | Pemeriksaan teks dan Git | `git status` menunjukkan `main` tanpa commit. `git remote -v` mengarah ke repo tujuan. Daftar berkas, 16 deklarasi tes, konfigurasi Gradle dan jalur artifact ditinjau. [D08](DECISIONS.md) dan [PHASE0.md](PHASE0.md). |
| 17 Des 2026 · Referensi API | Tidak berlaku | Context7 global dan sumber publik | Dokumentasi Compose, Android, GeckoView dan GitHub Actions tersedia. API GeckoView dicocokkan dengan [sumber Firefox 162](https://github.com/mozilla-firefox/firefox/blob/FIREFOX_162_0_RELEASE/mobile/android/geckoview/src/main/java/org/mozilla/geckoview/GeckoSession.java). Context7 tidak mengunci seluruh rujukan ke versi D02. Tidak ada resolusi dependensi lokal. |
| 17 Des 2026 · CI dan HP | Belum ada SHA | Daftar Actions dibaca melalui GitHub CLI selama sesi | 0 run saat diperiksa. Kompilasi, lint, tes, APK, isolasi pada origin sama, login, preview, penghapusan serta tampilan di HP belum diuji. |
| 16 Des 2026 · Akses GitHub | Belum ada SHA | Git dan GitHub CLI | `git ls-remote` berhasil tanpa ref. `gh repo view` mengonfirmasi repo kosong dan izin admin. [Actions](https://github.com/pandjiSTR/sekat/actions) mengembalikan 0 run. Push belum diuji. |
| 16 Des 2026 · Context7 | Tidak berlaku | Kueri MCP global | Lulus untuk [Next.js](https://github.com/vercel/next.js/blob/canary/docs/01-app/01-getting-started/01-installation.mdx) dan [LaunchedEffect](https://developer.android.com/reference/kotlin/androidx/compose/runtime/LaunchedEffect.composable). Context7 mengembalikan dokumentasi Compose terkini karena versi BOM `2025.10.01` tidak terindeks. |
| 16 Des 2026 · Fase 0 | Belum ada SHA | Pemeriksaan teks source, konfigurasi, referensi API dan jalur artifact | [Tes JVM](app/src/test/java/id/sekat/app/browser/SessionManagerTest.kt) dan [matriks HP](PHASE0.md) tersedia. Belum dijalankan. |
| 16 Des 2026 · Context7 | Belum ada SHA | Pemeriksaan konfigurasi Codex di Windows | [Pemasang resmi](https://context7.com/get-started.md) selesai. `codex mcp list` menampilkan `context7` aktif dengan status `not_logged_in`. Alat dokumentasi belum tersedia di sesi ini. CI dan HP belum diuji. |
| 16 Des 2026 · Persiapan | Belum ada SHA | Pemeriksaan teks dan visual | [D01–D06](DECISIONS.md). Rujukan lokal dan urutan tahap ditinjau. CI dan HP belum diuji. |

## Riwayat sesi

| Tanggal | Tahap dan hasil | Bukti atau kendala | Berikutnya |
|---|---|---|---|
| 17 Des 2026 | Push pertama dan perbaikan toolchain diotorisasi | [D09](DECISIONS.md) mempertahankan GeckoView 162. SDK 36 dan AGP 8.11.1 tidak memenuhi metadata AAR. | Verifikasi perbaikan pada SHA baru. |
| 17 Des 2026 | Persiapan push pertama ke main | Tinjau source, Gradle, dependensi, manifest, resource, workflow dan pola kredensial. Tambahkan pengecualian kunci, konfigurasi sensitif dan basis data ke .gitignore. Tidak ada build lokal. | Pantau Actions untuk SHA yang dikirim. |
| 17 Des 2026 | Fase 0 · Peninjauan prototipe awal dan persiapan CI pertama | Git lokal dan origin siap. Metadata kosong buatan sandbox disimpan di dalam `.git` saat repositori kosong dibuat ulang dengan akun Windows. Tidak ada perubahan kepercayaan global. API pembersihan konteks tetap tanpa sinyal selesai. | Commit pertama dan push setelah otorisasi. Cocokkan SHA sebelum mencatat hasil CI atau HP. |
| 16 Des 2026 | Akses baca ke repo tujuan `pandjiSTR/sekat` terverifikasi | Git lokal belum diinisialisasi. Tidak ada push, run CI atau uji HP. | Siapkan Git lokal dan remote untuk commit pertama |
| 16 Des 2026 | Akses dokumentasi melalui `context7` global terverifikasi | Kedua alat berhasil untuk Next.js dan Jetpack Compose. CI dan HP belum diuji. | Validasi CI pertama setelah diotorisasi |
| 16 Des 2026 | Fase 0 · Source prototipe GeckoView dan 12 tes unit ditulis | [D02 dan D07](DECISIONS.md). Kedua MCP proyek belum tersedia. Belum ada push, run atau pengujian HP. | Validasi CI pertama pada SHA yang sesuai |
| 16 Des 2026 | [SETUP.md](SETUP.md) diperbaiki agar login langsung dari ekstensi VS Code | [Panduan OpenAI](https://developers.openai.com/codex/mcp/#configure-in-the-ide-extension) dan teks ekstensi mengonfirmasi tombol Authenticate. Login dan akses dokumentasi belum terverifikasi. | Pilih Authenticate pada server `context7` dan periksa di sesi baru |
| 16 Des 2026 | Context7 dipasang secara global untuk Codex, panduan OAuth ditambahkan ke [SETUP.md](SETUP.md) | Kedua server MCP proyek tetap terdaftar. Belum ada akses dokumentasi yang terverifikasi. | Login melalui browser, buka ulang VS Code dan verifikasi di sesi baru |
| 16 Des 2026 | Persiapan dokumentasi dan konfigurasi selesai | [Perubahan](CHANGELOG.md). MCP belum tersedia. Tidak ada perubahan aplikasi. | 0A ketika implementasi diminta |
| 16 Des 2026 | Audit awal spesifikasi, kode, mockup, aset, skill dan workflow | Proyek masih berupa starter kit. Pilihan engine terbuka. | Susun roadmap dan aturan sesi |
