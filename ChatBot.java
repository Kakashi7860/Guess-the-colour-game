import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class ChatBotModernUI extends JFrame {

    private static final String KNOWLEDGE_FILE = "BotKnowledge.txt";
    private static final String CHAT_HISTORY_FILE = "ChatMemory.txt";

    private static Map<String, String> botKnowledge = new HashMap<>();
    private JPanel chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton sendButton, trainButton;

    public ChatBotModernUI() {
        setTitle("💬 JavaBot - Modern Chat");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(25, 25, 25));

        // Top title bar
        JLabel title = new JLabel("🤖 JavaBot", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // Chat area
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(25, 25, 25));

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(new Color(25, 25, 25));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom input panel
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBackground(new Color(35, 35, 35));
        inputPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        inputField.setForeground(Color.WHITE);
        inputField.setBackground(new Color(45, 45, 45));
        inputField.setCaretColor(Color.WHITE);
        inputField.setBorder(new RoundedBorder(10));

        sendButton = createButton("Send");
        trainButton = createButton("Train");

        inputPanel.add(trainButton, BorderLayout.WEST);
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        // Load bot memory
        loadBotKnowledge();

        // First message
        addMessage("🤖 JavaBot", "Hey there! I'm JavaBot. Type 'bye' to exit or click Train to teach me something new.", false);

        // Event Listeners
        sendButton.addActionListener(e -> handleUserMessage());
        inputField.addActionListener(e -> handleUserMessage());
        trainButton.addActionListener(e -> trainBot());

        setVisible(true);
    }

    // Modern rounded button
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new RoundedBorder(10));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(90, 150, 200));
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(70, 130, 180));
            }
        });
        return btn;
    }

    private void handleUserMessage() {
        String userInput = inputField.getText().trim().toLowerCase();
        if (userInput.isEmpty()) return;

        addMessage("🧑 You", userInput, true);
        saveChat("You: " + userInput);
        inputField.setText("");

        if (userInput.equals("bye")) {
            addMessage("🤖 JavaBot", "Goodbye! Have a great day!", false);
            saveChat("Bot: Goodbye! Have a great day!");
            inputField.setEditable(false);
            sendButton.setEnabled(false);
            trainButton.setEnabled(false);
            return;
        }

        String response = getBotResponse(userInput);
        addMessage("🤖 JavaBot", response, false);
        saveChat("Bot: " + response);
    }

    private void addMessage(String sender, String message, boolean isUser) {
        JPanel messageBubble = new JPanel();
        messageBubble.setLayout(new BoxLayout(messageBubble, BoxLayout.Y_AXIS));
        messageBubble.setBackground(new Color(25, 25, 25));

        JLabel nameLabel = new JLabel(sender);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        nameLabel.setForeground(isUser ? new Color(180, 180, 255) : new Color(255, 180, 180));
        messageBubble.add(nameLabel);

        JTextArea msgLabel = new JTextArea(message);
        msgLabel.setLineWrap(true);
        msgLabel.setWrapStyleWord(true);
        msgLabel.setEditable(false);
        msgLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        msgLabel.setBackground(isUser ? new Color(60, 60, 120) : new Color(50, 80, 50));
        msgLabel.setForeground(Color.WHITE);
        msgLabel.setBorder(new EmptyBorder(8, 10, 8, 10));
        msgLabel.setMaximumSize(new Dimension(400, Integer.MAX_VALUE));
        msgLabel.setBorder(new RoundedBorder(15));

        JPanel alignPanel = new JPanel();
        alignPanel.setLayout(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT));
        alignPanel.setBackground(new Color(25, 25, 25));
        alignPanel.add(msgLabel);

        chatPanel.add(messageBubble);
        chatPanel.add(alignPanel);
        chatPanel.add(Box.createVerticalStrut(10));
        chatPanel.revalidate();

        SwingUtilities.invokeLater(() ->
            scrollPane.getVerticalScrollBar().setValue(scrollPane.getVerticalScrollBar().getMaximum())
        );
    }

    private void loadBotKnowledge() {
        try (BufferedReader br = new BufferedReader(new FileReader(KNOWLEDGE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    botKnowledge.put(parts[0].trim().toLowerCase(), parts[1].trim());
                }
            }
        } catch (IOException e) {
            addMessage("🤖 JavaBot", "⚠️ I’m new here, but I’ll learn as we chat!", false);
        }
    }

    private void saveBotKnowledge(String keyword, String response) {
        try (FileWriter fw = new FileWriter(KNOWLEDGE_FILE, true)) {
            fw.write(keyword + "=" + response + "\n");
        } catch (IOException e) {
            addMessage("System", "❌ Error saving knowledge: " + e.getMessage(), false);
        }
    }

    private String getBotResponse(String userInput) {
        for (String keyword : botKnowledge.keySet()) {
            if (userInput.contains(keyword)) {
                return botKnowledge.get(keyword);
            }
        }
        return "Hmm... I don't know how to respond to that. Try clicking 'Train'.";
    }

    private void trainBot() {
        String keyword = JOptionPane.showInputDialog(this, "Enter a keyword I should recognize:");
        if (keyword == null || keyword.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keyword cannot be empty!");
            return;
        }

        String response = JOptionPane.showInputDialog(this, "Enter my response for '" + keyword + "':");
        if (response == null || response.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Response cannot be empty!");
            return;
        }

        botKnowledge.put(keyword.toLowerCase(), response);
        saveBotKnowledge(keyword.toLowerCase(), response);

        addMessage("🤖 JavaBot", "✅ Learned something new about '" + keyword + "'. Thanks!", false);
    }

    private void saveChat(String message) {
        try (FileWriter fw = new FileWriter(CHAT_HISTORY_FILE, true)) {
            fw.write(message + "\n");
        } catch (IOException e) {
            addMessage("System", "❌ Error saving chat: " + e.getMessage(), false);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatBotModernUI::new);
    }

    // Custom rounded border
    static class RoundedBorder extends AbstractBorder {
        private int radius;
        RoundedBorder(int radius) { this.radius = radius; }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(80, 80, 80));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(this.radius / 2, this.radius / 2, this.radius / 2, this.radius / 2);
        }
    }
}
