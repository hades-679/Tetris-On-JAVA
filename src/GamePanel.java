import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.IntConsumer;

public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private static final int COLS = 10;
    private static final int ROWS = 20;
    private static final int CELL_SIZE = 30; // pixels

    private Timer timer;
    private int[][] board; // 0 = empty, >0 = color index

    // Current falling tetromino
    private Tetromino curPiece = null;
    private int curRotation = 0;
    private int curX = 3, curY = 0;
    private Tetromino nextPiece = null;
    // scoring and level
    private int score = 0;
    private int level = 0; // starting level 0
    private int totalLinesCleared = 0;
    private boolean gameOver = false; // game state flag for game over
    private static final int INITIAL_DELAY = 500; // ms
    private static final int MIN_DELAY = 100; // ms
    private static final int DELAY_STEP = 40; // ms per level
    private JButton restartButton; // restart button

    public GamePanel() {
        setPreferredSize(new Dimension((COLS + 4) * CELL_SIZE, ROWS * CELL_SIZE));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        board = new int[ROWS][COLS];

        // Timer fires every 500ms (will be adjusted by level later)
        timer = new Timer(500, this);

        // prepare pieces
        nextPiece = Tetromino.random();
        curPiece = null;

        //draw restart button
        setLayout(null);

        restartButton = new JButton("Restart");
        restartButton.setVisible(false);
        restartButton.setFocusable(false);

        int buttonWidth = 100;
        int buttonHeight = 30;
        int buttonX = (COLS + 4) * CELL_SIZE / 2 - buttonWidth / 2;
        int buttonY = ROWS * CELL_SIZE / 2 + 10;
        restartButton.setBounds(buttonX, buttonY, buttonWidth, buttonHeight);

        restartButton.addActionListener(e -> {
            startGame();
            restartButton.setVisible(false);
        });

        add(restartButton);

    }

    public void setGameOverListener(IntConsumer listener) {
        this.gameOverListener = listener;
    }

    private IntConsumer gameOverListener = null;

    public void startGame() {
        // clear board
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) board[r][c] = 0;
        }
        score = 0;
        level = 0;
        totalLinesCleared = 0;
        timer.setDelay(INITIAL_DELAY);
        gameOver = false;
        spawnPiece();
        timer.start();
        restartButton.setVisible(false);
    }

    private void spawnPiece() {
        curPiece = nextPiece;
        nextPiece = Tetromino.random();
        curRotation = 0;
        curX = 3; curY = -1; // start slightly above visible area
        if (collides(curX, curY, curRotation)) {
            gameOver = true;
            timer.stop(); // stop game loop
                if (gameOverListener != null) {
                    gameOverListener.accept(score);
                }
            restartButton.setVisible(true);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // draw fixed blocks
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                int v = board[r][c];
                if (v != 0) {
                    g.setColor(getColor(v));
                    g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        // draw current tetromino
        if (curPiece != null) {
            g.setColor(getColor(curPiece.getColorIndex()));
            int[][] shape = curPiece.getRotation(curRotation);
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    if (shape[r][c] == 1) {
                        int bx = curX + c;
                        int by = curY + r;
                        if (by >= 0) { // only draw visible part
                            g.fillRect(bx * CELL_SIZE, by * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                        }
                    }
                }
            }
        }

        // draw UI: score and level
        g.setColor(Color.WHITE);
        g.drawString("Score: " + score, COLS * CELL_SIZE + 20, 135);
        g.drawString("Level: " + level, COLS * CELL_SIZE + 20, 150);
        g.drawString("Lines: " + totalLinesCleared, COLS * CELL_SIZE + 20, 165);

        g.drawLine(COLS * CELL_SIZE + 1, 0, COLS * CELL_SIZE + 1, ROWS * CELL_SIZE);

        // draw next piece preview
        int previewX = COLS * CELL_SIZE + 20;
        int previewY = 20;
        g.drawString("Next:", previewX, previewY - 5);
        int pCell = CELL_SIZE / 2;
        g.setColor(Color.DARK_GRAY);
        g.drawRect(previewX - 5, previewY - 2, pCell * 4 + 10, pCell * 4 + 10);
        if (nextPiece != null) {
            g.setColor(getColor(nextPiece.getColorIndex()));
            int[][] shape = nextPiece.getRotation(0);
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    if (shape[r][c] == 1) {
                        int bx = previewX + c * pCell;
                        int by = previewY + r * pCell;
                        g.fillRect(bx, by, pCell, pCell);
                    }
                }
            }
        }

        // draw game over message
        if (gameOver) {
            g.setColor(Color.RED);
            g.fillRect(0, (ROWS * CELL_SIZE) / 2 - CELL_SIZE, (COLS + 4) * CELL_SIZE, CELL_SIZE * 2 + 20);
            g.setColor(Color.WHITE);
            g.drawString("GAME OVER", (COLS + 4) * CELL_SIZE / 2 - 35, ROWS * CELL_SIZE / 2);
            g.setColor(Color.WHITE);
        }
    }

    private Color getColor(int idx) {
        switch (idx) {
            case 1: return Color.CYAN;
            case 2: return Color.MAGENTA;
            case 3: return Color.ORANGE;
            case 4: return Color.GREEN;
            case 5: return Color.RED;
            case 6: return Color.BLUE;
            case 7: return Color.YELLOW;
            default: return Color.WHITE;
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver) return; // do nothing if game over

        // drop by one row
        if (!collides(curX, curY + 1, curRotation)) {
            curY++;
        } else {
            // lock into board
            placeCurrent();
            int lines = clearFullRows();
            if (lines > 0) addScore(lines);
            // spawn new piece
            spawnPiece();
        }
        repaint();
    }

    private boolean collides(int x, int y, int rotation) {
        if (curPiece == null) return false;
        int[][] shape = curPiece.getRotation(rotation);
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] == 0) continue;
                int bx = x + c;
                int by = y + r;
                if (bx < 0 || bx >= COLS) return true;
                if (by >= ROWS) return true;
                if (by >= 0 && board[by][bx] != 0) return true;
            }
        }
        return false;
    }

    private void placeCurrent() {
        if (curPiece == null) return;
        int[][] shape = curPiece.getRotation(curRotation);
        int color = curPiece.getColorIndex();
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (shape[r][c] == 1) {
                    int bx = curX + c;
                    int by = curY + r;
                    if (by >= 0 && by < ROWS && bx >= 0 && bx < COLS) {
                        board[by][bx] = color;
                    }
                }
            }
        }
    }

    private void addScore(int lines) {
        // Classic Tetris scoring base values
        int[] base = {0, 100, 300, 500, 800};
        if (lines < 0 || lines > 4) return;
        score += base[lines] * (level + 1);
        totalLinesCleared += lines;

        // update level: every 10 lines -> +1 level
        int newLevel = totalLinesCleared / 10;
        if (newLevel > level) {
            level = newLevel;
            int newDelay = Math.max(MIN_DELAY, INITIAL_DELAY - level * DELAY_STEP);
            timer.setDelay(newDelay);
        }
    }

    /**
     * Clear full rows and return how many rows were cleared (0..4)
     */
    private int clearFullRows() {
        int cleared = 0;
        for (int r = ROWS - 1; r >= 0; r--) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] == 0) { full = false; break; }
            }
            if (full) {
                cleared++;
                // move everything above down
                for (int rr = r; rr > 0; rr--) {
                    System.arraycopy(board[rr-1], 0, board[rr], 0, COLS);
                }
                // clear top row
                for (int c = 0; c < COLS; c++) board[0][c] = 0;
                r++; // recheck same row index after shift
            }
        }
        return cleared;
    }

    // KeyListener
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_LEFT) {
            if (!collides(curX - 1, curY, curRotation)) curX--;
        } else if (code == KeyEvent.VK_RIGHT) {
            if (!collides(curX + 1, curY, curRotation)) curX++;
        } else if (code == KeyEvent.VK_DOWN) {
            if (!collides(curX, curY + 1, curRotation)) curY++;
        } else if (code == KeyEvent.VK_UP) {
            int newRot = (curRotation + 1) % 4;
            // try simple wall kicks: offsets 0, -1, 1, -2, 2
            int[] kicks = {0, -1, 1, -2, 2};
            for (int k : kicks) {
                if (!collides(curX + k, curY, newRot)) {
                    curX += k;
                    curRotation = newRot;
                    break;
                }
            }
        } else if (code == KeyEvent.VK_R) {
            // debug: rotate
            int newRot2 = (curRotation + 1) % 4;
            int[] kicks2 = {0, -1, 1, -2, 2};
            for (int k : kicks2) {
                if (!collides(curX + k, curY, newRot2)) {
                    curX += k;
                    curRotation = newRot2;
                    break;
                }
            }
        } else if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_7) {
            // debug: spawn specific tetromino for testing
            int idx = code - KeyEvent.VK_1;
            Tetromino[] vals = Tetromino.values();
            if (idx >= 0 && idx < vals.length) {
                curPiece = vals[idx];
                curRotation = 0;
                curX = 3; curY = 0;
            }
        } else if (code == KeyEvent.VK_SPACE) {
            // hard drop: move down until collision
            while (!collides(curX, curY + 1, curRotation)) curY++;
            actionPerformed(null);
        
        } else if (code == KeyEvent.VK_N) {
            // new game / restart
            startGame();
        }
        repaint();
    }
    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}
