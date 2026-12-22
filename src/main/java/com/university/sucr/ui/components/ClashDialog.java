// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.components;

import com.university.sucr.model.SectionInfo;
import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Random;

/**
 * Modal warning shown when a chosen course overlaps one the student already has. It names both
 * courses, the day and the exact overlapping time. Nothing is submitted when this appears.
 */
public final class ClashDialog {
    private ClashDialog() {}

    private static final String[] TITLES = {
            "Whoa! Two classes, one you.",
            "Time-travel not supported (yet).",
            "Plot twist: you can't be in two places!",
            "Your timetable just said \"nope\".",
            "Clash detected. Cloning is still in beta."};

    public static void show(Component parent, SectionInfo target, SectionInfo conflict, List<SectionInfo> alternatives) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog d = new JDialog(owner, "Timetable clash", Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        d.setBackground(new Color(0, 0, 0, 0));

        JPanel root = new JPanel(new BorderLayout(0, 14)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0, 0, 0, 50));
                g2.fill(new RoundRectangle2D.Float(6, 10, getWidth() - 12, getHeight() - 12, 28, 28));
                g2.setColor(Color.WHITE);
                RoundRectangle2D.Float r = new RoundRectangle2D.Float(4, 4, getWidth() - 14, getHeight() - 16, 28, 28);
                g2.fill(r);
                g2.setClip(r);
                g2.setPaint(new GradientPaint(0, 0, new Color(0xFF5E62), getWidth(), 0, new Color(0xFF9966)));
                g2.fillRect(0, 0, getWidth(), 92);
                g2.dispose();
            }
        };
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(18, 26, 24, 30));

        JPanel head = new JPanel(new GridLayout(2, 1, 0, 2));
        head.setOpaque(false);
        JLabel t = new JLabel(TITLES[new Random().nextInt(TITLES.length)]);
        t.setFont(Theme.bold(21));
        t.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Nothing was added. " + target.courseCode() + " overlaps " + conflict.courseCode() + ".");
        sub.setFont(Theme.font(13));
        sub.setForeground(new Color(255, 255, 255, 230));
        head.add(t);
        head.add(sub);
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        root.add(head, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JPanel pair = new JPanel(new GridLayout(1, 2, 14, 0));
        pair.setOpaque(false);
        pair.setAlignmentX(Component.LEFT_ALIGNMENT);
        pair.add(courseBox("YOU TRIED TO ADD", target, new Color(0xD64545)));
        pair.add(courseBox("ALREADY ON YOUR LIST", conflict, new Color(0x6B778C)));
        body.add(pair);
        body.add(Box.createVerticalStrut(14));

        JLabel overlap = new JLabel("<html><b>Clash:</b> " + target.courseCode() + " &amp; " + conflict.courseCode()
                + "<br>" + target.day() + ", overlapping " + target.overlapWith(conflict) + "</html>");
        overlap.setFont(Theme.font(14));
        overlap.setForeground(new Color(0xB42318));
        overlap.setOpaque(true);
        overlap.setBackground(new Color(0xFEE4E2));
        overlap.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        overlap.setAlignmentX(Component.LEFT_ALIGNMENT);
        overlap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        body.add(overlap);

        if (!alternatives.isEmpty()) {
            body.add(Box.createVerticalStrut(12));
            StringBuilder sb = new StringBuilder("<html>Other sections of " + target.courseCode() + " that fit: ");
            for (SectionInfo a : alternatives) sb.append("<b>").append(a.id()).append("</b> (").append(a.day()).append(' ')
                    .append(a.time()).append(")  ");
            JLabel alt = new JLabel(sb.append("</html>").toString());
            alt.setFont(Theme.font(12));
            alt.setForeground(Theme.TEXT_MUTED);
            alt.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(alt);
        }
        root.add(body, BorderLayout.CENTER);

        AppButton ok = AppButton.danger("Okay, I'll pick another");
        ok.icon(Icons.Glyph.CHECK);
        ok.addActionListener(e -> d.dispose());
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        foot.setOpaque(false);
        foot.add(ok);
        root.add(foot, BorderLayout.SOUTH);

        d.setContentPane(root);
        d.getRootPane().setDefaultButton(ok);
        d.setSize(560, alternatives.isEmpty() ? 420 : 460);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private static JPanel courseBox(String label, SectionInfo s, Color accent) {
        JPanel p = new JPanel(new GridLayout(4, 1, 0, 3));
        p.setBackground(Theme.tint(accent, 0.93f));
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.tint(accent, 0.6f)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel l = new JLabel(label);
        l.setFont(Theme.bold(10));
        l.setForeground(accent);
        JLabel code = new JLabel(s.courseCode() + "  (" + s.id() + ")");
        code.setFont(Theme.bold(17));
        code.setForeground(Theme.TEXT);
        JLabel name = new JLabel(s.courseName());
        name.setFont(Theme.font(12));
        name.setForeground(Theme.TEXT_MUTED);
        JLabel when = new JLabel(s.day() + ", " + s.time());
        when.setFont(Theme.bold(13));
        when.setForeground(Theme.TEXT);
        p.add(l); p.add(code); p.add(name); p.add(when);
        return p;
    }
}
