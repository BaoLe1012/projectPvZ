import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class Sun extends GameObject {
    
    private final int value;
    private final double targetY;
    private double lifeTimer= 10.0; //disappear after 10s
    private static final double FALL_SPEED= 60;
    private final BufferedImage sprite;

    public Sun(double x, double y, double targetY) {
        super(x, y, 44, 44);
        this.value= GameConstants.SUN_VALUE;
        this.targetY = targetY;
        this.sprite= ResourceManager.getInstance().getImage("ui/sun.png");
    }

    //contructor default
    public Sun(int x, int y){
        this(x,y,y);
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
        if(!isActive()) return ;

        if(this.y < targetY){
            this.y += FALL_SPEED *deltaTime;
            if(this.y > targetY){
                this.y = targetY;
            }
        } else {
            //reach botom then start countdown 10s to disappear
            lifeTimer -= deltaTime;
            if(lifeTimer <= 0){
            destroy();
            }
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        if (!isActive()) {
            return;
        }
        if(sprite != null){
            g2d.drawImage(sprite, (int)x, (int)y, width, height, null);
            return ;
        }

        Graphics2D g = (Graphics2D) g2d.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setColor(Color.ORANGE);
        g.fillOval((int)x, (int) y, width, height);

        g.setColor(Color.YELLOW);
        g.fillOval((int)x + 5,(int) y + 5, width - 10, height - 10);

        g.dispose();
    }
}
