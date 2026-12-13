import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class HudOverlay {

    public void render(Graphics2D g2d, int sun,
                       int wave, int totalWaves) {

        Graphics2D g = (Graphics2D) g2d.create();

        g.setColor(new Color(65, 45, 25));
        g.fillRoundRect(15, 15, 200, 55, 15, 15);

        drawSunIcon(g, 42, 42, 11);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString(String.valueOf(sun), 68, 50);

        g.setColor(new Color(65, 45, 25));
        g.fillRoundRect(
            GameConstants.SCREEN_WIDTH - 215,
            15, 200, 55, 15, 15
        );

        g.setColor(Color.WHITE);
        g.drawString(
            "Wave: " + wave + "/" + totalWaves,
            GameConstants.SCREEN_WIDTH - 195,
            50
        );

        g.dispose();
    }

    public static void drawSunIcon(Graphics2D g2d,
                                   int x, int y, int radius) {

        Graphics2D g = (Graphics2D) g2d.create();

        g.setRenderingHint(
            java.awt.RenderingHints.KEY_ANTIALIASING,
            java.awt.RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(new Color(245, 180, 30));

        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * i / 4;

            int x1 = x + (int)(Math.cos(angle) * (radius + 3));
            int y1 = y + (int)(Math.sin(angle) * (radius + 3));

            int x2 = x + (int)(Math.cos(angle) * (radius + 7));
            int y2 = y + (int)(Math.sin(angle) * (radius + 7));

            g.drawLine(x1, y1, x2, y2);
        }

        g.fillOval(x - radius, y - radius,
                   radius * 2, radius * 2);

        g.setColor(new Color(255, 220, 55));
        g.fillOval(x - radius + 2, y - radius + 2,
                   radius * 2 - 4, radius * 2 - 4);

        g.dispose();
    }
}
