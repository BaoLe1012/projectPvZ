public class NormalZombie extends Zombie {

    public NormalZombie(double x, double y, int row) {
        super(
            x,
            y,
            row,
            GameConstants.NORMAL_ZOMBIE_HP,
            GameConstants.ZOMBIE_BASE_SPEED * 0.25,
            GameConstants.ZOMBIE_BITE_DAMAGE,
            "zombies/normal_zombie.gif"
        );
    }
}