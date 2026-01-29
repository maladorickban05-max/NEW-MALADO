package the.lost.campus.Maze;


import javax.swing.*;


import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

import the.lost.campus.HomePage3;
public class MazeGame extends JFrame implements KeyListener, ActionListener, MouseMotionListener {
    private double posX, posY;
    private double dirX, dirY;
    private double planeX, planeY;

    private int lives;
    private boolean gameOver;
    private boolean gameWon;

    private double enemyX, enemyY; 
    private final double enemySpeed = 0.04; 
    private BufferedImage enemyTexture;
    private double exitX, exitY; 

    private final Rectangle homeButtonRect = new Rectangle(20, 100, 120, 40);

    private final int[][] worldMap = {
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1},
            {1,0,0,0,1,0,0,0,0,0,1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,0,0,0,0,1},
            {1,0,1,0,1,0,1,1,1,0,1,0,1,1,1,1,1,1,0,1,0,1,1,1,1,0,1,1,1,0,1,0,1,1},
            {1,0,1,0,0,0,0,0,0,0,0,0,1,0,0,0,0,1,0,0,0,0,0,0,1,0,0,0,1,0,1,0,0,1},
            {1,0,1,1,1,1,1,0,1,1,1,0,1,1,0,1,0,1,0,1,0,1,0,0,1,0,1,1,1,0,1,0,0,1},
            {1,0,0,0,0,0,1,0,0,0,1,0,0,0,0,1,0,1,0,1,0,1,1,0,1,0,1,0,0,0,1,1,0,1},
            {1,1,1,1,1,0,1,1,1,0,1,1,1,0,0,0,0,0,0,1,0,0,1,0,1,0,1,1,0,1,1,0,0,1},
            {1,0,1,0,1,0,0,0,0,0,0,0,1,1,0,1,0,1,0,0,0,0,1,0,0,0,0,0,0,1,0,0,0,1},
            {1,0,1,0,1,1,0,1,1,0,1,0,1,0,0,1,0,0,0,1,0,0,1,0,1,1,0,1,0,1,0,1,0,1},
            {1,0,0,0,0,0,0,0,1,0,1,0,1,0,1,1,0,1,0,1,1,0,1,1,1,0,0,1,0,1,0,1,0,1},
            {1,1,0,1,1,0,1,1,1,0,1,1,1,0,0,1,1,1,0,0,0,0,0,0,0,0,1,1,0,0,0,1,0,1},
            {1,0,0,1,0,0,0,0,1,0,0,0,0,0,0,0,0,1,1,1,0,1,1,0,1,1,1,0,0,1,0,1,0,1},
            {1,0,1,1,0,1,1,0,1,1,1,1,1,1,0,1,0,0,0,1,0,0,1,0,1,0,0,0,1,1,0,1,0,1},
            {1,0,0,1,0,0,1,0,0,0,0,0,1,0,0,1,0,1,0,1,0,0,1,0,1,0,1,1,1,0,0,1,0,1},
            {1,1,0,1,1,0,1,0,0,1,1,0,1,1,1,1,0,1,0,1,1,1,1,0,1,0,0,0,0,0,1,1,0,1},
            {1,0,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,0,1,0,0,0,0,0,1},
            {1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1}
    };

    private final javax.swing.Timer gameLoop;
    private boolean moveF, moveB, moveL, moveR;

    public MazeGame() {
        try {
            enemyTexture = ImageIO.read(new File("wega.jpg"));
        } catch (Exception e) {}

        restartGame(); // Initialize variables
        
        setTitle("3D Maze - [F] Home | [G] Restart");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        addMouseMotionListener(this);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (homeButtonRect.contains(e.getPoint())) goToHomePage();
            }
        });

        setCursor(getToolkit().createCustomCursor(
            new BufferedImage(3, 3, BufferedImage.TYPE_INT_ARGB), new Point(0,0), "null"));

        JPanel displayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                render3D(g);
                drawUI(g);
            }
        };

        add(displayPanel);
        addKeyListener(this);
        gameLoop = new javax.swing.Timer(16, this);
        gameLoop.start();
        setVisible(true);
    }

    private void restartGame() {
        posX = 2; posY = 2;
        dirX = -1; dirY = 0;
        planeX = 0; planeY = 0.66;
        lives = 3;
        gameOver = false;
        gameWon = false;
        enemyX = 3.0; enemyY = 2.0;
        spawnEscapeRoute();
    }

    private void goToHomePage() {
        gameLoop.stop();
        this.dispose();
        new HomePage3().setVisible(true); 
    }

    // ... [spawnEscapeRdoute, render3D, drawSprite, updateAI, findNextStep remain the same] ...

    private void spawnEscapeRoute() {
        Random rand = new Random();
        ArrayList<Point> validSpots = new ArrayList<>();
        for (int i = 0; i < worldMap.length; i++) {
            for (int j = 0; j < worldMap[0].length; j++) {
                if (worldMap[i][j] == 0) {
                    double dist = Math.sqrt(Math.pow(i - posX, 2) + Math.pow(j - posY, 2));
                    if (dist > 15) validSpots.add(new Point(i, j));
                }
            }
        }
        if (!validSpots.isEmpty()) {
            Point p = validSpots.get(rand.nextInt(validSpots.size()));
            exitX = p.x + 0.5;
            exitY = p.y + 0.5;
        }
    }

    private void render3D(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        double[] zBuffer = new double[w];
        g.setColor(new Color(10, 10, 15)); g.fillRect(0, 0, w, h / 2);
        g.setColor(new Color(30, 30, 30)); g.fillRect(0, h / 2, w, h / 2);
        for (int x = 0; x < w; x++) {
            double cameraX = 2 * x / (double) w - 1;
            double rayDirX = dirX + planeX * cameraX;
            double rayDirY = dirY + planeY * cameraX;
            int mapX = (int) posX, mapY = (int) posY;
            double dDX = Math.abs(1 / rayDirX), dDY = Math.abs(1 / rayDirY);
            double sDX, sDY;
            int stepX, stepY, hit = 0, side = 0;
            if (rayDirX < 0) { stepX = -1; sDX = (posX - mapX) * dDX; }
            else { stepX = 1; sDX = (mapX + 1.0 - posX) * dDX; }
            if (rayDirY < 0) { stepY = -1; sDY = (posY - mapY) * dDY; }
            else { stepY = 1; sDY = (mapY + 1.0 - posY) * dDY; }
            while (hit == 0) {
                if (sDX < sDY) { sDX += dDX; mapX += stepX; side = 0; }
                else { sDY += dDY; mapY += stepY; side = 1; }
                if (worldMap[mapX][mapY] > 0) hit = 1;
            }
            double pwd = (side == 0) ? (mapX - posX + (1 - stepX) / 2.0) / rayDirX : (mapY - posY + (1 - stepY) / 2.0) / rayDirY;
            zBuffer[x] = pwd;
            int lH = (int) (h / pwd);
            g.setColor((side == 1) ? new Color(0, 80, 180) : new Color(0, 50, 130));
            g.drawLine(x, -lH / 2 + h / 2, x, lH / 2 + h / 2);
        }
        drawSprite(g, exitX, exitY, null, Color.GREEN, w, h, zBuffer);
        drawSprite(g, enemyX, enemyY, enemyTexture, Color.RED, w, h, zBuffer);
    }

    private void drawSprite(Graphics g, double sX, double sY, BufferedImage tex, Color fallback, int w, int h, double[] zBuf) {
        double rX = sX - posX, rY = sY - posY;
        double invDet = 1.0 / (planeX * dirY - dirX * planeY);
        double tX = invDet * (dirY * rX - dirX * rY);
        double tY = invDet * (-planeY * rX + planeX * rY);
        if (tY <= 0.1) return;
        int screenX = (int)((w / 2) * (1 + tX / tY));
        int sH = Math.abs((int)(h / tY)), sW = Math.abs((int)(h / tY));
        int dStartX = -sW / 2 + screenX;
        for (int stripe = dStartX; stripe < dStartX + sW; stripe++) {
            if (stripe > 0 && stripe < w && tY < zBuf[stripe]) {
                if (tex != null) {
                    int txX = (int)(256 * (stripe - dStartX) * tex.getWidth() / sW) / 256;
                    g.drawImage(tex, stripe, -sH / 2 + h / 2, stripe + 1, sH / 2 + h / 2, txX, 0, txX + 1, tex.getHeight(), null);
                } else {
                    g.setColor(fallback);
                    g.drawLine(stripe, -sH / 2 + h / 2, stripe, sH / 2 + h / 2);
                }
            }
        }
    }

    private void updateAI() {
        double dist = Math.sqrt(Math.pow(posX - enemyX, 2) + Math.pow(posY - enemyY, 2));
        if (dist < 0.5) {
            lives--;
            enemyX = exitX; enemyY = exitY;
            if (lives <= 0) gameOver = true;
            return;
        }
        int startX = (int)enemyX, startY = (int)enemyY;
        int targetX = (int)posX, targetY = (int)posY;
        Point nextStep = findNextStep(startX, startY, targetX, targetY);
        double targetWorldX = nextStep.x + 0.5;
        double targetWorldY = nextStep.y + 0.5;
        double angle = Math.atan2(targetWorldY - enemyY, targetWorldX - enemyX);
        enemyX += Math.cos(angle) * enemySpeed;
        enemyY += Math.sin(angle) * enemySpeed;
    }

    private Point findNextStep(int sx, int sy, int tx, int ty) {
        if (sx == tx && sy == ty) return new Point(sx, sy);
        Queue<Point> q = new LinkedList<>();
        Map<Point, Point> parentMap = new HashMap<>();
        Point start = new Point(sx, sy);
        q.add(start);
        parentMap.put(start, null);
        int[] dx = {1, -1, 0, 0};
        int[] dy = {0, 0, 1, -1};
        while (!q.isEmpty()) {
            Point curr = q.poll();
            if (curr.x == tx && curr.y == ty) {
                Point step = curr;
                while (parentMap.get(step) != null && !parentMap.get(step).equals(start)) {
                    step = parentMap.get(step);
                }
                return step;
            }
            for (int i = 0; i < 4; i++) {
                Point next = new Point(curr.x + dx[i], curr.y + dy[i]);
                if (next.x >= 0 && next.x < worldMap.length && next.y >= 0 && next.y < worldMap[0].length 
                    && worldMap[next.x][next.y] == 0 && !parentMap.containsKey(next)) {
                    parentMap.put(next, curr);
                    q.add(next);
                }
            }
        }
        return new Point(sx, sy);
    }

    private void drawUI(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        String hearts = "";
        for (int i = 0; i < lives; i++) hearts += "❤";
        g.drawString("LIVES: " + hearts, 20, 30);
        g.drawString("[F] Home  [G] Restart", 20, 55);

        if(gameOver) {
            g.setColor(Color.RED); g.setFont(new Font("Arial", Font.BOLD, 80));
            g.drawString("CAUGHT", 230, 300);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Press 'G' to Try Again", 290, 340);
        }
        if(gameWon) {
            g.setColor(Color.GREEN); g.setFont(new Font("Arial", Font.BOLD, 80));
            g.drawString("ESCAPED", 200, 300);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver || gameWon) return;
        updateAI();
        double mS = 0.07;
        if (moveF) {
            if (worldMap[(int)(posX + dirX * mS)][(int)posY] == 0) posX += dirX * mS;
            if (worldMap[(int)posX][(int)(posY + dirY * mS)] == 0) posY += dirY * mS;
        }
        if (moveB) {
            if (worldMap[(int)(posX - dirX * mS)][(int)posY] == 0) posX -= dirX * mS;
            if (worldMap[(int)posX][(int)(posY - dirY * mS)] == 0) posY -= dirY * mS;
        }
        if (moveL) {
            if (worldMap[(int)(posX - dirY * mS)][(int)posY] == 0) posX -= dirY * mS;
            if (worldMap[(int)posX][(int)(posY + dirX * mS)] == 0) posY += dirX * mS;
        }
        if (moveR) {
            if (worldMap[(int)(posX + dirY * mS)][(int)posY] == 0) posX += dirY * mS;
            if (worldMap[(int)posX][(int)(posY - dirX * mS)] == 0) posY -= dirX * mS;
        }
        if (Math.sqrt(Math.pow(posX - exitX, 2) + Math.pow(posY - exitY, 2)) < 0.7) gameWon = true;
        repaint();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int diff = e.getX() - centerX;
        if (diff != 0) {
            double rotationSpeed = diff * 0.004;
            double oldDirX = dirX;
            dirX = dirX * Math.cos(-rotationSpeed) - dirY * Math.sin(-rotationSpeed);
            dirY = oldDirX * Math.sin(-rotationSpeed) + dirY * Math.cos(-rotationSpeed);
            double oldPlaneX = planeX;
            planeX = planeX * Math.cos(-rotationSpeed) - planeY * Math.sin(-rotationSpeed);
            planeY = oldPlaneX * Math.sin(-rotationSpeed) + planeY * Math.cos(-rotationSpeed);
            try {
                new Robot().mouseMove(getLocationOnScreen().x + centerX, getLocationOnScreen().y + centerY);
            } catch (Exception ex) {}
        }
    }

    @Override public void mouseDragged(MouseEvent e) { mouseMoved(e); }
    
    @Override public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W) moveF = true;
        if (k == KeyEvent.VK_S) moveB = true;
        if (k == KeyEvent.VK_A) moveL = true;
        if (k == KeyEvent.VK_D) moveR = true;
        
        // NEW HOTKEYS
        if (k == KeyEvent.VK_F) goToHomePage();
        if (k == KeyEvent.VK_G) restartGame();
    }

    @Override public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W) moveF = false;
        if (k == KeyEvent.VK_S) moveB = false;
        if (k == KeyEvent.VK_A) moveL = false;
        if (k == KeyEvent.VK_D) moveR = false;
    }
    @Override public void keyTyped(KeyEvent e) {}
    public static void main(String[] args) { new MazeGame(); }
}