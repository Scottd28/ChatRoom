package client;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import static client.Stationery.*;

final class Details {
    static final Color CREAM = new Color(0xfffbf3);
    static final Color PINK = new Color(0xf5a6b4);
    static final Color THREAD = new Color(0x476a89);

    static void gingham(Graphics2D g, int w, int h) {
        g.setColor(new Color(0xf4f8fb));
        g.fillRect(0,0,w,h);
        g.setColor(new Color(110,158,195,37));
        for (int x=0; x<w; x+=28) g.fillRect(x,0,14,h);
        for (int y=0; y<h; y+=28) g.fillRect(0,y,w,14);
    }

    static void heart(Graphics2D g, int x, int y, double scale) {
        var p = new Path2D.Double();
        p.moveTo(0,8);
        p.curveTo(-19,-4,-6,-14,0,-6);
        p.curveTo(6,-14,19,-4,0,8);
        var t = g.getTransform();
        g.translate(x,y);
        g.scale(scale,scale);
        g.setColor(PINK);
        g.fill(p);
        g.setTransform(t);
    }

    private static void oval(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(CREAM);
        g.fillOval(x,y,w,h);
        g.setColor(THREAD);
        g.drawOval(x,y,w,h);
    }

    static void bunny(Graphics2D g) {
        g.setStroke(new BasicStroke(2.2f,1,1));
        oval(g,24,4,19,46);
        oval(g,54,1,19,48);
        g.setColor(new Color(0xffd6d9));
        g.fillOval(30,11,7,27);
        g.fillOval(60,8,7,28);
        oval(g,11,28,77,58);
        g.setColor(CREAM);
        g.fillOval(25,25,17,17);
        g.fillOval(55,24,17,17);
        g.setColor(THREAD);
        g.fillOval(32,49,5,7);
        g.fillOval(62,49,5,7);
        g.drawArc(44,53,6,6,180,180);
        g.drawArc(50,53,6,6,180,180);
        g.setColor(PINK);
        g.fillOval(21,57,12,6);
        g.fillOval(66,57,12,6);
        heart(g,77,32,.85);
        letter(g,21,67,58,30);
        oval(g,14,69,16,13);
        oval(g,70,69,16,13);
    }

    static void letter(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(CREAM);
        g.fillRoundRect(x,y,w,h,5,5);
        g.setColor(THREAD);
        g.setStroke(new BasicStroke(1.6f,1,1));
        g.drawRoundRect(x,y,w,h,5,5);
        g.drawPolyline(new int[]{x+1,x+w/2,x+w-1},new int[]{y+2,y+h*3/5,y+2},3);
        heart(g,x+w/2,y+h/2,w/70.);
    }

    // Each row is a five-bit mask for the pearl lettering.
    private static final int[][] LETTERS = {
        {30,17,17,17,17,17,30}, {31,17,20,28,20,17,31},
        {4,10,10,17,31,17,17}, {30,17,17,30,20,18,17},
        {16,16,16,16,16,16,31}, {17,17,10,4,4,4,14}
    };

    static JComponent wordmark(int step) {
        var mark = new JComponent() {
            protected void paintComponent(Graphics graphics) {
                var g = smooth(graphics);
                g.translate((getWidth()-step*36)/2., (getHeight()-step*7)/2.);
                for (int i=0; i<6; i++) {
                    for (int y=0; y<7; y++) {
                        for (int x=0; x<5; x++) {
                            if ((LETTERS[i][y] & (16 >> x)) == 0) continue;
                            double px = (6*i+x)*step + (6-y)*.15*step;
                            double py = y*step;
                            g.setColor(THREAD);
                            g.fill(new Ellipse2D.Double(px,py,step*.94,step*.94));
                            g.setColor(new Color(255,255,255,135));
                            g.fill(new Ellipse2D.Double(px+.2*step,py+.1*step,step*.3,step*.3));
                        }
                    }
                }
                g.dispose();
            }
        };
        mark.setPreferredSize(new Dimension(step*36,step*8));
        mark.setMaximumSize(mark.getPreferredSize());
        mark.setAlignmentX(.5f);
        return mark;
    }
}
