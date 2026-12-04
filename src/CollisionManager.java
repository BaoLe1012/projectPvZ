package pvz.engine;

import pvz.entity.Plant;
import pvz.entity.Projectile;
import pvz.entity.Zombie;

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
    public boolean update(List<Zombie> zombies, List<Projectile> projectiles) {
        handleProjectileHits(zombies, projectiles);
        handleZombieEating(zombies);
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
                if (!z.isAlive() || z.getRow() != p.getRow()) continue;
                if (pBounds.intersects(z.getBounds())
                        && (target == null || z.getX() < target.getX())) {
                    target = z;
                }
            }

            if (target != null) {
                target.takeDamage(p.getDamage());
                p.onHit(target);
                p.deactivate();
            }
        }
    }

    /** Zombie chạm vào cây cùng hàng sẽ dừng lại ăn; hết cây thì đi tiếp. */
    private void handleZombieEating(List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (!z.isAlive()) continue;

            Plant victim = findPlantInFront(z);
            z.setTarget(victim); // null => tiếp tục đi
        }
    }

    private Plant findPlantInFront(Zombie z) {
        Rectangle zBounds = z.getBounds();
        int row = z.getRow();
        for (int col = 0; col < LawnGrid.COLS; col++) {
            Plant plant = grid.getPlant(row, col);
            if (plant != null && plant.isAlive() && zBounds.intersects(plant.getBounds())) {
                return plant;
            }
        }
        return null;
    }

    private boolean checkZombieReachedHouse(List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (z.isAlive() && z.getX() + z.getBounds().width < LawnGrid.leftEdge()) {
                return true;
            }
        }
        return false;
    }

    /** Dùng cho cây bắn đạn: còn zombie nào phía trước trên hàng này không? */
    public static boolean hasZombieAhead(List<Zombie> zombies, int row, int x) {
        for (Zombie z : zombies) {
            if (z.isAlive() && z.getRow() == row
                    && z.getX() > x && z.getX() < LawnGrid.rightEdge()) {
                return true;
            }
        }
        return false;
    }
}
