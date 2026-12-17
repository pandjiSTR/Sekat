# Sekat · Pengujian fase 0

**Status 17 Desember 2026 — CI pertama gagal saat pemeriksaan metadata AAR.** Perubahan toolchain dicatat di [D09](DECISIONS.md). Belum ada keputusan akhir engine. Gunakan akun uji dan berkas sintetis sampai isolasi terverifikasi.

## Build pertama

1. Git lokal memakai `main` dan `origin` mengarah ke [pandjiSTR/sekat](https://github.com/pandjiSTR/sekat). Periksa perubahan dan sertakan `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`, seluruh `app/src/`, [workflow](.github/workflows/android.yml) dan dokumen proyek dalam commit pertama. Sertakan juga `.gitignore`, `.gitattributes`, `.agents/skills/`, `SKILLS.lock.json`, konfigurasi MCP tanpa rahasia dan `mockups/`. Jangan sertakan kunci, log, sesi, APK atau data pengguna.
2. Setelah diotorisasi, push ke `main` atau `master`, atau buka PR. Alternatifnya jalankan **Actions → Sekat Android → Run workflow** setelah workflow tersedia di branch default. Perubahan Markdown saja tidak memicu build.
3. Catat SHA target dan tautan run. Untuk PR, bedakan SHA kepala PR dari SHA merge yang di-checkout. Periksa job `debug` untuk resolusi, kompilasi, `:app:testDebugUnitTest`, `:app:lintDebug` dan `:app:assembleDebug`. Seluruh proses ini hanya di runner GitHub. Periksa jumlah tes di laporan. Status tanpa tes yang dijalankan belum cukup.
4. Ringkasan run mencatat SHA sumber dan checkout. Setelah Gradle berhasil, workflow memeriksa XML JUnit untuk minimal 16 tes yang seluruhnya lulus tanpa dilewati, memeriksa satu APK debug dan mencatat SHA-256 berkasnya. Hasil yang diharapkan berupa satu APK universal `app/build/outputs/apk/debug/app-debug.apk` dengan nama artifact `Sekat-debug.apk` dan laporan `Sekat-reports` jika tersedia. Retensi tujuh hari. Bila gagal, catat kegagalan pertama yang relevan dan penyebab yang sudah disamarkan. Verifikasi perbaikan pada SHA baru.
5. Uji manual pada HP memakai APK tepercaya dari run yang dicatat. Uji persistensi pada instalasi yang sama. Menghapus aplikasi menghapus data dan kunci debug bisa berubah antar-run.

| Bukti | Hasil saat ini |
|---|---|
| SHA sumber / SHA dibangun / run pertama | `fa4ce6bb8f3dbfa5452282334d82d2e0bf9c9d4e` / sama / [49973488485](https://github.com/pandjiSTR/sekat/actions/runs/49973488485) |
| Resolusi, kompilasi, lint dan APK | Metadata AAR gagal. Kompilasi dan lint belum terbukti. Tidak ada APK. |
| [16 tes logika JVM](app/src/test/java/id/sekat/app/browser/SessionManagerTest.kt) | Belum diuji |
| Perangkat, Android, RAM, versi engine dan tanggal | Belum tersedia |

Tes JVM mencakup pemetaan UUID, penggunaan ulang sesi, pin, kapasitas 1 dan 3, LRU, timeout, tekanan RAM, 50 profil, callback A → B → A, pemblokiran saat capture, UUID pengganti, batas cache, masa berlaku Live, pemilik popup, retensi tab pembuka dan validasi origin. Pengujian ini tidak membuka GeckoView, memeriksa database pada HP atau membuktikan isolasi situs.

## Cara memakai prototipe

- Ketuk kartu **Profil A** atau **Profil B** untuk membuka Muse.ai. Ketuk domain di toolbar bawah untuk membuka alamat HTTPS pengujian. Domain berasal dari navigasi aktual. Gunakan tombol mundur, maju, muat ulang dan tutup untuk kembali ke daftar.
- Ketuk identitas di toolbar untuk berpindah profil. Menu **Tab** menampilkan sesi yang masih ditahan. Popup dengan asal dan gestur yang valid menggunakan konteks pembuka. Saat penuh, tutup satu tab lalu ulangi tindakan.
- Ketuk panah kartu untuk menampilkan satu preview tab utama. Ketuk preview atau **Layar penuh** untuk mengambil alih sesi. **Lepas sesi** menutup renderer. Snapshot terakhir hanya tersedia bila frame pernah berhasil diambil dan masih tersimpan di RAM.
- Gunakan **Edit profil** untuk menguji nama dan avatar. **Pin sesi** memberi prioritas retensi. **Hapus data profil** membutuhkan konfirmasi.
- Login dilakukan di halaman [Muse.ai](https://muse.ai/) asli. Halaman publik menampilkan metode email atau nomor ponsel saat diperiksa. Gunakan email uji bila tersedia dan catat metode lain secara terpisah. Jika penyedia membatasi login tertanam, catat batas tersebut. Jangan mengakali pembatasan, menyalin cookie atau mengirim kredensial ke pengembang.

## Matriks manual per SHA

Salin tabel untuk setiap kombinasi SHA, perangkat dan engine. Rekam model, versi OS, RAM, versi engine, waktu, langkah yang berbeda, hasil dan kendala. Gunakan **lulus**, **gagal**, **belum diuji** atau **tidak didukung**. Simpan hanya hasil komparasi tanpa isi cookie, data akun, token, URL sensitif, percakapan atau screenshot pengguna.

Gunakan satu origin HTTPS uji yang dikuasai tim dan mendukung penulisan, pembacaan serta penghapusan data uji. Gunakan skema, host dan port yang sama pada kedua profil. Hasil yang tidak dapat diamati tetap belum diuji.

| Skenario | Langkah dan kriteria lulus | GeckoView | WebView |
|---|---|---|---|
| Startup | Buka aplikasi. Periksa logo, dua avatar, tampilan daftar, belum ada tab yang dimuat otomatis. | Belum diuji | Belum diuji |
| Cookie dan localStorage | Tulis penanda berbeda pada A dan B. Baca bergantian, muat ulang dan restart. Masing-masing hanya melihat miliknya. | Belum diuji | Belum diuji |
| IndexedDB dan Cache Storage | Ulangi dengan nama basis data dan kunci cache sama. Perubahan A tidak mengubah B. | Belum diuji | Belum diuji |
| Service worker | Daftarkan pada lingkup yang sama dengan status berbeda. Lepas registrasi A. Pastikan B utuh. | Belum diuji | Belum diuji |
| Lokasi | Izinkan A, tolak B pada origin sama. Ulangi setelah izin OS dicabut, dengan lokasi perkiraan dan presisi jika diminta. Izin Android diperiksa terpisah. Persetujuan situs A tidak berlaku di B. | Belum diuji | Belum diuji |
| Email Muse.ai | Masuk dua akun uji, pindah 10 kali, tutup dan buka ulang aplikasi. Periksa akun yang dituju dan sesi persisten yang masih berlaku. | Belum diuji | Belum diuji |
| Google | Uji hanya bila ditawarkan dan diizinkan. Pastikan sesi kembali ke profil asal. Bila diblokir atau hanya berhasil di browser eksternal, catat tidak didukung. | Belum diuji | Belum diuji |
| Streaming dan berkas | Kirim permintaan uji, amati respons bertahap, unggah dan unduh contoh. Periksa isi berkas, pembatalan pemilih dan pemilik permintaan. | Belum diuji | Belum diuji |
| Formulir dan pemilih | Pilih satu dan beberapa opsi HTML. Putar HP saat memilih dokumen. Batalkan, lalu ulangi. Pastikan hanya dokumen dan tab asal menerima hasilnya. | Belum diuji | Belum diuji |
| TLS dan skema | Gunakan origin uji dengan sertifikat tidak valid. Pastikan koneksi gagal tanpa opsi melewati peringatan. Tolak URL HTTP serta intent eksternal. | Belum diuji | Belum diuji |
| Popup dan navigasi | Buka tautan HTTPS lewat gestur, verifikasi identitas, riwayat, Back, tutup popup dan batas tab. Tab utama tetap utuh. | Belum diuji | Belum diuji |
| Retensi popup | Biarkan popup aktif lebih dari 180 detik tanpa tekanan RAM. Tutup dan periksa draf tab pembuka. Ulangi dengan tiga tab lalu coba popup keempat. Harus ada pilihan tutup tab. | Belum diuji | Belum diuji |
| Preview dan fullscreen | Buka A, kembali ke daftar, pantau B, gulir lalu buka A. Periksa draf dan posisi halaman. Tidak ada klik situs dari preview atau reload saat sesi hidup. | Belum diuji | Belum diuji |
| Frame terlambat | Beralih cepat A → B → A. Tunggu frame lalu lepas sesi A. Periksa waktu Snapshot dan tidak ada frame silang. | Belum diuji | Belum diuji |
| Edit identitas | Batal dan simpan perubahan nama serta avatar. Periksa daftar, browser dan pemilih setelah restart tanpa pergantian akun. | Belum diuji | Belum diuji |
| Hapus A | Batalkan dahulu, lalu konfirmasi saat preview aktif. Periksa seluruh tab dan frame A hilang, B tetap dapat digunakan dan A diblokir sesudah restart. | Belum diuji | Belum diuji |
| Pembersihan lama | Verifikasi penyelesaian pembersihan penyimpanan konteks lama melalui bukti yang disediakan engine. Pisahkan hasil ini dari pengujian profil baru. | Belum diuji | Belum diuji |
| Profil pengganti | Setelah permintaan terkirim dan aplikasi dibuka ulang, pilih **Buat profil pengganti**. Ubah avatar lalu batalkan. Ulangi dan simpan dengan nama A. Pastikan tidak ada data A lama yang terlihat dan B tetap utuh. | Belum diuji | Belum diuji |
| Gangguan | Putar perangkat, putuskan jaringan, pulihkan, hentikan proses melalui pengaturan HP, buka ulang dan uji tekanan memori. Tidak crash, tidak mengirim ulang formulir atau mencampur akun. | Belum diuji | Belum diuji |
| Privasi dan aksesibilitas | Uji recent apps, keyboard, TalkBack, font besar, status teks, dua tema sistem dan mask ikon. | Belum diuji | Belum diuji |

## Batas bukti dan keputusan

- APK ini mengintegrasikan GeckoView. WebView tercantum sebagai pembanding untuk eksperimen berikutnya dan belum diimplementasikan. Ketika membandingkan, cek `MULTI_PROFILE`, pasang profil sebelum konfigurasi lain, tolak fallback bersama dan jalankan matriks pada perangkat yang sama.
- [API hapus GeckoView](https://github.com/mozilla-firefox/firefox/blob/FIREFOX_162_0_RELEASE/mobile/android/geckoview/src/main/java/org/mozilla/geckoview/StorageController.java#L139-L154) mengembalikan `void`. Permintaan yang dikirim belum membuktikan data disk bersih. UUID lama tetap diblokir dan masuk antrean coba ulang saat startup. UUID pengganti memberi konteks baru. Jaminan pembersihan tetap terbuka.
- Persistensi setelah proses mati bergantung pada data situs yang dipertahankan engine. Halaman dimulai lagi dari Muse.ai. Riwayat, draf, tab sementara dan frame RAM tidak dipulihkan dari disk. Status Live hanya menunjukkan pembaruan frame.
- Gugurkan kandidat jika terjadi kebocoran lintas profil. Catat kemampuan login per metode. Tunda keputusan engine bila isolasi atau pembersihan belum terbukti. Perbarui [PROGRESS.md](PROGRESS.md) dan [DECISIONS.md](DECISIONS.md) setelah bukti tersedia.

## Penyesuaian terhadap mockup

Fase 0 menggunakan dua kartu, satu preview dan dialog identitas. Toolbar dua baris menyediakan ruang untuk domain, profil dan navigasi. Logo dan avatar mengikuti aset terbaru. Peralihan instan menghindari penggunaan frame generasi lama ketika view berganti. Monitor, pembuatan massal, tipografi khusus dan animasi layar penuh menunggu tahap berikutnya. Tampilan dan aksesibilitas belum diperiksa pada HP.

## Pengamanan intent peluncur

**Prioritas tinggi.** Peluncuran kedua berisiko membuat pemilik sesi lain saat penghapusan. Perubahan khusus perutean peluncur hanya menyentuh [AndroidManifest.xml](app/src/main/AndroidManifest.xml), tanpa dependensi baru. Activity tidak memproses URL atau ekstra dari intent luar.

```diff
--- a/app/src/main/AndroidManifest.xml
+++ b/app/src/main/AndroidManifest.xml
@@ -17,3 +17,4 @@
             android:name=".MainActivity"
             android:exported="true"
+            android:launchMode="singleTask"
             android:windowSoftInputMode="adjustResize">
```

Di HP, buka profil lalu ketuk kembali ikon launcher saat aplikasi berada di latar. Pastikan tab yang sama kembali. Ulangi ketika A diblokir. Pastikan A tidak dapat dibuka kembali dan B tetap utuh. Hasil belum diuji.
