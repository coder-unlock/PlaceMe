# PlaceMe — Campus 2 Corporate Training Repo

A mini campus placement portal used as the running example for the
**25-hour Interview Preparation** training by **Campus 2 Corporate**.

Students clone this repo on Day 1 and grow it across the sessions.

---

## Stack

- **Backend:** Java 17, Spring Boot 3, Spring Data JPA, Spring Security, JWT, MySQL 8
- **Frontend:** React 18 + Vite + React Router + Axios
- **Infra:** Docker, docker-compose, GitHub Actions CI

---

## Quick start

### All-in-one (recommended)
```bash
docker compose up --build        # starts MySQL + backend + frontend
# frontend: http://localhost:5173
# backend : http://localhost:8080
# mysql   : localhost:3306  (user placeme / pass placeme / db placeme)
```

### Local dev (needs a MySQL on :3306 with db=placeme, user=placeme, pass=placeme)
```bash
cd backend  && mvn spring-boot:run
cd frontend && npm install && npm run dev
```
Override DB on the command line if needed:
`DB_URL=jdbc:mysql://host:3306/placeme DB_USER=foo DB_PASS=bar mvn spring-boot:run`

---

## Seeded accounts

| Role      | Email             | Password  |
|-----------|-------------------|-----------|
| Admin     | admin@c2c.io      | admin123  |
| Student   | priya@c2c.io      | pass1234  |
| Recruiter | hr@infy.com       | pass1234  |

---

## REST API

| Method | Path                           | Auth           | Purpose                         |
|--------|--------------------------------|----------------|---------------------------------|
| POST   | /api/auth/signup               | public         | Create user, returns JWT        |
| POST   | /api/auth/login                | public         | Login, returns JWT              |
| GET    | /api/jobs                      | public         | List jobs                       |
| GET    | /api/jobs/{id}                 | public         | Job detail                      |
| POST   | /api/jobs                      | RECRUITER/ADMIN| Post a job                      |
| POST   | /api/applications              | STUDENT        | Apply to a job                  |
| GET    | /api/applications/mine         | STUDENT        | My applications                 |
| GET    | /api/applications/job/{jobId}  | RECRUITER/ADMIN| Applicants for a job            |

---

## Talking to MySQL

```bash
# SQL shell inside the container
docker exec -it placeme-mysql-1 mysql -uplaceme -pplaceme placeme

# Or connect from MySQL Workbench / DBeaver on your Mac:
#   host:     127.0.0.1
#   port:     3306
#   user:     placeme
#   password: placeme
#   schema:   placeme
```
Data persists in the named volume `placeme_mysql_data` across restarts.
`docker compose down -v` wipes it.

---

## Lifecycle cheatsheet

```bash
docker compose up --build -d      # start everything
docker compose logs -f backend    # tail backend
docker compose ps                 # status
docker compose restart backend    # pick up code change (after rebuild)
docker compose stop               # pause
docker compose down               # stop + remove containers (data kept)
docker compose down -v            # full wipe (data gone)
```

Troubleshooting:
- **Port 3306 already in use** — change `3306:3306` → `3307:3306` in `docker-compose.yml`.
- **Backend keeps restarting** — MySQL isn't healthy yet; `docker compose logs mysql` to check.
- **`Communications link failure`** — backend started before MySQL; `docker compose restart backend`.

---

## Project structure

```
PlaceMe/
├── backend/          Spring Boot 3 + JPA + Security + JWT (Java 17, Maven)
│   └── src/main/java/.../  controller · service · repository · model · dto · config
├── frontend/         React 18 + Vite + React Router + Axios
│   ├── src/pages/    Home · Login · Signup · Jobs · PostJob · Applicants · MyApplications
│   ├── src/components/  NavBar
│   ├── src/services/ auth · jobs · applications (axios singleton w/ JWT interceptor)
│   └── nginx.conf    serves build + proxies /api/* to backend:8080
├── docker-compose.yml   MySQL 8 + backend + frontend (health-gated startup)
├── docs/             training materials (.md hand-written, .docx/.pptx generated — see CLAUDE.md)
└── assets/           brand logos used by the doc builders
```

Architecture, auth flow and non-obvious conventions are documented in `CLAUDE.md`.

---

