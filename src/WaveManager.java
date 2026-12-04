package pvz.engine;

import pvz.entity.Zombie;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;

/**
 * Điều phối các đợt zombie.
 * Mỗi đợt gồm danh sách loại zombie sẽ được thả lần lượt theo khoảng thời gian.
 * Giữa hai đợt có thời gian nghỉ.
 */
public class WaveManager {

    /** Một đợt tấn công. */
    public static class Wave {
        final List<String> zombieTypes;
        final double spawnInterval; // giây giữa 2 con zombie

        public Wave(double spawnInterval, String... zombieTypes) {
            this.spawnInterval = spawnInterval;
            this.zombieTypes = List.of(zombieTypes);
        }
    }

    public enum State { WAITING, SPAWNING, FINISHED }

    private final List<Wave> waves = new ArrayList<>();
    private final Random random = new Random();

    /** Nhà máy tạo zombie: (loại, hàng) -> Zombie. Do nhánh entity cung cấp. */
    private final BiFunction<String, Integer, Zombie> zombieFactory;

    private final double firstWaveDelay;
    private final double breakBetweenWaves;

    private int currentWave = -1;
    private int spawnedInWave = 0;
    private double timer;
    private State state = State.WAITING;

    public WaveManager(BiFunction<String, Integer, Zombie> zombieFactory,
                       double firstWaveDelay, double breakBetweenWaves) {
        this.zombieFactory = zombieFactory;
        this.firstWaveDelay = firstWaveDelay;
        this.breakBetweenWaves = breakBetweenWaves;
        this.timer = firstWaveDelay;
    }

    public WaveManager(BiFunction<String, Integer, Zombie> zombieFactory) {
        this(zombieFactory, 15.0, 10.0);
    }

    public WaveManager addWave(Wave wave) {
        waves.add(wave);
        return this;
    }

    /** Bộ đợt mặc định cho màn 1. */
    public WaveManager loadDefaultLevel() {
        addWave(new Wave(6.0, "normal", "normal", "normal"));
        addWave(new Wave(4.0, "normal", "normal", "cone", "normal", "cone"));
        addWave(new Wave(2.5, "normal", "cone", "cone", "bucket", "normal", "cone", "bucket"));
        return this;
    }

    /**
     * Gọi mỗi frame. Zombie mới sinh ra sẽ được thêm vào danh sách {@code zombies}.
     */
    public void update(double dt, List<Zombie> zombies) {
        if (state == State.FINISHED) return;

        timer -= dt;
        if (timer > 0) return;

        switch (state) {
            case WAITING -> startNextWave();
            case SPAWNING -> spawnNext(zombies);
            default -> { }
        }
    }

    private void startNextWave() {
        currentWave++;
        if (currentWave >= waves.size()) {
            state = State.FINISHED;
            return;
        }
        spawnedInWave = 0;
        state = State.SPAWNING;
        timer = 0;
    }

    private void spawnNext(List<Zombie> zombies) {
        Wave wave = waves.get(currentWave);
        String type = wave.zombieTypes.get(spawnedInWave);
        int row = random.nextInt(LawnGrid.ROWS);

        Zombie z = zombieFactory.apply(type, row);
        if (z != null) {
            zombies.add(z);
        }

        spawnedInWave++;
        if (spawnedInWave >= wave.zombieTypes.size()) {
            state = State.WAITING;
            timer = breakBetweenWaves;
        } else {
            timer = wave.spawnInterval;
        }
    }

    /** Thắng khi đã thả hết các đợt và không còn zombie sống. */
    public boolean isLevelComplete(List<Zombie> zombies) {
        if (state != State.FINISHED) return false;
        for (Zombie z : zombies) {
            if (z.isAlive()) return false;
        }
        return true;
    }

    public void reset() {
        currentWave = -1;
        spawnedInWave = 0;
        timer = firstWaveDelay;
        state = State.WAITING;
    }

    /** Số thứ tự đợt hiện tại (bắt đầu từ 1) để hiển thị lên HUD. */
    public int getCurrentWaveNumber() {
        return Math.max(0, Math.min(currentWave + 1, waves.size()));
    }

    public int getTotalWaves() {
        return waves.size();
    }

    public State getState() {
        return state;
    }

    /** Thời gian còn lại tới đợt kế tiếp (giây), chỉ có nghĩa khi đang WAITING. */
    public double getTimeUntilNextWave() {
        return state == State.WAITING ? Math.max(0, timer) : 0;
    }
}
