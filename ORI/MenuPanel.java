import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MenuPanel extends JPanel {
    private final Color BG_GRAY_100 = new Color(243, 244, 246);
    private final Color BG_WHITE = Color.WHITE;
    private final Color BLUE_500 = new Color(59, 130, 246);
    private final Color TEXT_GRAY_700 = new Color(55, 65, 81);

    public MenuPanel(TicTacToeMain mainFrame) {
        setLayout(new GridBagLayout()); 
        setBackground(BG_GRAY_100);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_WHITE);
        card.setBorder(new EmptyBorder(40, 40, 40, 40));
        
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0,0,0, 20), 1),
            new EmptyBorder(40, 40, 40, 40)
        ));

        JLabel title = new JLabel("Tic Tac Toe");
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(TEXT_GRAY_700);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton playBtn = createButton("Play Game", BLUE_500, TEXT_GRAY_700);
        playBtn.addActionListener(e -> mainFrame.showScreen("GAME"));

        JButton settingsBtn = createButton("Settings", Color.WHITE, TEXT_GRAY_700);
        settingsBtn.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 2));
        settingsBtn.addActionListener(e -> mainFrame.showScreen("SETTINGS"));

        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 40)));
        card.add(playBtn);
        card.add(Box.createRigidArea(new Dimension(0, 15)));
        card.add(settingsBtn);

        add(card);
    }

    private JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setMaximumSize(new Dimension(250, 50));
        btn.setPreferredSize(new Dimension(250, 50));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}