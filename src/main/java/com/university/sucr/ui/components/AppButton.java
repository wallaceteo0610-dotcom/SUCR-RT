// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.components;

import com.university.sucr.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * A rounded gradient button with an optional vector icon, a soft glow and a smooth hover animation.
 * Painted by hand so it looks identical on Windows, macOS and Linux (the native Windows
 * look-and-feel ignores button background colours).
 */
public class AppButton extends JButton {
    public enum Style { PRIMARY, DANGER, WARNING, SUCCESS, SECONDARY }

    private final Style style;
    private Icons.Glyph glyph;
    private float hoverAmount;          // 0 = idle, 1 = fully hovered (animated)
    private boolean hover, pressed;
    private final Timer animator;

    public AppButton(String text, Style style) {
        super(text);
        this.style = style;
        setFont(Theme.bold(13));
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(10, 18, 10, 18));

        animator = new Timer(16, e -> {
            float target = hover ? 1f : 0f;
            hoverAmount += (target - hoverAmount) * 0.25f;
            if (Math.abs(target - hoverAmount) < 0.02f) { hoverAmount = target; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; animator.start(); }
            @Override public void mouseExited(MouseEvent e)  { hover = false; pressed = false; animator.start(); }
            @Override public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e){ pressed = false; repaint(); }
        });
    }

    public static AppButton primary(String text)   { return new AppButton(text, Style.PRIMARY); }
    public static AppButton danger(String text)    { return new AppButton(text, Style.DANGER); }
    public static AppButton warning(String text)   { return new AppButton(text, Style.WARNING); }
    public static AppButton success(String text)   { return new AppButton(text, Style.SUCCESS); }
    public static AppButton secondary(String text) { return new AppButton(text, Style.SECONDARY); }

    /** Adds an icon to the left of the text. */
    public AppButton icon(Icons.Glyph glyph) {
        this.glyph = glyph;
        revalidate();
        repaint();
        return this;
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        int extra = glyph == null ? 0 : 24;
        return new Dimension(d.width + 12 + extra, Math.max(42, d.height));
    }

    private Color base() {
        return switch (style) {
            case PRIMARY -> Theme.PRIMARY;
            case DANGER -> Theme.DANGER;
            case WARNING -> Theme.WARNING;
            case SUCCESS -> Theme.SUCCESS;
            case SECONDARY -> Theme.SURFACE;
        };
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean secondary = style == Style.SECONDARY;
        Color base = base();
        int w = getWidth() - 1, h = getHeight() - 1;
        int lift = pressed ? 0 : Math.round(hoverAmount * 1.5f);
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 2 - lift, w, h - 3, 12, 12);

        // glow under coloured buttons, grows on hover
        if (!secondary && isEnabled()) {
            int a = Math.round(28 + 50 * hoverAmount);
            g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), a));
            g2.fill(new RoundRectangle2D.Float(2, 5 - lift, w - 4, h - 3, 12, 12));
        }

        Color text;
        if (!isEnabled()) {
            g2.setColor(secondary ? Theme.BACKGROUND : Theme.tint(base, 0.6f));
            g2.fill(shape);
            text = secondary ? Theme.TEXT_MUTED : Color.WHITE;
        } else if (secondary) {
            g2.setColor(mix(Theme.SURFACE, Theme.SELECTION, Math.max(hoverAmount, pressed ? 1f : 0f)));
            g2.fill(shape);
            g2.setColor(mix(Theme.BORDER, Theme.PRIMARY, hoverAmount));
            g2.draw(shape);
            text = mix(Theme.TEXT, Theme.PRIMARY_DARK, hoverAmount);
        } else {
            Color top = mix(brighten(base, 24), brighten(base, 40), hoverAmount);
            Color bottom = pressed ? base.darker() : mix(base, base.darker(), hoverAmount * 0.4f);
            g2.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
            g2.fill(shape);
            g2.setColor(new Color(255, 255, 255, 60));           // thin highlight along the top edge
            g2.drawLine(8, 3 - lift, w - 8, 3 - lift);
            text = Color.WHITE;
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int iconSize = 16, gap = 8;
        int textW = fm.stringWidth(getText());
        int total = textW + (glyph == null ? 0 : iconSize + gap);
        int x = (getWidth() - total) / 2;
        int cy = getHeight() / 2 - lift;
        if (glyph != null) {
            Icons.paint(g2, glyph, x, cy - iconSize / 2, iconSize, text);
            x += iconSize + gap;
        }
        g2.setColor(text);
        g2.drawString(getText(), x, cy - fm.getHeight() / 2 + fm.getAscent());
        g2.dispose();
    }

    static Color mix(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    private static Color brighten(Color c, int amount) {
        return new Color(Math.min(255, c.getRed() + amount), Math.min(255, c.getGreen() + amount), Math.min(255, c.getBlue() + amount));
    }
}
