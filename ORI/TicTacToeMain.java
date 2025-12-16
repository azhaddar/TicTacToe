import java.awt.*;
import javax.swing.*;

public class TicTacToeMain extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainPanel;

    // We store these so we can share data between them
    private SettingsPanel settingsPanel;
    private GamePanel gamePanel;
    private MenuPanel menuPanel;

    public TicTacToeMain() {
        setTitle("Tic Tac Toe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 750);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // 1. Create Settings Panel first
        settingsPanel = new SettingsPanel(this);

        // 2. Create Game Panel (it needs access to settingsPanel via 'this')
        gamePanel = new GamePanel(this);

        // 3. Create Menu Panel
        menuPanel = new MenuPanel(this);

        // Add them to the card layout
        mainPanel.add(menuPanel, "MENU");
        mainPanel.add(gamePanel, "GAME");
        mainPanel.add(settingsPanel, "SETTINGS");

        add(mainPanel);
        
        // Show Menu by default
        cardLayout.show(mainPanel, "MENU");
    }

    public void showScreen(String screenName) {
        // If switching to GAME, refresh it to apply new settings
        if (screenName.equals("GAME")) {
            gamePanel.refreshSettings();
        }
        cardLayout.show(mainPanel, screenName);
    }

    // This allows GamePanel to ask for the SettingsPanel
    public SettingsPanel getSettingsPanel() {
        return settingsPanel;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new TicTacToeMain().setVisible(true);
        });
    }
}