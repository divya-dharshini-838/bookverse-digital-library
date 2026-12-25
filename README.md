# BookVerse — Explore. Read. Discover.

A handcrafted, cartoon-inspired **Digital Library Management System** built with **Vue 3, Vuetify 3, Pinia, Vue Router, Axios, Chart.js, Lucide Icons, Java 21, Spring Boot 3.4, Spring Security (JWT), Flyway, SpringDoc OpenAPI (Swagger)**, and **MySQL Server 8.0** (`bookverse_db`).

---

## Key Features
- **Four Role-Based Portals**: `STUDENT`, `FACULTY`, `LIBRARIAN`, and `ADMIN` with strict frontend route guards and backend `@PreAuthorize` enforcement.
- **Public Landing & Auth Flow**: Editorial-cartoon landing page, live library statistics, JWT login/registration, and password change in Profile.
- **Rich Book Catalogue & Details**: Search by title/author/ISBN, filter by department, reading world (category), or availability, toggle grid/list views, view copy-level shelf barcodes, and reserve waitlisted books.
- **Self-Service Loans & Reservations**: Students and Faculty can track upcoming due dates, **renew active loans directly from their dashboard**, manage reservations, and inspect fines/receipts.
- **Staff Circulation Desk**: Issue copies by member code & barcode, quick barcode return, renew, mark lost, and filter the circulation ledger by **Active**, **Overdue**, or **All History**.
- **Catalogue, Copy & Taxonomy Management**: Search books, create/edit/delete titles with cover colors & featured flags, add/edit physical copy conditions & statuses, and manage authors & categories.
- **Member Administration**: Search and filter members by role/status, activate/deactivate accounts, and create new members (Admin only).
- **Fines, Policies & Reports**: Unpaid vs collected ledger summaries, receipt recording, configurable per-role loan policies (Admin), Chart.js analytics, and **one-click CSV exports** for Top Borrowed Titles and Overdue Loans.
- **Creative Cartoon UI & Theme Support**: Warm dotted cream paper aesthetic (`#FFF8E7`), **Dark / Light theme toggle**, smooth hover lifts, and responsive desktop/mobile navigation.

---

## Architecture
```mermaid
flowchart LR
  UI["Vue 3 + Vuetify 3 SPA (Vite)"] -->|"Axios + JWT /api proxy"| SEC["Spring Security + JWT Filter"]
  SEC --> CTRL["REST Controllers (Auth, Public, Catalogue, Circulation, Admin)"]
  CTRL --> SVC["Service Layer & Fine Calculator"]
  SVC --> REPO["Spring Data JPA Repositories"]
  REPO --> DB[("MySQL 8.0 (bookverse_db) + Flyway")]
```

---

## Creative Design Concept
- **Color Palette**: Cream `#FFF8E7` · Deep Purple `#34265C` · Mustard `#F9C74F` · Peach `#FF9874` · Pastel Blue `#CDEBFF` · Mint `#CDEFD5` · Lavender `#E8DCFF` · Charcoal `#252525`.
- **8 Original SVG Cartoon Illustrations** (`frontend/src/components/illustrations/`):
  - `OwlMascot`, `StudentsReadingHero`, `SmilingBooks`, `LibrarianShelf`, `StudentLaptop`, `BookStackStars`, `StudentCelebrating`, `ReadingUnderTree`.

---

## Technology Stack
| Layer | Stack |
| :--- | :--- |
| **Frontend** | Vue 3.5, Vuetify 3.7, Pinia 2.3, Vue Router 4.5, Axios, Chart.js, vue-chartjs, Lucide Icons, Vite 6, Vitest |
| **Backend** | Java 21, Spring Boot 3.4, Spring Security (JWT via jjwt 0.12.6), Spring Data JPA, Flyway, SpringDoc OpenAPI |
| **Database** | MySQL Server 8.0 (`bookverse_db`), H2 MySQL compatibility mode for automated tests |

---

## Screenshots

