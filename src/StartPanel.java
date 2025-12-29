import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class StartPanel extends JPanel {
    private JLabel highLabel;
    private JButton startButton;

    public StartPanel(int highScore, ActionListener onStart) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.BLACK);
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("TETRIS");
        title.setForeground(Color.CYAN);
        title.setFont(new Font("Monospaced", Font.BOLD, 48));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        highLabel = new JLabel("High Score: " + highScore);
        highLabel.setForeground(Color.WHITE);
        highLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        highLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        startButton = new JButton("Start Game");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        if (onStart != null) startButton.addActionListener(onStart);

        add(Box.createVerticalGlue());
        add(title);
        add(Box.createVerticalStrut(20));
        add(highLabel);
        add(Box.createVerticalStrut(30));
        add(startButton);
        add(Box.createVerticalGlue());
    }

    public void setHighScore(int highScore) {
        highLabel.setText("High Score: " + highScore);
    }

    public void setStartAction(ActionListener onStart) {
        for (ActionListener al : startButton.getActionListeners()) startButton.removeActionListener(al);
        if (onStart != null) startButton.addActionListener(onStart);
    }
}
