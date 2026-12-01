public class GameConstant {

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
    public static final int SUN_VALUE = 5;

    //Plant costs
    public static final int PEASHOOTER_COST = 100;
    public static final int SUNFLOWER_COST = 50;
    public static final int WALLNUT_COST = 50;
    public static final int CHERRYBOMB_COST = 150;
    public static final int SNOWPEA_COST = 175;

    //time buy plants
    public static final double PLANT_COOLDOWN = 5.0; // seconds
    public static final double SUNFLOWER_COOLDOWN = 7.0; // seconds
    public static final double WALLNUT_COOLDOWN = 10.0; // seconds
    public static final double CHERRYBOMB_COOLDOWN = 15.0; // seconds
    public static final double SNOWPEA_COOLDOWN = 20.0; // seconds

    //HP of plants
    public static final int PEASHOOTER_HP = 100;
    public static final int SUNFLOWER_HP = 50;
    public static final int WALLNUT_HP = 300;
    public static final int CHERRYBOMB_HP = 200;
    public static final int SNOWPEA_HP = 150;

    //HP of zombies
    public static final int BASIC_ZOMBIE_HP = 100;
    public static final int CONEHEAD_ZOMBIE_HP = 200;

    //speed of zombies
    public static final double BASIC_ZOMBIE_SPEED = 0.5; // pixels per frame
    public static final double CONEHEAD_ZOMBIE_SPEED = 0.3; // pixels per frame

    //speed of bullets
    public static final double PEASHOOTER_BULLET_SPEED = 5.0; // pixels per frame

    //damage of bullets
    public static final int PEASHOOTER_BULLET_DAMAGE = 20;
    public static final int SNOWPEA_BULLET_DAMAGE = 15;

    //spawn intervals for zombies
    public static final double BASIC_ZOMBIE_SPAWN_INTERVAL = 5.0; // seconds
    public static final double CONEHEAD_ZOMBIE_SPAWN_INTERVAL = 10.0; // seconds
}
