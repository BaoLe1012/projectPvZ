public abstract class Plant extends GameObject implements Damageable {
    protected int health;
    protected int maxHealth;
    protected  int cost;
    protected int row;
    protected int col;

    //constructor
    public Plant(int x, int y, int width, int height, int health, int maxHealth, int cost, int row, int col) {
        super(x, y, width, height);
        this.health = health;
        this.maxHealth = maxHealth;
        this.cost = cost;
        this.row = row;
        this.col = col;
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
    
    @Override
    public int getMaxHealth() {
        return this.maxHealth;
    }

}