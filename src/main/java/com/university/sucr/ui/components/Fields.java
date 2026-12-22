// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;
import java.util.Objects;

/** Factory methods for consistently styled form controls. */
public final class Fields {
    private Fields() {}

    /** An id/label pair for combo boxes: the box shows the label, code reads the id. */
    public record Item(String id, String label) {
        @Override public String toString() { return label; }
    }

    public static JTextField textField(String initial, int columns) {
        JTextField f = new JTextField(initial, columns);
        f.setFont(Theme.font(13));
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.PRIMARY);
        RoundedBorder idle = new RoundedBorder(Theme.BORDER, 10, 9, 12);
        RoundedBorder focus = new RoundedBorder(Theme.PRIMARY, 10, 9, 12);
        f.setBorder(idle);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(focus); }
            @Override public void focusLost(FocusEvent e)   { f.setBorder(idle); }
        });
        return f;
    }

    public static JComboBox<Item> combo() {
        JComboBox<Item> c = new JComboBox<>();
        c.setFont(Theme.font(13));
        ModernComboBoxUI.apply(c);
        c.setPreferredSize(new Dimension(220, 40));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                    boolean selected, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                l.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
                l.setForeground(Theme.TEXT);
                l.setBackground(selected ? Theme.SELECTION : Theme.SURFACE);
                return l;
            }
        });
        return c;
    }

    /**
     * Replaces the items of {@code combo} but keeps the user's current selection if that id still
     * exists. Without this, every refresh from a worker thread would reset what the user picked.
     */
    public static void refill(JComboBox<Item> combo, List<Item> items) {
        Item selected = (Item) combo.getSelectedItem();
        String keep = selected == null ? null : selected.id();
        combo.removeAllItems();
        Item restore = null;
        for (Item it : items) {
            combo.addItem(it);
            if (Objects.equals(it.id(), keep)) restore = it;
        }
        if (restore != null) combo.setSelectedItem(restore);
    }

    public static String selectedId(JComboBox<Item> combo) {
        Item it = (Item) combo.getSelectedItem();
        return it == null ? null : it.id();
    }

    /** Small muted caption that sits above a field. */
    public static JLabel caption(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(12));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.bold(16));
        l.setForeground(Theme.TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.font(12));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }
}
