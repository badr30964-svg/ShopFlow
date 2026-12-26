# ShopFlow React Web Application

## 1. Overview

The web client is a React application built with Vite. It talks to the Spring Boot API over JSON, keeps the access token in memory plus a stored session, and applies the same role rules as the backend (the server still enforces them; the UI only hides what a role cannot use).

## 2. Folder Structure

```text
frontend/src/
├── auth/            session provider, context and the useAuth hook
├── components/      shared presentational components
├── hooks/           data loading hook
├── layouts/         application shell with navigation and sync status
├── pages/           one component per screen
├── routes/          route table and route guards
└── services/        API client, endpoint wrappers, offline queue
```

## 3. Layers

- `services/apiClient.js` is the only place that talks to `fetch`. It adds the bearer token, unwraps the standard response envelope, and turns error responses into an `ApiError` with the server message and field errors.
- `services/shopService.js` groups endpoints by module (catalog, inventory, sales, customers, suppliers, purchases, returns, reports, settings, users).
- `hooks/useApiData.js` loads data for a page, exposes `loading` and `error`, and offers `reload`.
- `auth/AuthContext.jsx` stores the session, exposes `signIn`, `signOut`, `isManager`, and clears the session when the API answers 401.

## 4. Routing and Roles

| Route | Screen | Who |
|---|---|---|
| `/login` | Sign in | anyone |
| `/` | Dashboard | manager |
| `/pos` | Point of sale | cashier and manager |
| `/sales` | Sales history and detail | cashier and manager |
| `/products` | Catalogue; editing is manager-only | both, writes manager |
| `/inventory` | Balances, low stock, movements | both, movements manager |
| `/customers` | Customer records and balances | both, edits manager |
| `/suppliers`, `/purchases` | Purchasing | manager |
| `/returns` | Return requests and approvals | both, approvals manager |
| `/reports` | Reports | manager |
| `/settings`, `/users` | Configuration and user management | manager |

A cashier who opens a manager route is redirected to the point of sale, and the backend refuses the call anyway.

## 5. Point of Sale

The POS screen builds a cart in the browser, creates a draft sale on the server, confirms it (which deducts stock), then records the payment and shows the receipt. Prices always come from the server catalogue.

## 6. Offline Behaviour

`services/offlineQueue.js` keeps unsold offline sales in `localStorage` under `shopflow.pendingSales`. Each queued sale carries a client transaction id. When the browser comes back online the shell posts the queue to `POST /api/v1/sales/sync` and reports how many synced, duplicated or conflicted. Conflicts stay in the queue and stay visible.

## 7. Configuration

`VITE_API_BASE_URL` must point at the API root, for example `http://localhost:8090/api/v1`. See `.env.example`.

## 8. Running and Building

```bash
cd frontend
npm install
npm run dev      # development server on 5173
npm run build    # production bundle in dist/
npm run lint     # eslint
```
