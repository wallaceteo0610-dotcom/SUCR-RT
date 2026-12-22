// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.components;

import com.university.sucr.core.LogEntry;
import com.university.sucr.core.LogLevel;
import com.university.sucr.ui.Theme;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** The live event feed: newest line first, colour-coded by severity, tagged with the worker thread. */
public class ActivityLogView extends JScrollPane {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JTextPane pane = new JTextPane();

    public ActivityLogView() {
        pane.setEditable(false);
        pane.setBackground(Theme.SURFACE);
        pane.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        setViewportView(pane);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        getViewport().setBackground(Theme.SURFACE);
        ModernScrollBarUI.apply(this);
    }

    public void show(List<LogEntry> entries) {
        StyledDocument doc = pane.getStyledDocument();
        try {
            doc.remove(0, doc.getLength());
            for (int i = entries.size() - 1; i >= 0; i--) append(doc, entries.get(i));
        } catch (BadLocationException ignored) { /* cannot happen: we only touch our own document */ }
        pane.setCaretPosition(0);
    }

    private static void append(StyledDocument doc, LogEntry e) throws BadLocationException {
        doc.insertString(doc.getLength(), TIME.format(e.time()) + "  ", style(Theme.mono(12), Theme.TEXT_MUTED, false));
        doc.insertString(doc.getLength(), shortThread(e.thread()) + "  ", style(Theme.mono(12), Theme.PRIMARY, false));
        doc.insertString(doc.getLength(), e.message() + "\n", style(Theme.font(13), color(e.level()), e.level() == LogLevel.ALERT));
    }

    private static String shortThread(String name) {
        return name.startsWith("SUCR-Worker-") ? "W" + name.substring("SUCR-Worker-".length()) : "--";
    }

    private static Color color(LogLevel level) {
        return switch (level) {
            case INFO -> Theme.TEXT;
            case SUCCESS -> Theme.SUCCESS;
            case WARNING -> new Color(0xB87408);
            case ALERT -> Theme.DANGER;
        };
    }

    private static AttributeSet style(Font font, Color color, boolean bold) {
        SimpleAttributeSet a = new SimpleAttributeSet();
        StyleConstants.setFontFamily(a, font.getFamily());
        StyleConstants.setFontSize(a, font.getSize());
        StyleConstants.setForeground(a, color);
        StyleConstants.setBold(a, bold);
        StyleConstants.setSpaceBelow(a, 3f);
        return a;
    }
}
