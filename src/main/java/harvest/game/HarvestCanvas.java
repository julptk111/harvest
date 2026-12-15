package harvest.game;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import harvest.entity.Player;
import harvest.world.VillageMap;

/**
 * Main game loop and 240x320 portrait renderer.
 *
 * The renderer uses MIDP primitives for the first prototype. Replacing these
 * shapes with sprite sheets later will not change the world or input APIs.
 */
public final class HarvestCanvas extends GameCanvas implements Runnable {
    private static final int KEY_UP = 1;
    private static final int KEY_DOWN = 2;
    private static final int KEY_LEFT = 4;
    private static final int KEY_RIGHT = 8;
    private static final int KEY_INTERACT = 16;

    private static final int HEADER_HEIGHT = 26;
    private static final int FOOTER_HEIGHT = 18;
    private static final int TARGET_FRAME_MS = 33;

    private final VillageMap village;
    private final Player player;

    private Thread gameThread;
    private boolean running;
    private boolean paused;
    private int inputMask;
    private boolean interactWasDown;
    private int frame;
    private int messageTimer;
    private String message;

    public HarvestCanvas() {
        super(false);
        setFullScreenMode(true);
        village = new VillageMap();
        player = new Player(15 * VillageMap.TILE_SIZE, 18 * VillageMap.TILE_SIZE);
        message = "Welcome to Willowbrook!";
    }

    public synchronized void resumeGame() {
        paused = false;
        if (gameThread == null) {
            running = true;
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    public synchronized void pauseGame() {
        paused = true;
    }

    public synchronized void stopGame() {
        running = false;
        paused = false;
        if (gameThread != null) {
            gameThread.interrupt();
            gameThread = null;
        }
    }

    public void run() {
        while (running) {
            long start = System.currentTimeMillis();

            if (!paused) {
                updateGame();
                renderGame();
            }

            long elapsed = System.currentTimeMillis() - start;
            long sleep = TARGET_FRAME_MS - elapsed;
            if (sleep > 0) {
                try {
                    Thread.sleep(sleep);
                } catch (InterruptedException e) {
                    // The loop checks running again after an interrupt.
                }
            }
        }
    }

    private void updateGame() {
        int keys = readInput();
        int dx = 0;
        int dy = 0;

        if ((keys & KEY_LEFT) != 0) {
            dx -= 2;
        }
        if ((keys & KEY_RIGHT) != 0) {
            dx += 2;
        }
        if ((keys & KEY_UP) != 0) {
            dy -= 2;
        }
        if ((keys & KEY_DOWN) != 0) {
            dy += 2;
        }

        player.move(dx, dy, village);
        player.updateAnimation(dx != 0 || dy != 0);

        boolean interactDown = (keys & KEY_INTERACT) != 0;
        if (interactDown && !interactWasDown) {
            message = "A new day begins in Willowbrook.";
            messageTimer = 90;
        }
        interactWasDown = interactDown;

        if (messageTimer > 0) {
            messageTimer--;
        }
        frame++;
    }

    private synchronized int readInput() {
        return inputMask;
    }

    protected synchronized void keyPressed(int keyCode) {
        inputMask |= keyToMask(keyCode);
    }

    protected synchronized void keyReleased(int keyCode) {
        inputMask &= ~keyToMask(keyCode);
    }

    private int keyToMask(int keyCode) {
        if (keyCode == UP || keyCode == KEY_NUM2) {
            return KEY_UP;
        }
        if (keyCode == DOWN || keyCode == KEY_NUM8) {
            return KEY_DOWN;
        }
        if (keyCode == LEFT || keyCode == KEY_NUM4) {
            return KEY_LEFT;
        }
        if (keyCode == RIGHT || keyCode == KEY_NUM6) {
            return KEY_RIGHT;
        }
        if (keyCode == FIRE || keyCode == KEY_NUM5 || keyCode == KEY_NUM0) {
            return KEY_INTERACT;
        }
        return 0;
    }

    private void renderGame() {
        Graphics g = getGraphics();
        if (g == null) {
            return;
        }
        drawScene(g);
        flushGraphics();
    }

    protected void paint(Graphics g) {
        drawScene(g);
    }

    private void drawScene(Graphics g) {
        int width = getWidth();
        int height = getHeight();
        int viewHeight = height - HEADER_HEIGHT - FOOTER_HEIGHT;

        g.setColor(0x20382C);
        g.fillRect(0, 0, width, height);

        int cameraX = player.getX() - width / 2;
        int cameraY = player.getY() - viewHeight / 2;
        cameraX = clamp(cameraX, 0, village.getPixelWidth() - width);
        cameraY = clamp(cameraY, 0, village.getPixelHeight() - viewHeight);

        village.draw(g, cameraX, cameraY, HEADER_HEIGHT, viewHeight, width);
        player.draw(g, player.getX() - cameraX, HEADER_HEIGHT + player.getY() - cameraY);

        drawHeader(g, width);
        drawFooter(g, width, height);
        if (messageTimer > 0) {
            drawMessage(g, width, height);
        }
    }

    private void drawHeader(Graphics g, int width) {
        g.setColor(0x243D34);
        g.fillRect(0, 0, width, HEADER_HEIGHT);
        g.setColor(0xDDF0C7);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.drawString("HARVEST CHRONICLES", 6, 3, Graphics.TOP | Graphics.LEFT);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.setColor(0xB9D7A6);
        g.drawString("DAY 1   SPRING   06:00", 6, 14, Graphics.TOP | Graphics.LEFT);
    }

    private void drawFooter(Graphics g, int width, int height) {
        g.setColor(0x243D34);
        g.fillRect(0, height - FOOTER_HEIGHT, width, FOOTER_HEIGHT);
        g.setColor(0xE5E8C9);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.drawString("MOVE: 2/4/6/8     TALK: 5", 6, height - FOOTER_HEIGHT + 4,
                Graphics.TOP | Graphics.LEFT);
    }

    private void drawMessage(Graphics g, int width, int height) {
        int boxY = height - FOOTER_HEIGHT - 34;
        g.setColor(0x263E35);
        g.fillRect(5, boxY, width - 10, 28);
        g.setColor(0xD9E8C7);
        g.drawRect(5, boxY, width - 11, 27);
        g.setColor(0xFFFFFF);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.drawString(message, 10, boxY + 8, Graphics.TOP | Graphics.LEFT);
    }

    private int clamp(int value, int minimum, int maximum) {
        if (maximum < minimum) {
            return minimum;
        }
        if (value < minimum) {
            return minimum;
        }
        if (value > maximum) {
            return maximum;
        }
        return value;
    }
}
