# FYP Management System

A desktop app for running final-year projects at a university: students form groups and submit proposals, supervisors review progress and grade, and administrators oversee the whole cycle. Built in Java Swing with an MVC architecture for the Software Design & Analysis (SDA) course at FAST-NUCES Peshawar.

[![Build](https://github.com/aazannoorkhuwaja/FYP-Management-System-SDA-Project/actions/workflows/build.yml/badge.svg)](https://github.com/aazannoorkhuwaja/FYP-Management-System-SDA-Project/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/aazannoorkhuwaja/FYP-Management-System-SDA-Project)](https://github.com/aazannoorkhuwaja/FYP-Management-System-SDA-Project/releases/latest)
[![Java 8+](https://img.shields.io/badge/Java-8%2B-orange)](https://adoptium.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

![Student dashboard](docs/screenshots/student-dashboard.png)

## Download and run

1. Install Java 8 or newer, for example [Temurin from Adoptium](https://adoptium.net/). Check it with `java -version`.
2. Download **`FYP-Management-System-1.0.0.jar`** from the [latest release](https://github.com/aazannoorkhuwaja/FYP-Management-System-SDA-Project/releases/latest).
3. Double-click the JAR, or run:
   ```bash
   java -jar FYP-Management-System-1.0.0.jar
   ```

The app keeps its data in a `data/` folder in the directory you start it from: `data/database.dat` for records and `data/documents/` for uploaded files. Delete that folder to reset to the demo data.

### Demo accounts

| Role | Email | Password |
|------|-------|----------|
| Student | `aazan@fast.edu` | `pass123` |
| Student | `munesh@fast.edu` | `pass123` |
| Supervisor | `umer@fast.edu` | `pass123` |
| Admin | `admin@fast.edu` | `admin123` |

## What each role can do

**Students** submit proposals (with duplicate-title checks), request a supervisor, form groups of up to three, find teammates by skill, browse the idea bank, log weekly progress, upload documents with version history, review teammates privately, see deadlines, grades and rubrics, search the project archive, and file complaints.

**Supervisors** accept or decline supervision requests with a reason, define project phases and deadlines, post ideas, give feedback on progress logs and documents, define rubrics, grade students, and read peer reviews.

**Administrators** manage users and groups, set group-size and supervisor limits, publish a global rubric, send inactivity alerts, archive completed projects, and handle complaints.

| Supervisor | Admin |
|---|---|
| ![Supervisor dashboard](docs/screenshots/supervisor-dashboard.png) | ![Admin dashboard](docs/screenshots/admin-dashboard.png) |

## Requirement coverage

| ID | Requirement | Where |
|----|-------------|-------|
| FR-01 | Role-based dashboards | `StudentDashboardFrame`, `SupervisorDashboardFrame`, `AdminDashboardFrame` |
| FR-02 | Profiles with skills and research areas | `ProfileFrame`, `SupervisorProfilesFrame` |
| FR-03 | Supervisor average response time | `RequestController`, `SupervisorProfilesFrame` |
| FR-04 | Groups of up to 3 members (admin-configurable) | `CreateGroupFrame`, `GroupController` |
| FR-05 | Find group members by skill | `MemberListingFrame`, `AvailableStudentsFrame` |
| FR-06 | Idea bank | `IdeaBankFrame`, `IdeaBrowsingFrame` |
| FR-07, FR-08 | Proposal submission with duplicate-title check | `SubmitProposalFrame`, `ProposalController` |
| FR-09, FR-10 | Supervision requests, accept/decline with reason | `SupervisionRequestFrame`, `RequestController` |
| FR-12 | Phases and deadlines | `ProjectPhaseFrame`, `MilestoneTrackingFrame` |
| FR-13 | Document upload with version history | `DocumentListFrame`, `DocumentUploadFrame`, `DocumentController` |
| FR-14, FR-15 | Weekly progress logs and supervisor feedback | `ProgressLogFrame`, `ProgressReviewFrame` |
| FR-16 | Inactivity alerts | `Database.checkInactiveGroups`, Admin → Inactivity Alerts |
| FR-17 | Private peer reviews | `PeerReviewFrame`, `AggregatedReviewsFrame` |
| FR-18 | Rubric-based grading visible to students | `RubricDefinitionFrame`, `GradingFrame`, `StudentGradesFrame`, `RubricViewerFrame` |
| FR-19 | Searchable project archive | `ArchiveManagementFrame`, `ArchiveSearchFrame` |
| FR-20 | Complaints to the admin | `ComplaintFrame`, `ComplaintReviewFrame` |

## Design

- **MVC.** Models in `src/model`, Swing screens in `src/view`, business rules in `src/controller`.
- **Singleton persistence.** `Database` holds all records and saves them to `data/database.dat` with a rolling backup. If the file can't be read, the app restores the backup and keeps the unreadable file aside instead of overwriting it.
- **Inheritance.** `Student`, `Supervisor` and `Admin` extend `User`.
- **Security.** Passwords are stored as SHA-256 hashes, and loading the database only accepts an allow-list of classes.
- **Diagrams.** [Class diagram](docs/legacy/FYP_Class_Diagram_Updated.drawio.png), [SD-01 Group formation and proposal](docs/legacy/Sequence_Diagram_SD-01_Group_Formation_and_Proposal.jpg), [SD-03 Project execution](docs/legacy/SD-03_Project_Execution.drawio.png).

## Build from source

You need a JDK 8 or newer.

```bash
git clone https://github.com/aazannoorkhuwaja/FYP-Management-System-SDA-Project.git
cd FYP-Management-System-SDA-Project
./build.sh          # Windows: build.bat
java -jar dist/FYP-Management-System-1.0.0.jar
```

The build compiles for Java 8, runs all 45 test checks in a temporary folder (your `data/` is never touched), and writes the JAR to `dist/`. Set `SKIP_TESTS=1` to package without testing.

To compile and run without the script:

```bash
mkdir -p bin && find src -name "*.java" | xargs javac -d bin -cp src
java -cp bin Main
```

### Tests

| Test class | Covers |
|---|---|
| `AuthControllerTest` | Login for each role, wrong password, unknown user |
| `DashboardControllerTest` | Admin statistics |
| `IdeaBankControllerTest` | Idea validation and duplicate titles |
| `DocumentControllerTest` | Uploads, stored copies, version history |
| `UseCaseTestSuite` | Basic and alternate flows for UC-01 to UC-04 |

## Releases

Pushing a version tag builds the JAR on GitHub Actions and publishes it as a release, using the notes in `docs/releases/<tag>.md`:

```bash
git tag v1.0.0
git push origin v1.0.0
```

See [CHANGELOG.md](CHANGELOG.md) for what changed in each version.

## Project structure

```text
src/
  Main.java        entry point
  model/           data classes and the Database singleton
  view/            Swing screens and the shared Theme
  controller/      business rules for each feature
  util/            logging and diagnostics
  test/            test classes run by build.sh
docs/              requirements, plans, screenshots, release notes, diagrams
design/            UI design system and poster
build.sh, build.bat
```

## Contributors

- **Aazan Noor Khuwaja** (24P-0706)
- **Munesh Kumar** (24P-0635)
- **Ahmed Asim** (24P-0740)

## License

MIT. See [LICENSE](LICENSE).
