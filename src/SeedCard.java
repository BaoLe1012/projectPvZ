import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.BasicStroke;
import java.awt.*;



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
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;

        g.setColor(new Color(20, 15,5, 130));
        g.fillRoundRect(x +3, y +4, w, h, 14, 14);

        GradientPaint cardBg = new GradientPaint(x, y, new Color(248, 235, 190), x, y + h, new Color(222, 200, 148) );
        g.setPaint(cardBg);
        g.fillRoundRect(x, y, w, h, 14, 14);

        int iconX = x +w - 58;
        int iconY=y+10;
        int iconW = 50;
        int iconH = 56;

        if(icon != null){
            g.drawImage(icon, iconX, iconY, iconW, iconH, null);
        }
        
        g.setColor(new Color(55, 35, 15));
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString(plantType, x + 10, y + 23);

        HudOverlay.drawSunIcon(g2d, x+20, y+49, 7);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        //HudOverlay.drawSunIcon(g, x + 22, y + 47, 6);

        String costStr = String.valueOf(cost);
        g.setColor(new Color(255,255, 255, 150));
        //g.drawString(String.valueOf(cost), x + 40, y + 52);
        g.drawString(costStr, x+36, y+55);

        if(remainingCooldown >0 && cooldown >0){
            g.setColor(new Color(0, 0, 0, 110));
            g.fillRoundRect(x, y, w, h, 14, 14);
        
        //fil color for bar time count
        double ratio = Math.min(1.0, remainingCooldown / cooldown);
        int cdHeight = (int) (h* ratio);
        g.setColor(new Color(0, 0, 0, 95));
        g.fillRoundRect(x, y, w, cdHeight, 14, 14);

        //appear numer of seconds countdown
        String cdText= String.format("%.1fs", remainingCooldown);
        g.setFont(new Font("Arial", Font.BOLD, 22));
        FontMetrics fm = g.getFontMetrics();
        int textX = x + (w- fm.stringWidth(cdText)) / 2;
        int textY = y + (h - fm.getHeight()) / 2 + fm.getAscent(); 

        g.setColor(Color.BLACK);
        g.drawString(cdText, textX + 2, textY + 2);
        g.setColor(new Color(255, 230, 85));
        g.drawString(cdText, textX, textY);

        } else if (sun < cost) {
            g.setColor(new Color(0, 0, 0, 95));
            g.fillRoundRect(x, y, w, h, 14, 14);
        }

        //around make yellow color when mouse choose
        if (selected) {
            g.setStroke(new BasicStroke(3.2f));
            g.setColor(new Color(255, 215, 0));
        } else {
            g.setStroke(new BasicStroke(2.2f));
            g.setColor(new Color(85, 55, 25));
        }
        g.drawRoundRect(x, y, w, h, 14, 14);

        g.dispose();
    }
    /* 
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
*/
    public static SeedCard[] createDefaultCards() {
        return new SeedCard[] {
            new SeedCard("PEASHOOTER",
                GameConstants.PEASHOOTER_COST,
                GameConstants.PEASHOOTER_COOLDOWN,
                15, 85),

            new SeedCard("SUNFLOWER",
                GameConstants.SUNFLOWER_COST,
                GameConstants.SUNFLOWER_COOLDOWN,
                15, 172),

            new SeedCard("WALLNUT",
                GameConstants.WALLNUT_COST,
                GameConstants.WALLNUT_COOLDOWN,
                15, 259),

            new SeedCard("CHERRYBOMB",
                GameConstants.CHERRYBOMB_COST,
                GameConstants.CHERRYBOMB_COOLDOWN,
                15, 346),

            new SeedCard("SNOWPEA",
                GameConstants.SNOWPEA_COST,
                GameConstants.SNOWPEA_COOLDOWN,
                15, 433)
        };
    }
}
