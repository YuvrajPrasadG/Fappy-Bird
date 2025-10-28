import java.awt.*;
import java.util.Random;

public class Pipe {

    private static final int DEFAULT_SPEED = 5;
    private static final Color PIPE_COLOR = new Color(34, 139, 34);

    public int x;
    public final int width = 80;
    public final int gap = 220;
    public int topHeight;
    public boolean passed = false;

    private final int speed;
    private static final Random rand = new Random();

    public Pipe(int startX, int panelHeight) {
        this(startX, panelHeight, DEFAULT_SPEED);
    }

    public Pipe(int startX, int panelHeight, int speed) {
        this.x = startX;
        this.speed = speed;

        int minTop = 40;
        int maxTop = Math.max(panelHeight - gap - 120, minTop + 1);
        this.topHeight = minTop + rand.nextInt(maxTop - minTop);
    }

    public void update() {
        x -= speed;
    }

    public boolean isOffScreen() {
        return x + width < 0;
    }

    public Rectangle getTopRect() {
        return new Rectangle(x, 0, width, topHeight);
    }

    public Rectangle getBottomRect(int panelHeight) {
        return new Rectangle(x, topHeight + gap, width, panelHeight - (topHeight + gap));
    }

    public void draw(Graphics g, int panelHeight) {
        g.setColor(PIPE_COLOR);
        g.fillRect(x, 0, width, topHeight);
        g.fillRect(x, topHeight + gap, width, panelHeight - (topHeight + gap));
    }
}
