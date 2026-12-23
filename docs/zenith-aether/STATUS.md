# ZENITH AETHER — status fondasi ZalithLauncher2

Branch `zenith-aether-ui` di fork dafmika10-ai/ZalithLauncher2.

- Engine: ZalithLauncher2 asli (GPL v3), tidak diubah.
- Design system Liquid Glass Compose + shell 5 halaman ter-commit
  (d2eb671, cc24fa3).
- 2026-12-23: kael mengaktifkan GitHub Actions di fork ini.
  Commit ini memicu Build CI Debug untuk memverifikasi compile
  design system + shell.
- Status jujur: IMPLEMENTED kode di atas; TESTED menunggu hasil
  GitHub Actions run ini; BLOCKED uji perangkat MatePad/HarmonyOS,
  backdrop blur nyata tanpa haze.

## 2026-12-23 malam: ikon, dashboard utama, personalisasi, Haze
- Ikon ZENITH AETHER vektor Z lavender miring (gambar ulang acuan kael,
  bukan screenshot): adaptive icon + monochrome + latar obsidian,
  alias launcher default ON target SplashActivity; alias upstream
  default OFF untuk tukar ikon di Sesuaikan. Alias impor
  modpack/controls tidak disentuh. Commit e4d17c8.
- Shell jadi layar utama: Splash normal -> ZenithActivity; impor
  eksternal tetap -> MainActivity upstream. Tombol melayang ✦ ZENITH
  yang menimpa UI upstream dihapus. UI upstream penuh hanya fallback
  dari Pengaturan ZENITH. Commit fb9c8f6.
- Dashboard tablet landscape: sidebar kaca kiri logo Z + 5 menu
  Indonesia, top bar kaca judul + jam + status akun/versi nyata,
  kartu sambutan akun, versi terpilih, MAIN besar, aksi cepat
  (Versi/Mod/Shader/Pengaturan), grid 2 kolom >=720dp, konten
  Beranda maks 1180dp halaman lain 840dp. Latar anime ungu bergerak
  orisinal Compose (aurora, bintang, kelopak, bulan sabit, siluet
  atap) mengikuti palet tema terpilih, berhenti saat latar, bisa
  dimatikan persisten. Semua fungsi upstream dari Pengaturan ->
  Semua fungsi (akun, skin, versi, unduh game/modpack/mod/resource/
  shader/saves/favorit, file manager, multiplayer, grafis, game,
  sentuh, gamepad, tampilan, Java, layout kontrol, tentang).
  Commit 67272cd.
- Personalisasi: impor font TTF/OTF (validasi magic+Typeface, salin
  internal, terapkan shell, reset), wallpaper gambar + slider
  transparansi + hapus, ekspor/impor tema JSON (validasi/clamp),
  widget Beranda urutan naik/turun + sembunyi/tampil, navigasi
  label/tinggi/transparansi, tukar ikon. Semua persisten MMKV
  ZenithSettings. Commit 94ff982 + 67272cd.
- Liquid Glass nyata: Haze 2.1.0 terpin (haze + haze-glass),
  latar shell hazeSource, permukaan kaca hazeGlass refraksi/
  backdrop blur + tint tema + highlight/refleksi tepi. Kualitas
  Rendah = fallback translusen tanpa backdrop blur. Commit 5ca9421,
  4a506e5.
- Belum: wallpaper video (Media3 ExoPlayer ada di proyek, belum
  dipasang sebagai wallpaper; gambar impor berfungsi), cek update/
  sponsor otomatis MainActivity belum ditiru di ZenithActivity,
  uji MatePad/HarmonyOS oleh kael, verifikasi Actions run commit
  terakhir.
