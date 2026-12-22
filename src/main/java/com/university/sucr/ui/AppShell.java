// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.ui;

import com.university.sucr.core.Snapshot;
import com.university.sucr.model.Session;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.components.Icons;
import com.university.sucr.ui.panels.Page;
import com.university.sucr.ui.panels.Sidebar;
import com.university.sucr.ui.panels.StatusBar;

import javax.swing.*;
import java.awt.*;

/** The signed-in screen: sidebar + one page at a time + status bar. Used for both students and staff. */
public class AppShell extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Sidebar sidebar;
    private final String[] titles;
    private final Page[] pages;

    public AppShell(RegistrationService service, Session session, StatusBar statusBar, String[] titles,
                    Icons.Glyph[] icons, Page[] pages, Runnable onLogout) {
        super(new BorderLayout());
        this.titles = titles;
        this.pages = pages;
        content.setBackground(Theme.BACKGROUND);
        for (int i = 0; i < pages.length; i++) content.add(pages[i], titles[i]);
        sidebar = new Sidebar(session, titles, icons, this::showPage, onLogout);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BACKGROUND);
        right.add(content, BorderLayout.CENTER);
        right.add(statusBar, BorderLayout.SOUTH);
        add(sidebar, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        navigate(0);
    }

    /** Switches page and keeps the sidebar highlight in sync. */
    public void navigate(int index) {
        sidebar.select(index);
        showPage(index);
    }

    private void showPage(int index) { cards.show(content, titles[index]); }

    public void refresh(Snapshot snapshot) { for (Page p : pages) p.refresh(snapshot); }
}
