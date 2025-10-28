import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    private final int PANEL_WIDTH = 800;
    private final int PANEL_HEIGHT = 600;
    private final int BIRD_X = 100;
    private final int BIRD_WIDTH = 40;
    private final int BIRD_HEIGHT = 30;
    private final int GROUND_Y = 580;

    private int birdY = 250;
    private double velocity = 0;
    private final double GRAVITY = 0.6;
    private final double FLAP_STRENGTH = -8;

    private List<Pipe> pipes;
    private int score = 0;
    private boolean gameOver = false;
    private boolean started = false;

    private Timer timer;
    private ScoreDAO scoreDAO;

    public GamePanel(ScoreDAO dao) {
        this.scoreDAO = dao;
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(new Color(135, 206, 235)); // sky blue

        pipes = new ArrayList<>();
        timer = new Timer(20, this); // ~50 FPS

        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        // Add first pipe
        pipes.add(new Pipe(400, PANEL_HEIGHT));
    }

    public void start() {
        resetGame();
        timer.start();
        requestFocusInWindow();
    }

    private void resetGame() {
        birdY = 250;
        velocity = 0;
        pipes.clear();
        pipes.add(new Pipe(400, PANEL_HEIGHT));
        score = 0;
        gameOver = false;
        started = false;
    }

    private void addPipe() {
        int lastX = pipes.get(pipes.size() - 1).x;
        pipes.add(new Pipe(lastX + 300, PANEL_HEIGHT));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (started && !gameOver) {
            velocity += GRAVITY;
            birdY += velocity;

            // Bound bird vertically
            if (birdY > GROUND_Y - BIRD_HEIGHT) {
                birdY = GROUND_Y - BIRD_HEIGHT;
                gameOver = true;
            }
            if (birdY < 0) {
                birdY = 0;
                velocity = 0;
            }

            List<Pipe> toRemove = new ArrayList<>();
            for (Pipe pipe : pipes) {
                pipe.update();
                if (pipe.isOffScreen()) {
                    toRemove.add(pipe);
                }
            }
            pipes.removeAll(toRemove);

            if (pipes.size() < 4) {
                addPipe();
            }

            Rectangle birdRect = new Rectangle(BIRD_X, birdY, BIRD_WIDTH, BIRD_HEIGHT);
            for (Pipe pipe : pipes) {
                if (pipe.getTopRect().intersects(birdRect) || pipe.getBottomRect(PANEL_HEIGHT).intersects(birdRect)) {
                    gameOver = true;
                }
                if (!pipe.passed && pipe.x + pipe.width < BIRD_X) {
                    pipe.passed = true;
                    score++;
                }
            }

            if (gameOver) {
                timer.stop();
                scoreDAO.saveScore(score);
            }
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw bird
        g.setColor(Color.YELLOW);
        g.fillOval(BIRD_X, birdY, BIRD_WIDTH, BIRD_HEIGHT);

        // Draw pipes
        for (Pipe pipe : pipes) {
            pipe.draw(g, PANEL_HEIGHT);
        }

        // Draw ground
        g.setColor(Color.ORANGE);
        g.fillRect(0, GROUND_Y, PANEL_WIDTH, 20);

        // Draw score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.drawString("Score: " + score, 10, 30);

        // Draw messages
        g.setFont(new Font("Arial", Font.BOLD, 24));
        if (!started && !gameOver) {
            g.drawString("Press SPACE to Start", 280, 300);
        } else if (gameOver) {
            g.drawString("Game Over! Press SPACE to Restart", 180, 300);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            if (!started) {
                started = true;
                timer.start();
            } else if (gameOver) {
                resetGame();
                started = true;
                timer.start();
            }
            velocity = FLAP_STRENGTH;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}
}
