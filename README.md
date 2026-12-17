# Sekat · Browser Android multiprofil

Mulai setiap sesi dengan [AGENTS.md](AGENTS.md) dan [PROGRESS.md](PROGRESS.md). [PRD.md](PRD.md) menjadi acuan produk, desain, privasi dan pengujian. Gunakan [SETUP.md](SETUP.md) untuk tujuh skill dan dua koneksi MCP opsional.

| Dokumen | Kapan digunakan |
|---|---|
| [DEVELOPMENT.md](DEVELOPMENT.md) | Menentukan urutan kerja, skill dan syarat selesai per fase |
| [PROGRESS.md](PROGRESS.md) | Membaca dan memperbarui checklist, bukti serta langkah berikutnya |
| [DECISIONS.md](DECISIONS.md) | Memeriksa alasan keputusan, kandidat versi dan pertanyaan terbuka |
| [CHANGELOG.md](CHANGELOG.md) | Meninjau riwayat perubahan proyek |

## Build melalui GitHub Actions

Source eksperimen GeckoView tersedia. Ikuti [PHASE0.md](PHASE0.md) untuk build pertama dan matriks pengujian dua profil. Periksa [PROGRESS.md](PROGRESS.md) untuk bukti terbaru.

Seluruh kompilasi, resolusi dependensi Android, lint dan tes otomatis berjalan hanya pada runner GitHub. Laptop digunakan untuk pemeriksaan teks, penyuntingan dan Git. Uji manual di HP memakai APK dari run yang sesuai.

1. Ekstrak isi paket ke root folder proyek. Buka folder di VS Code. Pastikan .github/workflows/android.yml ikut terekstrak.
2. Gunakan [MULAI.md](MULAI.md) saat memulai implementasi fase 0. Sebelum push pertama, pastikan proyek Android lengkap. [Workflow](.github/workflows/android.yml) memeriksa keberadaan `settings.gradle.kts` dan `app/build.gradle.kts` sebelum menjalankan Gradle.
3. Di Source Control, periksa perubahan, commit dan gunakan Publish to GitHub untuk repo baru atau Push untuk repo yang sudah terhubung. Pilih repo privat selama eksperimen bila diinginkan. Jangan unggah ZIP sebagai pengganti isi folder.
4. Push kode ke main/master atau buka pull request. Untuk menjalankan manual, pastikan workflow ada di branch default dan Actions aktif. Buka GitHub → Actions → Sekat Android → Run workflow. Perubahan Markdown dan mockup saja tidak memicu build otomatis.
5. Setelah run hijau, cocokkan SHA dan catat tautan run di PROGRESS.md. Buka ringkasan run → Artifacts → Sekat-debug.apk dari HP yang login ke GitHub. Artefak disimpan tujuh hari. Gunakan hanya APK dari commit tepercaya milik sendiri. Tes login dan isolasi dilakukan di HP.
6. Jika gagal, buka job debug dan berikan error pertama serta bagian Caused by yang sudah dibersihkan dari data sensitif ke Codex. Laporan Sekat-reports tersedia jika Gradle sempat membuat laporan. Push perbaikan untuk mengulang.

## Batasan

Runner baru dapat membuat kunci debug berbeda. Android bisa menolak pembaruan di atas APK sebelumnya. Gunakan akun uji dan lakukan tes persistensi pada build yang sama. Menghapus instalasi menghapus data lokal. Siapkan signing stabil terpisah sebelum distribusi beta. Workflow ini tidak memublikasikan aplikasi ke Play Store dan tidak memerlukan kunci produksi.

Periksa pemakaian menit dan penyimpanan Actions di pengaturan billing GitHub. Run lama pada branch atau PR yang sama dibatalkan ketika run baru dimulai.
Paket v1.4 menyertakan 10 pilihan avatar dan komponen Compose. Integrasi form dan penyimpanan mengikuti PRD bagian 9.
