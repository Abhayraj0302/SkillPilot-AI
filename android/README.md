# SkillPilot

> **AI Career Operating System** that continuously builds an evidence-based picture of a person's skills, compares it with a target role, finds the gaps, generates a roadmap, and keeps adapting as new evidence arrives.

This README is the single source of context for humans and for LLM / coding agents working in this repository. **Read it fully before generating or changing code.**

---

## 0. Quick summary (TL;DR for LLMs)

| Item                      | Value                                                                                     |
|---------------------------|-------------------------------------------------------------------------------------------|
| Product                   | SkillPilot: AI career + workforce platform (startup project)                              |
| Current scope             | **Student portal only** (other portals are future work)                                   |
| Repo type                 | Monorepo: `android/`, `backend/`, `docs/`                                                 |
| Mobile app                | Native Android, **Kotlin + Jetpack Compose**, MVVM / feature-based Clean-ish architecture |
| Backend                   | **FastAPI (Python)** + Beanie/Motor on MongoDB Atlas, REST under `/api/v1`                |
| Database                  | **MongoDB Atlas**, database named `skillpilot_androidDB`                                  |
| AI service (later)        | Python (FastAPI) service for LLM / RAG, called only by the Spring Boot backend            |
| Environment               | Local development only. **No Docker, no CI, no deployment config yet**                    |
| Android package (current) | `com.example.android` (planned rename to `com.skillpilot.app`)                            |
| Core principle            | **Evidence before claims**: never treat a self-declared skill as verified fact            |

**Status legend used in this file**

- **Built**: exists in the repo now.
- **Planned**: agreed design, not implemented yet.
- **Future**: out of current scope; do not build unless asked.

---

## 1. What SkillPilot is

SkillPilot started as an AI career platform that analyzes a resume against a job description, finds missing skills and produces a learning roadmap. It has grown into a broader vision:

> One platform connecting education, skills, careers, academia and industry through evidence-backed skill intelligence, opportunities, collaboration workflows and workforce insights.

It is **not** just a resume checker, a job board, an LMS or a chatbot. Those are components of a coordinated ecosystem.

### 1.1 The core loop

```
CONNECT -> COLLECT -> UNDERSTAND -> BUILD CAREER GRAPH -> MEASURE REAL SKILLS
-> COMPARE WITH CAREER GOAL -> FIND SKILL GAPS -> CREATE ROADMAP
-> LEARN -> BUILD -> PRACTICE -> VERIFY -> TRACK -> DETECT SKILL DECAY
-> UPDATE ROADMAP -> REPEAT
```

### 1.2 Who it is for (long-term)

| Portal / role               | Purpose                                                                                                                   |
|-----------------------------|---------------------------------------------------------------------------------------------------------------------------|
| **Student** (current focus) | Profile, skills with evidence, assessments, resume/JD analysis, skill gap, roadmap, learning, internships/jobs, portfolio |
| Professional                | Upskilling, job switching, promotion readiness                                                                            |
| Faculty / academician       | Faculty development, industry engagement, curriculum insight                                                              |
| Institution                 | Cohort skills, placements, partnerships, reports                                                                          |
| Industry / employer         | Demand, jobs, internships, candidate discovery                                                                            |
| Platform admin              | Governance, moderation, audit                                                                                             |

One product, multiple role experiences, shared infrastructure, explicit permissions. A user may hold several roles; organization context stays explicit.

### 1.3 Differentiator (hypothesis, not proven)

An **industry-to-curriculum feedback loop**: employer demand is normalized, compared with verified student competencies, and turned into explainable skill-gap insights for students and faculty. This needs validation with real institutions and employers.

---

## 2. Current scope: Student portal

Build the Student section completely and correctly first. Do **not** build other portals yet.

### 2.1 Student features

