package client;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import org.json.*;
import static client.Stationery.*;

public class ChatScreen extends JFrame {
    public static final int PORT = 8000;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm");
    private final JTextField name = field("Display name"), host = field("Server");
    private final JTextField draft = field("Write a note…");
    private final JButton join = button("Join chat", this::connect);
    private final JButton send = button("Send", this::send);
    private final JLabel status = label(" ", BODY.deriveFont(13f), new Color(0x963f40));
    private Conversation history;
    private ReaderThread session;
    private JSONObject pending;
    private boolean joined;

    ChatScreen(String[] args) {
        super("Dearly");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (session != null) session.close();
            }
        });
        host.setText(args.length > 0 ? args[0] : "localhost");
        if (args.length > 1) name.setText(args[1]);
        name.addActionListener(e -> join.doClick());
        host.addActionListener(e -> join.doClick());
        draft.addActionListener(e -> send());
        setMinimumSize(new Dimension(390, 540));
        setSize(540, 700);
        setLocationRelativeTo(null);
        login(" ");
        setVisible(true);
        if (args.length > 1) connect();
    }

    private void login(String reason) {
        if (session != null) session.close();
        session = null;
        joined = false;
        pending = null;
        draft.setText("");
        history = new Conversation();
        setTitle("Dearly");
        join.setEnabled(true);
        name.setEditable(true);
        host.setEditable(true);
        status.setText(reason);
        Box form = Box.createVerticalBox();
        form.add(avatar(86));
        form.add(Box.createVerticalStrut(16));
        form.add(Details.wordmark(6));
        form.add(Box.createVerticalStrut(6));
        form.add(label("♡   a little room for friends   ♡", BODY, MUTED));
        form.add(Box.createVerticalStrut(20));
        form.add(name);
        form.add(Box.createVerticalStrut(16));
        form.add(label("Server", SMALL, MUTED));
        form.add(Box.createVerticalStrut(6));
        form.add(host);
        form.add(Box.createVerticalStrut(20));
        form.add(join);
        form.add(Box.createVerticalStrut(12));
        form.add(status);
        JPanel root = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics graphics) {
                var g = smooth(graphics);
                Details.gingham(g, getWidth(), getHeight());
                g.dispose();
            }
        };
        JPanel card = surface(new BorderLayout(), Details.CREAM, 48);
        card.setBorder(new EmptyBorder(30, 26, 10, 26));
        card.add(form);
        root.add(card);
        setContentPane(root);
        revalidate();
        repaint();
        SwingUtilities.invokeLater(name::requestFocusInWindow);
    }

    private void connect() {
        String user = name.getText().strip();
        if (!user.matches("[\\p{L}\\p{N}_.-]{3,30}") || user.equalsIgnoreCase("all")) {
            status.setText("Use 3–30 letters, digits, dots, _ or - (except all).");
            return;
        }
        if (host.getText().isBlank()) {
            status.setText("Enter a server address.");
            return;
        }
        name.setText(user);
        join.setEnabled(false);
        name.setEditable(false);
        host.setEditable(false);
        status.setText("Connecting…");
        session = new ReaderThread(this, host.getText().strip(), user);
        Thread.startVirtualThread(session);
    }

    private void room() {
        joined = true;
        setTitle("Dearly  ·  @" + name.getText());
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Details.CREAM);
        JPanel top = new JPanel(new BorderLayout(12, 0)) {
            protected void paintComponent(Graphics graphics) {
                var g = smooth(graphics);
                Details.gingham(g, getWidth(), getHeight());
                g.setColor(Details.CREAM);
                for (int x=-8; x<getWidth(); x+=16) g.fillOval(x,getHeight()-7,16,16);
                g.dispose();
            }
        };
        top.setBorder(new EmptyBorder(12, 18, 18, 18));
        top.add(avatar(56), BorderLayout.WEST);
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        JComponent title = Details.wordmark(3);
        JLabel account = label("Online  ·  @" + name.getText(), SMALL, MUTED);

        account.setForeground(INK);
        titles.add(title);
        titles.add(account);
        top.add(titles);
        Box actions = Box.createVerticalBox();
        actions.add(Box.createVerticalGlue());
        actions.add(button("Leave", () -> login(" ")));
        actions.add(Box.createVerticalGlue());
        top.add(actions, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(history);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Details.CREAM);
        root.add(scroll);
        JPanel compose = new JPanel(new BorderLayout(10, 9));
        compose.setOpaque(false);
        compose.setBorder(new EmptyBorder(8, 16, 14, 16));
        JButton stickers = button("♡", this::showStickers);
        stickers.setPreferredSize(new Dimension(46,46));
        stickers.setFont(BODY.deriveFont(25f));
        stickers.setToolTipText("Add a sticker");
        stickers.getAccessibleContext().setAccessibleName("Add a sticker");
        compose.add(stickers, BorderLayout.WEST);
        compose.add(draft);
        compose.add(send, BorderLayout.EAST);
        compose.add(label("Start with @name to send privately", SMALL, MUTED), BorderLayout.SOUTH);
        root.add(compose, BorderLayout.SOUTH);
        setContentPane(root);
        revalidate();
        repaint();
        ready();

    }

    private void showStickers() {
        if (!draft.isEditable()) return;
        JPopupMenu tray = new JPopupMenu();
        tray.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 4));
        tray.setBackground(Details.CREAM);
        tray.setBorder(BorderFactory.createLineBorder(LINE));
        for (Sticker sticker : Sticker.values()) {
            JButton choice = new JButton(sticker);
            choice.setPreferredSize(new Dimension(90, 90));
            choice.setBorder(null);
            choice.setContentAreaFilled(false);
            choice.setToolTipText(sticker.name().toLowerCase());
            choice.addActionListener(e -> {
                tray.setVisible(false);
                draft.setText((draft.getText().strip() + " " + sticker.text).strip());
                draft.requestFocusInWindow();
            });
            tray.add(choice);
        }
        tray.show(draft, -52, -tray.getPreferredSize().height - 6);
    }

    private void ready() {
        pending = null;
        draft.setEditable(true);
        send.setEnabled(true);
        draft.requestFocusInWindow();
    }

    static JSONObject createMessage(String text, String user) {
        String body = text.strip();
        StringBuilder tags = new StringBuilder();
        while (body.startsWith("@")) {
            String[] parts = body.split("\\s+", 2);
            if (!tags.isEmpty()) tags.append(' ');
            tags.append(parts[0]);
            body = parts.length == 2 ? parts[1] : "";
        }
        return new JSONObject().put("header", tags.isEmpty() ? "@all" : tags.toString())
            .put("message", body).put("sender", user).put("timestamp", LocalTime.now().format(CLOCK));
    }

    private void send() {
        if (!joined || pending != null || draft.getText().isBlank()) return;
        JSONObject packet = createMessage(draft.getText(), name.getText());
        if (packet.getString("message").isEmpty()) {
            notice("Add a message after the recipient.");
            return;
        }
        pending = packet;
        draft.setEditable(false);
        send.setEnabled(false);
        session.send("SEND " + packet);
    }

    void receive(ReaderThread source, String line) {
        if (session != source) return;
        if (!joined) {
            if ("200 OK".equals(line)) room();
            else login("409 NAME TAKEN".equals(line) ? "That name is already in use." : "Couldn’t join. Check the server and try again.");
        } else if (line == null) {
            joined = false;
            send.setEnabled(false);
            draft.setEditable(false);
            notice("Disconnected. Choose Leave to sign in again.");
        } else if (line.startsWith("{")) {
            try {
                display(new JSONObject(line), false);
            } catch (JSONException e) {
                notice("Couldn’t read an incoming message.");
            }
        } else if (pending != null) {
            if (line.equals("200 SENT")) {
                display(pending, true);
                draft.setText("");
            } else {
                notice(line.startsWith("404") ? "Recipient offline. Check the name and try again." : "Delivery incomplete. Check the recipients.");
            }
            ready();
        }
    }

    private void display(JSONObject packet, boolean mine) {
        String header = packet.optString("header");
        String who = mine ? "You" : packet.getString("sender");
        if (!header.isBlank() && !header.equals("@all")) who += mine ? "  →  " + header : "  ·  Private";
        history.message(who + "   ·   " + packet.optString("timestamp"), packet.getString("message"), mine);
    }

    private void notice(String text) {
        history.notice(text);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ChatScreen(args));
    }
}
