// PART 1 - Foundation & Shared Data | Owner: MUHAMMAD QAYYUM BIN ABDUL HAMED (308268)
package com.university.sucr.ui;

import com.university.sucr.ui.components.Icons.Glyph;

/** Staff page order, titles and sidebar icons in one place. */
public final class Pages {
    private Pages() {}

    public static final int DASHBOARD = 0, CATALOG = 1, FIND_STUDENT = 2, OPERATIONS = 3, RECORDS = 4, THREADS = 5;

    public static final String[] TITLES = {"Dashboard", "Course Catalog", "Find Student",
            "Real-Time Operations", "Students & Classes", "Worker Threads"};

    public static final Glyph[] ICONS = {Glyph.GRID, Glyph.PLUS, Glyph.SEARCH, Glyph.BOLT, Glyph.LIST, Glyph.BARS};
}
