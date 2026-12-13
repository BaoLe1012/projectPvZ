
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.function.BiFunction;
import java.nio.file.Path;

/**
 * Cửa sổ chính + vòng lặp game (~60 FPS).
 * Giữ toàn bộ thực thể và gọi LawnGrid, CollisionManager, WaveManager mỗi frame.
 */
public class GameWindow extends JFrame {

    private final HudOverlay hudOverlay = new HudOverlay();
    private final SeedCard[] seedCards = SeedCard.createDefaultCards();
    private SeedCard selectedCard = null;

    public static final int WIDTH = Math.max(GameConstants.SCREEN_WIDTH, 900);
    public static final int HEIGHT = Math.max(GameConstants.SCREEN_HEIGHT, 600);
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
    
    private final List<Sun> suns = new ArrayList<>();
    private final List<LawnMower> lawnMowers= new ArrayList<>();

    //private String selectedPlantType = "PEASHOOTER";
    private final SaveManager saveManager = new SaveManager(Path.of("data/saveGame.properties"));

    /** Nhà máy tạo cây: (hàng, cột) -> Plant. Do nhánh entity/UI cung cấp. */
    private BiFunction<Integer, Integer, Plant> plantFactory;
    private int plantCost = 100;

    private final GamePanel panel = new GamePanel();
    private final Timer loop;
    private long lastTime;

    private GameState state = GameState.PLAYING;
    private int sun = 150;
    private int hoverRow = -1, hoverCol = -1;
    private double skySunTimer = 4.0; // Mặt trời đầu tiên rơi sau 5 giây

    public GameWindow(WaveManager waveManager) {
        super("Plants vs Zombies");
        this.waveManager = waveManager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        panel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setContentPane(panel);
        pack();
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);

