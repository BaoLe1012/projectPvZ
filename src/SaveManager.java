import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class SaveManager {

    private final Path saveFile;

    public SaveManager() {
        this(Path.of(
            System.getProperty("user.home"),
            ".projectPvZ",
            "savegame.properties"
        ));
    }

    public SaveManager(Path saveFile) {
        this.saveFile = saveFile;
    }

    public boolean hasSave() {
        return Files.isRegularFile(saveFile);
    }

    public void save(Properties state)
            throws IOException {

        Path parent = saveFile.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (OutputStream output =
                Files.newOutputStream(saveFile)) {

            state.store(output, "Plants vs Zombies");
        }
    }

    public Properties load() throws IOException {
        Properties state = new Properties();

        try (InputStream input =
                Files.newInputStream(saveFile)) {

            state.load(input);
        }

        return state;
    }

    public void deleteSave() throws IOException {
        Files.deleteIfExists(saveFile);
    }
}
