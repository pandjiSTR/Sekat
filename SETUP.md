# Sekat v1.4 · Codex di VS Code

## Mulai tanpa instalasi Android

1. Ekstrak ZIP, lalu buka folder yang berisi AGENTS.md sebagai root di VS Code. Periksa .agents/skills, .codex/config.toml dan .github/workflows/android.yml. Jika sudah punya kode sendiri, gabungkan berkas dengan Git diff agar manifest dan perubahan lokal tidak tertimpa.
2. Periksa konfigurasi dan tandai proyek tepercaya di Codex bila diminta. Buka sesi baru. Ketik $ di input Codex untuk mencari sekat-browser. Jika belum muncul, buka ulang VS Code di root yang benar. Tidak perlu npx skills add.
3. Baca [AGENTS.md](AGENTS.md) dan [PROGRESS.md](PROGRESS.md). Tentukan cakupan sesi dari [DEVELOPMENT.md](DEVELOPMENT.md). Untuk pemeriksaan opsional, minta Codex menyebutkan tiga skill Sekat, aturan build dan status koneksi tanpa mencetak kredensial.
4. Gunakan [MULAI.md](MULAI.md) hanya ketika hendak mengimplementasikan fase 0. Push pertama dilakukan setelah proyek Android siap. Lihat [README.md](README.md) untuk alur GitHub Actions dan APK. Tidak ada build lokal atau publikasi otomatis.

## Dua koneksi opsional

Keduanya memakai HTTP jarak jauh. Tidak perlu Docker, Node atau GitHub CLI. Server dengan kredensial yang belum tersedia dapat menampilkan peringatan. Untuk menonaktifkan satu server, tambahkan enabled = false di bawah judul bloknya pada .codex/config.toml.

| Server | Variabel lingkungan | Akses |
|---|---|---|
| sekat_github | SEKAT_GITHUB_TOKEN | Buat fine-grained PAT di GitHub Settings → Developer settings → Personal access tokens. Batasi ke repo Sekat dengan Actions, Contents, Pull requests read-only dan Metadata bawaan. Atur masa berlaku. |
| sekat_context7 | SEKAT_CONTEXT7_KEY | API key dari dasbor Context7 untuk dokumentasi publik. |

Jika sudah memasang [Context7 untuk Codex](https://context7.com/get-started.md) secara global, masuk melalui [ekstensi Codex di VS Code](https://developers.openai.com/codex/mcp/#configure-in-the-ide-extension).

1. Buka panel Codex, klik ikon roda gigi dan pilih **MCP servers**. Jika server baru belum muncul, buka ulang VS Code.
2. Pada baris `context7`, klik **Authenticate** dan selesaikan login di browser. Peringatan tentang `SEKAT_CONTEXT7_KEY` hanya berlaku untuk server proyek `sekat_context7`.
3. Buka sesi Codex baru dan minta Codex mencari ID pustaka Next.js dengan `resolve-library-id` dan mengambil dokumentasi dengan `query-docs`. Kirim hanya pertanyaan tentang API publik.

Di Windows, cari “Edit environment variables for your account”. Tambahkan nama dan nilai pada User variables, tutup semua jendela VS Code dan buka kembali. Variabel pengguna dapat dibaca proses yang berjalan sebagai pengguna tersebut. Untuk komputer bersama, gunakan injeksi kredensial sementara melalui pengelola rahasia. Jangan simpan nilai di TOML, repo, prompt atau screenshot. Jika repo belum dibuat, lewati GitHub MCP sampai repo tersedia.

Uji GitHub dengan meminta daftar run Sekat Android beserta commit SHA. Daftar kosong wajar sebelum push. Untuk Context7 minta referensi publik LaunchedEffect di Jetpack Compose. Bila 401/403, periksa ketersediaan variabel, izin repo dan pembatasan organisasi. Jika konfigurasi proyek diblokir oleh kebijakan Codex, ikuti kebijakan tersebut. Pengguna tetap bisa melihat log lewat tab Actions dan menyalin potongan error yang sudah disamarkan. MCP ini tidak melakukan commit, push, rerun atau pemantauan terus-menerus.

Jika variabel belum tersedia bagi proses Codex, server bisa gagal sebelum autentikasi. Catat status tanpa nilainya. Saat Context7 tidak terhubung, gunakan dokumentasi resmi untuk versi yang diperiksa. Saat GitHub MCP tidak terhubung, gunakan hasil run yang dapat dicocokkan dengan SHA atau tandai belum diuji. Kedua server bersifat opsional.

## Isi dan asal skill

Skill ditemukan melalui skills.sh dan disalin beserta referensi Markdown langsung dari repositori sumber pada revisi berikut. Salinan bersifat tetap, tanpa pembaruan atau eksekusi skrip otomatis.

- [Android](https://github.com/android/skills/tree/be1f7881aa19e20341208930ef7527eaca102d83) · jetpack-compose-performance untuk evaluasi setelah UI tersedia, android-intent-security untuk intent dan popup eksternal, android-permissions-security untuk izin dan komponen. Contoh adb pada referensi tidak dijalankan di laptop. Benchmark menggunakan build release terpisah dari workflow debug.
- [Komunitas](https://github.com/new-silvermoon/awesome-android-agent-skills/tree/82900eacc8dbe13de93c6310af27b9df4b2bd2f6) · android-accessibility untuk TalkBack, ukuran sentuh dan kontras. Keempat skill eksternal menyertakan lisensi Apache 2.0 masing-masing.
- Sekat · sekat-browser untuk isolasi, sekat-session-manager untuk RAM dan preview, sekat-design-system untuk konsistensi lima mockup.

Seleksi membatasi duplikasi dan dependensi lokal. gh-fix-ci membutuhkan gh terautentikasi. Profiling perangkat dan emulator lokal tidak disertakan. Pemeriksaan statis mencakup struktur, nama, referensi, asal berkas dan pencarian perintah lokal. Ini tidak memverifikasi seluruh saran teknis dari sumber eksternal. Lihat SKILLS.lock.json untuk checksum tiap berkas.

[.gitattributes](.gitattributes) mempertahankan akhir baris LF pada salinan skill saat checkout, termasuk di Windows. Simpan berkas ini bersama [SKILLS.lock.json](SKILLS.lock.json). Lihat [aturan akhir baris Git](https://git-scm.com/docs/gitattributes).

## Dokumentasi

[Codex MCP](https://developers.openai.com/codex/mcp/) · [GitHub MCP](https://github.com/github/github-mcp-server/blob/main/docs/server-configuration.md) · [Context7](https://github.com/upstash/context7) · [Katalog Android](https://skills.sh/android/skills)
