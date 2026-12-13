import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame menuFrame = new JFrame("Plants vs Zombies");
            menuFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            menuFrame.setResizable(false);

            MenuPanel menuPanel = new MenuPanel(
                // 1. Start Game
                () -> {
                    try {
                        WaveManager waveManager = new WaveManager(EntityFactory::createZombie)
                                .loadDefaultLevel();
                        GameWindow gameWindow = new GameWindow(waveManager);
                        menuFrame.setVisible(false);
                        gameWindow.start();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(menuFrame, "Lỗi khi vào game: " + ex.getMessage());
                    }
                },
                // 2. Load Game
                () -> {
                    try {
                        WaveManager waveManager = new WaveManager(EntityFactory::createZombie)
                                .loadDefaultLevel();
                        GameWindow gameWindow = new GameWindow(waveManager);
                        if (gameWindow.loadGame()) {
                            menuFrame.setVisible(false);
                            gameWindow.start();
                        } else {
                            SoundManager.getInstance().playMusic("menu_bgm.wav");
                            JOptionPane.showMessageDialog(
                                menuFrame,
                                "Chưa có dữ liệu game đã lưu!",
                                "Thông báo",
                                JOptionPane.INFORMATION_MESSAGE
                            );
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(menuFrame, "Lỗi khi tải game: " + ex.getMessage());
                    }
                },
                // 3. Exit
                () -> System.exit(0)
            );

            menuFrame.add(menuPanel);
            menuFrame.pack();
            menuFrame.setLocationRelativeTo(null);
            menuFrame.setVisible(true);
        });
    }
}