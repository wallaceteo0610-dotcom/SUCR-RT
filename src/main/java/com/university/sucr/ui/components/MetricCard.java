// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;

/** A dashboard tile: small title, big number, one-line caption. */
public class MetricCard extends Card {
    private final JLabel value = new JLabel("0");
    private final JLabel caption = new JLabel();

    public MetricCard(String title, String captionText, Color accent) {
        super(new GridBagLayout());
        accent(accent);
        padding(20, 18, 16, 18);

        JLabel t = new JLabel(title);
        t.setFont(Theme.bold(11));
        t.setForeground(Theme.TEXT_MUTED);

        value.setFont(Theme.bold(34));
        value.setForeground(Theme.TEXT);

        caption.setText(captionText);
        caption.setFont(Theme.font(12));
        caption.setForeground(Theme.TEXT_MUTED);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.weightx = 1; c.anchor = GridBagConstraints.WEST;
        c.gridy = 0; add(t, c);
        c.gridy = 1; c.insets = new Insets(2, 0, 0, 0); add(value, c);
        c.gridy = 2; c.insets = new Insets(0, 0, 0, 0); add(caption, c);
    }

    public void setValue(int v) { value.setText(String.valueOf(v)); }
}
