// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.panels;

import com.university.sucr.model.Session;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.AppButton;
import com.university.sucr.ui.components.Icons;
import com.university.sucr.ui.components.NavButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.IntConsumer;

/** Dark navigation column on the left: brand + role badge, page buttons, signed-in user card and logout. */
public class Sidebar extends JPanel {
    private final NavButton[] buttons;

    public Sidebar(Session session, String[] pageTitles, Icons.Glyph[] icons, IntConsumer onSelect, Runnable onLogout) {
        setLayout(new BorderLayout());
        setBackground(Theme.SIDEBAR);
        setPreferredSize(new Dimension(240, 0));

        JPanel brand = new JPanel(new GridLayout(3, 1, 0, 3));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(26, 26, 22, 20));
        JLabel name = new JLabel("SUCR-RT");
        name.setFont(Theme.bold(24));
        name.setForeground(Color.WHITE);
        JLabel tag = new JLabel(session.isStaff() ? "Staff portal" : "Student portal");
        tag.setFont(Theme.bold(12));
        tag.setForeground(Theme.SIDEBAR_ACCENT);
        JLabel tag2 = new JLabel(session.isStaff() ? "Run the university, gently" : "Add. Drop. Survive.");
        tag2.setFont(Theme.font(11));
        tag2.setForeground(Theme.SIDEBAR_TEXT);
        brand.add(name);
        brand.add(tag);
        brand.add(tag2);
        add(brand, BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        ButtonGroup group = new ButtonGroup();
        buttons = new NavButton[pageTitles.length];
        for (int i = 0; i < pageTitles.length; i++) {
            final int index = i;
            buttons[i] = new NavButton(icons[i], pageTitles[i]);
            buttons[i].addActionListener(e -> onSelect.accept(index));
            group.add(buttons[i]);
            nav.add(buttons[i]);
            nav.add(Box.createVerticalStrut(2));
        }
        add(nav, BorderLayout.CENTER);

        JPanel foot = new JPanel(new GridLayout(4, 1, 0, 4));
        foot.setOpaque(false);
        foot.setBorder(new EmptyBorder(12, 22, 20, 20));
        JLabel who = new JLabel(session.name());
        who.setFont(Theme.bold(14));
        who.setForeground(Color.WHITE);
        JLabel id = new JLabel((session.isStaff() ? "Staff ID " : "Matric ") + session.id());
        id.setFont(Theme.font(12));
        id.setForeground(Theme.SIDEBAR_TEXT);
        AppButton logout = AppButton.secondary("Log out").icon(Icons.Glyph.USER);
        logout.addActionListener(e -> onLogout.run());
        foot.add(who);
        foot.add(id);
        foot.add(Box.createVerticalStrut(4));
        foot.add(logout);
        add(foot, BorderLayout.SOUTH);
    }

    public void select(int index) { buttons[index].setSelected(true); }
}
