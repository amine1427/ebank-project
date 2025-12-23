# eBank Frontend (React + Vite)

## Prérequis
- Node.js 18+

## Installation
```bash
npm install
npm run dev
```

App: http://localhost:5173

Backend attendu: http://localhost:8080
Tu peux changer via variable d'env:
- créer un fichier `.env`:
```
VITE_API_BASE_URL=http://localhost:8080
```

## Routes
- /login
- Client: /client/dashboard, /client/transfer, /client/operations/:rib
- Agent guichet: /agent/create-client, /agent/create-account

## Comptes de test (seed backend)
- agent / agent123
- client / client123
