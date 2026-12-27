package client;

import java.awt.*;
import javax.swing.*;

enum Sticker implements Icon {
    BUNNY("(\\_/) ♡"), LETTER("♡ love letter ♡"), HEART("♡ ♥ ♡");

    final String text;

    Sticker(String text) { this.text = text; }

    public int getIconWidth() { return 80; }
    public int getIconHeight() { return 80; }

    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        var g = Stationery.smooth(graphics);
        g.translate(x,y);
        g.scale(.8,.8);
        switch (this) {
            case BUNNY -> Details.bunny(g);
            case LETTER -> {
                g.rotate(-.18,50,50);
                Details.letter(g,9,23,82,55);
            }
            case HEART -> {
                Details.heart(g,50,52,4);
                g.setColor(Details.CREAM);
                g.fillOval(24,30,12,9);
                g.fillOval(20,42,5,5);
                g.setColor(Details.THREAD);
                g.fillOval(37,48,4,6);
                g.fillOval(59,48,4,6);
                g.setStroke(new BasicStroke(2));
                g.drawArc(45,50,10,9,180,180);
            }
        }
        g.dispose();
    }

    static Sticker match(String text) {
        for (Sticker sticker : values()) if (sticker.text.equals(text)) return sticker;
        return null;
    }
}
