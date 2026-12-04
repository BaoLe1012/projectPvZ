import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class Sun extends GameObject {

    private final int value;

    public Sun(int x, int y) {
        super(x, y, 44, 44);
        value = GameConstant.SUN_VALUE;
    }

    public int getValue() {
        return value;
    }

    public int collect() {
        if (!isActive()) {
            return 0;
        }

        destroy();
        return value;
    }

    @Override
    public void update(double deltaTime) {
    }

    @Override
    public void render(Graphics2D g2d) {
        if (!isActive()) {
            return;
        }

        Graphics2D g = (Graphics2D) g2d.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(Color.ORANGE);
        g.fillOval(x, y, width, height);

        g.setColor(Color.YELLOW);
        g.fillOval(x + 5, y + 5, width - 10, height - 10);

        g.dispose();
    }
}