| Feature            | What it does                                                          |
|--------------------|-----------------------------------------------------------------------|
| Auth               | Register, login, JWT access + refresh token, logout, `/me`            |
| Onboarding         | Consent, college selection, interests                                 |
| Profile            | Student profile, academic details                                     |
| Skills             | Claimed skills, evidence items, proficiency bands                     |
| Assessment         | Quizzes / skill assessments, attempts, scores                         |
| Resume             | Upload, parse status, review and correct parsed data                  |
| Career goal        | Target role, paste a job description, extract required skills         |
| Skill gap          | Compare requirements with evidence, explain each gap and its priority |
| Roadmap            | Versioned learning roadmap with milestones and tasks                  |
| Learning           | Courses and resources, enrollments, progress                          |
| Opportunities      | Internships / jobs, applications, application status                  |
| Portfolio          | Projects and credentials                                              |
| Assistant          | AI career chat (later backed by a Python RAG service)                 |
| Notifications      | In-app notifications                                                  |
| Dashboard          | Home screen summarizing the above                                     |
| Settings / Privacy | Preferences, data export, data deletion                               |

### 2.2 MVP loop (build this first end to end)

```
Sign up -> profile -> upload resume -> choose target role / paste JD
-> evidence-based skill gap (explained) -> roadmap -> track progress
```

MVP acceptance highlights: secure account and profile; resume upload with correctable extracted fields; JD parsing with inspectable requirements; every gap explained with the evidence used; bounded roadmap with milestones; every score/estimate has source, timestamp and confidence; users can export or delete their data.

### 2.3 Recommended build order

1. Backend auth + Android auth (first real vertical slice)
2. Onboarding + profile
3. Resume -> career goal / JD -> skill gap -> roadmap (core MVP loop)
4. Skills evidence + assessments
5. Dashboard, learning, opportunities, portfolio
6. AI assistant (Python RAG service), then GitHub integration

Each step must produce a **complete, testable workflow**, not a pile of disconnected screens.

---

## 3. Product principles (must be respected by all code)

1. **Evidence before claims.** Keep three separate concepts, never merge them:
   - **Claimed skill**: what the user says they know.
   - **Observed evidence**: what authorized artifacts show (projects, repos, learning activity).
   - **Assessed skill**: result of a structured, versioned assessment.
2. **Explain every score**: show evidence used, confidence, timestamp and limitations.
3. **Missing evidence is not missing skill.** Low activity is not proof of low ability or of forgotten skills.
4. **Use bands + confidence, not a single opaque 0-100 score.** Bands: Beginner, Developing, Intermediate, Advanced.
5. **Deterministic code for deterministic tasks; AI for language, extraction, synthesis.** AI never decides permissions and never writes unvalidated data.
6. **Privacy by default.** Explicit consent, minimal data, disconnect / export / delete controls. No reading of private messages and no covert surveillance.
7. **Decision support, not guarantees.** Never promise job outcomes or claim scientific precision.
8. **Start simple.** Modular monolith first; no premature microservices, graph DB or extra infrastructure.

---

## 4. Architecture

### 4.1 System overview

```
 Android app (Kotlin, Compose)
        |  HTTPS / JSON, JWT
        v
 FastAPI backend  (Python + Beanie/Motor, REST /api/v1)
        |
        v
   MongoDB Atlas
  (DB: skillpilot_androidDB)
```

- The Android app talks **only** to the Spring Boot backend.
- The Python AI service is **never** called directly by the app and never touches MongoDB with user authority; the backend passes it a minimal, authorized context packet.
- Authorization is enforced in the backend, not by the client and not by AI.

### 4.2 Why a modular monolith

The original design docs describe a large microservices target (identity, student, skill, assessment, career, learning, opportunity, recruitment, collaboration, credential, analytics, notification, document, AI services). That is the long-term direction, but a small team should **not** run 16+ services on day one. Decision: **one Spring Boot app with strict feature modules**, each owning its data. Split a module into its own service only when scale, security isolation or team ownership justifies it.

### 4.3 Stack decisions vs. the original design docs

The original PDFs proposed Next.js / NestJS / PostgreSQL. **This project deliberately uses:**

| Concern    | Original proposal         | **Actual choice**                           |
|------------|---------------------------|---------------------------------------------|
| Client     | Next.js web portals       | **Native Android (Kotlin + Compose)** first |
| Backend    | NestJS                    | **Python FastAPI**                          |
| Database   | PostgreSQL                | **MongoDB Atlas (`skillpilot_androidDB`)**  |
| AI service | Python FastAPI            | Python FastAPI (unchanged, planned)         |
| Deployment | Docker / Kubernetes later | Local only for now                          |

