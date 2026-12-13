import java.awt.Graphics2D;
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
    protected Image walkSprite;
    protected Image eatSprite;

    public Zombie(double x, double y, int row, int maxHealth, double speed, int damage, String walkImagePath, String eatImagePath) {
        super(x, y-20, GameConstants.CELL_WIDTH +25 , GameConstants.CELL_HEIGHT +35);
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

        this.walkSprite = ResourceManager.getInstance().getAnimatedImage(walkImagePath);
        this.eatSprite = ResourceManager.getInstance().getAnimatedImage(eatImagePath);
     //   this.sprite= ResourceManager.getInstance().getAnimatedImage(imagePath);
    }
    public Zombie(double x, double y, int row, int maxHealth, double speed, int damage, String imagePath){
        this(x, y, row, maxHealth, speed, damage, imagePath, imagePath);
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
                SoundManager.getInstance().playSound("eat.wav");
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
        if(target != null && target.isActive() ){
            this.targetPlant = target;
            this.isAttacking = true;
        }
        else {
            this.targetPlant = null;
            this.isAttacking= false;
           // this.attackTimer= 0;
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
        Image currentSprite = (isAttacking && eatSprite != null) ? eatSprite : walkSprite;
        if (currentSprite == null) return;

        if (!isSlowed) {
            g2d.drawImage(currentSprite, (int) x, (int) y, width, height, null);
        } else {
            java.awt.image.BufferedImage tinted = new java.awt.image.BufferedImage(
                width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB
            );
            Graphics2D tg = tinted.createGraphics();
            tg.drawImage(currentSprite, 0, 0, width, height, null);
            tg.setComposite(java.awt.AlphaComposite.SrcAtop);
            tg.setColor(new java.awt.Color(0, 180, 255, 110));
            tg.fillRect(0, 0, width, height);
            tg.dispose();

            g2d.drawImage(tinted, (int) x, (int) y, null);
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
