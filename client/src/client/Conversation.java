package client;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import static client.Stationery.*;

final class Conversation extends JPanel implements Scrollable {
    private final Box empty = Box.createVerticalBox();

    Conversation() {
        super(null);
        setBackground(Details.CREAM);
        empty.add(avatar(106));
        empty.add(Box.createVerticalStrut(16));
        empty.add(label("A little note, perhaps?", new Font("Georgia",Font.ITALIC,26), INK));
        empty.add(Box.createVerticalStrut(7));
        empty.add(label("Say hello with a message or a sticker.", BODY, MUTED));
        add(empty);
    }

    void message(String caption, String text, boolean mine) {
        append(new Bubble(caption, text, mine));
    }

    void notice(String text) {
        append(label(text, SMALL, new Color(0xa53950)));
    }

    private void append(JComponent row) {
        if (empty.getParent() == this) remove(empty);
        add(row);
        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> scrollRectToVisible(row.getBounds()));
    }

    private static final class Bubble extends JPanel {
        final JTextArea body = new JTextArea();
        final boolean mine;
        final JLabel metadata;
        final JPanel pill;
        final Sticker sticker;

        Bubble(String caption, String text, boolean mine) {
            super(new BorderLayout(0, 5));
            this.mine = mine;
            setOpaque(false);
            metadata = label(caption, SMALL, MUTED);
            metadata.setHorizontalAlignment(mine ? JLabel.RIGHT : JLabel.LEFT);
            metadata.setToolTipText(caption);
            add(metadata, BorderLayout.NORTH);
            sticker = Sticker.match(text);
            body.setText(text);
            body.setEditable(false);
            body.setOpaque(false);
            body.setFont(BODY.deriveFont(16f));
            body.setForeground(mine ? Color.WHITE : INK);
            body.setLineWrap(true);
            body.setWrapStyleWord(true);
            body.setBorder(null);
            pill = surface(new BorderLayout(), sticker != null ? Details.CREAM : mine ? BLUE : ICE, 32);
            pill.setBorder(new EmptyBorder(10, 15, 10, 15));
            if (sticker == null) pill.add(body);
            else {
                pill.setBorder(null);
                JLabel picture = new JLabel(sticker);
                picture.getAccessibleContext().setAccessibleName(sticker.name());
                pill.add(picture);
            }
            add(pill, mine ? BorderLayout.EAST : BorderLayout.WEST);
        }

        int measure(int width, int y) {
            int limit = width * 3 / 4;
            int w = Math.min(limit, 34 + body.getFontMetrics(body.getFont()).stringWidth(body.getText()));
            body.setSize(w - 30, Short.MAX_VALUE);
            int h = body.getPreferredSize().height + 20;
            if (sticker != null) w = h = 80;
            pill.setPreferredSize(new Dimension(w, h));
            int height = h + metadata.getPreferredSize().height + 5;
            setBounds(mine ? width - limit - 20 : 20, y, limit, height);
            return height;
        }
    }

    private int arrange() {
        int width = Math.max(300, getWidth());
        int y = 16;
        for (Component row : getComponents()) {
            if (row == empty) {
                int h = empty.getPreferredSize().height;
                empty.setBounds(0, Math.max(0, (getHeight()-h)/2), width, h);
                return h;
            }
            if (row instanceof Bubble bubble) y += bubble.measure(width, y);
            else {
                row.setBounds(0, y, width, 24);
                y += 24;
            }
            y += 16;
        }
        return y;
    }

    public void doLayout() { arrange(); }
    public Dimension getPreferredSize() { return new Dimension(300, arrange()); }
    public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    public boolean getScrollableTracksViewportWidth() { return true; }
    public boolean getScrollableTracksViewportHeight() {
        return getParent() != null && getPreferredSize().height <= getParent().getHeight();
    }
    public int getScrollableUnitIncrement(Rectangle r, int axis, int direction) { return 20; }
    public int getScrollableBlockIncrement(Rectangle r, int axis, int direction) { return r.height; }
}