The product concepts, entities and principles from the PDFs still apply; only the technology differs. Where the PDFs say "table", read "collection".

---

## 5. Tech stack

### 5.1 Android app (`android/`)

| Layer         | Technology                                                                                |
|---------------|-------------------------------------------------------------------------------------------|
| Language / UI | Kotlin, Jetpack Compose, Material 3                                                       |
| Architecture  | MVVM, feature-based, `data / domain / presentation` per feature                           |
| DI            | Hilt                                                                                      |
| Networking    | Retrofit + OkHttp (logging, auth interceptor, token authenticator), kotlinx.serialization |
| Local storage | Room (selected caches), DataStore (tokens, preferences)                                   |
| Async         | Kotlin Coroutines + Flow (`StateFlow` for UI state)                                       |
| Navigation    | Navigation Compose, single Activity                                                       |
| Images        | Coil                                                                                      |
| Build         | Gradle (Kotlin DSL) + version catalog `gradle/libs.versions.toml`                         |

Local dev base URL (emulator): `http://10.0.2.2:8000/api/v1/`. Cleartext HTTP is allowed only for `10.0.2.2` / `localhost` via `network_security_config.xml`.

### 5.2 Backend (`backend/`)

| Layer        | Technology                                                                         |
|--------------|------------------------------------------------------------------------------------|
| Framework    | Python FastAPI                                                                     |
| Security     | JWT (access + rotating refresh tokens), Passlib / Argon2 / BCrypt password hashing |
| Data         | MongoDB Atlas (`skillpilot_androidDB`), Beanie / Motor ODM                         |
| Validation   | Pydantic                                                                           |
| API docs     | OpenAPI (Swagger UI)                                                               |
| Local config | `.env` (never committed)                                                           |

### 5.3 AI service (**Planned / Future**)

Python + FastAPI. Responsibilities: resume and JD extraction, skill normalization, RAG-based assistant, roadmap drafting. Model access goes through a provider-neutral gateway so local models (e.g. Ollama) and hosted APIs are swappable. All model output is validated against a schema before being stored.

---

## 6. Repository layout

```
skillpilot/                  <- git root (only one repo)
├── README.md                <- this file
├── .gitignore               <- covers both android/ and backend/
├── android/                 <- Android Studio project
├── backend/                 <- Spring Boot project (planned)
└── docs/                    <- PRDs, API notes, design PDFs
```

Open `android/` in Android Studio. Open `backend/` in IntelliJ IDEA (or VS Code). Do not edit the same files from two IDEs at once. Commit from the repo root.

### 6.1 Android source tree (**Built**: scaffold with compilable stubs)

Base package currently `com.example.android`.

```
app/src/main/java/<package>/
├── SkillPilotApp.kt              # @HiltAndroidApp
├── MainActivity.kt               # single activity -> AppNavGraph
├── core/
│   ├── base/        BaseViewModel, UiEvent, UiState
│   ├── database/    AppDatabase, Converters
│   ├── datastore/   TokenManager, UserPrefs
│   ├── di/          NetworkModule, DatabaseModule, DataStoreModule, RepositoryModule
│   ├── navigation/  AppNavGraph, AuthNavGraph, OnboardingNavGraph, MainNavGraph,
│   │                BottomNavItem, Routes
│   ├── network/     ApiResponse, NetworkResult, SafeApiCall, AuthInterceptor, TokenAuthenticator
│   ├── ui/
│   │   ├── components/  SPButton, SPTextField, SPTopBar, SPCard, LoadingView, ErrorView,
│   │   │                EmptyState, SkillChip, EvidenceBadge, ProgressRing
│   │   └── theme/       Color, Type, Shape, Theme
│   └── util/        Constants, Extensions, DateUtils, FileUtils, Validators
└── feature/
    ├── auth/  onboarding/  profile/  skills/  assessment/  resume/  careergoal/
    └── skillgap/  roadmap/  learning/  opportunities/  portfolio/  assistant/
        notifications/  dashboard/  settings/
```

