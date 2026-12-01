import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;

import javax.imageio.ImageIO;

import java.awt.Color;
import java.awt.Graphics2D;

public class ResourceManager {
    private static ResourceManager instance;
    private final Map<String, BufferedImage> imageCache;
    private ResourceManager(){
        imageCache = new java.util.HashMap<>();
    }

    public static synchronized ResourceManager getInstance() {
        if (instance == null) {
            instance = new ResourceManager();
        }
        return instance;
    }

    //reads an image from the cache or loads it if not present
    public BufferedImage getImage(String relativePath){
        if(imageCache.containsKey(relativePath)){
            return imageCache.get(relativePath);
        }
        String fullPath = "resources/images/" + relativePath;

        try{
            File file = new File(fullPath);
            if(!file.exists()){
                BufferedImage img = ImageIO.read(file);
                imageCache.put(relativePath, img);
                return img;
            }
        }
        catch(IOException e){
            System.err.println("Error loading image: " + fullPath);
        }
        BufferedImage placeholder = createPlaceholderImage(64, 64, relativePath);
        imageCache.put(relativePath, placeholder);
        return placeholder;
    }

    //creates a placeholder image with a given width, height, and label
    private BufferedImage createPlaceholderImage(int w, int h, String label){
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(new Color(100, 180, 100, 100));
        g2d.fillRect(0, 0, w, h);
        g2d.setColor(Color.WHITE);
        g2d.drawRect(0, 0, w-1, h -1);
        g2d.dispose();
        return img;
    }
    public void clearCache() {
        imageCache.clear();
    }
}
