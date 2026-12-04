public class BucketheadZombie extends Zombie {

    public BucketheadZombie(double x, double y, int row) {
        super(x, y, row,GameConstants.BUCKETHEAD_ZOMBIE_HP,GameConstants.ZOMBIE_BASE_SPEED,GameConstants.ZOMBIE_BITE_DAMAGE,"zombies/buckethead.gif","zombies/buckethead_eat.gif");
    }
}