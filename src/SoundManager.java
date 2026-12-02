import java.io.File;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class SoundManager {

    private static final SoundManager instance =
        new SoundManager();

    private Clip musicClip;

    private SoundManager() {
    }

    public static SoundManager getInstance() {
        return instance;
    }

    private Clip loadClip(String fileName) {
        File file = new File(
            "resources/sounds/" + fileName
        );

        if (!file.isFile()) {
            return null;
        }

        Clip clip = null;

        try (AudioInputStream audio =
                AudioSystem.getAudioInputStream(file)) {

            clip = AudioSystem.getClip();
            clip.open(audio);

            return clip;

        } catch (IOException |
                 UnsupportedAudioFileException |
                 LineUnavailableException e) {

            if (clip != null) {
                clip.close();
            }

            System.err.println(
                "Cannot load sound: " + fileName
            );

            return null;
        }
    }

    public void playSound(String fileName) {
        Clip clip = loadClip(fileName);

        if (clip == null) {
            return;
        }

        clip.addLineListener(event -> {
            if (event.getType() == LineEvent.Type.STOP) {
                clip.close();
            }
        });

        clip.start();
    }

    public void playMusic(String fileName) {
        stopMusic();

        musicClip = loadClip(fileName);

        if (musicClip != null) {
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void stopMusic() {
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
        }
    }
}
