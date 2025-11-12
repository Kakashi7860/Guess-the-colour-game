import java.io.*;
import java.util.*;

public class ChatBot {

    private static final String KNOWLEDGE_FILE = "BotKnowledge.txt";
    private static final String CHAT_HISTORY_FILE = "ChatMemory.txt";
    private static Map<String, String> botKnowledge = new HashMap<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        loadBotKnowledge();
        System.out.println("🤖 Hello! I'm JavaBot. Type 'bye' to exit.");
        System.out.println("Type 'train' to teach me something new!");

        while (true) {
            System.out.print("You: ");
            String userInput = sc.nextLine().trim().toLowerCase();

            if (userInput.equals("bye")) {
                System.out.println("🤖 JavaBot: Goodbye! Have a great day!");
                saveChat("You: " + userInput);
                saveChat("Bot: Goodbye! Have a great day!");
                break;
            }

            if (userInput.equals("train")) {
                trainBot(sc);
                continue;
            }

            String response = getBotResponse(userInput);
            System.out.println("🤖 JavaBot: " + response);

            saveChat("You: " + userInput);
            saveChat("Bot: " + response);
        }
        sc.close();
    }

    // Loads bot knowledge from file
    private static void loadBotKnowledge() {
        try (BufferedReader br = new BufferedReader(new FileReader(KNOWLEDGE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("=", 2);
                if (parts.length == 2) {
                    botKnowledge.put(parts[0].trim().toLowerCase(), parts[1].trim());
                }
            }
        } catch (IOException e) {
            System.out.println("⚠️ No existing knowledge base found. Starting fresh!");
        }
    }

    // Save new training data to knowledge file
    private static void saveBotKnowledge(String keyword, String response) {
        try (FileWriter fw = new FileWriter(KNOWLEDGE_FILE, true)) {
            fw.write(keyword + "=" + response + "\n");
        } catch (IOException e) {
            System.out.println("❌ Error saving knowledge: " + e.getMessage());
        }
    }

    // Get response based on keywords
    private static String getBotResponse(String userInput) {
        for (String keyword : botKnowledge.keySet()) {
            if (userInput.contains(keyword)) {
                return botKnowledge.get(keyword);
            }
        }
        return "Hmm... I don't know how to respond to that. Try training me!";
    }

    // Train the bot with new knowledge
    private static void trainBot(Scanner sc) {
        System.out.print("🧩 Enter a keyword I should recognize: ");
        String keyword = sc.nextLine().trim().toLowerCase();

        System.out.print("🧠 Enter my response for that: ");
        String response = sc.nextLine().trim();

        botKnowledge.put(keyword, response);
        saveBotKnowledge(keyword, response);

        System.out.println("✅ Thanks! I’ve learned something new.");
    }

    // Save chat history
    private static void saveChat(String message) {
        try (FileWriter fw = new FileWriter(CHAT_HISTORY_FILE, true)) {
            fw.write(message + "\n");
        } catch (IOException e) {
            System.out.println("❌ Error saving chat: " + e.getMessage());
        }
    }
}
