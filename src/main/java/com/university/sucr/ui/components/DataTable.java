// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

/** A read-only, borderless table with zebra rows and a quiet header. */
public class DataTable extends JTable {

    public DataTable(String... columns) {
        super(new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        setRowHeight(40);
        setShowGrid(false);
        setIntercellSpacing(new Dimension(0, 0));
        setFillsViewportHeight(true);
        setFont(Theme.font(13));
        setForeground(Theme.TEXT);
        setSelectionBackground(Theme.SELECTION);
        setSelectionForeground(Theme.TEXT);
        setFocusable(false);
        setRowSelectionAllowed(true);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBorder(new EmptyBorder(0, 12, 0, 12));
        setDefaultRenderer(Object.class, cell);

        JTableHeader header = getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 38));
        header.setDefaultRenderer(new HeaderRenderer());
    }

    public DefaultTableModel tableModel() { return (DefaultTableModel) getModel(); }

    /** Replaces all rows. */
    public void setRows(Iterable<Object[]> rows) {
        DefaultTableModel m = tableModel();
        m.setRowCount(0);
        for (Object[] r : rows) m.addRow(r);
    }

    @Override public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        c.setBackground(isRowSelected(row) ? Theme.SELECTION : row % 2 == 0 ? Theme.SURFACE : Theme.ROW_ALT);
        if (!(c instanceof StatusCellRenderer)) c.setForeground(Theme.TEXT);
        return c;
    }

    /** Wraps the table in a scroll pane that matches the card it sits in. */
    public JScrollPane inScrollPane() {
        JScrollPane sp = new JScrollPane(this);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Theme.SURFACE);
        ModernScrollBarUI.apply(sp);
        return sp;
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setOpaque(true);
            setFont(Theme.bold(11));
            setForeground(Theme.TEXT_MUTED);
            setBackground(Theme.BACKGROUND);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER), new EmptyBorder(0, 12, 0, 12)));
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v == null ? "" : v.toString().toUpperCase(), s, f, r, c);
            setFont(Theme.bold(11));
            setForeground(Theme.TEXT_MUTED);
            setBackground(Theme.BACKGROUND);
            return this;
        }
    }
}
