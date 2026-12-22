# SUCR-RT — Smart University Course Registration & Real-Time Timetable Recovery

A Java 17 Swing + Maven demonstration project for IntelliJ IDEA and coursework on real-time programming with threads.
No external libraries and no database.

## What it does
1. **Welcome page** - animated first screen with the owl mascot and two big choices: **I'm a Student** or **I'm Staff**.
2. **Sign-in** - students use their **matric number + own password**; staff use their **staff ID + password**.
3. **Student portal** (violet, playful)
   - Add / drop courses. A course that **clashes** with one you already have is **not processed**: a warning shows both course codes and the exact overlapping time.
   - **Finish & generate timetable** builds a Sunday-Thursday timetable (Friday and Saturday are holidays) that can be downloaded as PNG.
   - Notifications (toasts + inbox) for added courses, clashes, waiting-list promotion and cancelled classes.
4. **Staff portal** (navy, calm)
   - **Course Catalog**: add a course by course code. A **passkey (your staff ID)** must be typed before every upload. Friday/Saturday classes are refused.
   - **Find Student**: search by matric number, then add or drop courses manually (same clash protection).
   - Dashboard, Real-Time Operations (cancel class / lecturer unavailable with automatic recovery), Students & Classes (filter + CSV export) and the Worker Threads lab (seat race, speed, reset).

## Demo accounts (sample data only)
| Role | ID | Password |
|---|---|---|
| Student (team members) | 308268, 307381, 307193, 304586, 304977 | `pass1234` |
| Student (others) | 308001, 308002, 308003 | `pass1234` |
| Staff | ST1001 (Puan Aisyah), ST1002 (Dr. Lim) | `staff1234` |
| Staff passkey | your own staff ID, e.g. `ST1001` | - |

Three wrong passwords (or passkeys) lock that ID for 15 seconds. Passwords are stored only as salted PBKDF2 hashes.
Try the clash demo: sign in as `304977`, select `CS101-A` and press *Add* (it overlaps `MA101-A` on Sunday 10:00-11:00).

## Project structure
```
com.university.sucr
├── Main.java
├── model/      Student, Staff, Section, Role, Session, Credentials, SchoolWeek (Sun-Thu), CourseDraft, immutable StudentInfo / SectionInfo
├── core/       SharedData (the data + THE lock), EnrollCheck, Notice + NoticeBus, CourseValidator, EventLog, Settings, Snapshot, Stats
├── threads/    ★ THREAD CODE - one class per section
│   ├── WorkerPool            0  fixed pool of 7 named worker threads
│   ├── TaskProcessor            shared rule: worker -> simulated I/O -> lock -> work -> refresh UI
│   ├── RegistrationProcessor 1  add course (clash blocked, full -> waiting list)
│   ├── DropProcessor         2  drop course / leave waiting list
│   ├── StudentProcessor      3  create student accounts
│   ├── ClassMonitorProcessor 4  cancelled class / lecturer unavailable
│   ├── RecoveryEngine        5  automatic timetable recovery
│   ├── WaitlistPromoter      6  waiting-list promotion
│   └── CatalogProcessor      7  staff course upload
├── service/    RegistrationService (single entry point, no Swing), AuthService, AuthException, SeedData
└── ui/         ★ DESIGN - no business logic
    ├── AppFrame (Welcome -> Login -> portal), AppShell, Theme (role palettes), Pages
    ├── auth/      WelcomePanel, LoginPanel
    ├── student/   StudentApp, StudentHomePage, CoursesPage, CourseManager, StudentTimetablePage
    ├── staff/     StaffApp, CatalogPage, FindStudentPage
    ├── panels/    Dashboard, Operations, Records, ThreadMonitor, Sidebar, StatusBar
    └── components/ Card, AppButton, Badge, ToastLayer, ClashDialog, Mascot, TimetableGrid, ...
```
See **TEAM_PARTS.md** (who owns which files, what to explain, demo, likely questions) and **FUNCTIONS.md** (every screen and thread section explained).

## Concurrency design
- `WorkerPool` runs every request on a fixed pool of 7 named threads, so the Swing Event Dispatch Thread is never blocked.
- All shared data lives in `SharedData` behind one lock. Check-and-write happens inside `synchronized (data.lock())`, so two requests can never take the same last seat and a clash can never slip in.
- A simulated I/O delay (default 450 ms) runs **outside** the lock so workers visibly overlap.
- The UI reads only immutable `Snapshot`s. Workers tell users what happened through the thread-safe `NoticeBus`; the UI hops to the Event Dispatch Thread before showing a toast.
- The instant clash warning uses `SharedData.check()` (read-only). The worker checks again inside the lock, so the rule holds even under a race.

## Run in IntelliJ IDEA
1. Extract the zip, then **File → Open** the `SUCR-RT` folder (the one with `pom.xml`) and let Maven sync.
2. Set Project SDK to Java 17 or newer.
3. Run `src/main/java/com/university/sucr/Main.java`.
4. To check the rules, run `src/test/java/com/university/sucr/ConcurrencyCheck.java` - it must end with `ALL PASS`.

## Scope / limitations
An in-memory prototype for demonstrating concurrency, not a production system: data resets when the app closes, and the demo passwords are published here on purpose. A real version would need a database, forced password change, audit history and server-side authentication.
