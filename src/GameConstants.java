public class GameConstants {

    //Screen dimensions
    public static final int SCREEN_WIDTH = 1024;
    public static final int SCREEN_HEIGHT = 600;

    //Game frame rate
    public static final int FPS= 60;
    public static final int FRAME_DELAY_MS = 1000 / FPS;

    //Grid size 5 rows and 9 columns
    public static final int GRID_ROWS = 5;
    public static final int GRID_COLUMNS = 9;
    public static final int GRID_OFFSET_X = 240;
    public static final int GRID_OFFSET_Y = 90;
    public static final int CELL_WIDTH = 82;
    public static final int CELL_HEIGHT = 96;

    //initial player resources
    public static final int INITIAL_SUN = 150;
    public static final int SUN_VALUE = 25;
    public static final double SKY_SUN_INTERVAL = 8.0;

    //Plant costs
    public static final int PEASHOOTER_COST = 100;
    public static final int SUNFLOWER_COST = 50;
    public static final int WALLNUT_COST = 50;
    public static final int CHERRYBOMB_COST = 150;
    public static final int SNOWPEA_COST = 175;

    //time cooldown for buying plants
    public static final double PEASHOOTER_COOLDOWN = 5.0; // seconds
    public static final double SUNFLOWER_COOLDOWN = 5.0; // seconds
    public static final double WALLNUT_COOLDOWN = 10.0; // seconds
    public static final double CHERRYBOMB_COOLDOWN = 15.0; // seconds
    public static final double SNOWPEA_COOLDOWN = 7.5; // seconds

    //HP of plants
    public static final int DEFAULT_PLANT_HP = 100;
    public static final int WALLNUT_HP = 600;

    //HP of zombies
    public static final int NORMAL_ZOMBIE_HP = 100;
    public static final int CONEHEAD_ZOMBIE_HP = 200;
    public static final int BUCKETHEAD_ZOMBIE_HP = 300;

    //damage of bullets
    public static final int PEA_DAMAGE = 25;
    public static final int SNOW_PEA_DAMAGE = 25;
    public static final int CHERRY_BOMB_DAMAGE = 1800;
    public static final int ZOMBIE_BITE_DAMAGE = 25;

    //speed of bullets and zombies
    public static final double PROJECTILE_SPEED = 300.0; // pixels per second
    public static final double ZOMBIE_BASE_SPEED = 100.0; // pixels per second
    public static final double LAWNMOWER_SPEED = 500.0; // pixels per second
    
}
