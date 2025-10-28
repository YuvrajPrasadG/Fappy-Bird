import java.awt.*;
import javax.swing.*;

public class Bird {
    public int x, y;
    public final int WIDTH = 40;
    public final int HEIGHT = 30;
    private double velocity = 0;
    private final double gravity = 0.6;
    private final double flapStrength = -8;
    private Image birdImage;

    /**
     * Constructs a bird positioned at (x, y).
     * Loads the bird image from given file path.
     */
    public Bird(int x, int y) {
        this.x = x;
        this.y = y;
        birdImage = new ImageIcon("500-5001041_flappy-bird-images-flappy-bird-pngtransparent-png.png").getImage();
    }

    /** Causes the bird to flap (jump up). */
    public void flap() {
        velocity = flapStrength;
    }

    /** Updates bird position for each frame applying gravity and velocity. */
    public void update() {
        velocity += gravity;
        y += velocity;

        // Prevent the bird from going below the ground (assuming ground at y=570)
        if (y > 600 - HEIGHT) {
            y = 600 - HEIGHT;
            velocity = 0;
        }

        // Prevent the bird from going above the top of the window
        if (y < 0) {
            y = 0;
            velocity = 0;
        }
    }

    /** Draws the bird using its image on the provided Graphics context. */
    public void draw(Graphics g) {
        g.drawImage(birdImage, x, y, WIDTH, HEIGHT, null);
    }

    /** Returns the bounding rectangle for collision detection. */
    public Rectangle getBounds() {
        return new Rectangle(x, y, WIDTH, HEIGHT);
    }
}
