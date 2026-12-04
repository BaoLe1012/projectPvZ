import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class WallNut extends Plant {
    private BufferedImage sprite; // Image for the WallNut

    // Constructor
    public WallNut(double x, double y, int row, int col) {
        super(x, y, row, col, GameConstants.WALLNUT_HP, GameConstants.WALLNUT_COST);
        this.sprite = ResourceManager.getInstance().getImage("plants/wallnut.png");
    }

    @Override
    public void update(double deltaTime) {
        // WallNut does not have any specific update logic for now
    }

    @Override
    public void render(Graphics2D g2d) {
        g2d.drawImage(sprite, (int)x, (int)y, null);
    }
    
}
