# Bukukas - Aplikasi Pelacakan Keuangan

## Deskripsi Masalah

Dengan banyaknya transaksi yang terjadi, entah itu secara personal maupun profesional, dibutuhkan adanya laporan transaksi sehingga perhitungan dapat terjadi. Akan tetapi sangat merepotkan dengan banyaknya nota secara fisik untuk dikelola di dunia nyata. Maka dari itu, **paperless** adalah solusinya.

Dengan adanya paperless, laporan keuangan bisa di-print dan tentu saja laporan keuangan yang berwujud kertas bisa diatasi, akan tetapi hal tersebut tetap sangat merepotkan jika masih bergantung pada cetakan fisik.

## Tujuan

Tujuan dari pembuatan aplikasi ini adalah untuk **mempermudah pengelolaan laporan keuangan** entah itu secara personal maupun profesional.

## Ruang Lingkup

- **Personal**: Transaksi yang terjadi secara pribadi
- **Profesional**: Dibatasi hanya untuk kepentingan pribadi saja, **bukan untuk perusahaan** atau entitas lainnya

## Kriteria Penyelesaian (Acceptance Criteria)

Aplikasi ini dianggap selesai ketika:
1. ✅ Data yang masuk bisa berfungsi dan mencapai tujuan aplikasi
2. ✅ Output/export yang dihasilkan bisa dibuka dengan **file formal seperti Excel**, sehingga mudah dibaca

## Fitur Utama

- 📝 **Pencatatan Transaksi** - Pemasukan & Pengeluaran
- 📎 **Penyimpanan Bukti Nota/Receipt** - Paperless storage
- 📊 **Laporan Keuangan** - Harian, Mingguan, Bulanan, Tahunan
- 📤 **Export Data** - Format Excel (formal, mudah dibaca)
- 📱 **Cross-Platform** - Mobile & Web App

## Teknologi

- **Mobile**: Native iOS/Android dengan komponen cross-platform
- **Web**: Framework modern, responsif
- **Backend**: RESTful API
- **Database**: SQLite (local) + Cloud sync
- **Auth**: Token-based authentication
- **Storage**: Cloud storage untuk receipt evidence

## Quick Start

```bash
# Clone
git clone https://github.com/orbit2eyes/bukukas.git
cd bukukas

# Mobile
cd mobile && [platform-specific setup]

# Web
cd web && npm install && npm run dev
```

## Dokumentasi

- [`AGENTS.md`](AGENTS.md) - Konteks proyek untuk AI agents
- [`openspec/`](pi/openspec/) - Spec-driven development specs
- [`docs/`](docs/) - Dokumentasi teknis detail