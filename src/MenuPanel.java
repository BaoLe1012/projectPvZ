import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

//import org.w3c.dom.events.MouseEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import java.awt.image.BufferedImage;
import java.awt.*;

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
        //add(title);
        add(Box.createVerticalStrut(110));

        add(createButton("Start Game",
        new Color(85, 165, 45),
        new Color(105,195,55), () -> {
            SoundManager.getInstance().playMusic("bgm.wav");
            if(startGame != null){
                startGame.run();
            }
        }));
        add(Box.createVerticalStrut(18));

        add(createButton("Load Game",
        new Color(145,95,45),
        new Color(175,115,55), () -> {
            SoundManager.getInstance().playMusic("bgm.wav");
            if(loadGame != null){
                loadGame.run();
            }
        } ));
        add(Box.createVerticalStrut(18));

        add(createButton("Exit",
        new Color(175, 60, 45),
        new Color(205, 75, 55), exitGame));
        add(Box.createVerticalGlue());
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(background != null){
            g.drawImage(background, 0 ,0, getWidth(), getHeight(), null );
        }
    }

   /* 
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
    */    
    private JButton createButton(String text, Color baseColor, Color hoverColor, Runnable action) {
        PvZButton button = new PvZButton(text, baseColor, hoverColor);

        button.setMaximumSize(new Dimension(260, 58));
        button.setPreferredSize(new Dimension(260, 58));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setEnabled(action != null);

        button.addActionListener(e -> {
            if (action != null) {
                action.run();
            }
        });

        return button;
    }

    private static class PvZButton extends JButton {
        private static final long serialVersionUID = 1L;
        private boolean hovered = false;
        private boolean pressed = false;
        private final Color baseColor;
        private final Color hoverColor;

        public PvZButton(String text, Color baseColor, Color hoverColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;

            setFont(new Font("Arial", Font.BOLD, 21));
            setForeground(new Color(255, 245, 210));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int offsetY = pressed ? 3 : 0;

            Color c1 = isEnabled() ? (hovered ? hoverColor.brighter() : baseColor.brighter()) : Color.GRAY;
            Color c2 = isEnabled() ? (hovered ? hoverColor.darker() : baseColor.darker()) : Color.DARK_GRAY;

            // Đổ bóng 3D phía dưới nút
            if (!pressed) {
                g2.setColor(new Color(25, 15, 5, 180));
                g2.fillRoundRect(4, 6, w - 8, h - 6, 22, 22);
            }

            // Thân nút chuyển sắc Gradient
            GradientPaint gp = new GradientPaint(0, offsetY, c1, 0, h - 4 + offsetY, c2);
            g2.setPaint(gp);
            g2.fillRoundRect(4, offsetY, w - 8, h - 6, 22, 22);

            // Viền ngoài nâu sẫm
            g2.setStroke(new BasicStroke(3f));
            g2.setColor(new Color(55, 30, 10));
            g2.drawRoundRect(4, offsetY, w - 8, h - 6, 22, 22);

            // Viền sáng mảnh tạo độ nổi cạnh trong
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(new Color(255, 255, 255, 80));
            g2.drawRoundRect(6, offsetY + 2, w - 12, h - 10, 18, 18);

            // Vẽ chữ có đổ bóng đen
            FontMetrics fm = g2.getFontMetrics();
            int textX = (w - fm.stringWidth(getText())) / 2;
            int textY = (h - 6 - fm.getHeight()) / 2 + fm.getAscent() + offsetY;

            g2.setColor(new Color(30, 15, 5, 210));
            g2.drawString(getText(), textX + 2, textY + 2);

            g2.setColor(isEnabled() ? (hovered ? Color.WHITE : getForeground()) : Color.LIGHT_GRAY);
            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }


}
