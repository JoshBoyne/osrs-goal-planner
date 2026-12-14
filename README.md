## OSRS Goal Planner

A full-stack cloud application for planning Old School RuneScape goals

- **Live site:** http://osrs-goal-planner-frontend.s3-website-us-east-1.amazonaws.com

> The app runs in an AWS Learner Lab account, so the live site only works while the lab session is running.

----

## Features

- Create, view, edit and delete goals (skill levels or items), with validation on both the frontend and backend
- Filter goals by type (skill or item) and by status (in progress or completed)
- Progress view: enter an OSRS username to see the current level, XP, XP remaining, percentage complete and estimated hours
- Admin login: anyone can view goals, but only the admin can create, edit or delete them

---

## Architecture

<img width="1043" height="382" alt="image" src="https://github.com/user-attachments/assets/d8559904-3159-4dca-9816-08b33289aabe" />

| Folder | Purpose |
|---|---|
| `osrs-tools/` | Library: XP formulas, hiscores client and parser, caching, goal progress calculator |
| `backend/` | Spring Boot REST API that uses the library |
| `frontend/` | React (Vite) app using React-Bootstrap |
| `.github/workflows/` | CI/CD pipeline (GitHub Actions) |


---

### The library (`osrs-tools`)

A reusable library with no Spring dependency, used by the backend for the progress feature:

- `XpCalculator`: the OSRS XP table, level for XP, XP remaining and percentage complete
- `HiscoresClient` and `HiscoresParser`: fetches and parses a player's stats from the hiscores API
- `CachingHiscoresSource`: caches lookups for 5 minutes so the hiscores aren't repeatedly hit
- `GoalProgressCalculator`: turns a player's stats and a target level into a progress summary with a time estimate

---

## Tech stack

| Area | Technology |
|---|---|
| Backend | Java 21, Spring Boot, Spring Web, Spring Data JPA, Spring Security, Bean Validation |
| Database | PostgreSQL on Amazon RDS |
| Front-end | React, Vite, React-Bootstrap, React Router |
| Testing | JUnit 5, AssertJ, MockMvc, Mockito (backend); Vitest, React Testing Library (front-end); JaCoCo coverage |
| CI/CD | GitHub Actions |
| Hosting | AWS Elastic Beanstalk (backend), Amazon S3 (front-end), Amazon RDS (database) |

---

## REST API

| Method | Path | Auth | Description |
|---|---|---|---|
| GET | `/api/goals` | public | List goals; optional `?type=SKILL\|ITEM` and `?completed=true\|false` |
| GET | `/api/goals/{id}` | public | Get one goal |
| POST | `/api/goals` | admin | Create a goal |
| PUT | `/api/goals/{id}` | admin | Update a goal |
| DELETE | `/api/goals/{id}` | admin | Delete a goal |
| GET | `/api/goals/{id}/progress?player=NAME` | public | Progress for a skill goal using the live hiscores data |
| GET | `/api/auth/check` | admin | Checks the admin login |
| GET | `/actuator/health` | public | Health check used by the pipeline |

---

## Security

- Any CRUD functionality need an admin login and the credentials come from the environment variables 
- Rate limiting per client address (429) and a 15-minute lockout after repeated failed logins
- A cap of 200 goals to stop the table being flooded
- Input validation on all requests and CORS restricted to the frontends origin

---

## How to run locally

Requirements: Java 21, Maven, Node 22.

**Backend**:

```bash
mvn -pl backend -am spring-boot:run
```

**Front-end:**

```bash
cd frontend
npm install
```

Create `frontend/.env.development` containing:

```
VITE_API_URL=http://localhost:8080
```

```bash
npm run dev
```

The app runs at http://localhost:5173. If the browser shows a CORS error, set `app.cors.allowed-origin=http://localhost:5173` for the backend.

---

## Testing

```bash
mvn verify            # backend + library tests, JaCoCo reports in target/site/jacoco
cd frontend
npm test              # front-end tests
npm run test:coverage # front-end tests with coverage
```

Test types used:

- **Unit tests:** XP maths, parser, caching, validation logic, the rate-limit filter (using a fake clock)
- **API / integration tests:** MockMvc tests covering CRUD, validation, filtering, progress and security rules against the real Spring context
- **Mocked external service:** the hiscores source is mocked so tests never call the real site
- **Front-end tests:** API client, login logic, form validation and components

----

## CI/CD

GitHub Actions (`.github/workflows/ci.yml`):

1. **build-test:** `mvn verify` for the backend and library with JaCoCo coverage reports uploaded
2. **frontend:** lint, tests with coverage and the production build
3. **deploy** (only on merges to `main`, after both jobs pass):
   - uploads the jar to S3, creates a new Elastic Beanstalk version and deploys it
   - smoke-tests `/actuator/health`
   - publishes the front-end build to the S3 website bucket
   - smoke-tests the front-end

Pull requests run the tests only so nothing is deployed until the change is merged.

---

## Data source

Progress data comes from the official [OSRS hiscores](https://secure.runescape.com/m=hiscore_oldschool/overview)
