---
name: sekat-session-manager
description: Gunakan untuk retensi sesi, kapasitas RAM, preview hanya-baca, Monitor, snapshot, dan pemulihan saat proses mati di Sekat.
---
# Pengelolaan sesi

Baca PRD bagian 3, 5 dan 6. Pisahkan kepemilikan renderer dari umur kartu Compose. Jangan membuat sesi ketika daftar profil pertama kali ditampilkan.

- Gunakan kunci frame (profileId, tabId, generation). Setiap perubahan pemilik, penguncian, atau pelepasan sesi membatalkan generasi sebelumnya. Periksa kembali kunci dan status akses di titik publikasi hasil asynchronous. Hilangkan frame lama sebelum menampilkan profil baru.
- Gunakan satu sumber status untuk alokasi kapasitas. Mulai dengan tiga halaman termasuk tab sementara. Prioritaskan fullscreen, pin, preview yang terlihat, lalu LRU. Bila semua slot berisi pin, tawarkan pelepasan pin atau tampilkan snapshot. Tekanan RAM boleh melepas pin. Lindungi sesi aktif selama memungkinkan.
- Pakai waktu monoton yang bisa disimulasikan. Lepas sesi standby setelah 180 detik. Cache gambar maksimal 24 MiB berdasarkan alokasi aktual. Simpan hanya di RAM. Jangan tampilkan snapshot setelah profil dikunci atau dihapus.
- Preview menerima gestur aplikasi saja. Biarkan daftar menangani scroll. Status Live memerlukan frame aktif. Jika tidak tersedia, tampilkan waktu snapshot terakhir atau placeholder. Jangan menyimpulkan progres tugas situs dari status renderer.

Sertakan tes deterministik di CI untuk kapasitas 1 dan 3, timeout, A→B→A dengan callback terlambat, hapus saat capture, lock, serta 50 profil tanpa 50 renderer. Rekam kasus yang memerlukan HP secara terpisah.
