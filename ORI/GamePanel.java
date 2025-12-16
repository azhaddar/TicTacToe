import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class GamePanel extends JPanel {
    private TicTacToeMain mainFrame; 
    
    // --- State Variables ---
    private String[] board; 
    private int boardSize = 3; 
    private int winCondition = 3; 
    private boolean isMultiplayer = false;
    private int botDifficulty = 2; 
    
    private boolean isPlayerTurn = true; 
    private int timerSeconds = 0;
    private boolean gameActive = true;
    private int player1Wins = 0;
    private int player2Wins = 0; 

    // --- UI Components ---
    private JLabel turnLabel, timerLabel, spotsLabel, p1WinsLabel, p2WinsLabel;
    private JPanel gridPanel;
    private List<JButton> gridButtons;
    private Timer gameTimer, botDelayTimer;

    // --- Colors ---
    private final Color BG_GRAY_100 = new Color(243, 244, 246);
    private final Color BG_WHITE = Color.WHITE;
    private final Color TEXT_GRAY_700 = new Color(55, 65, 81);
    private final Color TEXT_GRAY_600 = new Color(75, 85, 99);
    
    // UPDATED COLORS: Standard Red and Blue
    private final Color COLOR_X = Color.RED;
    private final Color COLOR_O = Color.BLUE;
    
    private final Color GRAY_300 = new Color(209, 213, 219);

    private final String ICON_CLOCK = "⏱"; 
    private final String ICON_SQUARE = "▣"; 
    private final String ICON_USER = "👤"; 
    private final String ICON_BOT = "🤖";

    public GamePanel(TicTacToeMain mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        setBackground(BG_GRAY_100);
        
        initGameLogic();

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0,0,0, 20), 1),
            new EmptyBorder(20, 30, 20, 30)
        ));

        // 1. Back Button (Left Aligned)
        JPanel backButtonContainer = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backButtonContainer.setBackground(BG_WHITE);
        backButtonContainer.setMaximumSize(new Dimension(Short.MAX_VALUE, 30));
        
        JButton backBtn = new JButton("← Back to Menu");
        backBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        backBtn.setBorderPainted(false);
        backBtn.setContentAreaFilled(false);
        backBtn.setForeground(TEXT_GRAY_600);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> mainFrame.showScreen("MENU"));
        
        backButtonContainer.add(backBtn);
        card.add(backButtonContainer);
        card.add(Box.createRigidArea(new Dimension(0, 5)));

        // 2. Stats Header
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(new BoxLayout(statsPanel, BoxLayout.Y_AXIS));
        statsPanel.setBackground(BG_GRAY_100);
        statsPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        statsPanel.setMaximumSize(new Dimension(400, 90));
        statsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        turnLabel = new JLabel("X's Turn", SwingConstants.CENTER);
        turnLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        turnLabel.setForeground(TEXT_GRAY_700);
        turnLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsPanel.add(turnLabel);
        statsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JPanel iconsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        iconsRow.setBackground(BG_GRAY_100);
        
        timerLabel = createStatLabel(ICON_CLOCK, "0");
        spotsLabel = createStatLabel(ICON_SQUARE, "0");
        p1WinsLabel = createStatLabel(ICON_USER, "0");
        p2WinsLabel = createStatLabel(ICON_BOT, "0");
        
        iconsRow.add(timerLabel);
        iconsRow.add(spotsLabel);
        iconsRow.add(p1WinsLabel);
        iconsRow.add(p2WinsLabel);
        statsPanel.add(iconsRow);
        card.add(statsPanel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));

        // 3. Game Grid
        gridPanel = new JPanel();
        gridPanel.setBackground(BG_WHITE);
        gridPanel.setMaximumSize(new Dimension(350, 350));
        gridPanel.setPreferredSize(new Dimension(350, 350));
        card.add(gridPanel);
        card.add(Box.createRigidArea(new Dimension(0, 15)));

        // 4. Reset Button (Center Aligned)
        JPanel resetContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        resetContainer.setBackground(BG_WHITE);
        resetContainer.setMaximumSize(new Dimension(Short.MAX_VALUE, 50));

        JButton resetBtn = new JButton("Reset Game");
        resetBtn.setFont(new Font("SansSerif", Font.BOLD, 15));
        resetBtn.setForeground(TEXT_GRAY_700);
        resetBtn.setFocusPainted(false);
        resetBtn.setPreferredSize(new Dimension(350, 40)); 
        resetBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resetBtn.addActionListener(e -> resetGame());
        
        resetContainer.add(resetBtn);
        card.add(resetContainer);

        add(card);

        // Timer
        gameTimer = new Timer(1000, (ActionEvent e) -> {
            boolean boardHasMoves = false;
            for(String s : board) if(s != null) boardHasMoves = true;
            if (gameActive && boardHasMoves && isVisible()) {
                timerSeconds++;
                updateStatsUI();
            }
        });
        gameTimer.start();
        
        // Initial Board Build
        buildGrid();
    }
    
    // --- Logic & Building ---
    private void initGameLogic() {
        SettingsPanel settings = mainFrame.getSettingsPanel();
        if (settings != null) {
            boardSize = settings.getBoardSize();
            isMultiplayer = settings.isMultiplayer();
            botDifficulty = settings.getBotDifficulty(); 
            
            if (boardSize == 3) winCondition = 3;
            else if (boardSize == 6) winCondition = 5;
            else winCondition = 4; 
        }
        board = new String[boardSize * boardSize];
        Arrays.fill(board, null);
    }

    private void buildGrid() {
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(boardSize, boardSize, 5, 5));
        gridButtons = new ArrayList<>();

        int fontSize = (boardSize > 4) ? 24 : 40; 

        for (int i = 0; i < board.length; i++) {
            JButton btn = new JButton("");
            btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
            btn.setFocusPainted(false);
            btn.setBackground(BG_WHITE);
            btn.setBorder(BorderFactory.createLineBorder(GRAY_300, 1));
            final int index = i;
            btn.addActionListener(e -> handleClick(index));
            gridButtons.add(btn);
            gridPanel.add(btn);
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    public void refreshSettings() {
        initGameLogic();
        buildGrid();
        resetGame();
    }

    private void handleClick(int index) {
        if (!gameActive || board[index] != null) return;
        
        if (isMultiplayer) {
            board[index] = isPlayerTurn ? "X" : "O";
            updateBoardUI();
            checkGameState();
            if (gameActive) {
                isPlayerTurn = !isPlayerTurn; 
                updateStatsUI();
            }
            return;
        }

        if (!isPlayerTurn) return; 
        
        board[index] = "X";
        updateBoardUI();
        if (checkGameState()) return;

        isPlayerTurn = false;
        updateStatsUI();

        botDelayTimer = new Timer(500, (ActionEvent e) -> {
            Integer botMove = getBotMove();
            if (botMove != null) {
                board[botMove] = "O";
                updateBoardUI();
                if (checkGameState()) { ((Timer)e.getSource()).stop(); return; }
            }
            isPlayerTurn = true;
            updateStatsUI();
            ((Timer)e.getSource()).stop();
        });
        botDelayTimer.setRepeats(false);
        botDelayTimer.start();
    }

    private boolean checkGameState() {
        String winner = checkWinnerGeneric();
        if (winner != null) {
            handleGameEnd(winner);
            return true;
        }
        if (Arrays.stream(board).noneMatch(x -> x == null)) {
            handleGameEnd("Draw");
            return true;
        }
        return false;
    }

    private String checkWinnerGeneric() {
        int[][] directions = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                String player = board[row * boardSize + col];
                if (player == null) continue;

                for (int[] dir : directions) {
                    int dr = dir[0], dc = dir[1];
                    int count = 1;
                    
                    for (int k = 1; k < winCondition; k++) {
                        int r = row + dr * k;
                        int c = col + dc * k;
                        
                        if (r < 0 || r >= boardSize || c < 0 || c >= boardSize) break;
                        
                        String next = board[r * boardSize + c];
                        if (player.equals(next)) {
                            count++;
                        } else {
                            break;
                        }
                    }
                    if (count == winCondition) return player;
                }
            }
        }
        return null;
    }

    private Integer getBotMove() {
        List<Integer> available = new ArrayList<>();
        for (int i = 0; i < board.length; i++) if (board[i] == null) available.add(i);
        if (available.isEmpty()) return null;

        if (botDifficulty == 0) {
            return available.get(new Random().nextInt(available.size()));
        }

        for (int i : available) {
            board[i] = "O";
            if ("O".equals(checkWinnerGeneric())) { board[i] = null; return i; }
            board[i] = null;
        }
        if (botDifficulty == 1) {
            return available.get(new Random().nextInt(available.size()));
        }

        for (int i : available) {
            board[i] = "X";
            if ("X".equals(checkWinnerGeneric())) { board[i] = null; return i; }
            board[i] = null;
        }
        
        int center = (boardSize * boardSize) / 2;
        if (board[center] == null) return center;

        return available.get(new Random().nextInt(available.size()));
    }

    private void updateBoardUI() {
        for (int i = 0; i < board.length; i++) {
            JButton btn = gridButtons.get(i);
            if (board[i] != null) {
                btn.setText(board[i]);
                // --- COLOR CHANGE HERE ---
                if (board[i].equals("X")) btn.setForeground(COLOR_X); 
                else btn.setForeground(COLOR_O);
            } else {
                btn.setText("");
            }
            btn.setEnabled(gameActive && board[i] == null);
        }
    }

    private void updateStatsUI() {
        SettingsPanel settings = mainFrame.getSettingsPanel();
        
        if (isMultiplayer) {
            turnLabel.setText(isPlayerTurn ? "Player 1 (X)" : "Player 2 (O)");
            p1WinsLabel.setText(ICON_USER + " P1: " + player1Wins);
            p2WinsLabel.setText(ICON_USER + " P2: " + player2Wins);
        } else {
            turnLabel.setText(isPlayerTurn ? "Your Turn" : "Bot's Turn");
            p1WinsLabel.setText(ICON_USER + " " + player1Wins);
            p2WinsLabel.setText(ICON_BOT + " " + player2Wins);
        }

        if (settings != null) {
            timerLabel.setVisible(settings.isTimerEnabled());
            spotsLabel.setVisible(settings.isBoardInfoEnabled());
            p1WinsLabel.setVisible(settings.isPlayerCounterEnabled());
            p2WinsLabel.setVisible(settings.isPlayerCounterEnabled());
        }

        timerLabel.setText(ICON_CLOCK + " " + timerSeconds);
        long taken = Arrays.stream(board).filter(x -> x != null).count();
        spotsLabel.setText(ICON_SQUARE + " " + taken);
    }
    
    private JLabel createStatLabel(String icon, String value) {
        JLabel label = new JLabel(icon + " " + value);
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        label.setForeground(TEXT_GRAY_600);
        return label;
    }

    private void handleGameEnd(String result) {
        setGameActive(false);
        Timer alertTimer = new Timer(100, e -> {
            String msg = "";
            if (result.equals("Draw")) {
                msg = "It's a Draw!";
            } else if (isMultiplayer) {
                if (result.equals("X")) { player1Wins++; msg = "Player 1 Wins!"; }
                else { player2Wins++; msg = "Player 2 Wins!"; }
            } else {
                if (result.equals("X")) { player1Wins++; msg = "You Win!"; }
                else { player2Wins++; msg = "Bot Wins!"; }
            }
            JOptionPane.showMessageDialog(this, msg);
            updateStatsUI();
        });
        alertTimer.setRepeats(false);
        alertTimer.start();
    }

    private void setGameActive(boolean active) {
        this.gameActive = active;
        for (JButton btn : gridButtons) btn.setEnabled(active && btn.getText().isEmpty());
    }

    private void resetGame() {
        Arrays.fill(board, null);
        isPlayerTurn = true;
        timerSeconds = 0;
        setGameActive(true);
        updateBoardUI();
        updateStatsUI();
    }
}