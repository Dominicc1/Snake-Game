import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

/**
 * SnakeGame.java
 * --------------------------------------------
 * A Java2D-based Snake game with:
 *  - Heart-shaped food ❤️
 *  - Orange snake body 🟧, green head 🟩
 *  - Pause/Resume (P) and Restart (R)
 *  - Gradual speed increase per food eaten
 *  - Smooth rendering using Java2D
 */
public class SnakeGame extends JPanel implements ActionListener, KeyListener {

    // Inner class to represent each tile (snake segment or food)
    private class Tile {
        int x, y;
        Tile(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    private final int boardWidth;
    private final int boardHeight;
    private final int tileSize = 25;

    private Tile snakeHead;
    private ArrayList<Tile> snakeBody;
    private Tile food;
    private Random random;

    private int velocityX;
    private int velocityY;
    private Timer gameLoop;
    private boolean gameOver = false;
    private boolean paused = false;
    private int score = 0;

    public SnakeGame(int boardWidth, int boardHeight) {
        this.boardWidth = boardWidth;
        this.boardHeight = boardHeight;

        setPreferredSize(new Dimension(boardWidth, boardHeight));
        setBackground(Color.black);
        setFocusable(true);
        addKeyListener(this);

        initializeGame();

        // Main game loop (runs every 100ms)
        gameLoop = new Timer(100, this);
        gameLoop.start();
    }

    /** Initialize or reset all game variables */
    private void initializeGame() {
        snakeHead = new Tile(5, 5);
        snakeBody = new ArrayList<>();
        random = new Random();
        food = new Tile(10, 10);
        placeFood();
        velocityX = 1;
        velocityY = 0;
        gameOver = false;
        paused = false;
        score = 0;
        if (gameLoop != null) gameLoop.setDelay(100);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw((Graphics2D) g);
    }

    /** Handles all Java2D drawing */
    private void draw(Graphics2D g2) {
        // Enable smooth 2D rendering
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        // Draw grid
        g2.setColor(Color.DARK_GRAY);
        for (int i = 0; i < boardWidth / tileSize; i++) {
            g2.drawLine(i * tileSize, 0, i * tileSize, boardHeight);
            g2.drawLine(0, i * tileSize, boardWidth, i * tileSize);
        }

        // Draw heart-shaped food ❤️
        g2.setColor(Color.RED);
        int fx = food.x * tileSize + tileSize / 2;
        int fy = food.y * tileSize + tileSize / 2;
        Shape heart = createHeartShape(fx, fy, tileSize / 1.2);
        g2.fill(heart);

        // Snake head (green)
        g2.setColor(new Color(0, 200, 0));
        g2.fillRoundRect(snakeHead.x * tileSize, snakeHead.y * tileSize, tileSize, tileSize, 6, 6);

        // Snake body (orange)
        g2.setColor(Color.ORANGE);
        for (Tile part : snakeBody) {
            g2.fillRoundRect(part.x * tileSize, part.y * tileSize, tileSize, tileSize, 6, 6);
        }

        // Score display
        g2.setFont(new Font("Consolas", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        g2.drawString("Score: " + score, 10, 20);

        // Overlay messages
        if (paused && !gameOver) {
            drawCenteredText(g2, "PAUSED", Color.YELLOW, 32);
        } else if (gameOver) {
            drawCenteredText(g2, "GAME OVER", Color.RED, 32);
            drawCenteredText(g2, "Press R to Restart", Color.WHITE, 18, 30);
        }
    }

    /** Helper to draw centered text on screen */
    private void drawCenteredText(Graphics2D g2, String text, Color color, int size) {
        drawCenteredText(g2, text, color, size, 0);
    }

    private void drawCenteredText(Graphics2D g2, String text, Color color, int size, int offsetY) {
        g2.setFont(new Font("Arial", Font.BOLD, size));
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(text);
        int x = (boardWidth - textWidth) / 2;
        int y = (boardHeight / 2) + offsetY;
        g2.drawString(text, x, y);
    }

    /** Create a heart shape centered at (x, y) */
    private Shape createHeartShape(double x, double y, double size) {
        Path2D.Double heart = new Path2D.Double();
        heart.moveTo(x, y);
        heart.curveTo(x - size, y - size, x - size * 1.5, y + size / 3, x, y + size);
        heart.curveTo(x + size * 1.5, y + size / 3, x + size, y - size, x, y);
        return heart;
    }

    /** Randomly place food on the board */
    private void placeFood() {
        food.x = random.nextInt(boardWidth / tileSize);
        food.y = random.nextInt(boardHeight / tileSize);
    }

    /** Update snake movement and game state */
    private void move() {
        if (paused || gameOver) return;

        // Eat food
        if (collision(snakeHead, food)) {
            snakeBody.add(new Tile(food.x, food.y));
            placeFood();
            score += 10;
            if (gameLoop.getDelay() > 40)
                gameLoop.setDelay(gameLoop.getDelay() - 2);
        }

        // Move body
        for (int i = snakeBody.size() - 1; i >= 0; i--) {
            Tile part = snakeBody.get(i);
            if (i == 0) {
                part.x = snakeHead.x;
                part.y = snakeHead.y;
            } else {
                Tile prev = snakeBody.get(i - 1);
                part.x = prev.x;
                part.y = prev.y;
            }
        }

        // Move head
        snakeHead.x += velocityX;
        snakeHead.y += velocityY;

        // Check collision with self or walls
        for (Tile part : snakeBody) {
            if (collision(snakeHead, part)) gameOver = true;
        }

        if (snakeHead.x < 0 || snakeHead.x * tileSize >= boardWidth ||
            snakeHead.y < 0 || snakeHead.y * tileSize >= boardHeight) {
            gameOver = true;
        }
    }

    private boolean collision(Tile a, Tile b) {
        return a.x == b.x && a.y == b.y;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        move();
        repaint();
        if (gameOver) gameLoop.stop();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (key == KeyEvent.VK_UP && velocityY != 1) {
            velocityX = 0; velocityY = -1;
        } else if (key == KeyEvent.VK_DOWN && velocityY != -1) {
            velocityX = 0; velocityY = 1;
        } else if (key == KeyEvent.VK_LEFT && velocityX != 1) {
            velocityX = -1; velocityY = 0;
        } else if (key == KeyEvent.VK_RIGHT && velocityX != -1) {
            velocityX = 1; velocityY = 0;
        } else if (key == KeyEvent.VK_P) {
            paused = !paused; // Pause/Resume
        } else if (key == KeyEvent.VK_R && gameOver) {
            initializeGame(); // Restart
            gameLoop.start();
        }
    }

    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}
}
