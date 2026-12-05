import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.io.File;
import java.util.List;
import javax.swing.ImageIcon;

public class LawnMower extends GameObject {
    private final int row;
    private boolean triggered = false;
    private final double speed;
    private final Image animatedSprite;
    private double animTime = 0.0;

    public LawnMower(int row) {
        super(
            GameConstants.GRID_OFFSET_X - GameConstants.CELL_WIDTH + 10,
            GameConstants.GRID_OFFSET_Y + row * GameConstants.CELL_HEIGHT + 15,
            GameConstants.CELL_WIDTH - 16,
            GameConstants.CELL_HEIGHT - 26
        );
        this.row = row;
        this.speed = GameConstants.LAWNMOWER_SPEED;
        this.animatedSprite = loadAnimatedImage("items/lawnmower.gif");
    }

    private Image loadAnimatedImage(String relativePath) {
        String fullPath = "resources/images/" + relativePath;
        File file = new File(fullPath);
        if (file.exists()) {
            return new ImageIcon(fullPath).getImage();
        }
        return ResourceManager.getInstance().getImage(relativePath);
    }

    public void activate() {
        if (!triggered && active) {
            triggered = true;
        }
    }

    @Override
    public void update(double deltaTime) {
        if (!active) {
            return;
        }
        animTime += deltaTime;
        if (triggered) {
            x += speed * deltaTime;
            if (x > GameConstants.SCREEN_WIDTH) {
                destroy();
            }
        }
    }

    public void checkCollisions(List<Zombie> zombies) {
        if (!active || zombies == null) {
            return;
        }

        Rectangle mowerBounds = getBounds();
        for (Zombie zombie : zombies) {
            if (zombie == null || !zombie.isActive() || zombie.getRow() != this.row) {
                continue;
            }

            if (!triggered && zombie.getX() <= this.x + this.width * 0.6) {
                activate();
            }

            if (triggered && mowerBounds.intersects(zombie.getBounds())) {
                zombie.takeDamage(zombie.getMaxHealth() + 9999);
            }
        }
    }

    public int getRow() {
        return row;
    }

    public boolean isTriggered() {
        return triggered;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    @Override
    public void render(Graphics2D g2d) {
        if (!active) {
            return;
        }

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Bóng đổ dưới gầm máy cắt cỏ
        g2d.setColor(new Color(0, 0, 0, 75));
        g2d.fillOval((int) x + 6, (int) y + height - 8, width - 12, 12);

        AffineTransform oldTransform = g2d.getTransform();

        // Rung nhẹ động cơ và bốc khói trắng phía sau khi máy cắt cỏ lao đi
        double vibrationY = 0;
        if (triggered) {
            vibrationY = Math.sin(animTime * 45.0) * 2.0;

            g2d.setColor(new Color(240, 240, 240, 140));
            int puffOffset = (int) ((animTime * 60) % 18);
            g2d.fillOval((int) x - 12 - puffOffset, (int) y + height / 2 - 6, 14, 14);
            g2d.fillOval((int) x - 22 - puffOffset, (int) y + height / 2 - 10, 10, 10);
        }

        if (animatedSprite != null) {
            g2d.drawImage(animatedSprite, (int) x, (int) (y + vibrationY), width, height, null);
        }

        g2d.setTransform(oldTransform);
    }
}