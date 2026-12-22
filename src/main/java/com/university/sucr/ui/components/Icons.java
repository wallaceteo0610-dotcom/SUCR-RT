// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.components;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Small vector icons drawn with Java2D, so there are no image files and they scale/recolour freely. */
public final class Icons {
    private Icons() {}

    public enum Glyph { PLUS, MINUS, CHECK, BOLT, SEARCH, ALERT, PLAY, REFRESH, USER, DOWNLOAD,
        CALENDAR, GRID, LIST, BARS, TRASH, FLAG }

    /** Draws {@code glyph} inside the square (x, y, size, size). */
    public static void paint(Graphics2D g0, Glyph glyph, int x, int y, int size, Color color) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(size, size);
        g.setColor(color);
        float w = Math.max(0.09f, 1.8f / size * (size / 14f));
        g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (glyph) {
            case PLUS -> { line(g, .5, .15, .5, .85); line(g, .15, .5, .85, .5); }
            case MINUS -> line(g, .15, .5, .85, .5);
            case CHECK -> { Path2D p = new Path2D.Double(); p.moveTo(.18, .55); p.lineTo(.42, .78); p.lineTo(.84, .26); g.draw(p); }
            case BOLT -> { Path2D p = new Path2D.Double(); p.moveTo(.6, .04); p.lineTo(.2, .58); p.lineTo(.48, .58);
                p.lineTo(.4, .96); p.lineTo(.82, .38); p.lineTo(.54, .38); p.closePath(); g.fill(p); }
            case SEARCH -> { g.draw(new Ellipse2D.Double(.12, .12, .5, .5)); line(g, .55, .55, .88, .88); }
            case ALERT -> { Path2D p = new Path2D.Double(); p.moveTo(.5, .1); p.lineTo(.93, .87); p.lineTo(.07, .87); p.closePath(); g.draw(p);
                line(g, .5, .38, .5, .6); g.fill(new Ellipse2D.Double(.46, .68, .08, .08)); }
            case PLAY -> { Path2D p = new Path2D.Double(); p.moveTo(.28, .14); p.lineTo(.86, .5); p.lineTo(.28, .86); p.closePath(); g.fill(p); }
            case REFRESH -> { g.draw(new Arc2D.Double(.14, .14, .72, .72, 40, 280, Arc2D.OPEN));
                Path2D p = new Path2D.Double(); p.moveTo(.68, .06); p.lineTo(.8, .24); p.lineTo(.58, .28); p.closePath(); g.fill(p); }
            case USER -> { g.draw(new Ellipse2D.Double(.3, .1, .4, .4)); g.draw(new Arc2D.Double(.12, .58, .76, .7, 0, 180, Arc2D.OPEN)); }
            case DOWNLOAD -> { line(g, .5, .1, .5, .64); Path2D p = new Path2D.Double(); p.moveTo(.26, .42); p.lineTo(.5, .68); p.lineTo(.74, .42); g.draw(p);
                line(g, .14, .88, .86, .88); }
            case CALENDAR -> { g.draw(new RoundRectangle2D.Double(.1, .2, .8, .7, .16, .16)); line(g, .1, .42, .9, .42);
                line(g, .32, .08, .32, .28); line(g, .68, .08, .68, .28); }
            case GRID -> { double s = .34; for (double gx : new double[]{.12, .54}) for (double gy : new double[]{.12, .54})
                g.fill(new RoundRectangle2D.Double(gx, gy, s, s, .1, .1)); }
            case LIST -> { for (double gy : new double[]{.22, .5, .78}) { g.fill(new Ellipse2D.Double(.1, gy - .05, .1, .1)); line(g, .34, gy, .9, gy); } }
            case BARS -> { g.fill(new RoundRectangle2D.Double(.14, .5, .16, .38, .06, .06)); g.fill(new RoundRectangle2D.Double(.42, .22, .16, .66, .06, .06));
                g.fill(new RoundRectangle2D.Double(.7, .38, .16, .5, .06, .06)); }
            case TRASH -> { line(g, .14, .26, .86, .26); line(g, .38, .26, .38, .12); line(g, .38, .12, .62, .12); line(g, .62, .12, .62, .26);
                Path2D p = new Path2D.Double(); p.moveTo(.24, .26); p.lineTo(.3, .9); p.lineTo(.7, .9); p.lineTo(.76, .26); g.draw(p); }
            case FLAG -> { line(g, .22, .08, .22, .94); Path2D p = new Path2D.Double(); p.moveTo(.22, .14); p.lineTo(.82, .14); p.lineTo(.66, .36);
                p.lineTo(.82, .58); p.lineTo(.22, .58); p.closePath(); g.fill(p); }
        }
        g.dispose();
    }

    private static void line(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new java.awt.geom.Line2D.Double(x1, y1, x2, y2));
    }
}
