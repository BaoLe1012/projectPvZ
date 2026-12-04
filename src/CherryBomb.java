import java.awt.image.BufferedImage;
import java.awt.Graphics2D;

public class CherryBomb extends Plant{
    private BufferedImage sprite;//Imagae for the cherry bomb

    //constructor default
    public CherryBomb(double x, double y, int row, int col){
        super(x, y, row, col, GameConstants.DEFAULT_PLANT_HP, GameConstants.CHERRYBOMB_COST);
        this.sprite= ResourceManager.getInstance().getImage("plants/cherrybomb.png");
    }

    @Override
    public void update(double deltaTime) {
        // CherryBomb does not have any specific update logic for now
    }

    @Override
    public void render(Graphics2D g2d) {
        g2d.drawImage(sprite, (int)x, (int)y, null);
    }
}
