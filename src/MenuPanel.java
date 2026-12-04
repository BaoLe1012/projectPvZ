import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Component;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.image.BufferedImage;
import java.awt.*;
import javax.swing.*;

public class MenuPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private final BufferedImage background;

    public MenuPanel(Runnable startGame,
                     Runnable loadGame,
                     Runnable exitGame) {

        setPreferredSize(new Dimension(
            GameConstants.SCREEN_WIDTH,
            GameConstants.SCREEN_HEIGHT
        ));

        this.background= ResourceManager.getInstance().getImage("ui/menu_bg.png");
        SoundManager.getInstance().playMusic("menu_bgm.wav");

        setBackground(new Color(35, 65, 30));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Plants vs Zombies");
        title.setFont(new Font("Arial", Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalGlue());
        add(title);
        add(Box.createVerticalStrut(60));

        add(createButton("Start Game", () -> {
            SoundManager.getInstance().playMusic("bgm.wav");
            if(startGame != null){
                startGame.run();
            }
        }));
        add(Box.createVerticalStrut(15));

        add(createButton("Load Game", () -> {
            SoundManager.getInstance().playMusic("bgm.wav");
            if(loadGame != null){
                loadGame.run();
            }
        } ));
        add(Box.createVerticalStrut(15));

        add(createButton("Exit", exitGame));
        add(Box.createVerticalGlue());
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(background != null){
            g.drawImage(background, 0 ,0, getWidth(), getHeight(), null );
        }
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
