# SUCR-RT - Function Guide

How to read this: section 1 explains every screen and button, section 2 the thread code, section 3 where files live, section 4 a demo script, section 5 ideas for later.

## 1. The screens

### First screen - Welcome
Animated gradient, floating bubbles, twinkling stars, a rotating joke, the owl mascot "Professor Hoot" and a ribbon showing **Sun-Thu = class, Fri-Sat = holiday**. Two big cards: **I'm a Student** and **I'm Staff** (they lift when you hover). Clicking one opens the matching sign-in page.

### Sign-in
Student: **matric number + password**. Staff: **staff ID + password**. *Show password* box, *Demo account* shortcut, *Back* button. Wrong details shake the card and show a funny message; three wrong tries lock that ID for 15 seconds. The same message is shown for an unknown ID and a wrong password.

### Student portal (violet)
* **Home** - greeting, number of courses / waiting / hours per week, whether today is a school day or a holiday, your next class, and the **Inbox** of notifications.
* **Add / Drop Courses** - search box + course tiles (tags ADDED, WAITING, CLASH, FULL, CLOSED, with a seat bar). Select a tile and press **Add selected course**. If it overlaps a course you already have, a **clash window** opens (both course codes, day, exact overlapping time, other sections that fit) and **nothing is added**. *My courses* lists what you have, each with **Drop** (or **Leave** for a waiting list). **Finish & generate timetable** jumps to the timetable.
* **My Timetable** - a short "generating" animation with jokes, then a **Sunday-Thursday** weekly grid (solid = enrolled, dashed = waiting), a *Friday & Saturday: holiday* banner, *Regenerate* and **Download PNG**.

### Staff portal (navy)
* **Dashboard** - six live numbers, shortcut tiles, section load, live activity log.
* **Course Catalog** - *Upload a course*: code, name, section, lecturer, day (Sunday-Thursday only), start, end, capacity and the **passkey (your staff ID)**. Wrong or missing passkey = nothing uploaded. Also a searchable table of every course.
* **Find Student** - type a matric number and press **Find**; see the student's profile, then add or drop courses for them (same clash protection and warnings).
* **Real-Time Operations** - *Cancel class & recover*, *Lecturer unavailable*, the *Automatic relocation* switch, and *Create student account* (matric number, name, starting password).
* **Students & Classes** - two tables with filters and **Export CSV**.
* **Worker Threads** - live view of the 7 workers, speed control, **Launch seat race**, **Reset data**.

### Notifications
Toasts slide in at the top right (green = good, amber = warning, red = clash/error, blue = info) and are kept in the student's inbox. A user only sees notices about themselves or things they did.

---
## 2. The thread code (package `threads`)
| # | Class | Job | Locking |
|---|---|---|---|
| 0 | `WorkerPool` | Fixed pool of 7 named threads (`SUCR-Worker-1..7`). Every request is a task. Tracks who is doing what. | - |
| - | `TaskProcessor` | Shared rule for sections 1-4 and 7: worker thread -> simulated I/O (no lock) -> **lock** -> do the work -> tell UI to refresh. | takes the lock |
| 1 | `RegistrationProcessor` | Add a course. Clash/seat check + enrol are one atomic step. A clash is refused with a CLASH notice naming both courses and the time; a full class puts the student on the waiting list. | inside lock |
| 2 | `DropProcessor` | Drop a class or leave a waiting list; then calls section 6. | inside lock |
| 3 | `StudentProcessor` | Create a student account (matric 5-10 digits, password 6+ chars; duplicate check + insert atomic). | inside lock |
| 4 | `ClassMonitorProcessor` | Detects *cancelled class* and *lecturer unavailable*; flags the section, then calls section 5. | inside lock |
| 5 | `RecoveryEngine` | Clears the waiting list, removes affected students, finds a same-course section that is active, has a seat, and does not clash; best-fit (fewest free seats). Honours the Automatic-relocation switch. | caller already holds lock |
| 6 | `WaitlistPromoter` | After a seat is freed, enrols the first waiting students in order; skips anyone who would now clash. | caller already holds lock |
| 7 | `CatalogProcessor` | Staff course upload. Re-validates, rejects duplicate sections, name mismatches and lecturer double-booking, then inserts atomically. The passkey was checked before it was queued. | inside lock |

