// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.auth;

import com.university.sucr.model.Role;
import com.university.sucr.model.Session;
import com.university.sucr.service.AuthException;
import com.university.sucr.service.RegistrationService;
import com.university.sucr.ui.Theme;
import com.university.sucr.ui.components.AppButton;
import com.university.sucr.ui.components.Card;
import com.university.sucr.ui.components.Fields;
import com.university.sucr.ui.components.Mascot;
import com.university.sucr.ui.components.RoundedBorder;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Random;
import java.util.function.Consumer;

/** Role-themed sign-in: matric number (students) or staff ID (staff) plus a password. Wrong tries shake the card. */
public class LoginPanel extends JPanel {
    private static final String[] OOPS = {
            "Hmm, that doesn't match. Even Professor Hoot is confused.",
            "Nope! Check the number and the password, then try again.",
            "Access denied. Did your cat walk on the keyboard?",
            "Not quite! Passwords are case-sensitive, like grumpy lecturers."};

    private final Role role;
    private final RegistrationService service;
    private final long start = System.nanoTime();
    private final JTextField idField = Fields.textField("", 18);
    private final JPasswordField passField = new JPasswordField(18);
    private final JLabel message = new JLabel(" ");
    private final JPanel holder = new JPanel(new GridBagLayout());
    private final Random rnd = new Random();
    private int shakeTicks;

    /** Build this only after {@link Theme#applyRole(Role)} so the controls pick up the role colours. */
    public LoginPanel(Role role, RegistrationService service, Consumer<Session> onSuccess, Runnable onBack) {
        super(new BorderLayout());
        this.role = role;
        this.service = service;
        boolean student = role == Role.STUDENT;

        passField.setFont(Theme.font(13));
        passField.setBorder(new RoundedBorder(Theme.BORDER, 10, 9, 12));
        passField.setEchoChar('•');

        Card card = new Card(new BorderLayout(0, 14)).accent(Theme.PRIMARY).padding(26, 30, 26, 30);
        JLabel title = new JLabel(student ? "Student sign-in" : "Staff sign-in");
        title.setFont(Theme.bold(24));
        JLabel sub = Fields.muted(student ? "Use your matric number and your own password."
                : "Use your staff ID and password.");
        JPanel head = new JPanel(new GridLayout(2, 1, 0, 3));
        head.setOpaque(false);
        head.add(title);
        head.add(sub);
        card.add(head, BorderLayout.NORTH);

        JCheckBox show = new JCheckBox("Show password");
        show.setOpaque(false);
        show.setFont(Theme.font(12));
        show.addActionListener(e -> passField.setEchoChar(show.isSelected() ? (char) 0 : '•'));

        message.setFont(Theme.bold(12));
        message.setForeground(Theme.DANGER);

        AppButton go = AppButton.primary(student ? "Let me in!" : "Open staff portal");
        go.addActionListener(e -> attempt(onSuccess));
        AppButton back = AppButton.secondary("Back");
        back.addActionListener(e -> onBack.run());
        JPanel buttons = new JPanel(new GridBagLayout());
        buttons.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1; gc.gridx = 0;
        buttons.add(go, gc);
        gc.gridx = 1; gc.weightx = 0; gc.insets = new Insets(0, 10, 0, 0);
        buttons.add(back, gc);

        String demoId = student ? "304977" : "ST1001";
        String demoPw = student ? "pass1234" : "staff1234";
        JButton chip = new JButton("Demo account: " + demoId + " / " + demoPw + "  (click to fill)");
        chip.setFont(Theme.font(12));
        chip.setForeground(Theme.PRIMARY_DARK);
        chip.setContentAreaFilled(false);
        chip.setBorderPainted(false);
        chip.setFocusPainted(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.setHorizontalAlignment(SwingConstants.LEFT);
        chip.addActionListener(e -> { idField.setText(demoId); passField.setText(demoPw); passField.requestFocus(); });

        Form f = new Form();
        f.field(student ? "Matric number" : "Staff ID", idField).field("Password", passField)
                .content(show).content(message).action(buttons).content(chip);
        card.add(f, BorderLayout.CENTER);
        card.setPreferredSize(new Dimension(430, 440));

        holder.setOpaque(false);
        holder.add(card);
        add(holder, BorderLayout.EAST);
        holder.setBorder(new EmptyBorder(0, 0, 0, 90));
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ENTER"), "login");
        getActionMap().put("login", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { attempt(onSuccess); }
        });
        new Timer(30, e -> { if (isShowing()) repaint(); }).start();
    }

