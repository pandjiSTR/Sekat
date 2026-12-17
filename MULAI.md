# Prompt implementasi fase 0 di VS Code

Baca AGENTS.md dan PROGRESS.md terlebih dahulu. Lanjutkan pekerjaan fase 0 yang belum selesai sesuai DEVELOPMENT.md dan DECISIONS.md. Gunakan $sekat-browser dan $sekat-session-manager serta semua skill lain yang relevan dengan tugas. Ikuti SETUP.md untuk MCP. Laporkan status koneksi tanpa mencetak kredensial.

Baca PRD.md, .github/workflows/android.yml dan lima mockup. Kerjakan fase 0 saja. Semua build, resolusi dependensi Android, lint dan tes otomatis wajib melalui GitHub Actions pada runner GitHub. Jangan instal, jalankan atau sinkronkan toolchain Android di laptop.

Pertahankan pekerjaan yang ada. Lengkapi manifest parsial tanpa menghapus konfigurasi ikon, gunakan namespace id.sekat.app dan tampilkan SekatLogo() pada header. Buat proyek Android Kotlin Compose langsung sebagai berkas teks di root repo. Sediakan settings.gradle.kts, build.gradle.kts, gradle.properties, modul :app dengan app/build.gradle.kts, manifest, resources, source dan unit test nyata. Gunakan AGP 8.11.1, Gradle 8.13 dari workflow, JDK 17, compileSdk 36, minSdk 29, Kotlin dan plugin Compose yang kompatibel. Konfigurasi repositori Mozilla dan GeckoView stabil dengan versi eksplisit. Pertahankan satu APK universal app/build/outputs/apk/debug/app-debug.apk. Tidak perlu wrapper lokal.

Implementasikan dua profil terpisah, preview hanya-baca, fullscreen dan hapus data per profil. Uji pemetaan konteks, penolakan frame silang dan penghapusan. Buat PHASE0.md untuk matriks PRD bagian 2 termasuk langkah manual pada HP dan perbandingan WebView. Bedakan permintaan hapus dari bukti bahwa pembersihan selesai. Pertahankan cakupan tanpa fitur Rooms. AndroidX Room adalah database metadata sesuai PRD bagian 5. Tunda UI lengkap.

Periksa konsistensi berkas tanpa build lokal. Sebutkan berkas yang perlu di-commit dan cara memicu workflow. Jika run tersedia, baca hasil sesuai SHA dan perbaiki error yang relevan. Jangan klaim build sukses sebelum run hijau. Jangan minta password atau token di chat. Jangan push atau rerun tanpa otorisasi. Perbarui PROGRESS.md sebelum mengakhiri sesi.

Tambahkan dependensi io.coil-kt.coil3:coil-compose versi stabil 3.x yang kompatibel dan dipatok di modul app. Pertahankan ProfileAvatar.kt dan seluruh aset. Gunakan ProfileAvatar pada kedua profil fase 0. Hubungkan AvatarSelector(selectedKey = draftKey, onSelect = { draftKey = it }) ke form buat/edit saat tersedia. Simpan CatAvatar.key, bukan ordinal atau ID resource. Gunakan ProfileAvatar di seluruh tampilan profil. Logo aplikasi tetap SekatLogo.
