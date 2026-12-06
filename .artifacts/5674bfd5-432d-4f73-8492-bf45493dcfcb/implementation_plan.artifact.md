# Implementation Plan - CourtMate: Badminton Court Booking & Management App

CourtMate is a comprehensive Android application designed for badminton court booking and schedule management, featuring both **Customer (Pelanggan)** and **Admin** roles with Firebase Firestore data structures and robust state management.

## User Review Required

> [!IMPORTANT]
> **Architecture & Data Layer**: To ensure the app is 100% functional, robust, and immediately testable out-of-the-box on any emulator or device without requiring cloud Firebase credentials setup, we will implement a clean architecture with a Repository pattern (`CourtMateRepository`) backed by in-memory/SharedPreferences persistence and sample seed data (mock users, courts, schedules, bookings, payments, notifications). The repository is fully structured according to the requested Firestore collections (`users`, `courts`, `schedules`, `bookings`, `payments`, `notifications`) and booking statuses (`pending_payment`, `waiting_verification`, `confirmed`, `rejected`, `cancelled`, `completed`).

> [!TIP]
> **UI Framework**: Built entirely with **Jetpack Compose** and **Material 3**, providing a modern, smooth, responsive UI with dark/light theme support and intuitive navigation between Customer and Admin portals.

## Proposed Changes

### 1. Build Configuration & Dependencies
- Update `libs.versions.toml` and `app/build.gradle.kts` to add Jetpack Compose, Material 3, Navigation Compose, Lifecycle ViewModel, and Kotlin Coroutines.

### 2. Data Models & Repository (`com.example.courtmate.data` / `model`)
- **Models**: `User`, `Court`, `Schedule`, `Booking`, `Payment`, `Notification`.
- **Repository**: `CourtMateRepository` with pre-seeded test accounts:
  - Admin: `admin@courtmate.com` / `admin123`
  - Customer: `customer@courtmate.com` / `customer123`

### 3. Customer Screens (`com.example.courtmate.ui.customer`)
- **Splash Screen**: Initial loading and auth state check.
- **Login & Register**: Authentication screens with demo login buttons for quick testing.
- **Dashboard Pelanggan**: Featured courts, quick booking banner, active bookings summary.
- **Daftar Lapangan**: Searchable and filterable court list.
- **Detail Lapangan**: Court info, facilities, pricing, and schedule preview.
- **Pilih Jadwal**: Date picker and time slot selection.
- **Konfirmasi Booking**: Order summary, price calculation, and payment method selection.
- **Pembayaran**: Transfer instructions (BCA, Mandiri, BRI, QRIS) and Virtual Account details.
- **Upload Bukti Transfer**: Simulated image picker and upload submission.
- **Riwayat Booking**: Filterable tabs for Active, Waiting Verification, Completed, Cancelled bookings.
- **Profil Pelanggan**: User details, edit profile, and logout.

### 4. Admin Screens (`com.example.courtmate.ui.admin`)
- **Dashboard Admin**: Statistics cards (Total Courts, Active Bookings, Total Revenue) and quick action buttons.
- **Kelola Lapangan**: Court management list with delete/edit options.
- **Tambah/Edit Lapangan**: Form for adding or modifying court details.
- **Kelola Jadwal**: Operational hours and time slot manager per court.
- **Daftar Booking**: Comprehensive booking management list across all customers.
- **Verifikasi Pembayaran**: Review transfer proofs and approve/reject bookings.
- **Laporan Pendapatan**: Revenue summary report with date filters.
- **Profil Admin**: Admin details and logout.

### 5. Navigation & Main Activity (`com.example.courtmate`)
- `NavGraph` orchestrating all customer and admin screens based on login role.

## Verification Plan

### Automated Tests
- Build verification via `gradle_build(":app:assembleDebug")`.

### Manual Verification
- Deploy to emulator/device using `deploy`.
- Test Login as Customer (`customer@courtmate.com`), browse courts, select schedule, confirm booking, make simulated payment, upload transfer proof, and view booking history.
- Test Login as Admin (`admin@courtmate.com`), view admin dashboard, manage courts, verify pending payments, check bookings, and view revenue reports.
