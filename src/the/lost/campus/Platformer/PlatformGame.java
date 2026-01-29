
package the.lost.campus.Platformer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import the.lost.campus.HomePage3;

public class PlatformGame extends JPanel implements ActionListener, KeyListener {

    // Game Stats
    private int currentLevel = 1;
    private final int MAX_LEVELS = 10;
    private int health = 3;
    private int points = 0;
    private int timeLeft = 60;
    private int timerCounter = 0;

    // UI Components
    private final JButton homeButton = new JButton("Home");

    // Player
    private int playerX = 50, playerY = 450;
    private double velX = 0, velY = 0; 
    private boolean isJumping = false;
    
    // Enemy
    private double enemyX = 400, enemyY = 400;
    private double enemySpeed = 1.5;

    // World
    private int goalX, goalY;
    private List<Rectangle> platforms = new ArrayList<>();
    private Color levelColor;
    private Timer gameTimer;
    private Random random = new Random();

    public PlatformGame() {
        this.setPreferredSize(new Dimension(1370, 768));
        this.setFocusable(true);
        this.setLayout(null); // REQUIRED for setBounds to work
        this.addKeyListener(this);

        // --- Home Button Setup ---
        // Positioning it at the top left (x=10, y=10)
        homeButton.setBounds(10, 10, 100, 30);
        homeButton.setFocusable(false); // Prevents button from stealing keyboard focus
        homeButton.addActionListener(e -> goHome());
        this.add(homeButton);

        loadLevel(currentLevel);
        
        gameTimer = new Timer(16, this);
        gameTimer.start();
    }

    private void goHome() {
        gameTimer.stop();
        Window ancestor = SwingUtilities.getWindowAncestor(this);
        if (ancestor != null) {
            ancestor.dispose(); 
        }
        // Open the Home Page
        HomePage3 nextPanel = new HomePage3();
        nextPanel.setVisible(true);
    }

    private void loadLevel(int level) {
        platforms.clear();
        timeLeft = 60; 
        velY = 0;
        velX = 0; 
        playerX = 50; 
        playerY = 400;
        isJumping = false;

        enemySpeed = 1.0 + (level * 0.2);
        levelColor = new Color(20 + (Math.min(level * 20, 150)), 30, 60);
        
        platforms.add(new Rectangle(0, 500, 150, 20));

        switch(level) {
            case 1:
                platforms.add(new Rectangle(250, 400, 100, 20));
                platforms.add(new Rectangle(450, 300, 100, 20));
                platforms.add(new Rectangle(650, 200, 150, 20));
                goalX = 700; goalY = 160;
                enemyX = 800; enemyY = 100;
                break;
            // ... (keep your other cases 2-10 here)
            default:
                platforms.add(new Rectangle(250, 400, 100, 20));
                goalX = 700; goalY = 160;
                break;
        }
    }

    private void restartGame() {
        currentLevel = 1;
        health = 3;
        points = 0;
        loadLevel(currentLevel);
        gameTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        this.setBackground(levelColor);

        // Draw World
        g.setColor(Color.LIGHT_GRAY);
        for (Rectangle rect : platforms) g.fillRect(rect.x, rect.y, rect.width, rect.height);

        g.setColor(Color.YELLOW);
        g.fillOval(goalX, goalY, 30, 30);

        g.setColor(Color.RED);
        g.fillRect((int)enemyX, (int)enemyY, 30, 30);

        g.setColor(Color.CYAN);
        g.fillRect(playerX, (int)playerY, 30, 30);

        // HUD - Shifted text to the right to make room for the Home Button
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0, 0, 1370, 50);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        
        // Started x at 120 to avoid overlapping the button
        g.drawString("LEVEL: " + currentLevel, 130, 30);
        g.drawString("HEALTH: " + health, 250, 30);
        g.drawString("POINTS: " + points, 400, 30);
        g.drawString("TIME: " + timeLeft + "s", 550, 30);
        g.drawString("PRESS 'R' TO RESTART", 850, 30);

        if (health <= 0) {
            g.setColor(new Color(0,0,0,200));
            g.fillRect(0,0,1370,768);
            g.setColor(Color.RED);
            g.drawString("GAME OVER! PRESS R", 600, 350);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (health <= 0) return;

        playerX += velX;
        playerY += velY;
        velY += 0.8;

        // Enemy AI
        if (enemyX < playerX) enemyX += enemySpeed;
        else enemyX -= enemySpeed;
        if (enemyY < playerY) enemyY += enemySpeed;
        else enemyY -= enemySpeed;

        // Collision logic
        Rectangle playerRect = new Rectangle(playerX, (int)playerY, 30, 30);
        for (Rectangle rect : platforms) {
            if (playerRect.intersects(rect)) {
                Rectangle intersection = playerRect.intersection(rect);
                if (intersection.height < intersection.width) {
                    if (playerY < rect.y) { 
                        playerY = rect.y - 30;
                        velY = 0;
                        isJumping = false;
                    } else { 
                        playerY = rect.y + rect.height;
                        velY = 0;
                    }
                } else {
                    if (playerX < rect.x) playerX = rect.x - 30;
                    else playerX = rect.x + rect.width;
                }
            }
        }

        // Enemy Collision
        Rectangle eRect = new Rectangle((int)enemyX, (int)enemyY, 30, 30);
        if (playerRect.intersects(eRect)) {
            health--;
            playerX = 50; playerY = 400; 
            if (health <= 0) gameTimer.stop();
        }

        // Timer
        timerCounter++;
        if (timerCounter >= 60) {
            timeLeft--;
            timerCounter = 0;
            if (timeLeft <= 0) health = 0;
        }

        if (playerY > 768) { health--; playerX = 50; playerY = 400; }

        checkGoal();
        repaint();
    }

    private void checkGoal() {
        if (new Rectangle(playerX, (int)playerY, 30, 30).intersects(new Rectangle(goalX, goalY, 30, 30))) {
            gameTimer.stop();
            askTrivia();
        }
    }

    private void askTrivia() {
        int a = random.nextInt(currentLevel * 5) + 2;
        int b = random.nextInt(currentLevel * 5) + 2;
        String input = JOptionPane.showInputDialog(this, "ANSWER: " + a + " + " + b);

        if (input != null && input.equals(String.valueOf(a + b))) {
            points += (timeLeft * 10);
            if (currentLevel < MAX_LEVELS) {
                currentLevel++;
                loadLevel(currentLevel);
            } else {
                JOptionPane.showMessageDialog(this, "YOU WIN! FINAL SCORE: " + points);
                goHome();
            }
        } else {
            health--;
            JOptionPane.showMessageDialog(this, "WRONG! -1 HEALTH");
        }
        if (health > 0) gameTimer.start();
        else repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_A) velX = -6;
        if (code == KeyEvent.VK_D) velX = 6;
        if ((code == KeyEvent.VK_W || code == KeyEvent.VK_SPACE) && !isJumping) {
            velY = -15; isJumping = true;
        }
        if (code == KeyEvent.VK_R) restartGame();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_A || e.getKeyCode() == KeyEvent.VK_D) velX = 0;
    }

    @Override public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame f = new JFrame("Math Runner Pro");
        f.add(new PlatformGame());
        f.pack();
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}