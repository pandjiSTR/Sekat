---
name: sekat-browser
description: Gunakan ketika membuat atau mengulas konteks GeckoView, tab hybrid, login, izin situs, dan penghapusan profil di Sekat.
---
# Browser Sekat

Baca PRD bagian 1–2 dan 5. Periksa API pada versi engine yang dipatok. Kerjakan perubahan berupa kode sumber. Gunakan GitHub Actions untuk pengujian otomatis.

1. Bentuk satu pemilik runtime per proses. Buat konteks persisten unik dari UUID profil sebelum memuat URL pertama. Pertahankan UUID saat nama atau avatar berubah. Jangan memasukkan token, cookie atau password ke Room, log dan laporan.
2. Tautkan setiap tab dengan pemiliknya. Popup dari gestur pengguna harus memakai konteks pembukanya. Bila asal tidak diketahui, batalkan. Pertahankan tab utama saat menutup tab sementara. Jika batas tab tercapai, minta pengguna memilih tab yang ditutup.
3. Periksa skema, origin dan izin Android sebelum meneruskan permintaan. Tampilkan domain yang sesungguhnya. Tolak kegagalan TLS. Jangan pindahkan sesi dari browser eksternal. Jika login ditolak, tampilkan kendala dan opsi email bila tersedia.
4. Hapus profil melalui status pending deletion persisten. Batalkan callback dan sesi, buang semua frame, bersihkan data konteks spesifik, lalu hapus metadata setelah sukses. Coba lagi setelah restart bila gagal. Jangan gunakan pembersihan global.
5. Jika engine tidak menyediakan isolasi yang terverifikasi, laporkan sebagai penghalang. Untuk pembanding WebView, periksa MULTI_PROFILE lalu pasang profil segera sesudah konstruksi. Jangan jatuh ke default bersama.

Bukti minimum dalam PHASE0.md berupa hasil A/B pada origin sama, ganti nama, popup, restart, hapus A dan cek B. Pisahkan pengujian logika, hasil pada HP, dan hal yang belum diuji.
