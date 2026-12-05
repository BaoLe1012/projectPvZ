import java.awt.Graphics2D;
import java.awt.Image;

public class BucketheadZombie extends Zombie {
    private final Image noBucketSprite;

    public BucketheadZombie(double x, double y, int row) {
        super(
            x,
            y,
            row,
            GameConstants.BUCKETHEAD_ZOMBIE_HP,
            GameConstants.ZOMBIE_BASE_SPEED * 0.23,
            GameConstants.ZOMBIE_BITE_DAMAGE,
            "zombies/buckethead_zombie.gif"
        );
        this.noBucketSprite = loadAnimatedImage("zombies/normal_zombie.gif");
    }

    @Override
    public void render(Graphics2D g2d) {
        if (health <= GameConstants.NORMAL_ZOMBIE_HP && noBucketSprite != null) {
            this.animatedSprite = noBucketSprite;
        }
        super.render(g2d);
    }
}