# Client Ledger — Offline Client Ledger & Customer Debt Tracker for Android

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20M3-4285F4?logo=jetpackcompose&logoColor=white)
![Offline First](https://img.shields.io/badge/Storage-100%25%20Offline--First-0F9D68)
![Version](https://img.shields.io/badge/Release-v1.1-0E6BA8)

An **open-source, offline-first client ledger, customer debt tracker, and small business credit/debit bookkeeping app for Android** built natively with **Kotlin**, **Jetpack Compose**, **Material Design 3**, and **Room Database**.

Designed for freelancers, local shops, wholesalers, and personal finance tracking, **Client Ledger** lets you manage customer accounts, log **Given / Received** (credit/debit, udhar/khata) transactions, generate **PDF statements**, export **CSV/Excel reports**, and keep full ownership of your financial records—**with no account, no cloud sync, no ads, and no internet permission required**.

---

## Screenshots

<p align="center">
  <img src="public/assets/aistudio/screenshot_2_ee645a77.png" width="210" alt="Client Ledger Dashboard showing I Owe Total, Owed to Me, Net Custody Balance, and Recent Operations" />
  <img src="public/assets/aistudio/screenshot_1_28899307.png" width="210" alt="Client Ledger Accounts directory with search bar, pastel avatars, and I owe them / They owe me / Settled badges" />
  <img src="public/assets/aistudio/screenshot_3_59802221.png" width="210" alt="General Ledger transaction log with notes search, Given/Received filters, date range filter, and Export CSV" />
  <img src="public/assets/aistudio/screenshot_4_232c5f20.png" width="210" alt="Client Ledger Settings screen with Light/Dark/System theme, multi-currency, date format, decimals, and ledger defaults" />
</p>

| Dashboard | Clients | General Ledger | Settings |
| :---: | :---: | :---: | :---: |
| Summary balances & recent activity | Searchable accounts & status pills | Filterable logs & CSV export | Themes, currency & local defaults |

---

## Key Features

### Accounting & Customer Debt Tracking
* **Instant Balance Dashboard**: Separates **I Owe Total**, **Owed to Me**, and **Net Custody Balance** with color-coded emerald green and rose-red indicators.
* **Client Account Directory**: Search clients instantly, view pastel initials avatars, and scan account status with **I owe them**, **They owe me**, and **Settled** badges.
* **Full Operation Logging**: Record **Given** and **Received** payments with timestamps, notes, and optional receipt photo attachments stored locally on-device.
* **Date Range Summarizer**: Expandable period calculator on the Dashboard to inspect total given, received, and net movement for any custom date range.
* **Direct Client Contact**: One-tap phone dialer and email actions right from each client profile.

### Export, Reporting & Local Backups
* **PDF Client Statements**: Generate and share clean A4 PDF account statements with totals, net balance, and filtered transaction history.
* **CSV / Excel Export**: Export filtered General Ledger transactions as Excel-compatible `.csv` spreadsheets via the Android share sheet.
* **JSON Backup & Restore**: Save full local JSON backups, import backup files, or copy/paste backup text when switching devices.
* **Demo Mode Support**: Includes optional sample data loading and a one-tap **Clear All Data** option in Settings.

### Customizable Settings
* **Theme Selector**: Defaults to a clean **Light** theme, with **Dark** and **System** options saved via DataStore.
* **Multi-Currency Support**: Choose from USD, EUR, GBP, CAD, AUD, CHF, MAD, AED, SAR, INR, JPY, or device default.
* **Date Format & Decimals**: Pick preferred date formatting (`MMM dd, yyyy`, `yyyy-MM-dd`, `dd/MM/yyyy`, `MM/dd/yyyy`) and toggle decimal precision.
* **Ledger Defaults**: Configure default operation type (**Given** / **Received**) and how many recent operations appear on the Dashboard (`5`, `10`, or `15`).

---

## Download the APK (`v1.1`)

1. Open the [**Releases**](../../releases) section on the right side of this GitHub repository (select **`v1.1`**).
2. Under **Assets**, download **`client-ledger-v1.1-release.apk`** (and optional `.sha256` checksum to verify integrity).
3. Open the downloaded file on your Android device (Android 7.0 / API 24+) to install.

> Every release APK is built, signed, verified with `apksigner` + SHA-256 checksum, and scanned automatically by **GitHub Actions** to confirm **no API keys** are bundled inside.

---

## Privacy-First & Offline-First Security

* **Zero Internet Permission**: The app does not request `android.permission.INTERNET`—all data stays strictly on your device.
* **No Accounts or Tracking**: No mandatory sign-in, no analytics SDKs, no ads, and no hidden API keys.
* **Local Persistence**: Client records and transaction logs are stored using **Room (SQLite)**, and preferences are stored with **Jetpack DataStore**.
* **Safe Media Handling**: Receipt attachments are saved locally inside app-private storage and shared only when you export a PDF or CSV.

---

## Tech Stack

* **Language**: Kotlin
* **UI**: Jetpack Compose & Material Design 3 (edge-to-edge, adaptive layouts)
* **Architecture**: MVVM (`ViewModel` + `StateFlow`) with Repository pattern
* **Local Database**: Room Database (SQLite) & Jetpack DataStore Preferences
* **Navigation & Media**: Navigation Compose & Coil
* **Exports**: Android `PdfDocument` API, `FileProvider`, CSV & JSON export helpers
* **CI/CD**: GitHub Actions auto-build, APK API-key check, and GitHub Releases

---

## Build Locally

```bash
git clone <your-repo-url>
cd client-ledger
./gradlew assembleDebug
```

The compiled APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Use Cases & Topics

Ideal for **small business bookkeeping**, **freelancer client balances**, **local shop credit/debit tracking (udhar / khata)**, **personal loan & IOU management**, and **privacy-first offline finance**.

`android` · `kotlin` · `jetpack-compose` · `material-3` · `room-database` · `offline-first` · `privacy-first` · `client-ledger` · `debt-tracker` · `debt-management` · `bookkeeping` · `khata` · `udhar` · `pdf-invoice` · `csv-export`

---

## Support

Found this useful? A coffee goes a long way ☕

<a href='https://ko-fi.com/P5P21ZQGK2' target='_blank'><img height='72' style='border:0px;height:72px;' src='https://storage.ko-fi.com/cdn/kofi6.png?v=6' border='0' alt='Buy Me a Coffee at ko-fi.com' /></a>