        initLawnMowers();
        loop = new Timer(1000 / FPS, e -> tick());
    }

    // ---------- Vòng lặp ----------

    public void start() {
        setVisible(true);
        panel.requestFocusInWindow();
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

        skySunTimer -= dt;
        if(skySunTimer <= 0){
            skySunTimer = 8.0;
            int rx = GameConstants.GRID_OFFSET_X + (int)(Math.random() * (LawnGrid.COLS * LawnGrid.CELL_WIDTH-50));
            int ty = GameConstants.GRID_OFFSET_Y + (int)(Math.random() * (LawnGrid.ROWS * LawnGrid.CELL_HEIGHT -50));
            suns.add(new Sun(rx, -30, ty));
        }
        for (Plant p : plants) p.update(dt);
        for (Zombie z : zombies) z.update(dt);
        for (Projectile p : projectiles) p.update(dt);
        for (Sun s : suns) s.update(dt);
        for (LawnMower m : lawnMowers) m.update(dt);
        for (SeedCard card : seedCards) card.update(dt);

        projectiles.addAll(pendingProjectiles);
        pendingProjectiles.clear();

        if (collisionManager.update(zombies, projectiles, lawnMowers)) {
            state = GameState.LOST;
        }

        cleanup();

        if (state == GameState.PLAYING && waveManager.isLevelComplete(zombies)) {
            state = GameState.WON;
        }
    }

    private void cleanup() {
        plants.removeIf(p -> !p.isActive());
        grid.removeDeadPlants();
        zombies.removeIf(z -> !z.isActive());
        projectiles.removeIf(p -> !p.isActive() || p.getX() > WIDTH);
    }

    public void restart() {
        plants.clear();
        zombies.clear();
        projectiles.clear();
        pendingProjectiles.clear();
        grid.clear();
        waveManager.reset();
        suns.clear();

        initLawnMowers();
        if (selectedCard != null) {
            selectedCard.setSelected(false);
            selectedCard = null;
        }
        
        waveManager.reset();
        sun = 150;
        skySunTimer = 4.0;
        state = GameState.PLAYING;
        panel.requestFocusInWindow();

    }

    private void initLawnMowers() {
    lawnMowers.clear();
    for (int r = 0; r < LawnGrid.ROWS; r++) {
        lawnMowers.add(EntityFactory.createLawnMower(r));
    }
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
        if (selectedCard == null || !grid.isInside(row, col)
                || grid.isOccupied(row, col) || !selectedCard.isAvailable(sun)) {
            return;
        }
        Plant plant = EntityFactory.createPlant(selectedCard.getPlantType(), row, col);
        if (plant instanceof Peashooter shooter) {
            shooter.setGameWindow(this);
        } else if (plant instanceof Sunflower flower) {
            flower.setGameWindow(this);
        } else if(plant instanceof CherryBomb bomb){
            bomb.setGameWindow(this);
        }
        if (plant != null && grid.placePlant(plant, row, col)) {
            plants.add(plant);
            sun -= selectedCard.getCost();
            selectedCard.startCooldown();
            selectedCard.setSelected(false);
            selectedCard = null;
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
                    requestFocusInWindow();
                    if (state != GameState.PLAYING) return;

                    int mx = e.getX();
                    int my = e.getY();

                    // 1. Nhặt mặt trời rơi trên màn hình
                    for (Sun s : suns) {
                        if (s.isActive() && s.getBounds().contains(mx, my)) {
                            sun += s.collect();
                            return;
                        }
                    }

                    // 2. Chọn hoặc bỏ chọn thẻ SeedCard bên trái
                    for (SeedCard card : seedCards) {
                        if (card.contains(mx, my)) {
                            if (card.isAvailable(sun)) {
                                if (selectedCard == card) {
                                    card.setSelected(false);
                                    selectedCard = null;
                                } else {
                                    if (selectedCard != null) selectedCard.setSelected(false);
                                    card.setSelected(true);
                                    selectedCard = card;
                                }
                            }
                            return;
                        }
                    }

                    // 3. Đặt cây đang chọn xuống ô cỏ
                    tryPlant(grid.rowAt(my), grid.colAt(mx));
                }
            };

            addMouseListener(mouse);
            addMouseMotionListener(mouse);

            /* 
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
                        case KeyEvent.VK_S -> {
                            if (state == GameState.PLAYING) saveGame();
                        }
                        default -> { }
                    }
                }
            }); */
 
            InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = getActionMap();

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restartGame");
            am.put("restartGame", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (state == GameState.WON || state == GameState.LOST) {
                        restart();
                    }
                }
            });

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), "togglePause");
            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "togglePause");
            am.put("togglePause", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (state == GameState.PLAYING) state = GameState.PAUSED;
                    else if (state == GameState.PAUSED) state = GameState.PLAYING;
                }
            });

            im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "saveGame");
            am.put("saveGame", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (state == GameState.PLAYING) saveGame();
                }
            });

        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            grid.draw(g, hoverRow, hoverCol);
            for(LawnMower m : lawnMowers) m.render(g);
            for (Plant p : plants) p.render(g);
            for (Zombie z : zombies) z.render(g);
            for (Projectile p : projectiles) p.render(g);
            for (Sun s : suns) s.render(g);

            hudOverlay.render(g, sun, waveManager.getCurrentWaveNumber(),waveManager.getTotalWaves());

            for( SeedCard card : seedCards){
                card.render(g, sun);
            }

            drawOverlay(g);
        }

        private void drawOverlay(Graphics2D g) {
            String msg = switch (state) {
                case PAUSED -> "PAUSED - Press P to countinue";
                case WON -> "YOU WIN! - Press R to play again";
                case LOST -> "ZOMBIE WIN! - Press R";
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

    //save state game
    public void saveGame(){
        try {
        Properties props = new Properties();
        props.setProperty("sun", String.valueOf(sun));
        props.setProperty("wave", String.valueOf(waveManager.getCurrentWaveNumber()));

        StringBuilder sb = new StringBuilder();
        for (Plant p : plants) {
            if (p.isActive()) {
                sb.append(p.getRow()).append(",")
                  .append(p.getCol()).append(",")
                  .append(p.getClass().getSimpleName().toUpperCase())
                  .append(";");
        }
    }
    props.setProperty("plants", sb.toString());
    saveManager.save(props);
        System.out.println("Save game successfully!");
    } catch (IOException e){
        System.err.print("Error to save: " + e.getMessage());
    }
}
    public boolean loadGame(){
        if(!saveManager.hasSave()){
            return false;
        }
        
    try {
        Properties props = saveManager.load();
        restart(); // Làm sạch màn chơi trước khi nạp dữ liệu cũ

        this.sun = Integer.parseInt(props.getProperty("sun", "150"));

        String plantsData = props.getProperty("plants", "");
        if (!plantsData.isEmpty()) {
            for (String item : plantsData.split(";")) {
                if (item.isBlank()) continue;
                String[] parts = item.split(",");
                int r = Integer.parseInt(parts[0]);
                int c = Integer.parseInt(parts[1]);
                String type = parts[2]; // Ví dụ: "PEASHOOTER", "SUNFLOWER"

                Plant p = EntityFactory.createPlant(type, r, c);
                if (p != null && grid.placePlant(p, r, c)) {
                    plants.add(p);
                }
            }
        }
        return true;
    } catch (IOException | NumberFormatException e) {
        System.err.println("Error to load: " + e.getMessage());
        return false;
        }
    }

    public void spawnSun(double x, double y) {
    suns.add(new Sun(x, y, y + 20));
}
    public boolean hasZombieAhead(int row, double x) {
        return CollisionManager.hasZombieAhead(zombies, row,(int) x);
    }

    public void explodeAt(int centerRow, double centerX) {
    double blastRadiusX = GameConstants.CELL_WIDTH * 1.6;
    for (Zombie z : zombies) {
        if (z.isActive() && Math.abs(z.getRow() - centerRow) <= 1) {
            double zombieCenterX = z.getX() + z.getBounds().width / 2.0;
            if (Math.abs(zombieCenterX - centerX) <= blastRadiusX) {
                z.takeDamage(1800);
            }
        }
    }
}
}
