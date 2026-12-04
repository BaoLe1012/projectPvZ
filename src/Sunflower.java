import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class Sunflower extends Plant {
    private double sunTimer; // Timer to track sun production
    private static final double SUN_PRODUCTION_INTERVAL = 10.0; // Interval in seconds
    private BufferedImage sprite;// Image for the sunflower
    
    //constructor
    public Sunflower(double x, double y, int row, int col){
        super(x, y, row, col,  GameConstants.DEFAULT_PLANT_HP, GameConstants.SUNFLOWER_COST);
        this.sunTimer = 0.0;
        this.sprite= ResourceManager.getInstance().getImage("plants/sunflower.png");
    }

    @Override
    public void update(double deltaTime) {
        sunTimer += deltaTime;
        if(sunTimer >= SUN_PRODUCTION_INTERVAL) {
            sunTimer = 0.0;
            // Produce sun and add it to the game
        }
        return;
    }
    
    @Override
    public void render(Graphics2D g2d) {
        g2d.drawImage(sprite, (int)x, (int)y, null);
    }
}
