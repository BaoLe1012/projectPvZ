public class FrozenPea extends Projectile {
    public FrozenPea(double x, double y, int row) {
        super(x, y, row, GameConstants.SNOW_PEA_DAMAGE, "projectiles/frozen_pea.png");
    }
    
    @Override
    public boolean isFreezing(){
        return true;
    }
}
