// PART 3 - Real-Time Events & Timetable Recovery | Owner: MUHAMMAD ALIF BIN ABD RASID (307193)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Page title and one-line description shown at the top of every page. */
public class PageHeader extends JPanel {
    public PageHeader(String title, String subtitle) {
        super(new GridLayout(2, 1, 0, 2));
        setOpaque(false);
        setBorder(new EmptyBorder(0, 0, 4, 0));
        JLabel t = new JLabel(title);
        t.setFont(Theme.bold(24));
        t.setForeground(Theme.TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(Theme.font(13));
        s.setForeground(Theme.TEXT_MUTED);
        add(t);
        add(s);
    }
}
