# Virtual Card Payments (Full-Stack Monorepo)

A GitHub-ready demo project that simulates a **Virtual Card Payment** platform with:
- **Backend:** Java **Spring Boot** (REST APIs, JWT auth, role-based access, global exception handling, structured logging, correlation IDs)
- **Database:** **MySQL** (schema + seed data)
- **Customer UI:** **React + TypeScript**
- **Admin UI:** **Angular** (admin console)
- **Infra:** **Docker Compose** (runs MySQL + Backend; frontends run locally)

> Note: This is a demo/simulation. No real PAN/CVV is stored. Cards are represented by a **token** and last4.

## Repo Structure
```
virtual-card-payments/
  backend/                  Spring Boot API
  frontend-react/           Customer UI (React)
  frontend-angular-admin/   Admin UI (Angular)
  infra/                    Docker + DB init scripts
  docs/                     Architecture + ERD notes
```

## Quick Start (Docker: MySQL + Backend)
1. Install Docker Desktop.
2. From the repo root:
```bash
docker compose up --build
```
3. Backend runs at: `http://localhost:8080`
4. Swagger UI: `http://localhost:8080/swagger-ui.html`

Default admin user (seeded):
- email: `admin@demo.com`
- password: `Admin123!`

Default normal user (seeded):
- email: `user@demo.com`
- password: `User123!`

## Run React Customer UI
```bash
cd frontend-react
npm install
npm run dev
```
Then open the printed Vite URL (usually `http://localhost:5173`).

## Run Angular Admin UI
```bash
cd frontend-angular-admin
npm install
npm start
```
Open `http://localhost:4200`.

## API Highlights
- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/cards`
- `GET /api/cards`
- `PATCH /api/cards/{id}/status`
- `POST /api/payments/authorize`
- `POST /api/payments/capture/{authId}`
- `POST /api/payments/refund/{txnId}`
- `GET /api/payments/transactions`
- Admin:
  - `GET /api/admin/users`
  - `GET /api/admin/transactions`
  - `PATCH /api/admin/cards/{id}/freeze`

## Notes
- Uses JWT access tokens. Keep it simple for demo purposes.
- Adds correlation ID via `X-Request-Id` header (or auto-generated). Included in logs and error responses.
- Global exception handling returns consistent JSON errors.

## License
MIT
