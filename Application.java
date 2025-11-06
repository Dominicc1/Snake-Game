import javax.swing.*;

/**
 * App.java
 * --------------------------------------------
 * Launches the SnakeGame in a JFrame window.
 * Keep both files (App.java + SnakeGame.java)
 * in the same package or source folder.
 */
public class App {
    public static void main(String[] args) {
        int boardWidth = 600;
        int boardHeight = boardWidth;

        JFrame frame = new JFrame("Snake Game ❤️ – Java2D");
        SnakeGame snakeGame = new SnakeGame(boardWidth, boardHeight);

        frame.add(snakeGame);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        snakeGame.requestFocus(); // ensures key input works
    }
}
