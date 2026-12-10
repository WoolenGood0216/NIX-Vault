# NIX Vault Android 3.0-alpha1

Proyek Android Studio untuk Android 8.0+ (minSdk 26), termasuk Android 11 pada realme C25Y.

## Fitur yang sudah ada
- Impor file backup JSON terenkripsi yang dibuat NIX Vault web.
- Dekripsi lokal dengan PBKDF2-HMAC-SHA256 dan AES-256-GCM, mengikuti format backup NIX Vault 2.1.
- Menampilkan layanan, email, dan password setelah master password benar.
- Menyimpan salinan backup tetap dalam bentuk terenkripsi di direktori privat aplikasi.
- Ekspor kembali file backup terenkripsi.

## Cara membuka di Android Studio
1. Ekstrak folder `android-app`.
2. Buka folder tersebut melalui Android Studio.
3. Tunggu Gradle Sync. Gunakan JDK 17 dan Android SDK Platform 35.
4. Hubungkan perangkat Android dengan USB debugging atau gunakan emulator.
5. Tekan Run untuk memasang aplikasi debug.

## Cara menggunakan
1. Di NIX Vault Windows, buka brankas lalu pilih Backup.
2. Pindahkan `nix-vault-backup.json` ke HP melalui kabel USB atau cara transfer lokal yang aman.
3. Di aplikasi NIX Vault Android, pilih Impor backup terenkripsi.
4. Masukkan master password yang sama dengan brankas Windows.

## Status dan batasan
- Ini source project alpha, bukan APK yang sudah ditandatangani atau diuji di perangkat fisik.
- Belum ada Android Autofill Service, biometrik, sinkronisasi otomatis, atau server cloud.
- Jangan gunakan sebagai satu-satunya password manager untuk akun penting sebelum audit dan pengujian keamanan.
- Gunakan akun percobaan dahulu. Jangan pernah membagikan file backup dan master password kepada orang lain.
