// PART 4 - Thread Pool, Monitoring & Dashboard | Owner: MUHAMMAD DANIAL ASYRAF BIN AZHAR (304586)
package com.university.sucr.ui.components;

import com.university.sucr.core.LogEntry;

import java.awt.*;
import java.util.List;

/** A card wrapping an {@link ActivityLogView}, so pages that trigger actions can show the outcome next to the buttons. */
public class ActivityCard extends Card {
    private final ActivityLogView view = new ActivityLogView();

    public ActivityCard(String title) {
        super(new BorderLayout(0, 12));
        add(Fields.title(title), BorderLayout.NORTH);
        add(view, BorderLayout.CENTER);
    }

    public void show(List<LogEntry> entries) { view.show(entries); }
}
