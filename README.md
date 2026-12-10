# NIX Vault

**Experimental / alpha software. Not ready for primary password storage.**

NIX Vault is a local-first credential-vault learning project targeting
Windows/Chrome and Android.

## Components

- `web/` — local HTML vault using Web Crypto and IndexedDB, encrypted backup,
  and Google/Chrome CSV import.
- `chrome-extension/` — Manifest V3 Chrome extension prototype with
  user-confirmed credential filling.
- `android-app/` — Kotlin Android app prototype for importing, decrypting,
  viewing, and exporting encrypted backups.

## Android 3.0-alpha1

The Android app can import the encrypted JSON backup format, decrypt it
locally with PBKDF2-HMAC-SHA256 and AES-256-GCM, display entries, retain the
backup encrypted in app-private storage, and export it again.

Android Autofill, biometric unlock, automatic sync, signed release APKs, and
independent security review are not implemented.

## Quick start

See [README-ID.md](README-ID.md) for Indonesian setup instructions, including
Windows, Chrome extension, and Android Studio.

## Security

Read [SECURITY.md](SECURITY.md) before testing. Use dummy accounts only. Never
commit real vault backups, CSV exports, credentials, tokens, cookies, or Android
signing keys. This project has not been independently audited.

## Contributing and license

See [CONTRIBUTING.md](CONTRIBUTING.md). Licensed under MIT; see [LICENSE](LICENSE).
