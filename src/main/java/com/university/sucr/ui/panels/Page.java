// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.ui.panels;

import com.university.sucr.core.Snapshot;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Base class of every screen. Pages are dumb views: they show a {@link Snapshot} and forward button clicks. */
public abstract class Page extends JPanel {
    protected Page() {
        super(new BorderLayout(0, 18));
        setOpaque(false);
        setBorder(new EmptyBorder(24, 28, 20, 28));
    }

    /** Pins a form to the top of its card so extra height becomes empty space at the bottom, not in the middle. */
    protected static JPanel top(JComponent content) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(content, BorderLayout.NORTH);
        return p;
    }

    /** Always called on the Event Dispatch Thread. */
    public abstract void refresh(Snapshot snapshot);
}
