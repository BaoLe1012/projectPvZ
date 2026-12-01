public interface Damageable {
    // Method to apply damage to the object
    void takeDamage(int damage);

    boolean isDestroyed();

    int getHealth();
    
    int getMaxHealth();
}

