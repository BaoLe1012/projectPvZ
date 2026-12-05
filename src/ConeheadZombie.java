import java.awt.Graphics2D;
import java.awt.Image;

public class ConeheadZombie extends Zombie {
    private final Image brokenConeSprite;

    public ConeheadZombie(double x, double y, int row) {
        super(
            x,
            y,
            row,
            GameConstants.CONEHEAD_ZOMBIE_HP,
            GameConstants.ZOMBIE_BASE_SPEED * 0.25,
            GameConstants.ZOMBIE_BITE_DAMAGE,
            "zombies/conehead_zombie.gif"
        );
        this.brokenConeSprite = loadAnimatedImage("zombies/normal_zombie.gif");
    }

    @Override
    public void render(Graphics2D g2d) {
        if (health <= GameConstants.NORMAL_ZOMBIE_HP && brokenConeSprite != null) {
            this.animatedSprite = brokenConeSprite;
        }
        super.render(g2d);
    }
}