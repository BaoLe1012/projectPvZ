import java.awt.Graphics2D;
import java.awt.Image;

public class CherryBomb extends Plant {
    private Image sprite;
    private double fuseTimer = 0.0;
    private static final double FUSE_DURATION = 1.2;
    private GameWindow gameWindow;

    public CherryBomb(double x, double y, int row, int col) {
        super(x, y, row, col, GameConstants.DEFAULT_PLANT_HP, GameConstants.CHERRYBOMB_COST);
        this.sprite = ResourceManager.getInstance().getAnimatedImage("plants/cherry_bomb.gif");
    }

    public void setGameWindow(GameWindow gameWindow) {
        this.gameWindow = gameWindow;
    }

    @Override
    public void update(double deltaTime) {
        fuseTimer += deltaTime;
        if (fuseTimer >= FUSE_DURATION) {
            if (gameWindow != null) {
                gameWindow.explodeAt(this.row, this.x + this.width / 2.0);
            }
            destroy();
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        if (sprite != null) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        }
    }
}