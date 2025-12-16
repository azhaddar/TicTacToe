import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SettingsPanel extends JPanel {

    // Colors
    private final Color BG_MAIN = new Color(240, 242, 245);
    private final Color BG_CARD = Color.WHITE;
    private final Color TEXT_TITLE = new Color(30, 41, 59);
    private final Color TEXT_DESC = new Color(100, 116, 139);
    private final Color TOGGLE_ON = new Color(20, 184, 166);
    private final Color TOGGLE_OFF = new Color(203, 213, 225);
    private final Color DIVIDER_COLOR = new Color(241, 245, 249);

    // Icons
    private final String ICON_MODE = "🎮";
    private final String ICON_GRID = "▦";
    private final String ICON_BRAIN = "🤖"; // Icon for Difficulty
    private final String ICON_TIMER = "⏱";
    private final String ICON_BOARD = "📄";
    private final String ICON_PLAYER = "👤";
    private final String ICON_RESET = "🔄";

    // Components
    private ModernToggleSwitch gamemodeToggle; 
    private JComboBox<String> difficultyBox; // NEW
    private JComboBox<String> boardSizeBox;
    private ModernToggleSwitch timerToggle;
    private ModernToggleSwitch boardInfoToggle;
    private ModernToggleSwitch playerCounterToggle;

    public SettingsPanel(TicTacToeMain mainFrame) {
        setLayout(new GridBagLayout());
        setBackground(BG_MAIN);

        JPanel contentCard = new JPanel();
        contentCard.setLayout(new BoxLayout(contentCard, BoxLayout.Y_AXIS));
        contentCard.setBackground(BG_CARD);
        contentCard.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Title
        JLabel mainTitle = new JLabel("Settings");
        mainTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        mainTitle.setForeground(TEXT_TITLE);
        mainTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentCard.add(mainTitle);
        contentCard.add(Box.createRigidArea(new Dimension(0, 20)));

        // --- SECTION 1: Game Options ---
        addHeader(contentCard, "Game Configuration");
        
        // Gamemode
        gamemodeToggle = new ModernToggleSwitch();
        gamemodeToggle.setSelected(false); // Default Singleplayer
        gamemodeToggle.addActionListener(e -> toggleDifficultyVisibility()); // Listener to hide/show difficulty
        contentCard.add(createSettingRow(ICON_MODE, "Multiplayer Mode", "OFF: vs Bot, ON: vs Human", gamemodeToggle));
        contentCard.add(createDivider());

        // Bot Difficulty (NEW)
        String[] difficulties = {"Easy (Random)", "Medium (Aggressive)", "Hard (Smart)"};
        difficultyBox = new JComboBox<>(difficulties);
        difficultyBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        difficultyBox.setBackground(BG_CARD);
        difficultyBox.setSelectedIndex(2); // Default to Hard
        difficultyBox.setFocusable(false);
        contentCard.add(createDropdownRow(ICON_BRAIN, "Bot Difficulty", "Adjust AI intelligence", difficultyBox));
        contentCard.add(createDivider());

        // Board Size
        String[] sizes = {"3x3 (Standard)", "4x4 (Connect 4)", "5x5 (Connect 4)", "6x6 (Connect 5)"};
        boardSizeBox = new JComboBox<>(sizes);
        boardSizeBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        boardSizeBox.setBackground(BG_CARD);
        boardSizeBox.setFocusable(false);
        contentCard.add(createDropdownRow(ICON_GRID, "Board Size", "Choose grid size & win rules", boardSizeBox));
        contentCard.add(Box.createRigidArea(new Dimension(0, 20)));

        // --- SECTION 2: Display Options ---
        addHeader(contentCard, "Match Info");

        timerToggle = new ModernToggleSwitch();
        timerToggle.setSelected(true);
        boardInfoToggle = new ModernToggleSwitch();
        boardInfoToggle.setSelected(true);
        playerCounterToggle = new ModernToggleSwitch();
        playerCounterToggle.setSelected(true);

        contentCard.add(createSettingRow(ICON_TIMER, "Match Timer", "Track match duration", timerToggle));
        contentCard.add(createDivider());
        contentCard.add(createSettingRow(ICON_BOARD, "Board Info", "Show spots taken", boardInfoToggle));
        contentCard.add(createDivider());
        contentCard.add(createSettingRow(ICON_PLAYER, "Player Counter", "Win/Loss count", playerCounterToggle));
        contentCard.add(Box.createRigidArea(new Dimension(0, 30)));

        // Reset Button
        JButton resetBtn = new JButton(ICON_RESET + " Reset to default");
        resetBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        resetBtn.setForeground(TEXT_TITLE);
        resetBtn.setBackground(BG_CARD);
        resetBtn.setFocusPainted(false);
        resetBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TOGGLE_OFF, 1),
                new EmptyBorder(10, 20, 10, 20)
        ));
        resetBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetBtn.addActionListener(e -> resetSettings());
        contentCard.add(resetBtn);

        // Back Button
        JButton backBtn = new JButton("← Back to Menu");
        backBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        backBtn.setForeground(TEXT_DESC);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> mainFrame.showScreen("MENU"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0;
        contentCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0,0,0, 15), 1),
                new EmptyBorder(30, 40, 30, 40)
        ));
        add(contentCard, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(20, 0, 0, 0);
        add(backBtn, gbc);
        
        // Initial check state
        toggleDifficultyVisibility();
    }

    // --- Public Getters ---
    public boolean isMultiplayer() { return gamemodeToggle.isSelected(); }
    
    public int getBotDifficulty() {
        // 0 = Easy, 1 = Medium, 2 = Hard
        return difficultyBox.getSelectedIndex();
    }
    
    public int getBoardSize() { 
        return boardSizeBox.getSelectedIndex() + 3; 
    }
    public boolean isTimerEnabled() { return timerToggle.isSelected(); }
    public boolean isBoardInfoEnabled() { return boardInfoToggle.isSelected(); }
    public boolean isPlayerCounterEnabled() { return playerCounterToggle.isSelected(); }

    // --- Helpers ---
    private void toggleDifficultyVisibility() {
        // If Multiplayer is ON, Difficulty should be disabled or look disabled
        boolean isSinglePlayer = !gamemodeToggle.isSelected();
        difficultyBox.setEnabled(isSinglePlayer);
    }

    private void addHeader(JPanel panel, String text) {
        JLabel header = new JLabel(text);
        header.setFont(new Font("SansSerif", Font.BOLD, 14));
        header.setForeground(TEXT_DESC);
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        headerPanel.setBackground(BG_CARD);
        headerPanel.add(header);
        panel.add(headerPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private JPanel createSettingRow(String iconUnicode, String titleText, String descText, ModernToggleSwitch toggle) {
        JPanel rowPanel = new JPanel(new BorderLayout(15, 0));
        rowPanel.setBackground(BG_CARD);
        rowPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel iconLabel = new JLabel(iconUnicode, SwingConstants.CENTER);
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 24));
        iconLabel.setForeground(TEXT_TITLE);
        iconLabel.setPreferredSize(new Dimension(40, 40));
        rowPanel.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setBackground(BG_CARD);
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_TITLE);
        JLabel desc = new JLabel(descText);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        desc.setForeground(TEXT_DESC);
        textPanel.add(title);
        textPanel.add(desc);
        rowPanel.add(textPanel, BorderLayout.CENTER);

        JPanel toggleContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toggleContainer.setBackground(BG_CARD);
        JLabel statusLabel = new JLabel("Off");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statusLabel.setForeground(TEXT_DESC);
        
        statusLabel.setText(toggle.isSelected() ? "On" : "Off");
        statusLabel.setForeground(toggle.isSelected() ? TOGGLE_ON : TEXT_DESC);

        toggle.addActionListener(e -> {
            boolean selected = toggle.isSelected();
            statusLabel.setText(selected ? "On" : "Off");
            statusLabel.setForeground(selected ? TOGGLE_ON : TEXT_DESC);
        });
        toggleContainer.add(toggle);
        toggleContainer.add(statusLabel);
        
        rowPanel.add(toggleContainer, BorderLayout.EAST);
        return rowPanel;
    }

    private JPanel createDropdownRow(String iconUnicode, String titleText, String descText, JComboBox<String> dropdown) {
        JPanel rowPanel = new JPanel(new BorderLayout(15, 0));
        rowPanel.setBackground(BG_CARD);
        rowPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel iconLabel = new JLabel(iconUnicode, SwingConstants.CENTER);
        iconLabel.setFont(new Font("SansSerif", Font.PLAIN, 24));
        iconLabel.setForeground(TEXT_TITLE);
        iconLabel.setPreferredSize(new Dimension(40, 40));
        rowPanel.add(iconLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setBackground(BG_CARD);
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(TEXT_TITLE);
        JLabel desc = new JLabel(descText);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        desc.setForeground(TEXT_DESC);
        textPanel.add(title);
        textPanel.add(desc);
        rowPanel.add(textPanel, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(BG_CARD);
        rightPanel.add(dropdown);
        rowPanel.add(rightPanel, BorderLayout.EAST);

        return rowPanel;
    }

    private JSeparator createDivider() {
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(DIVIDER_COLOR);
        sep.setBackground(DIVIDER_COLOR);
        return sep;
    }
    
    private void resetSettings() {
        gamemodeToggle.setSelected(false);
        difficultyBox.setSelectedIndex(2); // Hard
        boardSizeBox.setSelectedIndex(0);
        timerToggle.setSelected(true);
        boardInfoToggle.setSelected(true);
        playerCounterToggle.setSelected(true);
        toggleDifficultyVisibility();
        JOptionPane.showMessageDialog(this, "Settings reset to default.");
    }

    private class ModernToggleSwitch extends JToggleButton {
        private final int width = 50;
        private final int height = 28;
        private final int margin = 3;
        private final int thumbSize = height - (margin * 2);

        public ModernToggleSwitch() {
            super();
            setPreferredSize(new Dimension(width, height));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        public void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color trackColor = isSelected() ? TOGGLE_ON : TOGGLE_OFF;
            g2.setColor(trackColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, width, height, height, height));
            int thumbX = isSelected() ? (width - thumbSize - margin) : margin;
            g2.setColor(Color.WHITE);
            g2.fillOval(thumbX, margin, thumbSize, thumbSize);
        }
    }
}