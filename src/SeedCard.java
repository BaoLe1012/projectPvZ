import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class SeedCard {

    private final String plantType;
    private final int cost;
    private final double cooldown;
    private final Rectangle bounds;
    private final BufferedImage icon;

    private double remainingCooldown;
    private boolean selected;

    public SeedCard(String plantType, int cost,
                    double cooldown, int x, int y) {
        this.plantType = plantType;
        this.cost = cost;
        this.cooldown = cooldown;
        this.bounds = new Rectangle(x, y, 160, 75);
        this.icon = ResourceManager.getInstance().getImage("cards/" + plantType + ".png");
    }

    public String getPlantType() {
        return plantType;
    }

    public int getCost() {
        return cost;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean contains(int x, int y) {
        return bounds.contains(x, y);
    }

    public boolean isAvailable(int sun) {
        return sun >= cost && remainingCooldown <= 0;
    }

    public void startCooldown() {
        remainingCooldown = cooldown;
    }

    public void update(double deltaTime) {
        remainingCooldown = Math.max(
            0, remainingCooldown - deltaTime
        );
    }

    public void render(Graphics2D g2d, int sun) {
        Graphics2D g = (Graphics2D) g2d.create();

        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;

        g.setColor(new Color(238, 222, 174));
        g.fillRoundRect(x, y, w, h, 12, 12);

        if(icon != null){
            g.drawImage(icon, x + w - 54, y + 12, 46, 50, null);
        }
        
        g.setColor(new Color(45, 70, 35));
        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.drawString(plantType, x + 12, y + 25);

        g.setFont(new Font("Arial", Font.PLAIN, 13));
        HudOverlay.drawSunIcon(g, x + 22, y + 47, 6);

        g.setColor(new Color(45, 70, 35));
        g.drawString(String.valueOf(cost), x + 40, y + 52);

        if (!isAvailable(sun)) {
            g.setColor(new Color(0, 0, 0, 100));
            g.fillRoundRect(x, y, w, h, 12, 12);
        }

        if (remainingCooldown > 0) {
            g.setColor(Color.WHITE);
            g.drawString(
                (int) Math.ceil(remainingCooldown) + "s",
                x + w - 35, y + 52
            );
        }

        g.setColor(selected
            ? Color.YELLOW
            : new Color(90, 75, 45));

        g.drawRoundRect(x, y, w, h, 12, 12);
        g.dispose();
    }

    public static SeedCard[] createDefaultCards() {
        return new SeedCard[] {
            new SeedCard("PEASHOOTER",
                GameConstants.PEASHOOTER_COST,
                GameConstants.PEASHOOTER_COOLDOWN,
                15, 90),

            new SeedCard("SUNFLOWER",
                GameConstants.SUNFLOWER_COST,
                GameConstants.SUNFLOWER_COOLDOWN,
                15, 180),

            new SeedCard("WALLNUT",
                GameConstants.WALLNUT_COST,
                GameConstants.WALLNUT_COOLDOWN,
                15, 270),

            new SeedCard("CHERRYBOMB",
                GameConstants.CHERRYBOMB_COST,
                GameConstants.CHERRYBOMB_COOLDOWN,
                15, 360),

            new SeedCard("SNOWPEA",
                GameConstants.SNOWPEA_COST,
                GameConstants.SNOWPEA_COOLDOWN,
                15, 450)
        };
    }
}
