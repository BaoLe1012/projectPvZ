import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import java.util.List;

public class Peashooter extends Plant {
    protected double shootTimer;//timer to track shooting interval
    protected  static final double SHOOT_INTERVAL = 1.5; // Interval in seconds
    protected  boolean hasTargetInRow; // Flag to indicate if there is a target in the same row
    protected  BufferedImage sprite; // Image for the peashooter

    //constructor default
    public Peashooter(double x, double y, int row, int col) {
        this(x, y, row, col, GameConstant.DEFAULT_PLANT_HP, GameConstant.PEASHOOTER_COST);
    }

    //constructor with custom health and cost
    protected Peashooter(double x, double y, int row, int col, int maxHealth, int cost) {
        super(x, y, row, col, maxHealth, cost);
        this.shootTimer = 0.0;
        this.hasTargetInRow = false;
        this.sprite = ResourceManager.getInstance().getImage("plants/peashooter.png");
    }

    @Override
    public void update(double deltaTime) {
        //check if not has target in row
        if(hasTargetInRow && shootTimer>= SHOOT_INTERVAL) {
            shootTimer = 0.0;
            double spawnX = this.x + this.width*0.7; // Spawn the pea slightly in front of the peashooter
            double spawnY = this.y + this.height*0.2; // Spawn the pea at the vertical center of the peashooter
          //  projectiles.add(createProjectile(spawnX, spawnY));
        }
    }
    @Override
    public void render(Graphics2D g2d) {
        g2d.drawImage(sprite, (int)x, (int)y, null);
    }
    
    public void setHasTargetInRow(boolean hasTarget) {
        this.hasTargetInRow = hasTarget;
    }

}


