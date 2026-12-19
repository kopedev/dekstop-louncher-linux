# KOPE Desktop

Android Desktop Environment + Linux Runtime. **Tanpa root. Tanpa PC. Build lewat GitHub Actions.**

## Status

| Milestone | Status |
|---|---|
| 1. Native Launcher | Kode ditulis, **belum terbukti build/jalan** — run GitHub Actions pertama adalah ujinya |
| 2–7 | Belum dikerjakan |

## Yang ada di Milestone 1 (modul `launcher`)

- Terdaftar sebagai **aplikasi layar utama (Home)** lewat intent filter resmi Android.
- Desktop: wallpaper (4 pilihan), ikon desktop dari aplikasi tersemat.
- Taskbar: tombol Start, kotak cari, ikon aplikasi tersemat, baterai, jam/tanggal.
- Menu Start: pencarian, aplikasi tersemat, tombol Semua aplikasi.
- App drawer layar penuh dengan pencarian.
- Menu konteks: klik kanan mouse / tekan lama (desktop dan ikon aplikasi).
- Mouse: hover, klik kanan. Mode lanskap. Tema Terang / Gelap / Ikuti sistem.
- Pintasan keyboard:
  - **Meta** (tombol Windows) = Menu Start
  - **Ctrl+Esc** = Menu Start
  - **Meta+A** = Semua aplikasi
  - **Meta+D** = tutup semua panel
  - **Esc** = tutup panel

## Belum ada (jujur)

- Window-style app, multi-window internal, file manager, widget, Settings milik KOPE → Milestone 2+.
- Daftar aplikasi yang sedang berjalan di taskbar: Android membatasi ini; butuh izin khusus (Usage Access) dan akan dibahas di Milestone 2/5.
- Notification center dan Quick settings: butuh Notification Listener; Milestone 5.
- Modul `desktop-full`, `linux-runtime`, dst. belum dibuat. Struktur modul akan dipecah bertahap.

## Build dari HP

1. Push ke GitHub → tab **Actions** → run **Android Build**.
2. Buka run yang selesai → bagian **Artifacts** → unduh `KOPE-Desktop-Launcher-debug` (berupa zip).
3. Ekstrak zip (Files by Google / ZArchiver) → pasang `KOPE-Desktop-Launcher-debug.apk`.
4. Izinkan "pasang dari sumber ini" untuk aplikasi yang dipakai membuka APK.

## Jadikan default

Pengaturan → Aplikasi → Aplikasi default → **Aplikasi layar utama** → pilih **KOPE Desktop**.
Atau: klik kanan / tekan lama desktop → **Pilih launcher default**.
Untuk kembali ke launcher lama, pakai jalur yang sama.

## Teknis

Kotlin, Jetpack Compose, AGP 8.5.2, Kotlin 1.9.24, minSdk 29 (Android 10), targetSdk 34, JDK 17.
Build memakai Gradle yang dipasang oleh GitHub Actions (tidak ada gradle wrapper, jadi tidak perlu komputer).
