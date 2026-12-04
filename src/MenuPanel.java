import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Component;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MenuPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public MenuPanel(Runnable startGame,
                     Runnable loadGame,
                     Runnable exitGame) {

        setPreferredSize(new Dimension(
            GameConstants.SCREEN_WIDTH,
            GameConstants.SCREEN_HEIGHT
        ));

        setBackground(new Color(35, 65, 30));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Plants vs Zombies");
        title.setFont(new Font("Arial", Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalGlue());
        add(title);
        add(Box.createVerticalStrut(60));

        add(createButton("Start Game", startGame));
        add(Box.createVerticalStrut(15));

        add(createButton("Load Game", loadGame));
        add(Box.createVerticalStrut(15));

        add(createButton("Exit", exitGame));
        add(Box.createVerticalGlue());
    }

    private JButton createButton(String text, Runnable action) {
        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setMaximumSize(new Dimension(260, 55));
        button.setPreferredSize(new Dimension(260, 55));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);

        button.setEnabled(action != null);

        button.addActionListener(e -> {
            if (action != null) {
                action.run();
            }
        });

        return button;
    }
}
