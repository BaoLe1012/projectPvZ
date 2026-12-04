import java.awt.Graphics2D;
import java.awt.Image;

public class Sunflower extends Plant {
    private double sunTimer; // Timer to track sun production
    private static final double SUN_PRODUCTION_INTERVAL = 10.0; // Interval in seconds
    private Image sprite;// Image for the sunflower
    private GameWindow gameWindow;
    //constructor
    public Sunflower(double x, double y, int row, int col){
        super(x, y, row, col,  GameConstants.DEFAULT_PLANT_HP, GameConstants.SUNFLOWER_COST);
        this.sunTimer = 0.0;
        this.sprite= ResourceManager.getInstance().getAnimatedImage("plants/sunflower.gif");
    }

    public void setGameWindow(GameWindow gameWindow){
        this.gameWindow= gameWindow;
    }

   @Override
    public void update(double deltaTime) {
        sunTimer += deltaTime;
        if (sunTimer >= SUN_PRODUCTION_INTERVAL) {
            sunTimer = 0.0;
            if (gameWindow != null) {
                gameWindow.spawnSun(this.x + this.width * 0.25, this.y + this.height * 0.25);
            }
        }
    }
    
    @Override
    public void render(Graphics2D g2d) {
    if (sprite != null) {
        g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
    }
}
}
