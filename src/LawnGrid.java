
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Bãi cỏ 5 hàng x 9 cột. Quản lý việc quy đổi tọa độ pixel <-> ô
 * và lưu cây đang đứng ở mỗi ô.
 */
public class LawnGrid {

    public static final int ROWS = GameConstants.GRID_ROWS;
    public static final int COLS = GameConstants.GRID_COLUMNS;
    public static final int CELL_WIDTH = GameConstants.CELL_WIDTH;
    public static final int CELL_HEIGHT = GameConstants.CELL_HEIGHT;

    /** Góc trên-trái của bãi cỏ trong cửa sổ. */
    public static final int OFFSET_X = GameConstants.GRID_OFFSET_X;
    public static final int OFFSET_Y = GameConstants.GRID_OFFSET_Y;

    private static final Color GRASS_LIGHT = new Color(110, 190, 70);
    private static final Color GRASS_DARK = new Color(90, 170, 55);

    private final Plant[][] cells = new Plant[ROWS][COLS];
    private final BufferedImage background;

    public LawnGrid(){
        this.background = ResourceManager.getInstance().getImage("ui/lawn_bg.png");
    }

    // ---------- Quy đổi tọa độ ----------

    /** Trả về hàng chứa tọa độ y, hoặc -1 nếu nằm ngoài bãi cỏ. */
    public int rowAt(int y) {
        int row = (y - OFFSET_Y) / CELL_HEIGHT;
        return (y >= OFFSET_Y && row < ROWS) ? row : -1;
    }

    /** Trả về cột chứa tọa độ x, hoặc -1 nếu nằm ngoài bãi cỏ. */
    public int colAt(int x) {
        int col = (x - OFFSET_X) / CELL_WIDTH;
        return (x >= OFFSET_X && col < COLS) ? col : -1;
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public static int cellX(int col) {
        return OFFSET_X + col * CELL_WIDTH;
    }

    public static int cellY(int row) {
        return OFFSET_Y + row * CELL_HEIGHT;
    }

    /** Tọa độ y ở giữa hàng — dùng để đặt zombie / đạn. */
    public static int rowCenterY(int row) {
        return cellY(row) + CELL_HEIGHT / 2;
    }

    /** Mép phải bãi cỏ — nơi zombie xuất hiện. */
    public static int rightEdge() {
        return OFFSET_X + COLS * CELL_WIDTH;
    }

    /** Mép trái bãi cỏ — zombie vượt qua đây là thua. */
    public static int leftEdge() {
        return OFFSET_X;
    }

    // ---------- Quản lý cây ----------

    public boolean isOccupied(int row, int col) {
        return isInside(row, col) && cells[row][col] != null;
    }

    /** Đặt cây vào ô. Trả về false nếu ô không hợp lệ hoặc đã có cây. */
    public boolean placePlant(Plant plant, int row, int col) {
        if (!isInside(row, col) || cells[row][col] != null) {
            return false;
        }
        cells[row][col] = plant;
        return true;
    }

    public Plant getPlant(int row, int col) {
        return isInside(row, col) ? cells[row][col] : null;
    }

    public void removePlant(int row, int col) {
        if (isInside(row, col)) {
            cells[row][col] = null;
        }
    }

    /** Xóa các cây đã chết khỏi lưới. */
    public void removeDeadPlants() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (cells[r][c] != null && !cells[r][c].isActive()) {
                    cells[r][c] = null;
                }
            }
        }
    }

    public void clear() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                cells[r][c] = null;
            }
        }
    }

    // ---------- Vẽ ----------

    /** Vẽ nền cỏ dạng bàn cờ và ô đang được trỏ chuột (nếu có). */
    public void draw(Graphics2D g, int hoverRow, int hoverCol) {
        if(background != null){
            g.drawImage( background, 0 ,0, GameConstants.SCREEN_WIDTH, GameConstants.SCREEN_HEIGHT,null);
        } else{
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                g.setColor((r + c) % 2 == 0 ? GRASS_LIGHT : GRASS_DARK);
                g.fillRect(cellX(c), cellY(r), CELL_WIDTH, CELL_HEIGHT);
            }
        }
    }

        if (isInside(hoverRow, hoverCol)) {
            g.setColor(isOccupied(hoverRow, hoverCol)
                    ? new Color(255, 0, 0, 70)
                    : new Color(255, 255, 255, 70));
            g.fillRect(cellX(hoverCol), cellY(hoverRow), CELL_WIDTH, CELL_HEIGHT);
        }
    }
}
