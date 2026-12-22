// PART 2 - Registration, Drop & Waiting List | Owner: MUHAMMAD LUTFIR RAHMAN BIN KAHARMIZI (307381)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * A grid of clickable cards used instead of a drop-down: you see every choice at once, with its
 * seat bar and a status tag, and the chosen card lights up with a tick.
 */
public class TileSelector extends JPanel {

    /** One selectable card. {@code fraction} (0-1) fills the bar; {@code tag} may be null. */
    public record Tile(String id, String title, String subtitle, String tag, Color tagColor,
                       double fraction, Color barColor) {}

    private final int columns;
    private String selectedId;
    private Consumer<String> listener = id -> {};

    public TileSelector(int columns) {
        super(new GridLayout(0, columns, 10, 10));
        this.columns = columns;
        setOpaque(false);
    }

    public TileSelector onChange(Consumer<String> listener) { this.listener = listener; return this; }
    public String selectedId() { return selectedId; }

    /** Replaces all tiles but keeps the current selection if its id is still present. */
    public void setTiles(List<Tile> tiles) {
        boolean stillThere = tiles.stream().anyMatch(t -> Objects.equals(t.id(), selectedId));
        String before = selectedId;
        if (!stillThere) selectedId = null;
        removeAll();
        if (tiles.isEmpty()) {
            setLayout(new BorderLayout());
            JLabel empty = Fields.muted("Nothing to choose from right now.");
            empty.setBorder(BorderFactory.createEmptyBorder(26, 4, 26, 4));
            add(empty, BorderLayout.CENTER);
        } else {
            setLayout(new GridLayout(0, columns, 10, 10));
            for (Tile t : tiles) add(new TileView(t));
        }
        revalidate();
        repaint();
        if (!Objects.equals(before, selectedId)) listener.accept(selectedId);
    }

    private void choose(String id) {
        if (Objects.equals(id, selectedId)) return;
        selectedId = id;
        repaint();
        listener.accept(id);
    }

    private class TileView extends JComponent {
        private final Tile tile;
        private boolean hover;

        TileView(Tile tile) {
            this.tile = tile;
            setPreferredSize(new Dimension(180, 92));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) { choose(tile.id()); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean selected = Objects.equals(tile.id(), selectedId);
            int w = getWidth() - 1, h = getHeight() - 1;
            RoundRectangle2D.Float shape = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14);

            g2.setColor(selected ? Theme.tint(Theme.PRIMARY, 0.92f) : hover ? Theme.ROW_ALT : Theme.SURFACE);
            g2.fill(shape);
            g2.setStroke(new BasicStroke(selected ? 2f : 1f));
            g2.setColor(selected ? Theme.PRIMARY : hover ? Theme.tint(Theme.PRIMARY, 0.55f) : Theme.BORDER);
            g2.draw(shape);

            g2.setFont(Theme.bold(14));
            g2.setColor(Theme.TEXT);
            g2.drawString(tile.title(), 14, 24);

            g2.setFont(Theme.font(11));
            g2.setColor(Theme.TEXT_MUTED);
            String[] lines = tile.subtitle().split("\n");
            for (int i = 0; i < lines.length && i < 2; i++)
                g2.drawString(clip(g2, lines[i], w - 28), 14, 42 + i * 15);

            // seat bar
            int by = h - 18, bw = w - 28;
            g2.setColor(new Color(0xE9EDF4));
            g2.fillRoundRect(14, by, bw, 6, 6, 6);
            int fill = (int) Math.round(bw * Math.max(0, Math.min(1, tile.fraction())));
            if (fill > 0) {
                g2.setColor(tile.barColor() == null ? Theme.PRIMARY : tile.barColor());
                g2.fillRoundRect(14, by, Math.max(fill, 6), 6, 6, 6);
            }

            // tag pill (top right) or tick when selected
            if (selected) {
                g2.setColor(Theme.PRIMARY);
                g2.fillOval(w - 28, 9, 20, 20);
                Icons.paint(g2, Icons.Glyph.CHECK, w - 25, 12, 14, Color.WHITE);
            } else if (tile.tag() != null) {
                g2.setFont(Theme.bold(10));
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(tile.tag()) + 14;
                g2.setColor(Theme.tint(tile.tagColor(), 0.85f));
                g2.fillRoundRect(w - tw - 8, 10, tw, 18, 18, 18);
                g2.setColor(tile.tagColor());
                g2.drawString(tile.tag(), w - tw - 1, 23);
            }
            g2.dispose();
        }

        private String clip(Graphics2D g2, String text, int maxWidth) {
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(text) <= maxWidth) return text;
            while (fm.stringWidth(text + "…") > maxWidth && text.length() > 4) text = text.substring(0, text.length() - 1);
            return text + "…";
        }
    }
}
