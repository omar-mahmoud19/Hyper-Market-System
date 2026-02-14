package User;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class UserHistory {
    private final String filename = "src/data/history.txt";
    
    public UserHistory() {
    }
    
    public void addHistory(int userId, String username, String action, String details) {
        try {
            FileWriter fw = new FileWriter(filename, true);
            PrintWriter writer = new PrintWriter(fw);
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String timestamp = sdf.format(new Date());
            
            String record = userId + "|" + username + "|" + action + "|" + details + "|" + timestamp;
            writer.println(record);
            
            writer.close();
            fw.close();
        } catch (IOException e) {
            System.out.println("Error writing history: " + e.getMessage());
        }
    }
    
    public void showUserHistory(int userId) {
        System.out.println("\n========== User History ==========");
        File file = new File(filename);
        
        if (!file.exists()) {
            System.out.println("No history found.");
            return;
        }
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            boolean found = false;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    int id = Integer.parseInt(parts[0]);
                    if (id == userId) {
                        found = true;
                        System.out.println("\n[" + parts[4] + "]");
                        System.out.println("Action: " + parts[2]);
                        System.out.println("Details: " + parts[3]);
                        System.out.println("-----------------------------------");
                    }
                }
            }
            
            if (!found) {
                System.out.println("No history found for this user.");
            }
            
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading history: " + e.getMessage());
        }
        
        System.out.println("===================================");
    }
    
    public void showRecentHistory(int userId, int limit) {
        System.out.println("\n========== Recent History (Last " + limit + ") ==========");
        File file = new File(filename);
        
        if (!file.exists()) {
            System.out.println("No history found.");
            return;
        }
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            ArrayList<String> userRecords = new ArrayList<>();
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    int id = Integer.parseInt(parts[0]);
                    if (id == userId) {
                        userRecords.add(line);
                    }
                }
            }
            reader.close();
            
            if (userRecords.isEmpty()) {
                System.out.println("No history found for this user.");
            } else {
                int start = Math.max(0, userRecords.size() - limit);
                for (int i = userRecords.size() - 1; i >= start; i--) {
                    String[] parts = userRecords.get(i).split("\\|");
                    System.out.println("\n[" + parts[4] + "]");
                    System.out.println("Action: " + parts[2]);
                    System.out.println("Details: " + parts[3]);
                    System.out.println("-----------------------------------");
                }
            }
            
        } catch (IOException e) {
            System.out.println("Error reading history: " + e.getMessage());
        }
        
        System.out.println("======================================");
    }
    
    public ArrayList<String> getUserHistoryList(int userId) {
        ArrayList<String> history = new ArrayList<>();
        File file = new File(filename);
        
        if (!file.exists()) {
            return history;
        }
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    int id = Integer.parseInt(parts[0]);
                    if (id == userId) {
                        String record = "[" + parts[4] + "] " + parts[2] + ": " + parts[3];
                        history.add(record);
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("Error reading history: " + e.getMessage());
        }
        
        return history;
    }
}