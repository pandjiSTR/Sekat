# Sekat · Keputusan teknis

[PRD.md](PRD.md) tetap menjadi acuan produk. **Ditetapkan** berarti keputusan berlaku untuk perencanaan. **Kandidat** memerlukan validasi. **Terbuka** berarti keputusan belum diambil. Bukti implementasi dan hasil pengujian dicatat di [PROGRESS.md](PROGRESS.md).

## D01 · Lingkungan pengembangan

**Ditetapkan · 16 Desember 2026 · Semua fase**

Pertahankan [Sekat Android](.github/workflows/android.yml) sebagai workflow debug. Runner GitHub menyediakan Gradle langsung. Semua kompilasi, resolusi dependensi Android, lint dan tes otomatis hanya di GitHub Actions. Pemeriksaan teks dan Git dapat dilakukan di laptop. HP dipakai untuk uji manual APK dari SHA yang sesuai.

Gunakan `sekat_github` untuk membaca Actions dan PR. Pada PR, catat SHA sumber dan SHA merge yang benar-benar dibangun jika berbeda, sesuai [semantik event GitHub](https://docs.github.com/en/actions/reference/workflows-and-actions/events-that-trigger-workflows#pull_request). Hasil run lama tidak membuktikan commit baru. Pertahankan satu APK universal di `app/build/outputs/apk/debug/app-debug.apk`.

## D02 · Versi untuk eksperimen

**Versi percobaan pertama · 16 Desember 2026 · 0A · Toolchain digantikan oleh D09**

| Komponen | Acuan dan alasan |
|---|---|
| Toolchain | Pertahankan AGP 8.11.1, Gradle 8.13, JDK 17, compileSdk 36 dan Build Tools 35.0.0 sesuai [matriks AGP 8.11](https://developer.android.com/build/releases/agp-8-11-0-release-notes). Selaraskan perubahan dengan workflow dalam commit yang sama. |
| Android | minSdk 29 dan targetSdk 36 untuk eksperimen. Android 10 tetap usulan minimum produk. |
| Kotlin dan Compose Compiler | 2.2.21 untuk keduanya. Rentang [dukungan Kotlin](https://kotlinlang.org/docs/gradle-configure-project.html) mencakup toolchain ini. [Plugin Compose](https://developer.android.com/develop/ui/compose/compiler) mengikuti Kotlin. |
| UI | Compose BOM 2025.10.01, Activity Compose 1.10.1, Material Icons Core 1.7.8 dan Lifecycle 2.9.4. Lihat [pemetaan BOM](https://developer.android.com/develop/ui/compose/bom/bom-mapping). |
| Avatar | `io.coil-kt.coil3:coil-compose:3.3.0` memakai Kotlin 2.2.0 dan AGP 8.11.1 di [konfigurasi upstream](https://github.com/coil-kt/coil/blob/3.3.0/gradle/libs.versions.toml). |
| Metadata | [Room 2.8.4](https://developer.android.com/jetpack/androidx/releases/room#2.8.4) dengan [KSP 2.2.21-2.0.4](https://github.com/google/ksp/releases/tag/2.2.21-2.0.4) untuk identitas dan antrean penghapusan sejak fase 0. |
| Engine | [GeckoView 162.0.20261204170453](https://mvnrepository.com/artifact/org.mozilla.geckoview/geckoview/162.0.20261204170453) dari repositori Mozilla untuk eksperimen. Pembanding [AndroidX WebKit](https://developer.android.com/jetpack/androidx/releases/webkit) masih direncanakan. |

Penguncian versi ada di [root](build.gradle.kts) dan [modul app](app/build.gradle.kts). Context7 belum tersedia. Deklarasi API diperiksa melalui sumber publik termasuk [GeckoSession rilis 162](https://github.com/mozilla-firefox/firefox/blob/FIREFOX_162_0_RELEASE/mobile/android/geckoview/src/main/java/org/mozilla/geckoview/GeckoSession.java). Resolusi transitif dan build belum diuji. Tinjau pembaruan keamanan termasuk [MFSA 2026-142](https://www.mozilla.org/en-US/security/advisories/mfsa2026-142/) sebelum mengandalkan engine untuk data nyata. Cakupan patch itu pada artefak Android ini belum terverifikasi.

## D03 · Pemisahan profil dan pemilihan engine

**Ditetapkan untuk eksperimen · Pilihan akhir terbuka · 16 Desember 2026 · 0B–0E**

Gunakan satu pemilik runtime per proses. Turunkan konteks persisten dari UUID profil sebelum navigasi pertama. Setiap tab dan popup memiliki profil pemilik. Batalkan popup yang asalnya tidak diketahui. Uji [GeckoView contextId](https://mozilla.github.io/geckoview/javadoc/mozilla-central/org/mozilla/geckoview/GeckoSessionSettings.Builder.html) terlebih dahulu. Cocokkan dokumentasi pengembangan Mozilla dengan rilis yang dipatok.

Untuk WebView, cek `MULTI_PROFILE` lalu panggil [setProfile](https://developer.android.com/reference/androidx/webkit/WebViewCompat) segera setelah konstruksi, sebelum konfigurasi lain. Bila tidak tersedia, tandai tidak didukung. Jangan gunakan profil default bersama.

Pilih engine berdasarkan matriks PRD bagian 2. Isolasi data situs tidak mengubah identitas perangkat atau IP. Hormati [kebijakan Google OAuth](https://developers.google.com/identity/protocols/oauth2/policies). Jangan menyalin cookie dari browser eksternal. Periksa izin per profil dan origin serta izin OS saat digunakan. Tolak kesalahan TLS.

## D04 · Penghapusan yang dapat dipulihkan

**Kebijakan ditetapkan · Bukti penyelesaian terbuka · 16 Desember 2026 · 0D**

Setelah konfirmasi, simpan status penghapusan tertunda secara persisten dan blokir akses. Batalkan callback, buang frame dan tutup semua sesi konteks. Bersihkan hanya konteks sasaran dan data lokal terkait. Hapus metadata setelah berhasil. Jika gagal atau belum dapat dikonfirmasi, pertahankan blokir dan coba ulang secara aman setelah restart. Jangan memakai ulang UUID atau membersihkan semua profil.

Pada [sumber GeckoView rilis Firefox 162](https://github.com/mozilla-firefox/firefox/blob/FIREFOX_162_0_RELEASE/mobile/android/geckoview/src/main/java/org/mozilla/geckoview/StorageController.java#L139-L154), `clearDataForSessionContext` mengirim permintaan dan mengembalikan `void`. [ProfileStore.deleteProfile](https://developer.android.com/reference/androidx/webkit/ProfileStore) juga dapat menyelesaikan sebagian pekerjaan disk secara asinkron.

Catat terpisah bukti permintaan, bukti pembersihan konteks lama, dan hasil uji A baru serta B. UUID baru dapat menyembunyikan data lama yang masih tersimpan. Jika API rilis terpilih tidak cukup untuk membuktikan pembersihan, laporkan keterbatasannya sebelum memilih engine.

## D05 · Kepemilikan sesi dan data

**Ditetapkan · 16 Desember 2026 · Fase 0–2**

Satu Activity, Compose Navigation, ViewModel dan StateFlow menangani UI. BrowserEngine mengelola operasi browser. SessionManager mengatur kapasitas terpisah dari siklus hidup kartu Compose. AndroidX Room menyimpan metadata Profile, Group, Tab dan MonitorEntry. DataStore menyimpan preferensi. Fitur Rooms berada di luar cakupan produk.

Mulai dengan tiga halaman hidup termasuk tab sementara. Prioritaskan fullscreen, pin, preview terlihat, lalu sesi terakhir digunakan. Lepas standby setelah sekitar 180 detik atau lebih awal bila RAM menipis. Pisahkan kunci, keanggotaan Monitor dan status sesi.

Periksa `profileId`, `tabId`, generasi, waktu dan hak akses saat memublikasikan frame. Tampilkan Live selama render aktif. Jika berhenti, gunakan Snapshot bertanda waktu atau placeholder. Cache thumbnail hanya di RAM dengan batas awal 24 MiB. Buang saat dikunci, logout terdeteksi atau data dihapus. Jangan menebak progres dari DOM.

## D06 · Identitas visual

**Ditetapkan · 16 Desember 2026 · Semua fase**

Mockup memandu tata letak dan interaksi. Ikuti PRD bagian 8–9 untuk identitas terbaru. Pertahankan `icon`, `roundIcon`, glyph kucing dan jendela, wordmark serta sepuluh WebP. Gunakan [SekatLogo](app/src/main/java/id/sekat/app/ui/SekatLogo.kt) untuk aplikasi dan [ProfileAvatar](app/src/main/java/id/sekat/app/ui/ProfileAvatar.kt) di semua tampilan profil. Simpan `CatAvatar.key` hanya saat pengguna menyimpan draf. Mengedit nama atau avatar mempertahankan UUID dan konteks.

## D07 · Batas prototipe pertama

**Ditetapkan untuk uji CI · 16 Desember 2026 · Fase 0**

- Dua slot Room menyimpan nama, key avatar dan UUID. Tab utama menggunakan UUID sebagai konteks persisten. Popup baru memakai konteks pembuka. GeckoView mengelola penyimpanan situs. Setelah proses mati, buka kembali beranda pada konteks yang sama tanpa menyalin cookie, riwayat, URL atau formulir ke Room.
- Dua keadaan UI Compose dan BackHandler cukup untuk percobaan ini. Navigasi Compose antarlayar produk, grup, Monitor dan preferensi DataStore mengikuti fase selanjutnya. Peralihan preview ke fullscreen memakai sesi yang sama dan mengganti view secara instan agar frame lintas profil tidak ikut transisi.
- Preview memakai frame dari `capturePixels()` dengan lapisan piksel hanya-baca. Interval percobaan 900 ms pada preview dan 2.200 ms saat fullscreen untuk Snapshot. Batasi satu permintaan berjalan per view dan periksa tiket serta dokumen saat hasil tiba. Validasi Live, RAM, perubahan ukuran dan dampak FLAG_SECURE di HP.
- Unggahan memakai pemilih dokumen sistem. Salinan sementara di cache privat dipisah per UUID dan dibersihkan saat membuka aplikasi serta saat penghapusan. Unduhan memerlukan pemilihan tujuan oleh pengguna. Hanya permintaan lokasi origin aktif yang dapat meminta izin OS.
- Sesudah permintaan penghapusan terkirim, pengguna dapat membuat profil baru di slot yang sama. UUID lama tetap tercatat sebagai tertunda dan dicoba ulang ketika aplikasi dibuka. Ketiadaan sinyal selesai di D04 tetap menjadi penghambat keputusan akhir.

## D08 · Validitas sesi dan bukti CI

**Ditetapkan untuk eksperimen · 17 Desember 2026 · 0A–0E**

- Pertahankan versi D02 dan satu Activity peluncur dengan [singleTask](https://developer.android.com/guide/topics/manifest/activity-element#lmode). Hindari dua pemilik sesi yang dapat bersaing saat menghapus profil. Browser tetap mengabaikan payload intent luar.
- Terapkan HTTPS-only juga pada [runtime GeckoView](https://github.com/mozilla-firefox/firefox/blob/FIREFOX_162_0_RELEASE/mobile/android/geckoview/src/main/java/org/mozilla/geckoview/GeckoRuntimeSettings.java). Nonaktifkan debug logging Gecko, keluaran konsol dan remote debugging. Periksa log engine di HP sebelum menggunakan data nyata.
- Berikan izin satu kali untuk popup dari gestur pada origin aktif. Batalkan ketika dokumen atau profil berubah. Pertahankan pembuka selama tab anak ada pada kondisi RAM normal. Saat penuh, minta pengguna memilih tab. Lihat [SessionManager](app/src/main/java/id/sekat/app/browser/SessionManager.kt).
- Status Live memerlukan frame tab utama pada generasi aktif, sinyal render dan usia kurang dari tiga detik menurut jam monoton. Waktu kalender hanya untuk menampilkan waktu Snapshot. Perubahan status render membatalkan capture yang masih berjalan tanpa membatalkan pemilih berkas untuk dokumen yang sama.
- Batalkan transfer profil terkait dan tunggu pekerjaan I/O berhenti sebelum membersihkan cache unggahannya. Pertahankan antrean D04. Form pengganti dapat memakai nama dan avatar lama, tetapi seluruh sesi dimulai dari UUID baru.
- Catat SHA sumber, SHA checkout dan hash APK di [workflow](.github/workflows/android.yml). Periksa hasil JUnit secara eksplisit agar job gagal bila suite hilang, kurang dari 16 tes, ada tes dilewati, atau ada kegagalan. Periksa [matriks HP](PHASE0.md) terpisah.

## D09 · Toolchain untuk GeckoView 162

**Disetujui · 17 Desember 2026 · 0A**

[Run pertama](https://github.com/pandjiSTR/sekat/actions/runs/49973488485) gagal pada metadata AAR. GeckoView 162 memerlukan compileSdk 37. Core dan Core KTX 1.19.1 serta Lifecycle Runtime Compose 2.11.0 yang terpilih secara transitif juga memerlukan AGP minimal 9.1. Versi pada D02 adalah deklarasi langsung, bukan jaminan versi transitif.

Pertahankan engine, JDK 17, minSdk 29 dan targetSdk 36. Gunakan [AGP 9.2.1, Gradle 9.4.1 dan Build Tools 36.0.0](https://developer.android.com/build/releases/agp-9-2-0-release-notes) bersama compileSdk 37. Pakai [Kotlin bawaan AGP](https://developer.android.com/build/migrate-to-built-in-kotlin) dengan [KGP](https://kotlinlang.org/docs/gradle-configure-project.html) dan Compose Compiler 2.4.21, serta [KSP 2.3.15](https://github.com/google/ksp/releases/tag/2.3.15). Validasi melalui CI pada SHA baru.

## D10 · SDK minor 37.2 menggantikan D09

**17 Desember 2026 · 0A** — [Run 49974584162](https://github.com/pandjiSTR/sekat/actions/runs/49974584162) dengan AGP 9.2.1 memperlihatkan syarat minor GeckoView 162 yang tidak terlihat pada AGP 8.11.1. Gunakan [SDK 37.2](https://developer.android.com/blog/posts/android-17-qpr-2-is-live-in-aosp), [AGP minimal 9.4.0](https://developer.android.com/build/releases/about-agp), [Gradle 9.6.0](https://developer.android.com/build/releases/agp-9-4-0-release-notes), [Kotlin dan Compose Compiler 2.5.0](https://kotlinlang.org/docs/gradle-configure-project.html) dan [KSP 2.3.16](https://github.com/google/ksp/releases/tag/2.3.16) untuk perbaikan dependensi task Kotlin bawaan. JDK, Build Tools, minSdk, targetSdk dan GeckoView tetap.

## Memperbarui catatan

Tambahkan entri bernomor dengan tanggal, tahap, status, alasan, dampak dan tautan bukti. Bila keputusan berubah, tandai entri sebelumnya sebagai digantikan dan tautkan keputusan baru. Pertahankan riwayatnya.
