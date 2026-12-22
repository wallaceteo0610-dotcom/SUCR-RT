// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr;

import com.university.sucr.ui.AppFrame;
import com.university.sucr.ui.Theme;

import javax.swing.*;

/**
 * SUCR-RT: Smart University Course Registration & Real-Time Timetable Recovery System.
 * Demo application for Java concurrency / real-time programming coursework.
 *
 * <pre>
 * model    plain data (Student, Section, immutable *Info copies for the UI)
 * core     shared data + the one lock, event log, snapshots
 * threads  the thread code, one class per section (pool, registration, drop, student, monitor, recovery)
 * service  RegistrationService: the single entry point that wires it together (no Swing)
 * ui       everything visual: theme, components, pages, window
 * </pre>
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { /* fall back to the default look and feel */ }
            Theme.install();
            new AppFrame().setVisible(true);
        });
    }
}
