import java.awt.Graphics2D;
import java.awt.Image;

public class Peashooter extends Plant {
    protected double shootTimer;//timer to track shooting interval
    protected static final double SHOOT_INTERVAL = 1.5; // Interval in seconds
    protected boolean hasTargetInRow; // Flag to indicate if there is a target in the same row
    protected Image sprite; // Image for the peashooter
    protected GameWindow gameWindow;

    //constructor default
    public Peashooter(double x, double y, int row, int col) {
        this(x, y, row, col, GameConstants.DEFAULT_PLANT_HP, GameConstants.PEASHOOTER_COST);
    }

    //constructor with custom health and cost
    protected Peashooter(double x, double y, int row, int col, int maxHealth, int cost) {
        super(x, y, row, col, maxHealth, cost);
        this.shootTimer = SHOOT_INTERVAL;
        this.hasTargetInRow = false;
        this.sprite = ResourceManager.getInstance().getAnimatedImage("plants/peashooter.gif");
    }
    public void setGameWindow(GameWindow gameWindow){
        this.gameWindow = gameWindow;
    }
    protected  Projectile ceaProjectile(double spawnX, double spawnY){
        return new Pea(spawnX, spawnY, this.row);
    }


    protected Projectile createProjectile(double spawnX, double spawnY) {
        return new Pea(spawnX, spawnY, this.row);
    }

    @Override
    public void update(double deltaTime) {
        if (gameWindow != null) {
            this.hasTargetInRow = gameWindow.hasZombieAhead(this.row, this.x);
        }

        if (hasTargetInRow) {
            shootTimer += deltaTime;
            if (shootTimer >= SHOOT_INTERVAL) {
                shootTimer = 0.0;
                double spawnX = this.x + this.width * 0.7;
                double spawnY = this.y + this.height * 0.2;
                if (gameWindow != null) {
                    gameWindow.addProjectile(createProjectile(spawnX, spawnY));
                }
            }
        } else {
            shootTimer = SHOOT_INTERVAL;
        }
    }
    @Override
    public void render(Graphics2D g2d) {
    if (sprite != null) {
        g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
    }
}

    public void setHasTargetInRow(boolean hasTarget) {
        this.hasTargetInRow = hasTarget;
    }

}


