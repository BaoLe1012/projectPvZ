import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class GameObject {
    protected double x;
    protected double y;
    protected int width;
    protected int height;
    protected boolean active = true;

    public GameObject(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }
    // Abstract methods to be implemented by subclasses
    public abstract void update(double deltaTime);
    public abstract void render(Graphics2D g2d);

    //cretate hitbox for object
    
    public Rectangle getBounds(){
        return new Rectangle((int)x ,(int) y, width, height);
    }
    

    // Getters and setters for position and size
    public double getX() {
        return x;
    }
    public void setX(double x) {
        this.x = x;
    }
    public double getY() {
        return y;
    }
    public void setY(double y) {
        this.y = y;
    }
    public int getWidth() {
        return width;
    }
    public void setWidth(int width) {
        this.width = width;
    }
    public int getHeight() {
        return height;
    }
    public void setHeight(int height) {
        this.height = height;
    }

    //check object is alive or not
    public boolean isActive() {
        return active;
    }

    // Mark the object as inactive (destroy it)
    public void destroy() {
        this.active = false;
    }
}