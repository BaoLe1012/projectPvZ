package pvz.engine;

import pvz.entity.Plant;
import pvz.entity.Projectile;
import pvz.entity.Zombie;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Cửa sổ chính + vòng lặp game (~60 FPS).
 * Giữ toàn bộ thực thể và gọi LawnGrid, CollisionManager, WaveManager mỗi frame.
 */
public class GameWindow extends JFrame {

    public static final int WIDTH = LawnGrid.rightEdge() + 100;
    public static final int HEIGHT = LawnGrid.OFFSET_Y + LawnGrid.ROWS * LawnGrid.CELL_HEIGHT + 40;
    private static final int FPS = 60;

    public enum GameState { PLAYING, PAUSED, WON, LOST }

    private final LawnGrid grid = new LawnGrid();
    private final CollisionManager collisionManager = new CollisionManager(grid);
    private final WaveManager waveManager;

    private final List<Plant> plants = new ArrayList<>();
    private final List<Zombie> zombies = new ArrayList<>();
    private final List<Projectile> projectiles = new ArrayList<>();
    // Thực thể sinh ra trong lúc update được gom lại, thêm sau để tránh ConcurrentModificationException
    private final List<Projectile> pendingProjectiles = new ArrayList<>();

    /** Nhà máy tạo cây: (hàng, cột) -> Plant. Do nhánh entity/UI cung cấp. */
    private BiFunction<Integer, Integer, Plant> plantFactory;
    private int plantCost = 100;

    private final GamePanel panel = new GamePanel();
    private final Timer loop;
    private long lastTime;

    private GameState state = GameState.PLAYING;
    private int sun = 150;
    private int hoverRow = -1, hoverCol = -1;

    public GameWindow(WaveManager waveManager) {
        super("Plants vs Zombies");
        this.waveManager = waveManager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(panel);
        pack();
        setLocationRelativeTo(null);

        loop = new Timer(1000 / FPS, e -> tick());
    }

    // ---------- Vòng lặp ----------

    public void start() {
        setVisible(true);
        lastTime = System.nanoTime();
        loop.start();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = Math.min((now - lastTime) / 1_000_000_000.0, 0.1); // chặn dt khi bị lag
        lastTime = now;

        if (state == GameState.PLAYING) {
            update(dt);
        }
        panel.repaint();
    }

    private void update(double dt) {
        waveManager.update(dt, zombies);

        for (Plant p : plants) p.update(dt, this);
        for (Zombie z : zombies) z.update(dt);
        for (Projectile p : projectiles) p.update(dt);

        projectiles.addAll(pendingProjectiles);
        pendingProjectiles.clear();

        if (collisionManager.update(zombies, projectiles)) {
            state = GameState.LOST;
        }

        cleanup();

        if (state == GameState.PLAYING && waveManager.isLevelComplete(zombies)) {
            state = GameState.WON;
        }
    }

    private void cleanup() {
        plants.removeIf(p -> !p.isAlive());
        grid.removeDeadPlants();
        zombies.removeIf(z -> !z.isAlive());
        projectiles.removeIf(p -> !p.isActive() || p.getX() > WIDTH);
    }

    public void restart() {
        plants.clear();
        zombies.clear();
        projectiles.clear();
        pendingProjectiles.clear();
        grid.clear();
        waveManager.reset();
        sun = 150;
        state = GameState.PLAYING;
    }

    // ---------- API cho thực thể (Plant gọi trong update) ----------

    public void addProjectile(Projectile p) {
        pendingProjectiles.add(p);
    }

    public boolean hasZombieAhead(int row, int x) {
        return CollisionManager.hasZombieAhead(zombies, row, x);
    }

    public void addSun(int amount) {
        sun += amount;
    }

    public void setPlantFactory(BiFunction<Integer, Integer, Plant> factory, int cost) {
        this.plantFactory = factory;
        this.plantCost = cost;
    }

    public LawnGrid getGrid() { return grid; }
    public GameState getGameState() { return state; }
    public int getSun() { return sun; }

    // ---------- Trồng cây ----------

    private void tryPlant(int row, int col) {
        if (plantFactory == null || !grid.isInside(row, col)
                || grid.isOccupied(row, col) || sun < plantCost) {
            return;
        }
        Plant plant = plantFactory.apply(row, col);
        if (plant != null && grid.placePlant(plant, row, col)) {
            plants.add(plant);
            sun -= plantCost;
        }
    }

    // ---------- Panel vẽ + input ----------

    private class GamePanel extends JPanel {

        GamePanel() {
            setPreferredSize(new Dimension(WIDTH, HEIGHT));
            setBackground(new Color(60, 40, 20));
            setFocusable(true);

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    hoverRow = grid.rowAt(e.getY());
                    hoverCol = grid.colAt(e.getX());
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (state == GameState.PLAYING) {
                        tryPlant(grid.rowAt(e.getY()), grid.colAt(e.getX()));
                    }
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);

            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> {
                            if (state == GameState.PLAYING) state = GameState.PAUSED;
                            else if (state == GameState.PAUSED) state = GameState.PLAYING;
                        }
                        case KeyEvent.VK_R -> {
                            if (state == GameState.WON || state == GameState.LOST) restart();
                        }
                        default -> { }
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            grid.draw(g, hoverRow, hoverCol);
            for (Plant p : plants) p.draw(g);
            for (Zombie z : zombies) z.draw(g);
            for (Projectile p : projectiles) p.draw(g);

            drawHud(g);
            drawOverlay(g);
        }

        private void drawHud(Graphics2D g) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRoundRect(10, 10, 260, 50, 12, 12);
            g.setColor(Color.YELLOW);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.drawString("☀ " + sun, 25, 43);

            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.PLAIN, 16));
            String wave = "Wave " + waveManager.getCurrentWaveNumber() + "/" + waveManager.getTotalWaves();
            if (waveManager.getState() == WaveManager.State.WAITING) {
                wave += String.format(" (%.0fs)", waveManager.getTimeUntilNextWave());
            }
            g.drawString(wave, 120, 41);
        }

        private void drawOverlay(Graphics2D g) {
            String msg = switch (state) {
                case PAUSED -> "PAUSED - nhấn P để tiếp tục";
                case WON -> "BẠN THẮNG! - nhấn R để chơi lại";
                case LOST -> "ZOMBIE ĐÃ ĂN NÃO BẠN! - nhấn R";
                default -> null;
            };
            if (msg == null) return;

            g.setColor(new Color(0, 0, 0, 160));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 30));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(msg, (getWidth() - fm.stringWidth(msg)) / 2, getHeight() / 2);
        }
    }
}