Every feature uses the same shape:

```
feature/<name>/
├── data/
│   ├── remote/            <F>Api.kt, dto/*.kt
│   ├── local/             Entity + Dao (only where offline cache is needed)
│   ├── mapper/            <F>Mapper.kt   (DTO -> domain model)
│   └── repository/        <F>RepositoryImpl.kt
├── domain/
│   ├── model/             pure Kotlin models
│   ├── repository/        <F>Repository.kt (interface)
│   └── usecase/           one class per action, operator fun invoke()
└── presentation/
    ├── <screen>/          <Screen>Screen.kt, <Screen>ViewModel.kt, <Screen>UiState.kt
    └── components/
```

**Current status:** Auth is being wired end-to-end to the Python FastAPI backend per CONTRACT v1 (email+password signup, login, rotating token refresh, logout, `/auth/me`).

Navigation: Auth graph -> Onboarding graph (first run) -> Main graph. Bottom navigation: **Dashboard, Skills, Roadmap, Opportunities, Profile**. Dashboard is the start destination of the main graph.

### 6.2 Backend source tree (**Planned**)

Base package `com.skillpilot.backend`, package-by-feature:

```
src/main/java/com/skillpilot/backend/
├── SkillPilotApplication.java
├── common/   config/ security/ exception/ response/ audit/ util/
└── <module>/  controller/ service/ repository/ model/ dto/ mapper/
```

Modules: `auth, user, student, organization, skill, assessment, resume, careergoal, skillgap, roadmap, learning, opportunity, portfolio, notification, integration, ai, privacy, storage`.

---

## 7. Architecture rules (mandatory)

### Android

1. Dependency direction: `presentation -> domain <- data`. `domain/` is pure Kotlin: no Android, Retrofit or Room imports.
2. Screens never touch Retrofit or Room. Flow: Screen -> ViewModel -> UseCase -> Repository (interface) -> RepositoryImpl -> Api / Dao.
3. DTOs live only in `data/`. Screens and ViewModels use domain models.
4. Each ViewModel exposes one `StateFlow<XUiState>` plus a one-shot event channel (`UiEvent`) for snackbars and navigation.
5. Features must not import another feature's `data/` or `presentation/`. Shared code goes to `core/` or a shared domain model.
6. Tokens are stored via `TokenManager` (DataStore). `AuthInterceptor` attaches the access token; `TokenAuthenticator` handles refresh.
7. Edit incrementally. Do not rewrite or reformat unrelated files.

### Backend

1. A module may call another module's **service**, never its repository.
2. Controllers expose **DTOs only**, never `@Document` classes.
3. Derive `userId` from the JWT. **Never trust a user id sent by the client.**
4. All queries are scoped to the authenticated user (and org where relevant).
5. Services own business rules; controllers stay thin.
6. AI output is validated before it is persisted. AI never grants access or changes ownership.

---

## 8. Database: single MongoDB database `skillpilot`

One database for the whole startup, all portals included. Collections are plural snake_case. Every document has `_id` (ObjectId), `createdAt`, `updatedAt`; add `deletedAt` where soft delete matters. MongoDB does not enforce foreign keys, so the service layer must verify referenced ids.

### 8.1 Collections (Student scope + shared)

| Domain        | Collections                                                                          |
|---------------|--------------------------------------------------------------------------------------|
| Identity      | `users`, `refresh_tokens`, `consents`, `audit_events`                                |
| Organization  | `organizations`                                                                      |
| Student       | `student_profiles`                                                                   |
| Skills        | `skills` (global taxonomy), `user_skill_claims`, `evidence_items`, `skill_estimates` |
| Assessment    | `assessments`, `attempts`                                                            |
| Career        | `resumes`, `career_goals`, `job_descriptions`, `skill_gaps`, `roadmaps`              |
| Learning      | `courses`, `enrollments`                                                             |
| Opportunities | `opportunities`, `applications`                                                      |
| Portfolio     | `portfolio_items`                                                                    |
| Assistant     | `chat_sessions`, `chat_messages`                                                     |
| Other         | `notifications`                                                                      |

