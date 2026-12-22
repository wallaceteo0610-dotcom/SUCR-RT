# SUCR-RT - Team Work Split (5 members)

The project is split into **five vertical slices**. Each member owns the thread code *and* the screens for one feature, so everyone can demo and explain their own part end to end. Every source file starts with a comment line `// PART n - ... | Owner: ...` so the owner is visible in IntelliJ.

## Overview
| Part | Member | ID | Area | Files | Lines |
|---|---|---|---|---|---|
| 1 | MUHAMMAD QAYYUM BIN ABDUL HAMED | 308268 | Foundation & Shared Data | 29 | 1109 |
| 2 | MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI | 307381 | Registration, Drop & Waiting List | 11 | 917 |
| 3 | MUHAMMAD ALIF BIN ABD RASID | 307193 | Real-Time Events & Timetable Recovery | 13 | 1085 |
| 4 | MUHAMMAD DANIAL ASYRAF BIN AZHAR | 304586 | Thread Pool, Monitoring & Dashboard | 18 | 1182 |
| 5 | WALLACE TEO MING HANG | 304977 | UI Design System & Records | 13 | 1427 |

Swap names and parts if the group prefers - only the first-line comment in each file would need updating.

## How the parts connect (contracts)
| Who calls | What | Provided by |
|---|---|---|
| Parts 2, 3, 4 | `SharedData` methods (`enroll`, `check`, `unenroll`, `joinWaitlist`, `addStudent`, `tryAddSection`, `snapshot`, `lock()`), `Settings`, `EventLog` | Part 1 |
| Parts 2, 3 | `NoticeBus.publish` to tell a user what happened (CLASH, added, promoted...) | Part 4 |
| `AppFrame` (Part 1) | `LoginPanel`, `WelcomePanel`, `ToastLayer` (Part 5); `StudentApp`, `StaffApp` (Part 4) | Parts 5, 4 |
| Parts 2, 3 | `TaskProcessor.execute(taskName, criticalSection)` - every processor extends it | Part 4 |
| Part 1 (`RegistrationService`) | Creates and wires `RegistrationProcessor`, `DropProcessor`, `WaitlistPromoter` (Part 2), `ClassMonitorProcessor`, `RecoveryEngine`, `StudentProcessor`, `CatalogProcessor` (Part 3), `WorkerPool`, `AuthService`, `NoticeBus` (Part 4) | Parts 2, 3, 4 |
| `DropProcessor` (Part 2) | `WaitlistPromoter.promote` | Part 2 |
| `ClassMonitorProcessor` (Part 3) | `RecoveryEngine.recover` | Part 3 |
| All pages | `Theme`, `AppButton`, `Card`, `Badge`, `Icons` (Part 5); `PageHeader` (Part 3); `Fields`, `Form` (Part 2) | Parts 5, 3, 2 |
| Parts 4, 5 | `DataTable`, `SegmentedControl` (Part 4) | Part 4 |
| Dashboard (Part 4) | `ActionTile` (Part 3), `ProgressBar` (Part 2) | Parts 3, 2 |

## Suggested workflow (GitHub)
1. One person creates the repository and pushes this full project to `main`.
2. Each member creates a branch: `part1-foundation`, `part2-registration`, `part3-recovery`, `part4-threads-dashboard`, `part5-ui-design`.
3. Only edit the files you own (see the table in your part). Because files are not shared, merge conflicts are rare.
4. Merge order: Part 1, then Part 4, then Parts 2 and 3, then Part 5 - the order in which the others depend on them.
5. Before every merge run the app and run `ConcurrencyCheck` (Part 1) - it must print `ALL PASS`.

## Presentation order (about 3-4 minutes each)
1. **Part 1** - architecture slide: one shared object, one lock, snapshots. Run `ConcurrencyCheck`.
2. **Part 4** - the pool and the Worker Threads lab (this is the most impressive demo).
3. **Part 2** - registration, race for the last seat, waiting list.
4. **Part 3** - cancel a class, automatic recovery, timetable.
5. **Part 5** - design system and records, then close with a click-through of the finished app.

