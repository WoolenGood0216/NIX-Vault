# NIX Vault

**Status: experimental / alpha. Belum siap untuk menyimpan password utama.**

NIX Vault adalah proyek brankas kredensial lokal untuk eksperimen dan
pembelajaran keamanan aplikasi. Target pengembangan: Windows/Chrome dan
Android.

## Komponen

| Folder | Fungsi | Status |
|---|---|---|
| `web/` | Brankas lokal berbasis HTML, Web Crypto, IndexedDB, backup terenkripsi, impor CSV | Prototype |
| `chrome-extension/` | Ekstensi Chrome Manifest V3; pengisian kredensial setelah konfirmasi pengguna | Prototype |
| `android-app/` | Aplikasi Kotlin untuk impor, dekripsi, melihat, dan ekspor backup | 3.0-alpha1 |

## Fitur Android alpha

- Impor backup JSON terenkripsi dari web vault.
- Dekripsi lokal dengan PBKDF2-HMAC-SHA256 dan AES-256-GCM.
- Menampilkan daftar layanan, email/nama pengguna, dan password.
- Menyimpan backup tetap terenkripsi di direktori privat aplikasi.
- Ekspor ulang backup terenkripsi.

Belum tersedia: Android Autofill Service, biometrik, sinkronisasi otomatis,
pemulihan cloud, dan APK release bertanda tangan.

## Menjalankan web vault di Windows

1. Buka folder proyek di komputer.
2. Jalankan server lokal dari direktori proyek, misalnya:
   `python -m http.server 8000`
3. Buka `http://localhost:8000/web/nix-vault.html` di Chrome.
4. Buat brankas dengan master password yang kuat.
5. Impor CSV hanya jika memang diperlukan; CSV berisi password teks biasa.
6. Setelah impor diverifikasi, hapus CSV sumber secara aman.

Jangan membuka file vault melalui server publik yang tidak Anda kendalikan.

## Menjalankan Android alpha

Persyaratan:
- Android Studio versi yang mendukung Android Gradle Plugin 8.7.3.
- JDK 17.
- Android SDK Platform 35.
- Perangkat Android 8.0 atau lebih baru.

Langkah:
1. Buka folder `android-app` sebagai proyek di Android Studio.
2. Tunggu Gradle Sync.
3. Hubungkan perangkat melalui USB debugging atau jalankan emulator.
4. Jalankan konfigurasi `app`.
5. Dari web vault, ekspor backup terenkripsi.
6. Transfer file JSON ke HP melalui kabel USB atau media lokal yang Anda percaya.
7. Impor file tersebut di NIX Vault Android dan masukkan master password vault.

Android alpha belum diuji pada semua perangkat. Pengujian khusus realme C25Y
(Android 11) masih diperlukan.

## Ekstensi Chrome

1. Buka `chrome://extensions`.
2. Aktifkan Developer mode.
3. Pilih **Load unpacked** dan arahkan ke folder `chrome-extension`.
4. Impor backup terenkripsi melalui popup ekstensi.
5. Periksa domain dan akun secara teliti sebelum menekan tombol isi.

Ekstensi meminta tindakan pengguna dan bukan autofill diam-diam. Pencocokan
domain masih sederhana; jangan mengandalkannya tanpa memeriksa alamat situs.

## Format backup

Backup berisi metadata aplikasi dan objek `record` terenkripsi. Jangan
mengedit struktur kriptografi secara manual. Perubahan format harus menjaga
kompatibilitas atau menaikkan versi format secara eksplisit.

## Rencana pengembangan

- [x] Web vault lokal dan backup terenkripsi
- [x] Impor CSV Google/Chrome
- [x] Ekstensi Chrome prototipe
- [x] Android alpha untuk impor/dekripsi/ekspor
- [ ] Penguncian otomatis dan penghapusan data sensitif dari memori saat tidak aktif
- [ ] Android Autofill Service
- [ ] BiometricPrompt + Android Keystore
- [ ] Pengujian lintas perangkat dan pengujian keamanan
- [ ] Sinkronisasi terenkripsi end-to-end (opsional, setelah desain threat model)
- [ ] Build APK release dan penandatanganan yang aman

## Keamanan

Baca [SECURITY.md](SECURITY.md). Proyek ini belum diaudit secara independen.
Gunakan akun percobaan dan password dummy. Jangan jadikan satu-satunya tempat
menyimpan kredensial penting.

Jangan pernah commit:
- file `nix-vault-backup.json`;
- ekspor CSV dari Google Password Manager;
- password, recovery code, token, cookie, atau screenshot berisi kredensial;
- keystore Android atau kunci penandatanganan.

## Lisensi

MIT. Lihat [LICENSE](LICENSE).
