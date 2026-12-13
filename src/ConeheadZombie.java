public class ConeheadZombie extends Zombie {

    public ConeheadZombie(double x, double y, int row) {
        super(x, y, row,GameConstants.CONEHEAD_ZOMBIE_HP,GameConstants.ZOMBIE_BASE_SPEED,GameConstants.ZOMBIE_BITE_DAMAGE,"zombies/conehead.gif","zombies/conehead_eat.gif");
    }
}
