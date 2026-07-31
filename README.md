# Bukukas - Mobile App (Branch: main)

> Versi mobile dari aplikasi pelacakan keuangan paperless.
> Untuk versi web, lihat branch [`webapp`](https://github.com/orbit2eyes/bukukas/tree/webapp).

## Deskripsi Masalah

Dengan banyaknya transaksi yang terjadi, entah itu secara personal maupun profesional, dibutuhkan adanya laporan transaksi sehingga perhitungan dapat terjadi. Akan tetapi sangat merepotkan dengan banyaknya nota secara fisik untuk dikelola di dunia nyata. Maka dari itu, **paperless** adalah solusinya.

## Tujuan

Membangun aplikasi mobile untuk **mempermudah pengelolaan laporan keuangan** secara paperless.

## Fitur Utama

- Pencatatan Transaksi - Pemasukan & Pengeluaran
- Penyimpanan Bukti Nota/Receipt via Kamera
- Laporan Keuangan - Harian, Mingguan, Bulanan, Tahunan
- Export Data - Format Excel & CSV

## Tech Stack (Rencana)

- **Framework:** React Native / Expo
- **Database:** SQLite (expo-sqlite)
- **Shared Types:** `shared/types.ts`
- **Storage:** File lokal + opsional cloud

## Quick Start

```bash
cd mobile
# Setup menyusul
```

## Lihat Juga

- [`AGENTS.md`](AGENTS.md) - Konteks proyek
- [`openspec/`](openspec/) - Spesifikasi & design docs
- [Branch webapp](https://github.com/orbit2eyes/bukukas/tree/webapp) - Versi web