## Report sections
Each member writes the report section for their own part, using the 'What you must be able to explain' list as the outline. Part 1 also writes the introduction and the architecture diagram; Part 5 writes the conclusion and future work (see section 5 of `FUNCTIONS.md`).

---

## Part 1 - Foundation & Shared Data
**Owner:** MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)  ·  **29 files, about 1109 lines**

Owns the data everyone shares: the model classes, the single shared object with its lock, the event log, the immutable snapshots the screens read, the live settings, the accounts (hashed passwords, roles, sessions), the Sunday-Thursday calendar, the sample data, the service that wires all thread sections together, and the app start-up / window flow (Welcome -> Login -> portal -> Logout).

### Files
| File | Lines |
|---|---|
| `Main.java` | 30 |
| `model/Section.java` | 85 |
| `model/SectionInfo.java` | 36 |
| `model/SectionStatus.java` | 18 |
| `model/Student.java` | 37 |
| `model/StudentInfo.java` | 9 |
| `model/Role.java` | 5 |
| `model/Session.java` | 8 |
| `model/Credentials.java` | 39 |
| `model/Staff.java` | 18 |
| `model/SchoolWeek.java` | 22 |
| `model/CourseDraft.java` | 6 |
| `core/EnrollResult.java` | 20 |
| `core/EnrollCheck.java` | 10 |
| `core/EventLog.java` | 42 |
| `core/LogEntry.java` | 7 |
| `core/LogLevel.java` | 6 |
| `core/Settings.java` | 21 |
| `core/SharedData.java` | 209 |
| `core/Snapshot.java` | 14 |
| `core/Stats.java` | 6 |
| `service/RegistrationService.java` | 149 |
| `service/SeedData.java` | 53 |
| `ui/AppFrame.java` | 94 |
| `ui/AppShell.java` | 49 |
| `ui/Pages.java` | 16 |
| `ui/panels/Page.java` | 28 |
| `ui/components/ModernScrollBarUI.java` | 40 |
| `ui/components/RoundedBorder.java` | 32 |

### What you must be able to explain
1. **One shared resource, one lock.** `SharedData` holds all students and sections. Every public method does `synchronized (lock)`. The lock is reentrant, so a worker can wrap several steps (check seat -> enrol) in one `synchronized (data.lock())` and nobody can slip in between.
2. **`enroll` / `check` are the heart of correctness.** Checks in order: student exists, section exists, section active, not already registered, **timetable clash**, seat free - then enrol. The clash is reported *before* 'full', so nobody is offered a waiting list for a class they cannot attend. `check()` does the same test without changing anything (used for the instant clash warning). Check and write are one atomic step, so two students can never take the last seat. The result (`EnrollCheck`) carries the clashing course so the UI can show its code and time.
3. **Accounts and passwords.** `Credentials` stores a salted PBKDF2 hash, never the password. `Student` and `Staff` own one. `AuthService` (Part 4) checks logins; `Session` says who is signed in. Students can only change their own timetable; staff can change anyone's (enforced in `RegistrationService`).
4. **`SchoolWeek`** defines our calendar: Sunday-Thursday are school days, Friday and Saturday are holidays. The course validator and the timetable use it.
5. **Snapshots.** The UI never touches live `Student`/`Section` objects. `SharedData.snapshot()` copies everything under the lock into immutable records (`StudentInfo`, `SectionInfo`, `Stats`, `Snapshot`). This removes data races between worker threads and the Swing thread.
6. **No deadlock.** `EventLog` has its own small lock. Code always takes the data lock first and the log lock second, and the log never calls back into the data, so the order can never reverse.
7. **`Settings`** uses `volatile` fields so a change made on the UI thread (speed, auto-relocation) is immediately visible to worker threads.
8. **`RegistrationService`** is the only class the UI talks to. It creates the pool, the shared data and the processors and hands the UI simple methods (`register`, `drop`, `cancelClass`, `race`, `reset`, ...). It contains no Swing code.
9. **`AppFrame.requestRefresh`** collapses many 'data changed' signals from workers into one UI refresh (`AtomicBoolean` + `SwingUtilities.invokeLater`). `Main` creates the window on the Event Dispatch Thread. `AppFrame` switches between the Welcome page, the Login page and the student or staff portal (`AppShell`).

