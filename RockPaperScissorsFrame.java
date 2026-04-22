import javax.swing.*;
import java.awt.*;
import java.util.Random;

/**
 * RockPaperScissorsFrame - GUI for the Rock Paper Scissors game.
 */
public class RockPaperScissorsFrame extends JFrame {

    // Player move counts - used by inner strategy classes
    private int rockCount     = 0;
    private int paperCount    = 0;
    private int scissorsCount = 0;
    private String lastPlayerMove = "";

    // Stats
    private int playerWins   = 0;
    private int computerWins = 0;
    private int ties         = 0;

    // GUI components
    private JTextField playerWinsField;
    private JTextField computerWinsField;
    private JTextField tiesField;
    private JTextArea  resultsArea;

    // Strategy instances
    private Strategy cheat    = new Cheat();
    private Strategy random2  = new RandomStrategy();
    private Strategy least    = new LeastUsed();
    private Strategy most     = new MostUsed();
    private Strategy last     = new LastUsed();

    private Random random = new Random();

    /**
     * Constructor - builds the GUI.
     */
    public RockPaperScissorsFrame() {
        setTitle("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Size to 3/4 screen and center
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension screen = toolkit.getScreenSize();
        int w = (int)(screen.width  * 0.75);
        int h = (int)(screen.height * 0.75);
        setSize(w, h);
        setLocation((screen.width - w) / 2, (screen.height - h) / 2);

        // Button panel (NORTH)
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Make Your Choice"));

        JButton rockBtn     = new JButton("Rock");
        JButton paperBtn    = new JButton("Paper");
        JButton scissorsBtn = new JButton("Scissors");
        JButton quitBtn     = new JButton("Quit");

        // Load images if present
        loadIcon(rockBtn,     "rock.png");
        loadIcon(paperBtn,    "paper.png");
        loadIcon(scissorsBtn, "scissors.png");
        loadIcon(quitBtn,     "quit.png");

        // Single action listener using lambda - ae determines which button
        rockBtn.addActionListener(ae     -> playGame("R"));
        paperBtn.addActionListener(ae    -> playGame("P"));
        scissorsBtn.addActionListener(ae -> playGame("S"));
        quitBtn.addActionListener(ae     -> System.exit(0));

        buttonPanel.add(rockBtn);
        buttonPanel.add(paperBtn);
        buttonPanel.add(scissorsBtn);
        buttonPanel.add(quitBtn);
        add(buttonPanel, BorderLayout.NORTH);

        // Results panel (CENTER)
        resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("SansSerif", Font.PLAIN, 14));
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Game Results"));
        add(scrollPane, BorderLayout.CENTER);

        // Stats panel (SOUTH)
        JPanel statsPanel = new JPanel();
        statsPanel.setBorder(BorderFactory.createTitledBorder("Stats"));

        playerWinsField   = new JTextField("0", 5);
        computerWinsField = new JTextField("0", 5);
        tiesField         = new JTextField("0", 5);
        playerWinsField.setEditable(false);
        computerWinsField.setEditable(false);
        tiesField.setEditable(false);

        statsPanel.add(new JLabel("Player Wins:"));
        statsPanel.add(playerWinsField);
        statsPanel.add(new JLabel("Computer Wins:"));
        statsPanel.add(computerWinsField);
        statsPanel.add(new JLabel("Ties:"));
        statsPanel.add(tiesField);
        add(statsPanel, BorderLayout.SOUTH);
    }

    /**
     * Loads an ImageIcon onto a button if the image file exists in src/.
     */
    private void loadIcon(JButton btn, String filename) {
        java.net.URL url = getClass().getResource("/" + filename);
        if (url != null) {
            Image img = new ImageIcon(url).getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
            btn.setIcon(new ImageIcon(img));
            btn.setVerticalTextPosition(SwingConstants.BOTTOM);
            btn.setHorizontalTextPosition(SwingConstants.CENTER);
        }
    }

