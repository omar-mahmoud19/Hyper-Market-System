package Main;
// GUI imports
import GUI.UnifiedLoginFrame;
import javax.swing.*;

public class Main {
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException | UnsupportedLookAndFeelException e) {
            System.err.println("Error setting Look and Feel: " + e.getMessage());
        }

        SwingUtilities.invokeLater(() -> {
            try {
                System.out.println("========================================");
                System.out.println("  Hyper Market Management System");
                System.out.println("  Starting Application...");
                System.out.println("========================================");
                UnifiedLoginFrame loginFrame = new UnifiedLoginFrame();
                loginFrame.setVisible(true);
                
                System.out.println(" Application started successfully !");
                System.out.println("========================================\n");
                
            } catch (Exception e) {
                System.err.println(" Error starting application:");
                
                JOptionPane.showMessageDialog(null,
                    "Error starting application:\n" + e.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
                
                System.exit(1);
            }
        });
    }

}