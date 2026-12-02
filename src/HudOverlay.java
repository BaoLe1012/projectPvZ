import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class HudOverlay {

    public void render(Graphics2D g2d, int sun,
                       int wave, int totalWaves) {

        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(new Color(65, 45, 25));
        g.fillRoundRect(15, 15, 200, 55, 15, 15);

        g.setColor(Color.YELLOW);
        g.fillOval(28, 28, 28, 28);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Sun: " + sun, 68, 50);

        g.setColor(new Color(65, 45, 25));
        g.fillRoundRect(
            GameConstant.SCREEN_WIDTH - 215,
            15, 200, 55, 15, 15
        );

        g.setColor(Color.WHITE);
        g.drawString(
            "Wave: " + wave + "/" + totalWaves,
            GameConstant.SCREEN_WIDTH - 195,
            50
        );

        g.dispose();
    }
}
