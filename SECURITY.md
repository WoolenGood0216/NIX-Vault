# Security Policy

NIX Vault is an experimental password-vault project. It has not undergone an
independent security audit and must not yet be treated as a production-grade
password manager.

## Reporting a vulnerability

Do not publish passwords, backup files, master passwords, recovery codes, or
working exploit details in a public issue. For a suspected vulnerability,
contact the repository maintainer privately through GitHub's private
vulnerability reporting feature, if enabled.

When reporting, include the affected version, platform, reproduction steps,
and impact. Use test credentials only.

## Current limitations

- No independent cryptographic or application security audit.
- No automatic cloud synchronization.
- Android app is an alpha prototype; Android Autofill and biometric unlock are
  not implemented.
- Chrome extension is a developer-loaded prototype and its site matching is
  basic.
- CSV imports are plaintext before encryption; remove exported CSV files after
  confirming import.
- Browser storage and device backups depend on the security of the host device.

## Safe testing

Use dummy accounts and unique test passwords. Never commit real vault backups,
CSV exports, screenshots containing credentials, signing keys, or secrets.
