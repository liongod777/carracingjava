import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    Timer timer;
    Random rand = new Random();

    int carX = 170, carY = 450;

    int[] enemyX = {70, 170, 270};
    int[] enemyY = {-100, -300, -500};

    int speed = 8;
    int score = 0;

    int level = 1;
    int timeLeft = 15;

    boolean gameOver = false;
    boolean levelComplete = false;

    int roadY = 0;

    // 🔥 SHIELD SYSTEM
    boolean shieldActive = false;
    int shieldX = 170, shieldY = -200;
    int shieldTimer = 0;

    int shieldsSpawned = 0;

    // IMAGES
    Image playerCar;
    Image enemyCar;

    int lastLane = 1;

    public GamePanel() {

        setFocusable(true);
        addKeyListener(this);
        setFocusTraversalKeysEnabled(false);
        requestFocus();

        playerCar = new ImageIcon(getClass().getResource("/image/rcar.png")).getImage();
        enemyCar = new ImageIcon(getClass().getResource("/image/ecar.png")).getImage();

        timer = new Timer(30, this);
        timer.start();

        new Timer(1000, e -> {
            if (!gameOver && !levelComplete) {
                timeLeft--;
                if (timeLeft <= 0) levelComplete = true;
            }
        }).start();
    }

    public void actionPerformed(ActionEvent e) {

        if (!gameOver && !levelComplete) {

            // ROAD ANIMATION
            roadY += speed;
            if (roadY > 40) roadY = 0;

            int enemyCount = Math.min(level, 3);

            // ENEMY MOVEMENT
            for (int i = 0; i < enemyCount; i++) {

                enemyY[i] += speed;

                if (enemyY[i] > 600) {

                    enemyY[i] = -200;

                    int lane;
                    do {
                        lane = rand.nextInt(3);
                    } while (lane == lastLane);

                    lastLane = lane;
                    enemyX[i] = 70 + (lane * 100);

                    score++;
                }
            }

            // 🔥 SIMPLE GUARANTEED SHIELD
            if (shieldsSpawned == 0 && level <= 4) {
                shieldY = -100;
                shieldX = 70 + (rand.nextInt(3) * 100);
                shieldsSpawned = 1;
            }

            if (shieldY >= 0) shieldY += speed;

            Rectangle player = new Rectangle(carX, carY, 60, 100);

            // COLLISION
            for (int i = 0; i < enemyCount; i++) {

                Rectangle enemy = new Rectangle(enemyX[i], enemyY[i], 60, 100);

                if (player.intersects(enemy)) {

                    if (!shieldActive) {
                        gameOver = true;
                    } else {
                        enemyY[i] = -200;
                    }
                }
            }

            // SHIELD PICK
            Rectangle shield = new Rectangle(shieldX, shieldY, 40, 40);

            if (player.intersects(shield) && shieldY > 0) {
                shieldActive = true;
                shieldY = -200;
                shieldTimer = 150;
            }

            if (shieldActive) {
                shieldTimer--;
                if (shieldTimer <= 0) shieldActive = false;
            }
        }

        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // ROAD
        g.setColor(Color.DARK_GRAY);
        g.fillRect(0, 0, 400, 600);

        g.setColor(Color.WHITE);
        for (int i = -roadY; i < getHeight(); i += 40) {
            g.fillRect(190, i, 20, 20);
        }

        // PLAYER (TRANSPARENT WHEN SHIELD)
        if (shieldActive) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        }

        g.drawImage(playerCar, carX, carY, 60, 100, null);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        // ENEMIES
        int enemyCount = Math.min(level, 3);
        for (int i = 0; i < enemyCount; i++) {
            g.drawImage(enemyCar, enemyX[i], enemyY[i], 60, 100, null);
        }

        // SHIELD VISUAL
        if (shieldY > 0) {
            g.setColor(new Color(0, 255, 100));
            g.fillOval(shieldX, shieldY, 40, 40);

            g.setColor(Color.WHITE);
            g.drawOval(shieldX - 5, shieldY - 5, 50, 50);
        }

        // UI
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, 10, 20);
        g.drawString("Level: " + level, 300, 20);
        g.drawString("Time: " + timeLeft, 170, 20);

        if (shieldActive) {
            g.drawString("SHIELD ON", 10, 40);
        }

        if (gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 30));
            g.drawString("GAME OVER", 100, 300);
            g.drawString("Press R", 150, 350);
        }

        if (levelComplete) {
            g.setFont(new Font("Arial", Font.BOLD, 25));
            g.drawString("LEVEL COMPLETE!", 80, 300);
            g.drawString("Press N", 140, 340);
            g.drawString("Press A", 140, 380);
        }
    }

    public void keyPressed(KeyEvent e) {

        if (!gameOver && !levelComplete) {

            if (e.getKeyCode() == KeyEvent.VK_LEFT && carX > 50) carX -= 20;
            if (e.getKeyCode() == KeyEvent.VK_RIGHT && carX < 290) carX += 20;
            if (e.getKeyCode() == KeyEvent.VK_UP && carY > 50) carY -= 20;
            if (e.getKeyCode() == KeyEvent.VK_DOWN && carY < 500) carY += 20;

            repaint();
        }

        if (e.getKeyCode() == KeyEvent.VK_R && gameOver) resetGame();

        if (e.getKeyCode() == KeyEvent.VK_N && levelComplete) {
            level++;
            speed += 2;
            timeLeft += 15;
            resetRound();
        }

        if (e.getKeyCode() == KeyEvent.VK_A && levelComplete) {
            level = 1;
            speed = 8;
            timeLeft = 15;
            score = 0;
            resetRound();
        }
    }

    void resetGame() {
        carX = 170;
        carY = 450;
        score = 0;
        level = 1;
        timeLeft = 15;
        speed = 8;
        gameOver = false;
        resetRound();
    }

    void resetRound() {
        levelComplete = false;
        shieldActive = false;
        shieldY = -200;
        shieldsSpawned = 0;

        for (int i = 0; i < enemyY.length; i++) {
            enemyY[i] = -200 * (i + 1);
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}
}