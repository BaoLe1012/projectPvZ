
public abstract class Plant extends GameObject implements Damageable {
    protected int health;
    protected int maxHealth;
    protected int cost;
    protected int row;
    protected int col;

    //constructor
    public Plant(double x, double y, int row, int col, int maxHealth, int cost) {
        super(x+5, y+5, GameConstants.CELL_WIDTH -10, GameConstants.CELL_HEIGHT - 10); // Width and height can be initialized to 0 for now
        this.cost = cost;
        this.row = row;
        this.col = col;
        this.health = maxHealth;
        this.maxHealth = maxHealth;
    }

    //method to apply damage to the plant
    @Override
    public void takeDamage(int amount) {
        if(isDestroyed()) {
            return;
        }
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            destroy(); // active = false to LawnGrid clear the plant
        }
    }

    //method to check if the plant is destroyed
    @Override
    public boolean isDestroyed() {
            return this.health <= 0 || !this.active;
        }
    
    @Override
    public int getHealth() {
        return this.health;
    }

    public boolean isAlive(){
        return !isDestroyed();
    }
    
    @Override
    public int getMaxHealth() {
        return this.maxHealth;
    }

    public int getCost(){
        return this.cost;
    }

    public int getRow(){
        return this.row;
    }

    public int getCol(){
        return this.col;
    }
}