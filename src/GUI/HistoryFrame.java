package GUI;
// User imports
import User.User;
import User.UserManager;
// GUI imports
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;

public class HistoryFrame extends JFrame {
    private final UserManager userManager;
    private final User currentUser;
    private JTextArea historyArea;

    public HistoryFrame(UserManager userManager) {
        this.userManager = userManager;
        this.currentUser = userManager.getCurrentUser();
        initComponents();
        loadHistory();
    }

    private void initComponents() {
        setTitle("My History");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main Panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBackground(new Color(240, 240, 240));

        // Title Panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(41, 128, 185));
        titlePanel.setPreferredSize(new Dimension(700, 70));
        JLabel titleLabel = new JLabel(" My History");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);

        // History Area
        historyArea = new JTextArea();
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        historyArea.setEditable(false);
        historyArea.setBackground(Color.WHITE);
        historyArea.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(240, 240, 240));
        buttonPanel.setPreferredSize(new Dimension(700, 70));

        JButton refreshButton = new JButton(" Refresh");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 14));
        refreshButton.setPreferredSize(new Dimension(140, 40));
        refreshButton.setBackground(new Color(52, 152, 219));
        refreshButton.setForeground(Color.BLACK);
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> loadHistory());

        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.BOLD, 14));
        closeButton.setPreferredSize(new Dimension(140, 40));
        closeButton.setBackground(new Color(231, 76, 60));
        closeButton.setForeground(Color.BLACK);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

private void loadHistory() {
    historyArea.setText("");
    String filename = "src/data/history.txt";
    File file = new File(filename);

    if (!file.exists()) {
        historyArea.setText(" No history available yet.\n\n");
        return;
    }

    try {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line;
        ArrayList<String> userRecords = new ArrayList<>();
        
        while ((line = reader.readLine()) != null) {
            String[] parts = line.split("\\|");
            if (parts.length == 5) {
                int recordUserId = Integer.parseInt(parts[0]);
                if (recordUserId == currentUser.getId()) {
                    userRecords.add(line);
                }
            }
        }
        reader.close();
        
        if (userRecords.isEmpty()) {
            historyArea.setText(" No history found for your account.\n\n");
            return;
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         ACTIVITY HISTORY\n");
        sb.append("========================================\n\n");
        
        for (String record : userRecords) {
            String[] parts = record.split("\\|");
            sb.append(" Date/Time: ").append(parts[4]).append("\n");  
            sb.append(" Action: ").append(parts[2]).append("\n");     
            sb.append(" Details: ").append(parts[3]).append("\n");    
            sb.append("----------------------------------------\n\n");
        }
        
        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(0);
        
    } catch (IOException e) {
        historyArea.setText(" Error reading history: " + e.getMessage());
    }
    
}

}

