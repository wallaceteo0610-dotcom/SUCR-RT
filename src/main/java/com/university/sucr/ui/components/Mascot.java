// PART 5 - UI Design System & Records | Owner: WALLACE TEO MING HANG (304977)
package com.university.sucr.ui.components;

import java.awt.*;
import java.awt.geom.*;

/** "Professor Hoot", an original owl drawn with Java2D. Bobs, blinks and tips his graduation cap. */
public final class Mascot {
    private Mascot() {}

    /** @param t animation time in seconds; (cx, cy) is the centre of the body; size is the body width. */
    public static void paint(Graphics2D g0, double cx, double cy, double size, double t, Color body, boolean cap) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double s = size / 200.0;
        g.translate(cx, cy + Math.sin(t * 2.2) * 6 * s);
        g.scale(s, s);

        // shadow
        g.setColor(new Color(0, 0, 0, 45));
        g.fill(new Ellipse2D.Double(-70, 112 - Math.sin(t * 2.2) * 3, 140, 18));
        // wings (flap slightly)
        double flap = Math.sin(t * 4.4) * 4;
        g.setColor(body.darker());
        g.fill(rot(new Ellipse2D.Double(-112, -20, 46, 100), -12 + flap, -90, 30));
        g.fill(rot(new Ellipse2D.Double(66, -20, 46, 100), 12 - flap, 90, 30));
        // feet
        g.setColor(new Color(0xFFB020));
        for (int sx : new int[]{-1, 1}) for (int i = 0; i < 3; i++)
            g.fill(new RoundRectangle2D.Double(sx * 28 - 11 + i * 9, 100, 8, 16, 8, 8));
        // body
        g.setPaint(new GradientPaint(0, -90, body.brighter(), 0, 110, body));
        g.fill(new RoundRectangle2D.Double(-78, -88, 156, 200, 110, 120));
        // belly
        g.setColor(new Color(255, 255, 255, 215));
        g.fill(new Ellipse2D.Double(-48, 6, 96, 96));
        g.setColor(new Color(body.getRed(), body.getGreen(), body.getBlue(), 70));
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) g.draw(new Arc2D.Double(-24 + (i - 1) * 4, 28 + i * 22, 48, 24, 200, 140, Arc2D.OPEN));
        // ear tufts
        g.setColor(body.darker());
        g.fill(poly(-70, -70, -50, -112, -26, -80));
        g.fill(poly(70, -70, 50, -112, 26, -80));
        // eyes
        double blink = (t % 4.0) > 3.85 ? 0.12 : 1.0;
        for (int sx : new int[]{-1, 1}) {
            double ex = sx * 36;
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(ex - 30, -62, 60, 60 * blink));
            g.setColor(new Color(0, 0, 0, 40));
            g.draw(new Ellipse2D.Double(ex - 30, -62, 60, 60 * blink));
            if (blink > 0.5) {
                double lx = Math.sin(t * 1.3) * 6;
                g.setColor(new Color(0x1B1240));
                g.fill(new Ellipse2D.Double(ex - 13 + lx, -48, 26, 26));
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(ex - 6 + lx, -44, 9, 9));
            }
        }
        // beak
        g.setColor(new Color(0xFFB020));
        g.fill(poly(-12, -12, 12, -12, 0, 12));
        // cheeks
        g.setColor(new Color(255, 120, 150, 90));
        g.fill(new Ellipse2D.Double(-70, -12, 26, 16));
        g.fill(new Ellipse2D.Double(44, -12, 26, 16));

        if (cap) {
            AffineTransform old = g.getTransform();
            g.rotate(Math.toRadians(Math.sin(t * 1.5) * 4), 0, -92);
            g.setColor(new Color(0x1B1240));
            g.fill(poly(-64, -94, 0, -114, 64, -94, 0, -74));      // board
            g.fill(new RoundRectangle2D.Double(-30, -88, 60, 22, 12, 12)); // skull cap
            g.setColor(new Color(0xFFD23F));
            g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(0, -94, 52, -88));
            g.draw(new Line2D.Double(52, -88, 52, -64));
            g.fill(new Ellipse2D.Double(46, -66, 12, 14));
            g.setTransform(old);
        }
        g.dispose();
    }

    private static Shape rot(Shape s, double deg, double px, double py) {
        return AffineTransform.getRotateInstance(Math.toRadians(deg), px, py).createTransformedShape(s);
    }

    private static Path2D poly(double... p) {
        Path2D path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) path.lineTo(p[i], p[i + 1]);
        path.closePath();
        return path;
    }
}
