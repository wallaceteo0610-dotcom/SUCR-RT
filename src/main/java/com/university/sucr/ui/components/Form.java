// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.components;

import javax.swing.*;
import java.awt.*;

/** A simple one-column form: caption above field, fields stretch to the full width. */
public class Form extends JPanel {
    private final GridBagConstraints gbc = new GridBagConstraints();

    public Form() {
        super(new GridBagLayout());
        setOpaque(false);
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
    }

    public Form field(String caption, JComponent field) {
        gbc.gridy++;
        gbc.insets = new Insets(gbc.gridy == 1 ? 0 : 14, 0, 6, 0);
        add(Fields.caption(caption), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(field, gbc);
        return this;
    }

    /** Adds a component with no caption (e.g. a row of several fields). */
    public Form content(JComponent component) {
        gbc.gridy++;
        gbc.insets = new Insets(gbc.gridy == 1 ? 0 : 14, 0, 0, 0);
        add(component, gbc);
        return this;
    }

    public Form action(JComponent button) {
        gbc.gridy++;
        gbc.insets = new Insets(20, 0, 0, 0);
        add(button, gbc);
        return this;
    }

    /** Pushes everything above it to the top when the form is taller than its content. */
    public Form fillBottom() {
        gbc.gridy++;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        add(Box.createGlue(), gbc);
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return this;
    }
}