### Live demo (about 2 minutes)
- Run `ConcurrencyCheck` (src/test) in IntelliJ and show every line says `PASS` and the last line says `ALL PASS`.
- Log in as staff (ST1001 / staff1234), open Worker Threads, click **Reset data** to show the sample data being reloaded under the lock.

### Questions the lecturer may ask
**Q: Why one lock instead of one per section?**  
A: The rules span several objects (a student and a section change together, recovery touches many sections). One lock keeps every rule atomic and makes deadlock impossible. The cost is less parallelism, which is fine because the locked part is tiny - the slow part (simulated I/O) is outside the lock.

**Q: Why snapshots instead of reading the real objects in the UI?**  
A: Worker threads change the live objects while Swing is painting. Reading them without the lock is a data race. A snapshot is an immutable copy taken under the lock, so the UI always sees a consistent picture.

**Q: Why `volatile` in Settings?**  
A: Without it a worker thread could keep reading an old cached value after the user changed the switch. `volatile` guarantees visibility.

**Q: Where are passwords kept?**  
A: Only as a salted PBKDF2 hash inside `Credentials`. `matches` compares in constant time. Three wrong tries lock that ID for 15 seconds, and unknown IDs get the same answer as wrong passwords.

**Q: Could two threads corrupt the event log?**  
A: No. `EventLog` guards its list with `synchronized`, and the counter is an `AtomicInteger`.


---

## Part 2 - Registration, Drop & Waiting List
**Owner:** MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)  ·  **11 files, about 917 lines**

Owns the student-facing flow: registering for a class, dropping it, the waiting list with automatic promotion, clash blocking with a warning, and the screens for them (student Add / Drop Courses, staff Find Student).

### Files
| File | Lines |
|---|---|
| `threads/RegistrationProcessor.java` | 66 |
| `threads/DropProcessor.java` | 43 |
| `threads/WaitlistPromoter.java` | 50 |
| `ui/student/CourseManager.java` | 178 |
| `ui/student/CoursesPage.java` | 24 |
| `ui/staff/FindStudentPage.java` | 95 |
| `ui/components/ClashDialog.java` | 134 |
| `ui/components/TileSelector.java` | 138 |
| `ui/components/ProgressBar.java` | 37 |
| `ui/components/Form.java` | 55 |
| `ui/components/Fields.java` | 97 |

### What you must be able to explain
1. **`RegistrationProcessor`** runs on a worker thread. It calls `SharedData.enroll`. If the result is `SECTION_FULL` it puts the student on the waiting list (`joinWaitlist`) and logs their position instead of just rejecting them.
2. **Waiting list = first come, first served.** Each `Section` keeps a `LinkedHashSet` of student IDs, which remembers the order they joined.
3. **`DropProcessor`** removes the student (or removes them from the waiting list), then calls the promoter.
4. **`WaitlistPromoter`** runs *inside the same lock hold* as the drop, so nobody can grab the freed seat in between. It enrols waiting students in order and skips (and removes) anyone who would now clash with their timetable.
5. **Clash blocking.** Before a request is sent, `CourseManager` calls `service.preview()`. If the course overlaps one the student already has, `ClashDialog` opens showing both course codes, the day and the exact overlapping time (plus other sections that fit) and **nothing is submitted**. The worker re-checks under the lock and sends a CLASH notice, so a race cannot sneak a clash through.
6. **`CourseManager`** is one component used twice: on the student's *Add / Drop Courses* page (own timetable) and on the staff *Find Student* page (someone else's). Course tiles carry tags ADDED / WAITING / CLASH / FULL; the right side lists My courses with Drop buttons.
7. **Find Student (staff):** type a matric number, see the profile, then add or drop courses manually with the same clash protection.

### Live demo (about 2 minutes)
- Student 304977 (password pass1234) -> Add / Drop Courses -> select CS101-A -> *Add*. The clash dialog shows CS101 vs MA101, Sunday 10:00 - 11:00, and nothing is added.
- Staff -> Worker Threads -> race **30** students for CS102-B, then watch the waiting list and a `WAITLIST PROMOTION` after a drop.

