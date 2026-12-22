// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.components;

import com.university.sucr.model.SectionStatus;
import com.university.sucr.ui.Theme;

import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

/** Draws a {@link SectionStatus} cell as a coloured pill. */
public class StatusCellRenderer extends JPanel implements TableCellRenderer {
    private SectionStatus status;

    public StatusCellRenderer() { setOpaque(true); }

    @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                             boolean focus, int row, int col) {
        status = value instanceof SectionStatus s ? s : null;
        return this;
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (status == null) return;
        Font font = Theme.bold(11);
        FontMetrics fm = getFontMetrics(font);
        int w = Badge.pillWidth(status.label(), font, fm);
        Badge.paintPill((Graphics2D) g, status.label(), Theme.statusColor(status), font,
                12, (getHeight() - 24) / 2, w, 24);
    }
}
