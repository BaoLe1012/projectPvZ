import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class LawnMower extends GameObject {
    private int row;
    private boolean triggered;
    private double speed;
    private BufferedImage sprite;

    public LawnMower(double x, double y, int row){
        super( x , y, GameConstants.CELL_WIDTH - 10, GameConstants.CELL_HEIGHT - 10);
        this.row=row;
        this.triggered= false;
        this.speed = GameConstants.LAWNMOWER_SPEED;
        this.sprite = ResourceManager.getInstance().getImage("ui/lawnmower.png");
    }

    public void trigger(){
        if(!triggered){
            this.triggered= true;
        }
    }

    @Override
    public void update( double deltaTime){
        if(triggered){
            this.x += speed*deltaTime;
            if(this.x > GameConstants.SCREEN_WIDTH){
                destroy();
            }
        }
    }

    @Override
    public void render(Graphics2D g2d){
        if(sprite != null){
            g2d.drawImage(sprite, (int)x, (int)y, width, height, null);
        }
    }

    public int getRow(){
        return row;
    }

    public boolean isTriggered(){
        return triggered;
    }
}