### Questions the lecturer may ask
**Q: What stops two students getting the last seat?**  
A: The seat check and the enrolment are inside one lock hold in `enroll`. The second request sees `seats() == 0` and goes to the waiting list.

**Q: Why is promotion done in the same lock hold as the drop?**  
A: If the lock were released in between, a new registration could take the freed seat and the waiting student would be skipped.

**Q: Why `LinkedHashSet` for the waiting list?**  
A: It keeps insertion order (fairness) and prevents the same student joining twice.

**Q: What if the first waiting student has a clash now?**  
A: They are skipped and removed, and the next student is tried.


---

## Part 3 - Real-Time Events & Timetable Recovery
**Owner:** MUHAMMAD ALIF BIN ABD RASID (307193)  ·  **13 files, about 1085 lines**

Owns the real-time events that break a timetable and the automatic recovery from them: class cancellation, lecturer unavailable, relocation of students, course upload by staff (passkey protected), new student creation, and the screens for them (Course Catalog, Real-Time Operations, student My Timetable).

### Files
| File | Lines |
|---|---|
| `threads/ClassMonitorProcessor.java` | 55 |
| `threads/RecoveryEngine.java` | 97 |
| `threads/StudentProcessor.java` | 42 |
| `threads/CatalogProcessor.java` | 45 |
| `core/CourseValidator.java` | 42 |
| `ui/staff/CatalogPage.java` | 141 |
| `ui/panels/OperationsPage.java` | 202 |
| `ui/student/StudentTimetablePage.java` | 145 |
| `ui/components/TimetableGrid.java` | 115 |
| `ui/components/ToggleSwitch.java` | 56 |
| `ui/components/ActionTile.java` | 76 |
| `ui/components/ModernComboBoxUI.java` | 44 |
| `ui/components/PageHeader.java` | 25 |

### What you must be able to explain
1. **`ClassMonitorProcessor`** detects the two events (`cancelClass`, `lecturerUnavailable`), flags the section, and calls the recovery engine - all in one lock hold, so no new student can register into the section half-way.
2. **`RecoveryEngine.recover`** closes the section's waiting list, removes the affected students, then for each one looks for an alternative section: same course code, active, has a free seat, and no timetable clash. It picks the best fit (fewest free seats) so other sections stay open.
3. **Recovery queue.** A student with no suitable alternative stays unplaced and is logged as `RECOVERY QUEUE`; they show on the Dashboard as 'No class'.
4. **Automatic relocation switch** (`Settings.autoRecovery`) turns relocation off to show the difference.
5. **`StudentProcessor`** creates student accounts (matric number 5-10 digits, password of 6+ characters); the duplicate-ID check and the insert are atomic.
6. **`CatalogProcessor` + `CourseValidator`** let staff publish a course section. Rules: code like CS101, name 3-60 chars, day Sunday-Thursday only (Friday/Saturday refused as holidays), 08:00-18:00, end after start, capacity 1-300, no duplicate section, an existing code keeps its name, and a lecturer cannot teach two classes at the same time. Validation runs once for instant feedback and again inside the lock.
7. **Passkey.** Before anything is uploaded `AuthService.verifyPasskey` checks that the typed passkey equals the signed-in staff member's own staff ID. Wrong passkeys are counted and lock after three tries.
8. **Screens:** Course Catalog (upload form + searchable table), Real-Time Operations (event buttons, switch, workflow steps, recovery log) and the student's My Timetable: a short 'generating' animation, then `TimetableGrid` paints a Sunday-Thursday calendar (solid = enrolled, dashed = waiting), a Friday & Saturday holiday banner and **Download PNG**.

### Live demo (about 2 minutes)
- Staff -> Course Catalog -> upload a course: first with a wrong passkey (blocked), then with your staff ID (accepted). Try Friday to see the holiday refusal.
- Operations -> switch relocation **On**, cancel CS101-A. Show the `AUTO-RELOCATION` lines and the notice the student receives.
- Switch relocation **Off**, cancel another class, show the students landing in 'No class' on the Dashboard.

### Questions the lecturer may ask
**Q: Why does recovery run inside the same lock as the cancellation?**  
A: Otherwise another thread could register a student into the cancelled section while it is being emptied, or take the seat we want to move someone into.

