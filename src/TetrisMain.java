import java.awt.BorderLayout;

public class TetrisMain {
    // in-memory high score for this run
    private static int highScore = 0;

    public static void main(String[] args) {
        // Ensure Swing components are created on Event Dispatch Thread
        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JFrame frame = new javax.swing.JFrame("Tetris");
            frame.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            frame.setLayout(new BorderLayout());

            // Start panel (shows title, high score and Start button)
            StartPanel startPanel = new StartPanel(highScore, null);
            startPanel.setStartAction(e -> showGame(frame, startPanel));
            frame.getContentPane().add(startPanel, BorderLayout.CENTER);

            frame.pack();
            frame.setLocationRelativeTo(null); // center on screen
            frame.setVisible(true);
        });
    }

    private static void showGame(javax.swing.JFrame frame, StartPanel startPanel) {
        GamePanel panel = new GamePanel();

        // when game over, update high score file and return to start screen
        panel.setGameOverListener(finalScore -> {
            if (finalScore > highScore) highScore = finalScore;
            int newHigh = highScore;
            javax.swing.SwingUtilities.invokeLater(() -> {
                startPanel.setHighScore(newHigh);
                frame.getContentPane().removeAll();
                frame.getContentPane().add(startPanel, BorderLayout.CENTER);
                frame.revalidate();
                frame.pack();
            });
        });

        frame.getContentPane().removeAll();
        frame.getContentPane().add(panel, BorderLayout.CENTER);
        frame.revalidate();
        frame.pack();
        panel.startGame();
        panel.requestFocusInWindow();
    }

    // high score is kept in memory for this session only
}
