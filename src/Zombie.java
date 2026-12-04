import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Image;

public abstract class Zombie extends GameObject implements Damageable {
    protected int health;
    protected int maxHealth;
    protected double baseSpeed;
    protected double currentSpeed;
    protected int damage;
    protected int row;

    protected Plant targetPlant;
    protected boolean isAttacking;
    protected double attackTimer;
    protected static final double ATTACK_INTERVAL= 1.0;

    protected boolean isSlowed;
    protected double slowTimer;
    protected static final double SLOW_DURATION = 4.0;

    protected Image sprite;

    public Zombie(double x, double y, int row, int maxHealth, double speed, int damage, String imagePath) {
        super(x, y, GameConstants.CELL_WIDTH, GameConstants.CELL_HEIGHT +15);
        this.row= row;
        this.maxHealth = maxHealth;
        this.health= maxHealth;
        this.baseSpeed = speed; 
        this.currentSpeed= speed;
        this.damage=damage;

        this.targetPlant = null;
        this.isAttacking=false;
        this.attackTimer=0;
        this.isSlowed=false;
        this.slowTimer=0;

        this.sprite= ResourceManager.getInstance().getAnimatedImage(imagePath);
    }

    @Override
    public void update(double deltaTime) {
        // cout time slow
        if(isSlowed){
            slowTimer -= deltaTime;
            if(slowTimer <=0){
                isSlowed=false;
                currentSpeed= baseSpeed; // return the base speed when end freeze
            }
        }
        //if no blocking, countine to left
        if( !isAttacking || targetPlant==null || targetPlant.isDestroyed() ){
            this.isAttacking= false;
            this.targetPlant = null;
            this.x -= currentSpeed*deltaTime;
        } else {
            //eating ( include freeze)
            double effectiveDelta = isSlowed ? deltaTime * 0.5 : deltaTime;
            attackTimer += effectiveDelta;

            if(attackTimer >= ATTACK_INTERVAL){
                attackTimer=0;
                targetPlant.takeDamage(this.damage);
            }
        }
    }

    //call fuct Collision when reach plant
    public int tryAttacking(){
        if(isAttacking && attackTimer >= ATTACK_INTERVAL){
            attackTimer = 0;
            return this.damage;
        }
        return 0;
    }

    public void setTarget( Plant target){
        if(target != null && !target.isDestroyed() ){
            this.targetPlant = target;
            this.isAttacking = true;
        }
        else {
            this.targetPlant = null;
            this.isAttacking= false;
            this.attackTimer= 0;
        }
    }

    //apply slow
    public void applySlow(){
        this.isSlowed=true;
        this.slowTimer=SLOW_DURATION;
        this.currentSpeed=this.baseSpeed*0.5;
    }

    @Override
    public void render(Graphics2D g2d) {
        if (sprite != null) {
            g2d.drawImage(sprite, (int)x, (int)y, width, height, null);
        }
        if(isSlowed){
            g2d.setColor(new Color(0, 150,225, 80));
            g2d.fillRect((int)x, (int)y, width, height);
        }
    }

    //link interface damageable
    @Override
    public void takeDamage(int amount) {
        if(isDestroyed()){
            return ;
        }
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            destroy();
        }
    }

    @Override
    public boolean isDestroyed(){
        return this.health <= 0 || !this.active;
    }

    public boolean isActive(){
        return !isDestroyed();
    }

    @Override
    public int getHealth() {
        return this.health;
    }

    @Override
    public  int getMaxHealth(){
        return this.maxHealth;
    }
    
    //getter and setter for Collision Manager
    public int getRow(){
        return row;
    }

    public boolean isAttacking(){
        return isAttacking;
    }

    public void setAttacking( boolean attacking){
        this.isAttacking= attacking;
        if(!attacking){
            this.attackTimer= 0;// reset frame eating when zombie done or walk
        }
    }
}