    /** Clears the form each time the page is shown. */
    public void reset() {
        idField.setText("");
        passField.setText("");
        message.setText(" ");
        idField.requestFocusInWindow();
    }

    private void attempt(Consumer<Session> onSuccess) {
        try {
            String pw = new String(passField.getPassword());
            Session s = role == Role.STUDENT ? service.loginStudent(idField.getText(), pw)
                    : service.loginStaff(idField.getText(), pw);
            passField.setText("");
            message.setText(" ");
            onSuccess.accept(s);
        } catch (AuthException ex) {
            passField.setText("");
            switch (ex.reason()) {
                case EMPTY -> message.setText("Fill in both boxes first, please.");
                case LOCKED -> message.setText("Too many tries! Take a breather for " + ex.lockedSeconds() + "s.");
                default -> message.setText(OOPS[rnd.nextInt(OOPS.length)] + " (" + ex.attemptsLeft() + " left)");
            }
            shake();
        }
    }

    private void shake() {
        shakeTicks = 0;
        Timer t = new Timer(25, null);
        t.addActionListener(e -> {
            int dx = (int) (Math.sin(shakeTicks * 1.4) * 14 * (1 - shakeTicks / 16.0));
            holder.setBorder(new EmptyBorder(0, 0, 0, 90 - dx));
            holder.revalidate();
            if (++shakeTicks > 16) { holder.setBorder(new EmptyBorder(0, 0, 0, 90)); holder.revalidate(); t.stop(); }
        });
        t.start();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        double t = (System.nanoTime() - start) / 1e9;
        boolean student = role == Role.STUDENT;
        Color c1 = student ? new Color(0x3B1B9A) : new Color(0x0F1F3D);
        Color c2 = student ? new Color(0xFF5FA2) : new Color(0x2F6FED);
        g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
        g2.fillRect(0, 0, w, h);
        for (int i = 0; i < 14; i++) {
            double x = (Math.sin(i * 12.9 + t * 0.15) * 0.5 + 0.5) * w;
            double y = ((i * 0.137 - t * 0.02) % 1 + 1) % 1 * h;
            int r = 14 + (i * 7) % 40;
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillOval((int) x - r, (int) y - r, r * 2, r * 2);
        }
        Mascot.paint(g2, w * 0.28, h * 0.5, Math.min(230, w * 0.25), t,
                student ? new Color(0xFFB703) : new Color(0x38BDF8), student);
        g2.setFont(Theme.bold(30));
        String line = student ? "Welcome back, scholar!" : "Welcome back, boss!";
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(line, (int) (w * 0.28) - fm.stringWidth(line) / 2, (int) (h * 0.5) - 170);
        g2.setFont(Theme.font(14));
        fm = g2.getFontMetrics();
        String s2 = student ? "Sunday to Thursday: classes.  Friday & Saturday: holiday." : "Courses, students and recovery, all in one place.";
        g2.setColor(new Color(255, 255, 255, 220));
        g2.drawString(s2, (int) (w * 0.28) - fm.stringWidth(s2) / 2, (int) (h * 0.5) + 190);
        g2.dispose();
    }

    /** Local alias so the form code reads naturally. */
    private static final class Form extends com.university.sucr.ui.components.Form {}
}
