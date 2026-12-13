public class EntityFactory {

    public static Plant createPlant(String type, int row, int col){
        if(type == null){
            return null;
        }

        double x= GameConstants.GRID_OFFSET_X + col*GameConstants.CELL_WIDTH;
        double y = GameConstants.GRID_OFFSET_Y +row*GameConstants.CELL_HEIGHT;

        switch (type.toUpperCase()) {
            case "SUNFLOWER":
                return new Sunflower(x, y, row, col);
            case "PEASHOOTER":
                return new Peashooter(x, y, row, col);
            case "SNOW_PEA":
            case "SNOWPEA":
                return new SnowPea(x, y, row, col);
            case "WALLNUT":
                return new WallNut(x, y, row, col);
            case "CHERRY_BOMB":
            case "CHERRYBOMB":
                return new CherryBomb(x, y, row, col);       
            default:
                return null;
        }
    }

    public static Zombie createZombie(String type, int row){
            if(type == null){
                return null;
            }
            double spawnX= GameConstants.SCREEN_WIDTH;
            double spawnY=GameConstants.GRID_OFFSET_Y+ row * GameConstants.CELL_HEIGHT - 15;

            switch (type.toUpperCase()) {
                case "NORMAL":
                    return new NormalZombie(spawnX, spawnY, row);
                case "CONE":    
                case "CONEHEAD":
                    return new ConeheadZombie(spawnX, spawnY, row);
                case "BUCKET":    
                case "BUCKETHEAD":
                    return new BucketheadZombie(spawnX, spawnY, row);   
                default:
                    return null;
            }
    }

    public static LawnMower createLawnMower(int row) {
        double x = GameConstants.GRID_OFFSET_X - 70;
        double y = GameConstants.GRID_OFFSET_Y + row * GameConstants.CELL_HEIGHT + 5;
        return new LawnMower(x, y, row);
    }
}