### Landing Page (Desktop & Mobile)
![BookVerse Landing Page](docs/screenshots/landing.png)
![BookVerse Mobile Landing](docs/screenshots/mobile-landing.png)

### Login Portal
![BookVerse Login](docs/screenshots/login.png)

### Student Dashboard (Desktop & Mobile)
![Student Dashboard](docs/screenshots/student-dashboard.png)
![Student Dashboard Mobile](docs/screenshots/mobile-student-dashboard.png)

### Faculty Dashboard
![Faculty Dashboard](docs/screenshots/faculty-dashboard.png)

### Librarian Dashboard & Circulation Desk
![Librarian Dashboard](docs/screenshots/librarian-dashboard.png)
![Circulation Desk](docs/screenshots/circulation.png)

### Admin Control Room (Light & Dark Mode)
![Admin Dashboard](docs/screenshots/admin-dashboard.png)
![Admin Dashboard Dark Mode](docs/screenshots/admin-dashboard-dark.png)

### Book Catalogue (Dark Mode) & Book Details
![Book Catalogue Dark Mode](docs/screenshots/catalogue-dark.png)
![Book Detail](docs/screenshots/book-detail.png)

### Management Pages & Reports
![Manage Books](docs/screenshots/manage-books.png)
![Manage Members](docs/screenshots/members.png)
![Reports & Analytics](docs/screenshots/reports.png)
![Settings & Policies](docs/screenshots/settings.png)

---

## Demo Accounts
| Role | Email | Password |
| :--- | :--- | :--- |
| **Student** | `student@bookverse.edu` | `Student@123` |
| **Faculty** | `faculty@bookverse.edu` | `Faculty@123` |
| **Librarian** | `librarian@bookverse.edu` | `Librarian@123` |
| **Admin** | `admin@bookverse.edu` | `Admin@123` |

---

## Setup Instructions

### 1. Configure `.env`
Copy `.env.example` to `.env` in the project root and set your MySQL password and JWT secret:
```powershell
Copy-Item .env.example .env
```
> `.env` is ignored by `.gitignore` and must never be committed.

### 2. Start Backend (`http://localhost:8081`)
Spring Boot automatically creates `bookverse_db`, applies Flyway migrations (`V1` + `V2`), and seeds demo accounts:
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
- Swagger UI: `http://localhost:8081/swagger-ui.html`

### 3. Start Frontend (`http://localhost:5175`)
```powershell
cd frontend
npm install
npm run dev
```
> Vite proxies `/api` requests to `http://localhost:8081`. If Vite binds another port (e.g. `5176`), both `5175` and `5176` are included in `CORS_ALLOWED_ORIGINS`.

---

## Tests & Verification Results
```powershell
# Backend tests (JUnit 5, Flyway H2 MySQL mode)
cd backend; .\mvnw.cmd test

# Frontend tests (Vitest + Vue Test Utils) & production build
cd frontend; npm test; npm run build
```
- **Backend tests**: 4/4 passed (`BUILD SUCCESS`)
- **Frontend tests**: 3/3 passed (`vitest run`)
- **Production build**: Passed (`vite build`)
- **Live Browser Verification (Headless Chrome CDP)**:
  - All 4 roles (`ADMIN`, `LIBRARIAN`, `STUDENT`, `FACULTY`) verified end-to-end
  - Light & Dark modes checked across dashboard and catalogue
  - Desktop (`1440×900`) and Mobile (`390×844`) layouts checked: **0 horizontal overflows, 0 JS console errors, 0 failed network requests**
- **RBAC Checks**: 24/24 passed (403 properly returned for unauthorized role access)
- **Live MySQL CRUD Smoke Test**: Create/Read/Update/Delete verified cleanly against `bookverse_db`

---

## Security
- BCrypt password hashing (`BCryptPasswordEncoder`)
- JWT stateless authentication (`jjwt 0.12.6`)
- Role-based access control (`ADMIN`, `LIBRARIAN`, `STUDENT`, `FACULTY`)
- Secrets read strictly from environment variables / local `.env` (verified excluded from Git)
