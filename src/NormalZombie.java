public class NormalZombie extends Zombie{
    public NormalZombie(double x, double y, int row){
        super(x, y, row, GameConstants.NORMAL_ZOMBIE_HP, GameConstants.ZOMBIE_BASE_SPEED,GameConstants.ZOMBIE_BITE_DAMAGE, "zombies/normal.gif", "zombies/normal_eat.gif");
    }
    
}
