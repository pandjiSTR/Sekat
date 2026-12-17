# Sekat · Riwayat perubahan

Catat perubahan bermakna menurut tanggal, terbaru di atas. Gunakan bagian **Belum dirilis** sampai ada rilis aktual. Saat merilis, pindahkan entri terkait ke versi dan tanggal rilis. Catat pekerjaan berjalan di [PROGRESS.md](PROGRESS.md) dan alasan teknis di [DECISIONS.md](DECISIONS.md).

## Belum dirilis

### 17 Desember 2026 · Perbaikan build pertama

- Perbaiki deteksi SDK pada runner. Sesuaikan versi minor ke 37.2, AGP 9.4.0, Gradle 9.6.0, Kotlin dan Compose Compiler 2.5.0 serta KSP 2.3.16 setelah CI memperlihatkan persyaratan minor GeckoView.
- Selaraskan compileSdk 37, AGP 9.2.1, Gradle 9.4.1 dan Build Tools 36.0.0 dengan metadata AAR GeckoView 162 dan AndroidX. Gunakan Kotlin bawaan AGP dengan Compose Compiler 2.4.21 dan KSP 2.3.15. Versi minimum Android tetap 10.

### 17 Desember 2026 · Fase 0 sebelum CI

- Perluas pengecualian Git untuk kunci, konfigurasi kredensial dan data sesi lokal sebelum push pertama.
- Tambahkan pilihan formulir HTML, petunjuk login di situs resmi, keterangan kegagalan koneksi aman dan editor avatar untuk profil pengganti.
- Batasi popup ke tab dan origin pembuka, pertahankan tab induk ketika popup aktif, dan kedaluwarsakan status Live menurut usia frame.
- Perketat pengaturan HTTPS dan logging Gecko. Periksa izin lokasi Android dan izin situs secara terpisah. Gunakan kembali Activity peluncur dan tunggu penyalinan berkas profil berhenti sebelum menghapus cache.
- Tambahkan empat tes JVM untuk popup dan usia frame. Workflow mencatat kedua SHA Git, memeriksa hasil 16 tes serta jumlah APK, dan menghitung SHA-256 APK.
- Perluas [matriks pengujian](PHASE0.md). Belum ada hasil kompilasi, CI atau HP.

### 16 Desember 2026 · Fase 0 siap untuk CI pertama

#### Ditambahkan

- Proyek Gradle Kotlin DSL, modul Android `:app`, tema terang/gelap, Activity Compose, pembatasan backup dan proteksi recent apps.
- Dua profil Room, editor nama dan avatar bawaan, runtime GeckoView per proses dan konteks persisten per UUID.
- Navigasi HTTPS, perpindahan profil, popup, pemilih dokumen, unduhan, perizinan lokasi dan halaman Muse.ai asli.
- Preview hanya-baca, penggunaan ulang sesi fullscreen, cache RAM, pin, pelepasan sesi dan antrean penghapusan per profil.
- Dua belas tes unit JVM dan [matriks pengujian fase 0](PHASE0.md). Hasil CI, login, isolasi dan penghapusan pada perangkat masih belum diuji.

#### Diubah

- Manifest dilengkapi dengan mempertahankan ikon launcher. Workflow debug dan aset asli tetap utuh.

### 16 Desember 2026 · Context7

- [Panduan Codex](SETUP.md) menjelaskan cara masuk dan memeriksa Context7 global melalui OAuth. Konfigurasi MCP proyek tetap sama.

### 16 Desember 2026 · Persiapan pengembangan

#### Ditambahkan

- [Roadmap](DEVELOPMENT.md) fase 0–3, pemetaan tujuh skill dan kriteria penerimaan.
- [Checklist](PROGRESS.md) per fase, bukti per commit, penghambat dan catatan sesi.
- [Catatan keputusan](DECISIONS.md) tentang lingkungan build, kandidat dependensi, isolasi, penghapusan, retensi dan identitas visual.
- [Aturan Git](.gitattributes) untuk menjaga akhir baris LF pada salinan skill agar checksum stabil setelah checkout di Windows.

#### Diubah

- [AGENTS.md](AGENTS.md) mewajibkan pembacaan dan pembaruan progres pada setiap sesi pengembangan.
- [README.md](README.md), [SETUP.md](SETUP.md) dan [MULAI.md](MULAI.md) menyelaraskan alur mulai, status MCP, pelacakan SHA dan batas fase 0.
- [.gitignore](.gitignore) mengecualikan berkas kunci PKCS#12, heap dump dan log lokal.

PRD v1.4, source code, manifest, desain, aset, salinan skill, konfigurasi MCP dan workflow Android tetap utuh. Belum ada rilis aplikasi.
