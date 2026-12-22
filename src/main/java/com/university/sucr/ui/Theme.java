// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui;

import com.university.sucr.model.Role;
import com.university.sucr.model.SectionStatus;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * All colours, fonts and spacing in one place. Change a value here and the whole app follows.
 */
public final class Theme {
    private Theme() {}

    // ---- palette -----------------------------------------------------------------
    public static Color BACKGROUND   = new Color(0xF4F6FA);
    public static Color SURFACE      = Color.WHITE;
    public static Color BORDER       = new Color(0xE2E7EF);
    public static Color ROW_ALT      = new Color(0xF8FAFD);
    public static Color SELECTION    = new Color(0xE4EDFD);

    public static Color SIDEBAR      = new Color(0x111C33);
    public static Color SIDEBAR_HOVER = new Color(0x1B2A4A);
    public static Color SIDEBAR_ACTIVE = new Color(0x2A4378);
    public static Color SIDEBAR_TEXT = new Color(0xA9B6CF);

    public static Color TEXT         = new Color(0x1B2536);
    public static Color TEXT_MUTED   = new Color(0x6B778C);

    public static Color PRIMARY      = new Color(0x2F6FED);
    public static Color PRIMARY_DARK = new Color(0x2559C4);
    public static Color SUCCESS      = new Color(0x179C69);
    public static Color WARNING      = new Color(0xE0941A);
    public static Color DANGER       = new Color(0xD64545);
    public static Color VIOLET       = new Color(0x7A5AF8);
    public static Color SIDEBAR_ACCENT = new Color(0x6EA0FF);
    public static Color TEAL         = new Color(0x0E9FB3);

    /** Student pages are violet and playful; staff pages keep the calm navy/blue look. Call before building a shell. */
    public static void applyRole(Role role) {
        if (role == Role.STUDENT) {
            BACKGROUND = new Color(0xF8F5FF); BORDER = new Color(0xE6DEF7); ROW_ALT = new Color(0xFBF9FF);
            SELECTION = new Color(0xEDE5FD);
            SIDEBAR = new Color(0x1E1147); SIDEBAR_HOVER = new Color(0x2E1C66); SIDEBAR_ACTIVE = new Color(0x4527A0);
            SIDEBAR_TEXT = new Color(0xC9BCEB); SIDEBAR_ACCENT = new Color(0xFFD23F);
            PRIMARY = new Color(0x7C3AED); PRIMARY_DARK = new Color(0x5B21B6);
            VIOLET = new Color(0xD6457A);
        } else {
            BACKGROUND = new Color(0xF4F6FA); BORDER = new Color(0xE2E7EF); ROW_ALT = new Color(0xF8FAFD);
            SELECTION = new Color(0xE4EDFD);
            SIDEBAR = new Color(0x111C33); SIDEBAR_HOVER = new Color(0x1B2A4A); SIDEBAR_ACTIVE = new Color(0x2A4378);
            SIDEBAR_TEXT = new Color(0xA9B6CF); SIDEBAR_ACCENT = new Color(0x6EA0FF);
            PRIMARY = new Color(0x2F6FED); PRIMARY_DARK = new Color(0x2559C4);
            VIOLET = new Color(0x7A5AF8);
        }
        UIManager.put("Panel.background", BACKGROUND);
    }

    // ---- spacing / shape ---------------------------------------------------------
    public static final int GAP = 16;
    public static final int RADIUS = 14;

    // ---- fonts -------------------------------------------------------------------
    private static final String FAMILY = pickFamily("Segoe UI", "SF Pro Text", "Helvetica Neue", "Inter", "Roboto", "Noto Sans", "Dialog");
    private static final String MONO = pickFamily("Cascadia Mono", "Consolas", "Menlo", "DejaVu Sans Mono", "Monospaced");

    public static Font font(float size)       { return new Font(FAMILY, Font.PLAIN, 1).deriveFont(size); }
    public static Font bold(float size)       { return new Font(FAMILY, Font.BOLD, 1).deriveFont(size); }
    public static Font mono(float size)       { return new Font(MONO, Font.PLAIN, 1).deriveFont(size); }

    private static String pickFamily(String... wanted) {
        Set<String> installed = Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames()).collect(Collectors.toSet());
        for (String f : wanted) if (installed.contains(f)) return f;
        return wanted[wanted.length - 1];
    }

    // ---- status colours ----------------------------------------------------------
    public static Color statusColor(SectionStatus status) {
        return switch (status) {
            case OPEN -> SUCCESS;
            case FULL -> WARNING;
            case CANCELLED -> DANGER;
            case LECTURER_UNAVAILABLE -> VIOLET;
        };
    }

    /** A pale tint of {@code c}, used for badge backgrounds. */
    public static Color tint(Color c, float amount) {
        int r = Math.round(c.getRed() + (255 - c.getRed()) * amount);
        int g = Math.round(c.getGreen() + (255 - c.getGreen()) * amount);
        int b = Math.round(c.getBlue() + (255 - c.getBlue()) * amount);
        return new Color(r, g, b);
    }

    // ---- install -----------------------------------------------------------------
    /** Applies the default font and a few colours to every Swing component. Call once at start-up. */
    public static void install() {
        FontUIResource base = new FontUIResource(font(13));
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key, base);
        }
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ToolTip.font", new FontUIResource(font(12)));
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.selectionBackground", SELECTION);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
    }
}