### 8.2 Embedded vs referenced

```
student_profiles   academics{degree,branch,year,cgpa,graduationYear}, interests[], preferences{weeklyHours,location}
assessments        questions[{qId,text,type,options[],correctIndex,skillId}]
attempts           responses[{qId,selected,correct}], score, startedAt, submittedAt
resumes            parsed{summary,education[],experience[],projects[],skills[]}, parseStatus
job_descriptions   requiredSkills[{skillId,name,importance: REQUIRED|PREFERRED}]
skill_gaps         items[{skillId,requiredLevel,currentBand,priority,reason,evidenceIds[]}]
roadmaps           items[{itemId,skillId,title,taskType,status,dueAt,rationale}], version
applications       statusHistory[]
```

Embed what is read together and owned by the parent. Reference what is shared, large or independently queried (users, skills, courses, opportunities, goals).

### 8.3 Key fields

```
users              email(unique), passwordHash, name, roles[], status, orgId?, onboardingDone, lastLoginAt
refresh_tokens     userId, tokenHash, deviceInfo, expiresAt, revokedAt
consents           userId, scope, grantedAt, revokedAt, policyVersion
organizations      name, type(COLLEGE|COMPANY), domain
skills             canonicalName(unique), aliases[], category, parentSkillId?
user_skill_claims  userId, skillId, claimedLevel, source
evidence_items     userId, skillId, sourceType(PROJECT|ASSESSMENT|GITHUB|CREDENTIAL), sourceRef, strength, observedAt
skill_estimates    userId, skillId, band, confidence, methodVersion, computedAt     (versioned snapshots)
career_goals       userId, targetRole, targetCompany?, targetDate?, status
enrollments        userId, courseId, progress, status
applications       userId, opportunityId, status, appliedAt
chat_messages      sessionId, role(USER|ASSISTANT), content, createdAt
```

`skill_estimates` and `roadmaps` are **versioned**: write a new document instead of overwriting history.

### 8.4 Indexes

Unique: `users.email`, `student_profiles.userId`, `skills.canonicalName`, `user_skill_claims(userId,skillId)`, `enrollments(userId,courseId)`, `applications(userId,opportunityId)`. TTL: `refresh_tokens.expiresAt`. Compound: `evidence_items(userId,skillId,observedAt)`, `skill_estimates(userId,skillId,computedAt desc)`, `chat_messages(sessionId,createdAt)`, `notifications(userId,read,createdAt)`. Plain `userId` / `goalId` indexes on the rest.

---

## 9. API conventions

- REST under `/api/v1`, JSON only.
- Consistent envelope: `{ success, data, error }` (mirrored by Android `ApiResponse`).
- Pagination on list endpoints; validation on all inputs; request IDs / correlation IDs; idempotency keys for retryable writes.
- Auth: access JWT (short-lived) in `Authorization: Bearer`, rotating refresh token, logout revokes the refresh token.

Planned endpoint families:

```
/auth        POST register | login | refresh | logout,  GET me
/profile     GET, PATCH
/resumes     POST, GET /:id, DELETE /:id
/career-goals            GET, POST, PATCH
/job-descriptions        POST, GET /:id
/career-goals/:id/gap-analysis   POST
/skills  /evidence  /skill-estimates
/assessments  /assessments/:id/submit
/roadmaps  /roadmap-items/:id
/courses  /enrollments
/opportunities  /applications
/portfolio
/assistant/chat
/notifications
/data-export  /data-deletion
```

Exact paths and payloads must be agreed in an API contract before implementation.

---

## 10. AI and intelligence design (Planned)

