---
name: sekat-design-system
description: Gunakan saat mengimplementasikan atau meninjau layar Compose, avatar, warna tema, aksesibilitas dan transisi Sekat.
---
# Desain Sekat

Baca PRD bagian 3, 4, 8 dan 9. Pilih acuan di mockups/ sesuai alur. Gambar 01 dan 02 merupakan dua keadaan kartu yang sama. Gambar 03 untuk Monitor, 04 untuk browser, 05 untuk bottom sheet.

1. Gunakan token warna, bentuk, tipografi dan durasi terpusat. Gunakan SekatLogo dan ProfileAvatar dari paket, dengan avatarKey stabil. Saat mengedit, simpan draf terpisah dan buang saat batal. Jangan mengubah logo berdasarkan warna avatar.
2. Gunakan key UUID pada daftar. Saat expand, pertahankan posisi gulir, putar chevron dan animasikan tinggi. Animasikan frame statis milik profil aktif menuju fullscreen, lalu tukar ke renderer yang sama setelah siap. Jika frame tidak aman atau gerak dikurangi, gunakan transisi instan.
3. Pisahkan aksi kartu, chevron dan menu. Labeli kontrol ikon, status dan pilihan untuk TalkBack. Jaga target sentuh 48 dp, font besar, inset keyboard dan kontras di tema terang serta gelap. Sediakan aksi menu untuk gestur tersembunyi.
4. Tinjau keadaan kosong, memuat, gagal, offline dan terkunci. Jangan menampilkan percakapan atau foto contoh Muse sebagai data produksi.

Laporkan perbedaan dari mockup dan alasan. Verifikasi visual dengan hasil nyata dari CI atau HP bila tersedia. Tandai aspek yang belum diuji. Selama fase 0 fokus pada dua profil dan preview.
