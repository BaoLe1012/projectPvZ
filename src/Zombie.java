import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.io.File;
import javax.swing.ImageIcon;

public abstract class Zombie extends GameObject implements Damageable {
    protected int health;
    protected int maxHealth;
    protected double speed;
    protected int damage;
    protected int row;

    // Trạng thái chiến đấu & hiệu ứng
    protected boolean eating = false;
    protected double attackCooldown = 1.0; // 1 giây cắn 1 lần
    protected double attackTimer = 0.0;

    protected boolean chilled = false;
    protected double chillTimer = 0.0;

    // Biến phục vụ Animation & Hiệu ứng hình ảnh
    protected Image animatedSprite;
    protected double animTime = 0.0;
    protected double hitFlashTimer = 0.0;

    public Zombie(double x, double y, int row, int maxHealth, double speed, int damage, String imagePath) {
        super(x, y, GameConstants.CELL_WIDTH - 6, GameConstants.CELL_HEIGHT - 4);
        this.row = row;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.speed = speed;
        this.damage = damage;
        this.animatedSprite = loadAnimatedImage(imagePath);
    }

    /**
     * Hỗ trợ tải ảnh động (.gif) hoặc ảnh tĩnh (.png) từ resources/images/
     */
    protected Image loadAnimatedImage(String relativePath) {
        String fullPath = "resources/images/" + relativePath;
        File file = new File(fullPath);
        if (file.exists()) {
            return new ImageIcon(fullPath).getImage();
        }
        return ResourceManager.getInstance().getImage(relativePath);
    }

    @Override
    public void update(double deltaTime) {
        if (!active || isDestroyed()) {
            return;
        }

        animTime += deltaTime;

        if (hitFlashTimer > 0) {
            hitFlashTimer -= deltaTime;
        }

        if (chilled) {
            chillTimer -= deltaTime;
            if (chillTimer <= 0) {
                chilled = false;
                chillTimer = 0;
            }
        }

        if (!eating) {
            double currentSpeed = chilled ? speed * 0.5 : speed;
            x -= currentSpeed * deltaTime;
        } else {
            attackTimer += deltaTime;
        }
    }

    public void attack(Damageable target, double deltaTime) {
        if (target == null || target.isDestroyed()) {
            eating = false;
            return;
        }
        eating = true;
        if (attackTimer >= attackCooldown) {
            target.takeDamage(damage);
            attackTimer = 0.0;
            if (target.isDestroyed()) {
                eating = false;
            }
        }
    }

    public void applyChill(double durationSeconds) {
        this.chilled = true;
        this.chillTimer = Math.max(this.chillTimer, durationSeconds);
    }

    @Override
    public void takeDamage(int damage) {
        if (!active || isDestroyed()) {
            return;
        }
        health -= damage;
        hitFlashTimer = 0.12; // Chớp sáng 0.12s khi trúng đạn
        if (health <= 0) {
            health = 0;
            destroy();
        }
    }

    @Override
    public boolean isDestroyed() {
        return health <= 0 || !active;
    }

    @Override
    public int getHealth() {
        return health;
    }

    @Override
    public int getMaxHealth() {
        return maxHealth;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public int getDamage() {
        return damage;
    }

    public boolean isEating() {
        return eating;
    }

    public void setEating(boolean eating) {
        this.eating = eating;
    }

    public boolean isChilled() {
        return chilled;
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

        // 1. Vẽ bóng đổ dưới chân Zombie cho có chiều sâu trên bãi cỏ
        g2d.setColor(new Color(0, 0, 0, 75));
        g2d.fillOval((int) x + 12, (int) y + height - 10, width - 24, 14);

        // 2. Tính toán góc nghiêng lắc lư khi bước đi hoặc chúi người khi cắn cây
        AffineTransform oldTransform = g2d.getTransform();
        double centerX = x + width / 2.0;
        double bottomY = y + height;

        double tiltAngle;
        double bobOffsetY = 0;
        if (eating) {
            // Chúi người tới trước theo nhịp cắn
            tiltAngle = -0.14 + Math.sin(animTime * 14.0) * 0.08;
        } else {
            // Lắc lư nhẹ theo nhịp bước chân
            double freq = chilled ? 3.5 : 7.0;
            tiltAngle = Math.sin(animTime * freq) * 0.05;
            bobOffsetY = Math.abs(Math.sin(animTime * freq)) * -3.0;
        }

        g2d.rotate(tiltAngle, centerX, bottomY);

        // 3. Vẽ hình Zombie (tự chạy animation nếu là file .gif)
        if (animatedSprite != null) {
            g2d.drawImage(animatedSprite, (int) x, (int) (y + bobOffsetY), width, height, null);
        }

        // 4. Hiệu ứng chớp sáng khi trúng đạn hoặc phủ băng khi bị làm chậm
        if (hitFlashTimer > 0) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            g2d.setColor(Color.WHITE);
            g2d.fillRoundRect((int) x + 8, (int) (y + bobOffsetY), width - 16, height, 16, 16);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        } else if (chilled) {
            g2d.setColor(new Color(90, 190, 255, 85));
            g2d.fillRoundRect((int) x + 8, (int) (y + bobOffsetY), width - 16, height, 16, 16);
        }

        g2d.setTransform(oldTransform);

        // 5. Thanh máu bo tròn hiện đại phía trên đầu
        int barWidth = width - 16;
        int barHeight = 6;
        int barX = (int) x + 8;
        int barY = (int) y - 10;

        g2d.setColor(new Color(30, 30, 30, 190));
        g2d.fillRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        double hpRatio = Math.max(0, (double) health / maxHealth);
        Color hpColor = chilled
            ? new Color(70, 200, 255)
            : (hpRatio > 0.5 ? new Color(76, 217, 100) : (hpRatio > 0.25 ? new Color(255, 165, 0) : new Color(255, 59, 48)));
        g2d.setColor(hpColor);
        g2d.fillRoundRect(barX, barY, (int) (barWidth * hpRatio), barHeight, 6, 6);

        g2d.setStroke(new BasicStroke(1f));
        g2d.setColor(new Color(255, 255, 255, 160));
        g2d.drawRoundRect(barX, barY, barWidth, barHeight, 6, 6);
    }
}