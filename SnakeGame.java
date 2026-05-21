import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {
    private static final int TILE_SIZE = 25;
    private static final int COLS = 25;
    private static final int ROWS = 25;
    private static final int WIDTH = COLS * TILE_SIZE;
    private static final int HEIGHT = ROWS * TILE_SIZE + 60;
    private static final int INITIAL_SPEED = 120;

    private final LinkedList<Point> snake = new LinkedList<>();
    private Point food;
    private char direction = 'R';
    private char nextDirection = 'R';
    private boolean running = true;
    private boolean paused = false;
    private int score;
    private final Timer timer;
    private final Random rand = new Random();
    private final Font gameFont = new Font("Monospaced", Font.BOLD, 18);
    private final Font titleFont = new Font("Monospaced", Font.BOLD, 14);

    public SnakeGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(30, 30, 30));
        setFocusable(true);
        addKeyListener(this);

        initGame();
        timer = new Timer(INITIAL_SPEED, this);
        timer.start();
    }

    private void initGame() {
        snake.clear();
        snake.add(new Point(COLS / 2, ROWS / 2));
        snake.add(new Point(COLS / 2 - 1, ROWS / 2));
        snake.add(new Point(COLS / 2 - 2, ROWS / 2));
        direction = 'R';
        nextDirection = 'R';
        spawnFood();
        score = 0;
        running = true;
        paused = false;
    }

    private void spawnFood() {
        do {
            int x = rand.nextInt(COLS);
            int y = rand.nextInt(ROWS);
            food = new Point(x, y);
        } while (snake.contains(food));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !paused) {
            direction = nextDirection;
            move();
        }
        repaint();
    }

    private void move() {
        Point head = snake.getFirst();
        Point newHead = switch (direction) {
            case 'U' -> new Point(head.x, head.y - 1);
            case 'D' -> new Point(head.x, head.y + 1);
            case 'L' -> new Point(head.x - 1, head.y);
            case 'R' -> new Point(head.x + 1, head.y);
            default -> new Point(head.x, head.y);
        };

        // wall collision
        if (newHead.x < 0 || newHead.x >= COLS || newHead.y < 0 || newHead.y >= ROWS) {
            running = false;
            return;
        }

        // self collision (check against all body except tail, since tail moves)
        if (snake.contains(newHead) && !newHead.equals(snake.getLast())) {
            running = false;
            return;
        }

        snake.addFirst(newHead);

        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
            int newDelay = Math.max(50, INITIAL_SPEED - score / 2);
            timer.setDelay(newDelay);
        } else {
            snake.removeLast();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // info bar
        g.setColor(new Color(50, 50, 50));
        g.fillRect(0, 0, WIDTH, 55);

        g.setColor(Color.WHITE);
        g.setFont(titleFont);
        g.drawString("SCORE: " + score, 15, 25);
        g.drawString("SPEED: " + (INITIAL_SPEED - timer.getDelay()) / 2 + "%", 15, 45);

        g.drawString("↑↓←→  MOVE | P  PAUSE | R  RESTART", 200, 25);
        String status = running ? (paused ? "PAUSED" : "RUNNING") : "GAME OVER";
        g.setColor(running ? (paused ? Color.YELLOW : Color.GREEN) : Color.RED);
        g.drawString(status, 200, 45);

        // game area background
        g.setColor(new Color(20, 20, 20));
        g.fillRect(0, 55, WIDTH, HEIGHT - 55);

        // grid lines
        g.setColor(new Color(40, 40, 40));
        for (int i = 0; i <= COLS; i++) {
            g.drawLine(i * TILE_SIZE, 55, i * TILE_SIZE, HEIGHT);
        }
        for (int i = 0; i <= ROWS; i++) {
            g.drawLine(0, 55 + i * TILE_SIZE, WIDTH, 55 + i * TILE_SIZE);
        }

        // food
        g.setColor(new Color(255, 60, 60));
        g.fillOval(food.x * TILE_SIZE + 2, 55 + food.y * TILE_SIZE + 2, TILE_SIZE - 4, TILE_SIZE - 4);
        g.setColor(new Color(255, 120, 120));
        g.fillOval(food.x * TILE_SIZE + 5, 55 + food.y * TILE_SIZE + 5, TILE_SIZE - 10, TILE_SIZE - 10);

        // snake
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            int x = p.x * TILE_SIZE;
            int y = 55 + p.y * TILE_SIZE;
            float brightness = 1.0f - (float) i / (snake.size() + 10);
            g.setColor(new Color(0, (int)(180 * brightness), (int)(100 * brightness)));
            g.fillRoundRect(x + 1, y + 1, TILE_SIZE - 2, TILE_SIZE - 2, 6, 6);

            if (i == 0) {
                // eyes
                g.setColor(Color.WHITE);
                int eyeSize = 5;
                int[][] eyes = switch (direction) {
                    case 'R' -> new int[][]{{17, 7}, {17, 15}};
                    case 'L' -> new int[][]{{4, 7}, {4, 15}};
                    case 'U' -> new int[][]{{7, 4}, {15, 4}};
                    case 'D' -> new int[][]{{7, 17}, {15, 17}};
                    default -> new int[][]{{17, 7}, {17, 15}};
                };
                for (int[] eye : eyes) {
                    g.fillOval(x + eye[0], y + eye[1], eyeSize, eyeSize);
                }
                g.setColor(Color.BLACK);
                for (int[] eye : eyes) {
                    g.fillOval(x + eye[0] + 1, y + eye[1] + 1, eyeSize - 2, eyeSize - 2);
                }
            }
        }

        // game over overlay
        if (!running) {
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRect(0, 55, WIDTH, HEIGHT - 55);
            g.setColor(Color.RED);
            g.setFont(gameFont);
            String msg = "GAME OVER";
            int msgW = g.getFontMetrics().stringWidth(msg);
            g.drawString(msg, (WIDTH - msgW) / 2, HEIGHT / 2 + 40);
            g.setFont(titleFont);
            String hint = "Press R to restart";
            int hintW = g.getFontMetrics().stringWidth(hint);
            g.drawString(hint, (WIDTH - hintW) / 2, HEIGHT / 2 + 65);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> { if (direction != 'D') nextDirection = 'U'; }
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> { if (direction != 'U') nextDirection = 'D'; }
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> { if (direction != 'R') nextDirection = 'L'; }
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> { if (direction != 'L') nextDirection = 'R'; }
            case KeyEvent.VK_P -> { if (running) paused = !paused; }
            case KeyEvent.VK_R -> initGame();
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            frame.add(new SnakeGame());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
