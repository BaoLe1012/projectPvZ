import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public abstract class Projectile extends GameObject {
    protected double speed;
    protected int damage;
    protected int row;
    protected BufferedImage sprite;

    // Constructor
    public Projectile(double x, double y, int row, int damage, String imagePath) {
        super(x, y, 24, 24); // Set width and height to 24 for the projectile
        this.damage = damage;
        this.row = row;
        this.speed= GameConstants.PROJECTILE_SPEED;
        this.sprite = ResourceManager.getInstance().getImage(imagePath); // Load the projectile image
    }
    
    @Override
    public void update(double deltaTime) {
        // Move the projectile to the right based on its speed and deltaTime
        this.x += speed * deltaTime;
        if(this.x > GameConstants.SCREEN_WIDTH) {
            destroy(); // Mark the projectile as inactive if it goes off-screen
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        if (sprite != null) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        }
    }

    public void onHit(Zombie target) {
        if (target == null || !isActive()) {
            return;
        }
        target.takeDamage(this.damage);
        if (isFreezing()) {
            target.applySlow();
        }
        destroy();
    }

    public boolean isFreezing() {
        return false;
    }

    public int getRow(){
        return this.row;
    }

    public int getDamage(){
        return this.damage;
    }

    public void deactivate(){
        destroy();
    }
}
