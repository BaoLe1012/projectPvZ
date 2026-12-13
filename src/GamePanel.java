import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.JPanel;

public class GamePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final HudOverlay hud = new HudOverlay();
    private final SeedCard[] seedCards =
        SeedCard.createDefaultCards();

    private final List<GameObject> objects =
        new ArrayList<>();

    private int sun = GameConstants.INITIAL_SUN;
    private int wave;
    private int totalWaves;

    private SeedCard selectedCard;

    private BiConsumer<Integer, Integer> clickHandler;
    private Consumer<Graphics2D> boardRenderer;

    public GamePanel() {
        setPreferredSize(new Dimension(
            GameConstants.SCREEN_WIDTH,
            GameConstants.SCREEN_HEIGHT
        ));

        setBackground(new Color(80, 110, 50));

        setFocusable(true);
        requestFocusInWindow();

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                handleClick(e.getX(), e.getY());
            }
        });
    }

    public void setGameState(int sun, int wave,
                             int totalWaves,
                             List<? extends GameObject> entities) {

        this.sun = sun;
        this.wave = wave;
        this.totalWaves = totalWaves;

        objects.clear();
        objects.addAll(entities);

        repaint();
    }

    public void setClickHandler(
            BiConsumer<Integer, Integer> handler) {

        this.clickHandler = handler;
    }

    public void setBoardRenderer(
            Consumer<Graphics2D> renderer) {

        this.boardRenderer = renderer;
    }

    public SeedCard getSelectedCard() {
        return selectedCard;
    }

    public void clearSelection() {
        for (SeedCard card : seedCards) {
            card.setSelected(false);
        }

        selectedCard = null;
        repaint();
    }

    public void updateCards(double deltaTime) {
        for (SeedCard card : seedCards) {
            card.update(deltaTime);
        }

        repaint();
    }

    private void handleClick(int x, int y) {
        for (SeedCard card : seedCards) {
            if (card.contains(x, y)) {

                boolean sameCard = selectedCard == card;

                clearSelection();

                if (!sameCard && card.isAvailable(sun)) {
                    selectedCard = card;
                    card.setSelected(true);
                }

                repaint();
                return;
            }
        }

        if (clickHandler != null) {
            clickHandler.accept(x, y);
        }
    }

    private void drawGrid(Graphics2D g) {
        for (int row = 0;
             row < GameConstants.GRID_ROWS; row++) {

            for (int col = 0;
                 col < GameConstants.GRID_COLUMNS; col++) {

                int x = GameConstants.GRID_OFFSET_X
                    + col * GameConstants.CELL_WIDTH;

                int y = GameConstants.GRID_OFFSET_Y
                    + row * GameConstants.CELL_HEIGHT;

                g.setColor((row + col) % 2 == 0
                    ? new Color(135, 185, 75)
                    : new Color(115, 165, 65));

                g.fillRect(x, y,
                    GameConstants.CELL_WIDTH,
                    GameConstants.CELL_HEIGHT);
            }
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        if (boardRenderer != null) {
            boardRenderer.accept(g);
        } else {
            drawGrid(g);
        }

        for (GameObject object : objects) {
            if (object.isActive()) {
                object.render(g);
            }
        }

        for (SeedCard card : seedCards) {
            card.render(g, sun);
        }

        hud.render(g, sun, wave, totalWaves);

        g.dispose();
    }
}