**Q: How is the alternative section chosen?**  
A: Filter: same course, active, seat free, no clash. Then `min` by free seats (best fit).

**Q: What happens when nothing fits?**  
A: The student is logged in the recovery queue and has no class until someone intervenes.

**Q: Is `RecoveryEngine` a thread?**  
A: No. It is plain logic that runs on the worker thread of `ClassMonitorProcessor` while that thread already holds the lock.


---

## Part 4 - Thread Pool, Monitoring & Dashboard
**Owner:** MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)  ·  **18 files, about 1182 lines**

Owns the threading machinery itself - the worker pool and the common task template - plus the sign-in and notification plumbing (`AuthService`, `Notice`, `NoticeBus`), the two portals (`StudentApp`, `StaffApp`), and everything that lets you watch the threads: the Worker Threads lab and the Dashboard, and the student Home page.

### Files
| File | Lines |
|---|---|
| `threads/WorkerPool.java` | 66 |
| `threads/WorkerState.java` | 7 |
| `threads/TaskProcessor.java` | 57 |
| `core/Notice.java` | 27 |
| `core/NoticeBus.java` | 45 |
| `service/AuthService.java` | 82 |
| `service/AuthException.java` | 19 |
| `ui/panels/ThreadMonitorPage.java` | 208 |
| `ui/panels/DashboardPage.java` | 153 |
| `ui/student/StudentHomePage.java` | 139 |
| `ui/student/StudentApp.java` | 27 |
| `ui/staff/StaffApp.java` | 26 |
| `ui/components/ActivityLogView.java` | 67 |
| `ui/components/ActivityCard.java` | 20 |
| `ui/components/MetricCard.java` | 38 |
| `ui/components/SegmentedControl.java` | 84 |
| `ui/components/DataTable.java` | 85 |
| `ui/components/StatusCellRenderer.java` | 32 |

### What you must be able to explain
1. **`WorkerPool`** is a `ThreadPoolExecutor` with a fixed 7 threads, a `LinkedBlockingQueue`, named daemon threads (`SUCR-Worker-1..7`), started up-front. It records which task each worker is running in a `ConcurrentHashMap` and exposes active / queued / completed counts.
2. **`TaskProcessor.execute`** is the template used by every processor: run on a worker -> simulated I/O delay (`Thread.sleep`) **outside** the lock -> take the lock -> run the work -> always notify the UI in `finally`. Exceptions are caught and logged as alerts.
3. **Why the delay is outside the lock:** workers overlap while 'waiting for I/O', and only the short read-check-write is serialised. That is exactly what you see on the Worker Threads page.
4. **Worker Threads screen:** a Swing `Timer` polls the pool every 200 ms and repaints the 7 worker cards; speed selector sets `Settings.ioDelayMs`; **Launch seat race** calls `service.race`; **Reset data** calls `service.reset`.
5. **`NoticeBus`** is a thread-safe publish/subscribe list. Workers publish a `Notice` (course added, CLASH, promoted from waiting list, class cancelled...) and the UI shows it as a toast and in the student's inbox. Listeners run on the worker thread, so the UI hops to the Event Dispatch Thread before painting.
6. **`AuthService`** checks matric number / staff ID + password and the staff passkey, with a 3-tries-then-15-second lockout, using one `synchronized` map so parallel logins cannot corrupt the counters.
7. **Student Home:** greeting, today's status (school day or holiday), next class and the inbox. **`StudentApp` / `StaffApp`** assemble each portal's pages and sidebar.
8. **Dashboard (staff):** six metric cards, four shortcut tiles, section-load bars and the colour-coded live activity log (`W1..W7` = the worker that wrote the line).

### Live demo (about 2 minutes)
- Worker Threads -> speed **Slow**, race **30**. Point out 7 blue active workers and the growing 'queued' badge, then watch them drain.
- Switch to **Instant** and race again to show the same correct result, only faster.

### Questions the lecturer may ask
**Q: Why a thread pool and not `new Thread` per click?**  
A: Creating threads is expensive and unlimited threads can overwhelm the system. A pool reuses 7 threads and queues extra work.

