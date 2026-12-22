// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.ui;

import com.university.sucr.model.Role;
import com.university.sucr.model.Session;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.auth.LoginPanel;
import com.university.sucr.ui.auth.WelcomePanel;
import com.university.sucr.ui.components.ToastLayer;
import com.university.sucr.ui.panels.StatusBar;
import com.university.sucr.ui.staff.StaffApp;
import com.university.sucr.ui.student.StudentApp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The window. Flow: Welcome -> Login (student or staff) -> the matching portal -> Logout -> Welcome.
 * It owns the service, turns "data changed" signals from worker threads into one UI refresh on the Event
 * Dispatch Thread, and shows notices for the signed-in user as toasts.
 */
public class AppFrame extends JFrame {
    private final RegistrationService service;
    private final AtomicBoolean refreshQueued = new AtomicBoolean();
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final ToastLayer toasts = new ToastLayer();
    private final StatusBar statusBar;
    private AppShell shell;
    private LoginPanel login;
    private Runnable unsubscribe = () -> {};

    public AppFrame() {
        super("SUCR-RT | Smart University Registration & Timetable Recovery");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 880);
        setMinimumSize(new Dimension(1120, 780));
        setLocationRelativeTo(null);
        service = new RegistrationService(this::requestRefresh);
        statusBar = new StatusBar(service);
        setGlassPane(toasts);
        toasts.setVisible(true);
        root.add(new WelcomePanel(this::showLogin), "welcome");
        setContentPane(root);
        cards.show(root, "welcome");
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { service.shutdown(); }
        });
    }

    private void showLogin(Role role) {
        Theme.applyRole(role);                 // build the login with this role's colours
        if (login != null) root.remove(login);
        login = new LoginPanel(role, service, this::enter, this::showWelcome);
        root.add(login, "login");
        cards.show(root, "login");
        login.reset();
    }

    private void showWelcome() { cards.show(root, "welcome"); }

    private void enter(Session session) {
        Theme.applyRole(session.role());
        if (shell != null) root.remove(shell);
        shell = session.isStaff() ? StaffApp.build(service, session, statusBar, () -> logout())
                                  : StudentApp.build(service, session, statusBar, () -> logout());
        root.add(shell, "app");
        unsubscribe.run();
        unsubscribe = service.notices().subscribe(n -> { if (n.concerns(session.id())) toasts.show(n); });
        cards.show(root, "app");
        refreshAll();
        toasts.show(com.university.sucr.core.Notice.of("system", session.id(), com.university.sucr.core.Notice.Kind.SUCCESS,
                "Welcome, " + session.name() + "!", session.isStaff() ? "Staff portal unlocked." : "Let's build a clash-free timetable."));
    }

    private void logout() {
        unsubscribe.run();
        unsubscribe = () -> {};
        if (shell != null) { root.remove(shell); shell = null; }
        showWelcome();
    }

    /** Called from worker threads. Many quick changes collapse into one refresh. */
    private void requestRefresh() {
        if (refreshQueued.compareAndSet(false, true)) {
            SwingUtilities.invokeLater(() -> { refreshQueued.set(false); refreshAll(); });
        }
    }

    private void refreshAll() { if (shell != null) shell.refresh(service.snapshot()); }
}
