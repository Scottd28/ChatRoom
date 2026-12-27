package client;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

final class Stationery {
    static final Color INK = new Color(0x29445d), MUTED = new Color(0x61738a),
        BLUE = new Color(0x50779a), ICE = new Color(0xe2eff8), LINE = new Color(0xdce6f3);
    static final Font BODY = new Font("SansSerif", Font.PLAIN, 15);
    static final Font SMALL = BODY.deriveFont(13f);
    static final Font TITLE = BODY.deriveFont(Font.BOLD, 29f);

    static Graphics2D smooth(Graphics graphics) {
        var g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }

    static JPanel surface(LayoutManager layout, Color fill, int radius) {
        JPanel panel = new JPanel(layout) {
            protected void paintComponent(Graphics graphics) {
                var g = smooth(graphics);
                g.setColor(fill);
                g.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.putClientProperty("html.disable", true);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(.5f);
        return l;
    }

    static JLabel avatar(int size) {
        JLabel icon = new JLabel() {
            protected void paintComponent(Graphics graphics) {
                var g = smooth(graphics);
                g.scale(size / 80., size / 80.);
                g.translate(0, (getHeight()-size)/2.);
                g.scale(.8,.8);
                Details.bunny(g);
                g.dispose();
            }
        };
        icon.setPreferredSize(new Dimension(size, size));
        icon.setMaximumSize(icon.getPreferredSize());
        icon.setAlignmentX(.5f);
        return icon;
    }

    static JTextField field(String hint) {
        JTextField field = new JTextField() {
            protected void paintComponent(Graphics graphics) {
                var g = smooth(graphics);
                int w = getWidth(), h = getHeight();
                g.setColor(Color.WHITE);
                g.fillRoundRect(0, 0, w, h, h, h);
                g.setColor(hasFocus() ? BLUE : LINE);
                g.drawRoundRect(0, 0, w-1, h-1, h, h);
                if (getText().isEmpty()) {
                    g.setColor(MUTED);
                    g.drawString(hint, 18, h/2 + 5);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        field.setUI(new javax.swing.plaf.basic.BasicTextFieldUI());
        field.setOpaque(false);
        field.setFont(BODY);
        field.setForeground(INK);
        field.setCaretColor(BLUE);
        field.getAccessibleContext().setAccessibleName(hint);
        field.setBorder(new EmptyBorder(0, 18, 0, 18));
        field.setPreferredSize(new Dimension(310, 46));
        field.setMaximumSize(field.getPreferredSize());
        field.setAlignmentX(.5f);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { field.repaint(); }
            public void focusLost(java.awt.event.FocusEvent e) { field.repaint(); }
        });
        return field;
    }

    static JButton button(String caption, Runnable action) {
        boolean secondary = caption.equals("Leave");
        boolean arrow = caption.equals("Send");
        JButton b = new JButton(arrow ? "" : caption) {
            protected void paintComponent(Graphics graphics) {
                var g = smooth(graphics);
                boolean hover = getModel().isRollover() || hasFocus();
                g.setColor(!isEnabled() ? new Color(0xb7cbee) : secondary ? hover ? LINE : ICE : hover ? BLUE.darker() : BLUE);
                int h = getHeight();
                g.fillRoundRect(0, 0, getWidth(), h, h, h);
                if (arrow) {
                    g.rotate(hover ? -.23 : -.10,23,23);
                    Details.letter(g,10,14,26,18);
                }
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorder(null);
        b.setPreferredSize(new Dimension(arrow ? 46 : secondary ? 72 : 310, secondary ? 34 : 46));
        b.setMaximumSize(b.getPreferredSize());
        b.setForeground(secondary ? BLUE : Color.WHITE);
        b.setFont(BODY.deriveFont(Font.BOLD, secondary ? 13f : 15f));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setRolloverEnabled(true);
        b.setAlignmentX(.5f);
        b.getAccessibleContext().setAccessibleName(caption);
        b.addActionListener(e -> action.run());
        return b;
    }
}