**Q: Why `Thread.sleep` outside the synchronized block?**  
A: Sleeping while holding the lock would make all workers wait for each other and remove the parallelism.

**Q: Why daemon threads?**  
A: So the application can exit when the window closes even if workers are idle. `shutdown()` also calls `shutdownNow()`.

**Q: How do you know what a worker is doing?**  
A: `WorkerPool.submit` stores the task name per thread name in a `ConcurrentHashMap` while it runs and removes it in `finally`.


---

## Part 5 - UI Design System & Records
**Owner:** WALLACE TEO MING HANG (304977)  ·  **13 files, about 1427 lines**

Owns the look and feel: the design system (colours, fonts, buttons, cards, badges, icons), the animated Welcome page with the Student/Staff choice, the Login page, toasts, the owl mascot, the sidebar and status bar, and the Students & Classes records screen.

### Files
| File | Lines |
|---|---|
| `ui/Theme.java` | 120 |
| `ui/panels/Sidebar.java` | 75 |
| `ui/panels/StatusBar.java` | 50 |
| `ui/panels/RecordsPage.java` | 137 |
| `ui/auth/WelcomePanel.java` | 235 |
| `ui/auth/LoginPanel.java` | 184 |
| `ui/components/ToastLayer.java` | 141 |
| `ui/components/Mascot.java` | 95 |
| `ui/components/AppButton.java` | 146 |
| `ui/components/Badge.java` | 58 |
| `ui/components/Card.java` | 64 |
| `ui/components/Icons.java` | 60 |
| `ui/components/NavButton.java` | 62 |

### What you must be able to explain
1. **`Theme`** holds every colour, font and spacing value in one place. Change one value and the whole app follows.
2. **Custom-painted components.** `AppButton`, `Card`, `Badge`, `NavButton` and `Icons` are painted with Java2D (anti-aliasing on). This is because the native Windows look-and-feel ignores button colours, so custom painting makes the app look identical on every OS.
3. **Animation.** `AppButton` uses a Swing `Timer` on the Event Dispatch Thread to fade the hover state, add a glow and lift the button. No extra threads are needed for UI animation.
4. **`Icons`** draws every icon as vector shapes (no image files), so they scale and take any colour.
5. **Welcome page (`WelcomePanel`).** A Swing `Timer` repaints an animated gradient, bubbles and stars; `Mascot` draws 'Professor Hoot' with Java2D (he bobs, blinks and flaps); two big cards (Student / Staff) lift on hover; a rotating joke fades in and out; a Sunday-Thursday ribbon shows school days and the Friday/Saturday holiday.
6. **Different looks per role.** `Theme.applyRole` switches the palette before a portal is built: violet and playful for students, navy and calm for staff.
7. **`LoginPanel`** takes a matric number (or staff ID) and password with a show-password box, a demo-account shortcut, funny error messages and a shake animation on a wrong password.
8. **`ToastLayer`** is the glass pane: slide-in notifications that let clicks pass through except on the toast itself.
9. **`Sidebar` / `StatusBar`:** navigation with an active marker; the status bar shows the last action message and polls the pool numbers every 250 ms.
10. **Records screen:** two tables, a status filter using `TableRowSorter` + `RowFilter`, and **Export CSV** which writes `students.csv` and `classes.csv` with quoted fields.

### Live demo (about 2 minutes)
- Start the app: show the animated Welcome page, hover the two cards, then log in as a student and as staff to show the two different designs.
- Students & Classes -> click **Full**, **Cancelled** filters, then **Export CSV** and open the file.

### Questions the lecturer may ask
**Q: Why not use a UI library such as FlatLaf?**  
A: The assignment is plain Java with no external libraries, so everything is built with Swing and Java2D.

**Q: Why must UI updates happen on the Event Dispatch Thread?**  
A: Swing is not thread-safe. Workers never touch components; they call `onChange`, and `AppFrame` uses `invokeLater` to refresh.

**Q: How does the CSV avoid breaking on commas?**  
A: Every cell is wrapped in quotes and inner quotes are doubled.

**Q: How does the filter work without rebuilding the table?**  
A: A `TableRowSorter` with a `RowFilter` hides rows in the view; the model keeps all rows.


---