- **Use code for:** auth, permissions, sync state, deduplication, simple scoring, validation, scheduling.
- **Use AI for:** resume/JD extraction, ambiguous skill mapping, evidence synthesis, roadmap drafting, conversational guidance.
- **Skill gap flow:** pick target role or paste JD -> extract and normalize required skills -> retrieve permitted evidence -> evaluate proficiency and evidence quality -> compute gaps with confidence -> prioritized roadmap -> track and reassess. Rank gaps by role importance, evidence gap, prerequisites, time horizon and learning cost; a missing preferred skill must not outrank a missing required skill.
- **Recommendation pipeline:** authorized request -> retrieve permitted profile/evidence -> normalize -> rules + scoring + optional AI reasoning -> validate against policy and evidence -> return explanation and confidence -> persist a versioned recommendation with feedback.
- **RAG safeguards:** filter by user/tenant *before* retrieval; treat resumes, READMEs and JDs as **untrusted input** (prompt-injection risk); keep source references; send only a bounded context packet, never the full history.
- **Skill decay** is only an activity signal, not proof of forgetting; prefer reassessment.
- **Agents (later):** logical roles (orchestrator, resume/JD analysis, evidence/skill, roadmap, assessment). They may summarize, classify, extract, recommend and draft. They must **not** grant access, change memberships, issue credentials, or make final decisions.

---

## 11. Security and privacy

- Hash passwords (BCrypt/Argon2); short-lived access tokens; refresh-token rotation and revocation.
- Authorize every request on the server; enforce ownership on every resource; never trust client-supplied ids.
- Validate all input; rate-limit auth endpoints; keep file uploads private with type/size limits.
- Never log tokens, passwords, resume contents or private documents.
- Consent is recorded; users can export and delete their data (including files, embeddings and cached summaries).
- Secrets live in environment files that are git-ignored (`.env`, `application-local.yml`, `google-services.json`, keystores). Commit only `.env.example`.

---

## 12. UI / design direction (Student app)

A 24-screen student Figma design exists. It is being restyled toward a calmer, premium look:

- Sage / off-white surfaces, **lime accent**, big rounded cards, pill chips, thin large numerals, hatched progress bars.
- Shared components live in `core/ui/components` (`SPButton`, `SPCard`, `SkillChip`, `EvidenceBadge`, `ProgressRing`, ...). Use them instead of ad-hoc composables.
- `EvidenceBadge` distinguishes **Claimed / Observed / Assessed** skills visually. This distinction is core to the product.
- Support light and dark themes through `SkillPilotTheme`.

---

## 13. Running locally

> No Docker, no cloud. Everything runs on the developer machine.

**Prerequisites:** Android Studio (latest stable), JDK 21, MongoDB running locally (`mongodb://localhost:27017`) or a free Atlas cluster, Git.

```bash
# Android
# open android/ in Android Studio -> Gradle sync -> run on emulator
# ./gradlew clean app:assembleDebug     (from android/)

# Backend (once scaffolded)
# cd backend && ./mvnw spring-boot:run     (or ./gradlew bootRun)
# API:     http://localhost:8000/api/v1
# Swagger: http://localhost:8000/docs
```

Emulator reaches the host machine at `10.0.2.2`. A physical phone needs the laptop's LAN IP instead.

Backend environment (see `.env.example`):

```
MONGO_URI=mongodb+srv://.../skillpilot_androidDB
JWT_SECRET=change-me-in-local-only
JWT_ACCESS_TTL_MIN=15
JWT_REFRESH_TTL_DAYS=7
```

---

## 14. Git workflow

- Single monorepo, `main` branch, commit from the repo root.
- Prefix commit messages with the area: `android:`, `backend:`, `docs:`.
- Commit after each completed step; never commit secrets, `local.properties`, build folders or keystores.

---

## 15. Roadmap

**Original product versions (long-term vision):** V1 core career platform -> V2 advanced student intelligence -> V3 professional intelligence -> V4 academia-industry connect -> V5 employer and workforce intelligence -> V6 AI intelligence ecosystem -> V7 unified ecosystem.

**Implementation phases for this repo:**

