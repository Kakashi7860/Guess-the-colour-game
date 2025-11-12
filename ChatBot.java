import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class ChatBotGUI extends JFrame {

    private static final String KNOWLEDGE_FILE = "BotKnowledge.txt";
    private static final String CHAT_HISTORY_FILE = "ChatMemory.txt";

    private static Map<String, String> botKnowledge = new HashMap<>();

    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton, trainButton;

    public ChatBotGUI() {
        setTitle("💬 JavaBot");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Chat display area
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        JScrollPane scrollPane = new JScrollPane(chatArea);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom panel for input and buttons
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputField = new JTextField();
        sendButton = new JButton("Send");
        trainButton = new JButton("Train Bot");

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        inputPanel.add(trainButton, BorderLayout.WEST);
        add(inputPanel, BorderLayout.SOUTH);

        // Load bot knowledge from file
        loadBotKnowledge();

        // Welcome message
        appendChat("🤖 JavaBot", "Hello! I'm JavaBot. Type 'bye' to exit or click Train to teach me something new.");

        // Send message on button click
        sendButton.addActionListener(e -> processUserMessage());
        trainButton.addActionListener(e -> trainBot());
        inputField.addActionListener(e -> processUserMessage());

        setVisible(true);
    }

    private void processUserMessage() {
        String userInput = inputField.getText().trim().toLowerCase();
        if (userInput.isEmpty()) return;

        appendChat("🧑 You", userInput);
        saveChat("You: " + userInput);

        if (userInput.equals("bye")) {
            appendChat("🤖 JavaBot", "Goodbye! Have a great day!");
            saveChat("Bot: Goodbye! Have a great day!");
            inputField.setEditable(false);
            sendButton.setEnabled(false);
            return;
        }

        String response = getBotResponse(userInput);
        appendChat("🤖 JavaBot", response);
        saveChat("Bot: " + response);

        inputField.setText("");
    }

    private void appendChat(String sender, String message) {
        chatArea.append(sender + ": " + message + "\n\n");
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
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
            appendChat("🤖 JavaBot", "⚠️ No existing knowledge base found. I’ll learn as we chat!");
        }
    }

    private void saveBotKnowledge(String keyword, String response) {
        try (FileWriter fw = new FileWriter(KNOWLEDGE_FILE, true)) {
            fw.write(keyword + "=" + response + "\n");
        } catch (IOException e) {
            appendChat("System", "❌ Error saving knowledge: " + e.getMessage());
        }
    }

    private String getBotResponse(String userInput) {
        for (String keyword : botKnowledge.keySet()) {
            if (userInput.contains(keyword)) {
                return botKnowledge.get(keyword);
            }
        }
        return "Hmm... I don't know how to respond to that. Try clicking 'Train Bot'!";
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

        appendChat("🤖 JavaBot", "✅ Thanks! I’ve learned something new about '" + keyword + "'.");
    }

    private void saveChat(String message) {
        try (FileWriter fw = new FileWriter(CHAT_HISTORY_FILE, true)) {
            fw.write(message + "\n");
        } catch (IOException e) {
            appendChat("System", "❌ Error saving chat: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatBotGUI::new);
    }
}
