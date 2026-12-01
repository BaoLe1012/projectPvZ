import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class GameObject {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected boolean active = true;

    public GameObject(int x, int y, int width, int height) {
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
        return new Rectangle(x, y, width, height);
    }

    // Getters and setters for position and size
    public int getX() {
        return x;
    }
    public void setX(int x) {
        this.x = x;
    }
    public int getY() {
        return y;
    }
    public void setY(int y) {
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