| Phase | Focus                                                              | Status         |
|-------|--------------------------------------------------------------------|----------------|
| A     | Monorepo, Android MVVM scaffold (16 features, 35 screens, DI, nav) | **Built**      |
| B     | Backend scaffold + auth (JWT) + MongoDB schema                     | Planned (next) |
| C     | Android auth, onboarding, profile wired to backend                 | Planned        |
| D     | Resume -> JD -> skill gap -> roadmap (core MVP loop)               | Planned        |
| E     | Skills evidence, assessments, dashboard                            | Planned        |
| F     | Learning, opportunities, portfolio                                 | Planned        |
| G     | AI assistant (Python RAG service), GitHub evidence integration     | Planned        |
| H     | Hardening: tests, security review, accessibility, deployment       | Future         |

---

## 16. Out of scope for now (do NOT build unless asked)

- Faculty, institution, employer and admin portals
- Microservices split, Kubernetes, Docker, CI/CD, cloud deployment
- Separate graph database, vector database, search cluster, Kafka
- Web (Next.js) client
- LinkedIn / LeetCode scraping or unofficial APIs (GitHub is the first integration candidate; verify current API terms first)
- Predictive scores such as dropout risk, fully autonomous career decisions, opaque scoring
- Blockchain credentials

---

## 17. Known open decisions

- Rename Android package `com.example.android` -> `com.skillpilot.app` (best done before real code grows).
- Backend language: Java vs Kotlin.
- Skill taxonomy source and licensing; scoring formulas and confidence calibration (prototype only after evaluation data exists).
- File storage for resumes (local disk now, S3-compatible later) and retention policy.
- Which local LLM / provider to benchmark first for the AI service.
- Unique feature count: the original catalogue's raw total (827 entries) contains overlaps and is **not** a verified unique-feature count.

---

## 18. Instructions for LLMs and coding agents

1. **Read sections 0, 3, 6 and 7 before writing code.** Respect the architecture rules in section 7.
2. **Stay inside the current scope** (Student portal, Android first). Ask before adding anything from section 16.
3. **Match existing structure and naming.** New features follow the feature template in section 6.1. Do not create parallel structures.
4. **Prefer small, targeted edits** to existing files. Do not rewrite or reformat code that is not part of the task.
5. **Treat `domain/` as pure Kotlin** and DTOs as `data/`-only.
6. **Never hardcode secrets or tokens.** Local base URL lives in `core/util/Constants.kt`.
7. **Keep claimed / observed / assessed skills separate** in models, APIs, UI and AI prompts.
8. **When a requirement is ambiguous, state your assumption briefly** and continue with the simplest option that fits section 3.
9. After each task: the project must build (`./gradlew app:assembleDebug` for Android), and you should list files created or changed.
10. Mark anything you invent that is not in this README as an assumption.

---

## 19. Glossary

| Term              | Meaning                                                                           |
|-------------------|-----------------------------------------------------------------------------------|
| Claimed skill     | Self-reported knowledge or level                                                  |
| Observed evidence | Authorized artifacts or activity supporting a skill (projects, commits, learning) |
| Assessed skill    | Result of a structured, versioned assessment                                      |
| Skill estimate    | Versioned inference: band + confidence + method + timestamp                       |
| Skill gap         | Difference between a role's required skills and the user's current evidence       |
| Career graph      | Linked representation of skills, roles, projects, evidence, goals and resources   |
| Roadmap           | Versioned plan of tasks and milestones that closes skill gaps                     |
| RAG               | Retrieval-augmented generation: retrieve permitted sources to ground model output |
| Context packet    | Bounded, task-specific data sent to an AI component                               |
| Modular monolith  | One deployable app with strict internal module boundaries                         |
| Tenant / org      | Institution or company boundary for data isolation (future multi-portal use)      |

---

## 20. Source documents

This README consolidates two project documents kept in `docs/`:

1. **SkillPilot AI: Complete Product and Technical Dossier**: full ecosystem vision (six portals, 11 engines, feature catalogue, microservices target, workflows, security, roadmap).
2. **SkillPilot Complete Project Documentation (V1 + V2)**: V1 (existing, separate project with resume/JD analysis, roadmap, RAG assistant) and V2 (evidence-based career OS: skill evidence model, GitHub integration, adaptive roadmaps, assessments, agent architecture).

V1 is a separate, older project and must stay independent; this repository is the new build. Statements in those documents are proposals unless marked as built here.