    /**
     * Plays one round given the player's move.
     */
    private void playGame(String playerMove) {
        // Update move counts
        if (playerMove.equals("R")) rockCount++;
        else if (playerMove.equals("P")) paperCount++;
        else scissorsCount++;

        // Pick strategy by probability 1-100
        int prob = random.nextInt(100) + 1;
        String computerMove;
        String strategyName;

        if (prob <= 10) {
            computerMove = cheat.getMove(playerMove);
            strategyName = "Cheat";
        } else if (prob <= 30) {
            computerMove = least.getMove(playerMove);
            strategyName = "Least Used";
        } else if (prob <= 50) {
            computerMove = most.getMove(playerMove);
            strategyName = "Most Used";
        } else if (prob <= 70) {
            if (lastPlayerMove.isEmpty()) {
                computerMove = random2.getMove(playerMove);
                strategyName = "Random";
            } else {
                computerMove = last.getMove(playerMove);
                strategyName = "Last Used";
            }
        } else {
            computerMove = random2.getMove(playerMove);
            strategyName = "Random";
        }

        lastPlayerMove = playerMove;

        // Determine winner and build result string
        String result;
        if (playerMove.equals(computerMove)) {
            ties++;
            result = moveName(playerMove) + " ties " + moveName(computerMove) +
                    ". (Tie! Computer: " + strategyName + ")";
        } else if (beats(playerMove, computerMove)) {
            playerWins++;
            result = beatPhrase(playerMove, computerMove) +
                    " (Player wins! Computer: " + strategyName + ")";
        } else {
            computerWins++;
            result = beatPhrase(computerMove, playerMove) +
                    " (Computer wins! Computer: " + strategyName + ")";
        }

        resultsArea.append(result + "\n");
        resultsArea.setCaretPosition(resultsArea.getDocument().getLength());

        playerWinsField.setText(String.valueOf(playerWins));
        computerWinsField.setText(String.valueOf(computerWins));
        tiesField.setText(String.valueOf(ties));
    }

    /** Returns true if move a beats move b. */
    private boolean beats(String a, String b) {
        return (a.equals("R") && b.equals("S")) ||
                (a.equals("S") && b.equals("P")) ||
                (a.equals("P") && b.equals("R"));
    }

    /** Returns the descriptive beat phrase. */
    private String beatPhrase(String winner, String loser) {
        if (winner.equals("R") && loser.equals("S")) return "Rock breaks Scissors.";
        if (winner.equals("S") && loser.equals("P")) return "Scissors cuts Paper.";
        if (winner.equals("P") && loser.equals("R")) return "Paper covers Rock.";
        return moveName(winner) + " beats " + moveName(loser) + ".";
    }

    /** Returns the full name of a move code. */
    private String moveName(String move) {
        if (move.equals("R")) return "Rock";
        if (move.equals("P")) return "Paper";
        if (move.equals("S")) return "Scissors";
        return move;
    }

    // =========================================================
    // Inner Strategy Classes
    // =========================================================

    /**
     * LeastUsed - counters the symbol player has used least.
     * Inner class because it needs access to rockCount, paperCount, scissorsCount.
     */
    private class LeastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            String least;
            if (rockCount <= paperCount && rockCount <= scissorsCount) least = "R";
            else if (paperCount <= scissorsCount) least = "P";
            else least = "S";
            // beat the least used symbol
            return new Cheat().getMove(least);
        }
    }

    /**
     * MostUsed - counters the symbol player has used most.
     * Inner class because it needs access to rockCount, paperCount, scissorsCount.
     */
    private class MostUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            String most;
            if (rockCount >= paperCount && rockCount >= scissorsCount) most = "R";
            else if (paperCount >= scissorsCount) most = "P";
            else most = "S";
            // beat the most used symbol
            return new Cheat().getMove(most);
        }
    }

    /**
     * LastUsed - counters whatever the player played last round.
     * Inner class because it needs access to lastPlayerMove.
     */
    private class LastUsed implements Strategy {
        @Override
        public String getMove(String playerMove) {
            return new Cheat().getMove(lastPlayerMove);
        }
    }

    // =========================================================
    // Main
    // =========================================================

    /**
     * Entry point - launches on the Swing Event Dispatch Thread.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RockPaperScissorsFrame frame = new RockPaperScissorsFrame();
            frame.setVisible(true);
        });
    }
}