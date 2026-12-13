
import java.awt.*;
import java.util.List;

/**
 * Xử lý mọi va chạm trong mỗi frame:
 *  - Đạn trúng zombie
 *  - Zombie chạm cây thì dừng lại và ăn cây
 *  - Zombie đi tới nhà thì thua
 */
public class CollisionManager {

    private final LawnGrid grid;

    public CollisionManager(LawnGrid grid) {
        this.grid = grid;
    }
    
    /**
     * Chạy toàn bộ kiểm tra va chạm.
     *
     * @return true nếu có zombie đã vào tới nhà (game over)
     */
    public boolean update(List<Zombie> zombies, List<Projectile> projectiles, List<LawnMower> lawnMowers) {
        handleProjectileHits(zombies, projectiles);
        handleZombieEating(zombies);
        handleLawnMowers(zombies, lawnMowers);
        return checkZombieReachedHouse(zombies);
    }

    /** Đạn chỉ trúng zombie cùng hàng; mỗi viên trúng tối đa 1 zombie. */
    private void handleProjectileHits(List<Zombie> zombies, List<Projectile> projectiles) {
        for (Projectile p : projectiles) {
            if (!p.isActive()) continue;

            Rectangle pBounds = p.getBounds();
            Zombie target = null;

            // Chọn zombie gần nhất (bên trái nhất) đang chạm đạn
            for (Zombie z : zombies) {
                if (!z.isActive() || z.getRow() != p.getRow()) continue;
                if (pBounds.intersects(z.getBounds())
                        && (target == null || z.getX() < target.getX())) {
                    target = z;
                }
            }

            if (target != null) {
                p.onHit(target);
            }
        }
    }

    /** Zombie chạm vào cây cùng hàng sẽ dừng lại ăn; hết cây thì đi tiếp. */
    private void handleZombieEating(List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (!z.isActive()) continue;

            Plant victim = findPlantInFront(z);
            z.setTarget(victim); // null => tiếp tục đi
        }
    }

    private Plant findPlantInFront(Zombie z) {
        int row = z.getRow();
        double zLeft = z.getX() + 15;
        double zRight = z.getX() + z.getBounds().width - 15;

        for (int col = 0; col < LawnGrid.COLS; col++) {
            Plant plant = grid.getPlant(row, col);
            if (plant != null && plant.isActive()) {
                double pLeft = plant.getX();
                double pRight = plant.getX() + plant.getBounds().width;
                if (zLeft <= pRight && zRight >= pLeft) {
                    return plant;
                }
            }
        }
        return null;
    }
    private void handleLawnMowers(List<Zombie> zombies, List<LawnMower> lawnMowers){
        for(LawnMower mower : lawnMowers){
            if(!mower.isActive()) continue;

            double mowerRightEdge = mower.getX() + mower.getBounds().width;
            double mowerLeftEdge = mower.getX();

            for( Zombie z : zombies ){
            if(!z.isActive() || z.getRow() != mower.getRow()) continue;

            double zombieLeft = z.getX();
            double zombieRight = z.getX() + z.getBounds().width;
            if(zombieLeft <= mowerRightEdge && zombieRight >= mowerLeftEdge){
                if(!mower.isTriggered()){
                    mower.trigger();
                    SoundManager.getInstance().playSound("lawnmower.wav");
                }
                z.destroy();
            }
        }
    }
}
    private boolean checkZombieReachedHouse(List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (z.isActive() && z.getX() + z.getBounds().width < LawnGrid.leftEdge()-65) {
                return true;
            }
        }
        return false;
    }

    /** Dùng cho cây bắn đạn: còn zombie nào phía trước trên hàng này không? */
    public static boolean hasZombieAhead(List<Zombie> zombies, int row, int x) {
        for (Zombie z : zombies) {
            if (z.isActive() && z.getRow() == row
                    && z.getX() > x && z.getX() < LawnGrid.rightEdge()) {
                return true;
            }
        }
        return false;
    }
}