**Enrolment rules** (`SharedData.enroll`, checked in this order): student exists -> section exists -> section active ->
not already registered -> **timetable clash** -> seat free. (Clash comes before "full" so nobody is offered a waiting list for a class they cannot attend.)
`SharedData.check` runs the same rules without changing anything, so the screen can warn before sending the request.

**Accounts:** `Credentials` (salted PBKDF2 hash), `Student`, `Staff`, `Session`, `AuthService` (3 tries then 15 s lock, staff passkey = own staff ID).
A student session can only change its own timetable; staff can change anyone's (checked in `RegistrationService`).

**Calendar:** `SchoolWeek` - Sunday to Thursday are school days, Friday and Saturday holidays. `CourseValidator` refuses Friday/Saturday classes.

---
## 3. Where everything lives
```
model/    Student, Staff, Section (+ waiting list), Role, Session, Credentials, SchoolWeek, CourseDraft, SectionStatus, StudentInfo / SectionInfo
core/     SharedData (data + THE lock), EnrollCheck, EnrollResult, Notice, NoticeBus, CourseValidator, Settings, EventLog, Snapshot, Stats
threads/  WorkerPool, TaskProcessor, Registration/Drop/Student/ClassMonitor/Catalog processors, RecoveryEngine, WaitlistPromoter
service/  RegistrationService (only entry point for the UI), AuthService, AuthException, SeedData (sample accounts + courses)
ui/       AppFrame, AppShell, Theme (role palettes), Pages (staff page order)
ui/auth/        WelcomePanel, LoginPanel
ui/student/     StudentApp, StudentHomePage, CoursesPage, CourseManager, StudentTimetablePage
ui/staff/       StaffApp, CatalogPage, FindStudentPage
ui/components/  AppButton, Card, Badge, ToastLayer, ClashDialog, Mascot, TileSelector, TimetableGrid, Icons, ...
ui/panels/      Dashboard, Operations, Records, ThreadMonitor, Sidebar, StatusBar
```

---
## 4. Five-minute demo script
1. Start the app: show the **Welcome** page and hover both cards.
2. **Student** -> sign in as `304977` / `pass1234`. Home shows courses and the Friday/Saturday holiday message.
3. **Add / Drop Courses** -> select `CS101-A` -> *Add*: the **clash window** shows CS101 vs MA101, Sunday 10:00 - 11:00, and nothing is added. Add `EN101-A` instead (works, green toast).
4. **Finish & generate timetable** -> animation, then the Sunday-Thursday grid. Press *Download PNG*.
5. *Log out*, choose **Staff** -> `ST1001` / `staff1234`.
6. **Course Catalog** -> fill a course (e.g. CS301, Operating Systems, A, Dr. Zed, Thursday 14:00-16:00, capacity 20). Press upload with a **wrong passkey** (blocked), then with `ST1001` (accepted). Try *Friday* to see the holiday refusal.
7. **Find Student** -> `308003` -> add `EN101-A` manually; try one that clashes.
8. **Worker Threads** -> speed **Slow**, race **30** students; watch the waiting list and promotions. **Reset data** to start over.

---
## 5. Ideas not built yet (for a report or next version)
* Save/load data (file or SQLite) so it survives a restart.
* Password change screen and a real database for accounts.
* Course prerequisites and a maximum credit load per student.
* Manual "relocate to ..." for students left in the recovery queue.
* Dark mode and a seat-usage chart over time.
* JUnit tests for the race and promotion rules (the checks used while building this can be turned into tests).
* A network version: server holds `SharedData`, clients send requests.
