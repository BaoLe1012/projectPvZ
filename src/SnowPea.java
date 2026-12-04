import java.awt.Graphics2D;

public class SnowPea extends Peashooter {
 //   private static final double SLOW_EFFECT_DURATION = 3.0; // Duration of the slow effect in seconds
   // private static final double SLOW_EFFECT_MULTIPLIER = 0.5; // Multiplier for slowing down zombies

    //constructor default
    public SnowPea(double x, double y, int row, int col) {
        this(x, y, row, col, GameConstants.DEFAULT_PLANT_HP, GameConstants.SNOWPEA_COST);
    }

    //constructor with custom health and cost
    protected SnowPea(double x, double y, int row, int col, int maxHealth, int cost) {
        super(x, y, row, col, maxHealth, cost);
        this.sprite = ResourceManager.getInstance().getAnimatedImage("plants/snow_pea.gif");
    }

    @Override
    public void update(double deltaTime) {
        super.update(deltaTime);
        // Additional logic for slowing down zombies can be implemented here
    }

    @Override
    public void render(Graphics2D g2d) {
    if (sprite != null) {
        g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
    }
}
    @Override
    protected Projectile createProjectile(double spawnX, double spawnY) {
        return new FrozenPea(spawnX, spawnY, this.row);
    }
    
}
