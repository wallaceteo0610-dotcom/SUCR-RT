// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.staff;

import com.university.sucr.model.Session;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.AppShell;
import com.university.sucr.ui.Pages;
import com.university.sucr.ui.panels.*;

/** Builds the staff portal: dashboard, catalogue upload, student lookup, operations, records, threads. */
public final class StaffApp {
    private StaffApp() {}

    public static AppShell build(RegistrationService service, Session session, StatusBar status, Runnable onLogout) {
        AppShell[] shell = new AppShell[1];
        Page[] pages = new Page[Pages.TITLES.length];
        pages[Pages.DASHBOARD] = new DashboardPage(i -> shell[0].navigate(i));
        pages[Pages.CATALOG] = new CatalogPage(service, session, status::show);
        pages[Pages.FIND_STUDENT] = new FindStudentPage(service, session, status::show);
        pages[Pages.OPERATIONS] = new OperationsPage(service, session, status::show);
        pages[Pages.RECORDS] = new RecordsPage(status::show);
        pages[Pages.THREADS] = new ThreadMonitorPage(service, status::show);
        shell[0] = new AppShell(service, session, status, Pages.TITLES, Pages.ICONS, pages, onLogout);
        return shell[0];
    }
}
