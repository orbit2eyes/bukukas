# Project AGENTS.md (Branch: main)

## Konteks Proyek

`bukukas` adalah aplikasi pelacakan keuangan lintas platform. Branch `main` dikhususkan untuk **Mobile App**.

Versi web ada di branch [`webapp`](https://github.com/orbit2eyes/bukukas/tree/webapp).

## Struktur Repository (main)

```
bukukas/
├── mobile/          # Mobile app (React Native / Expo)
├── shared/          # Shared types dan utilities
├── openspec/        # OpenSpec artifacts
├── docs/            # Dokumentasi teknis
├── pi/              # Pi agent tooling
├── AGENTS.md
├── README.md
├── LICENSE
└── .gitignore
```

## Branch Strategy

- **main** — Mobile app (aktif)
- **webapp** — Web app Next.js (terpisah)

## Status Mobile App

- Folder `mobile/` dibuat
- Implementasi belum dimulai
- Rencana stack: React Native / Expo + SQLite

## Referensi

- Shared types di `shared/types.ts`
- Spek lengkap di `openspec/changes/bukukas-0/`
