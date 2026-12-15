package harvest.game;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.GameCanvas;
import harvest.entity.Player;
import harvest.world.VillageMap;

/** Portrait game loop. No footer HUD: Android J2ME keypads often cover it. */
public final class HarvestCanvas extends GameCanvas implements Runnable {
    private static final int KEY_UP = 1, KEY_DOWN = 2, KEY_LEFT = 4;
    private static final int KEY_RIGHT = 8, KEY_INTERACT = 16;
    private static final int HEADER_HEIGHT = 34;
    private static final int TARGET_FRAME_MS = 33;

    private final VillageMap village;
    private final Player player;
    private Thread gameThread;
    private volatile boolean running;
    private volatile boolean paused;
    private int inputMask;
    private boolean interactWasDown;
    private int messageTimer;
    private String message;

    public HarvestCanvas() {
        super(false);
        setFullScreenMode(true);
        village = new VillageMap();
        player = new Player(15 * VillageMap.TILE_SIZE + 8,
                18 * VillageMap.TILE_SIZE + 8);
        message = "Welcome to Willowbrook!";
        messageTimer = 100;
    }

    public synchronized void resumeGame() {
        paused = false;
        if (gameThread == null) {
            running = true;
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    public synchronized void pauseGame() { paused = true; }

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
            long sleep = TARGET_FRAME_MS - (System.currentTimeMillis() - start);
            if (sleep > 0) {
                try { Thread.sleep(sleep); }
                catch (InterruptedException e) { }
            }
        }
    }

    private void updateGame() {
        int keys = readInput();
        int dx = 0, dy = 0;
        if ((keys & KEY_LEFT) != 0) dx -= 2;
        if ((keys & KEY_RIGHT) != 0) dx += 2;
        if ((keys & KEY_UP) != 0) dy -= 2;
        if ((keys & KEY_DOWN) != 0) dy += 2;

        player.move(dx, dy, village);
        player.updateAnimation(dx != 0 || dy != 0);

        boolean interactDown = (keys & KEY_INTERACT) != 0;
        if (interactDown && !interactWasDown) {
            message = "The village is full of life today.";
            messageTimer = 75;
        }
        interactWasDown = interactDown;
        if (messageTimer > 0) messageTimer--;
    }

    private synchronized int readInput() { return inputMask; }
    protected synchronized void keyPressed(int keyCode) {
        inputMask |= keyToMask(keyCode);
    }
    protected synchronized void keyReleased(int keyCode) {
        inputMask &= ~keyToMask(keyCode);
    }

    private int keyToMask(int keyCode) {
        if (keyCode == UP || keyCode == KEY_NUM2) return KEY_UP;
        if (keyCode == DOWN || keyCode == KEY_NUM8) return KEY_DOWN;
        if (keyCode == LEFT || keyCode == KEY_NUM4) return KEY_LEFT;
        if (keyCode == RIGHT || keyCode == KEY_NUM6) return KEY_RIGHT;
        if (keyCode == FIRE || keyCode == KEY_NUM5 || keyCode == KEY_NUM0)
            return KEY_INTERACT;
        return 0;
    }

    private void renderGame() {
        Graphics g = getGraphics();
        if (g == null) return;
        drawScene(g);
        flushGraphics();
    }

    public void paint(Graphics g) { drawScene(g); }

    private void drawScene(Graphics g) {
        int width = getWidth();
        int height = getHeight();
        int viewHeight = height - HEADER_HEIGHT;
        g.setColor(0x20382C);
        g.fillRect(0, 0, width, height);

        int cameraX = clamp(player.getX() - width / 2, 0,
                village.getPixelWidth() - width);
        int cameraY = clamp(player.getY() - viewHeight / 2, 0,
                village.getPixelHeight() - viewHeight);

        village.drawGround(g, cameraX, cameraY, HEADER_HEIGHT, viewHeight, width);
        village.drawTrees(g, cameraX, cameraY, HEADER_HEIGHT, viewHeight,
                width, player.getY(), false);
        player.draw(g, player.getX() - cameraX,
                HEADER_HEIGHT + player.getY() - cameraY);
        village.drawTrees(g, cameraX, cameraY, HEADER_HEIGHT, viewHeight,
                width, player.getY(), true);

        drawHeader(g, width);
        if (messageTimer > 0) drawMessage(g, width);
    }

    private void drawHeader(Graphics g, int width) {
        g.setColor(0x1B302A);
        g.fillRect(0, 0, width, HEADER_HEIGHT);
        g.setColor(0xDDEBCB);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.drawString("SPRING 01   MON   06:00", 6, 2, Graphics.TOP | Graphics.LEFT);
        drawStatusBar(g, "HP", 6, 19, 56, 0xD95F5A);
        drawStatusBar(g, "MP", 82, 19, 56, 0x5C9BD2);
        drawStatusBar(g, "ST", 158, 19, width - 166, 0x8DBD59);
    }

    private void drawStatusBar(Graphics g, String label, int x, int y,
            int barWidth, int color) {
        g.setColor(0xDDEBCB);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_BOLD, Font.SIZE_SMALL));
        g.drawString(label, x, y - 3, Graphics.TOP | Graphics.LEFT);
        g.setColor(0x101D19);
        g.fillRect(x + 15, y, barWidth - 15, 6);
        g.setColor(color);
        g.fillRect(x + 16, y + 1, (barWidth - 17) * 9 / 10, 4);
    }

    private void drawMessage(Graphics g, int width) {
        int boxY = HEADER_HEIGHT + 4;
        g.setColor(0x263E35);
        g.fillRect(5, boxY, width - 10, 24);
        g.setColor(0xD9E8C7);
        g.drawRect(5, boxY, width - 11, 23);
        g.setColor(0xFFFFFF);
        g.setFont(Font.getFont(Font.FACE_SYSTEM, Font.STYLE_PLAIN, Font.SIZE_SMALL));
        g.drawString(message, 10, boxY + 6, Graphics.TOP | Graphics.LEFT);
    }

    private int clamp(int value, int minimum, int maximum) {
        if (maximum < minimum) return minimum;
        if (value < minimum) return minimum;
        if (value > maximum) return maximum;
        return value;
    }
}
