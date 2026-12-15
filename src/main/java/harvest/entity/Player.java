package harvest.entity;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;
import harvest.world.VillageMap;

/** Four-direction player with a four-frame walk cycle. */
public final class Player {
    private static final int FRAME_WIDTH = 28;
    private static final int FRAME_HEIGHT = 44;
    private int x;
    private int y;
    private int facing;
    private int animationClock;
    private int animationFrame;
    private Image spriteSheet;

    public Player(int startX, int startY) {
        x = startX;
        y = startY;
        try {
            spriteSheet = Image.createImage("/assets/player.png");
        } catch (Exception e) {
            spriteSheet = null;
        }
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public void move(int dx, int dy, VillageMap map) {
        if (dx < 0) facing = 1;
        else if (dx > 0) facing = 2;

        if (dy < 0 && (dx == 0 || Math.abs(dy) >= Math.abs(dx))) facing = 3;
        else if (dy > 0 && (dx == 0 || Math.abs(dy) >= Math.abs(dx))) facing = 0;

        if (dx != 0 && dy != 0) {
            dx = dx < 0 ? -1 : 1;
            dy = dy < 0 ? -1 : 1;
        }
        moveAxis(dx, true, map);
        moveAxis(dy, false, map);
    }

    private void moveAxis(int amount, boolean horizontal, VillageMap map) {
        int direction = amount < 0 ? -1 : 1;
        int remaining = Math.abs(amount);
        while (remaining > 0) {
            int nextX = x + (horizontal ? direction : 0);
            int nextY = y + (horizontal ? 0 : direction);
            if (blockedAt(nextX, nextY, map)) break;
            x = nextX;
            y = nextY;
            remaining--;
        }
    }

    private boolean blockedAt(int centerX, int footY, VillageMap map) {
        return map.isSolidWorld(centerX - 5, footY - 3)
                || map.isSolidWorld(centerX + 5, footY - 3)
                || map.isSolidWorld(centerX - 5, footY - 1)
                || map.isSolidWorld(centerX + 5, footY - 1);
    }

    public void updateAnimation(boolean moving) {
        if (!moving) {
            animationClock = 0;
            animationFrame = 1;
            return;
        }
        animationClock++;
        if (animationClock >= 3) {
            animationClock = 0;
            animationFrame = (animationFrame + 1) & 3;
        }
    }

    public void draw(Graphics g, int screenX, int screenFootY) {
        if (spriteSheet != null) {
            g.drawRegion(spriteSheet, animationFrame * FRAME_WIDTH,
                    facing * FRAME_HEIGHT, FRAME_WIDTH, FRAME_HEIGHT,
                    Sprite.TRANS_NONE, screenX - FRAME_WIDTH / 2,
                    screenFootY - FRAME_HEIGHT, Graphics.TOP | Graphics.LEFT);
            return;
        }

        int left = screenX - 8;
        int top = screenFootY - 24;
        g.setColor(0x49372B);
        g.fillArc(left + 2, top + 1, 12, 10, 0, 360);
        g.setColor(0xE8B889);
        g.fillRect(left + 4, top + 6, 8, 7);
        g.setColor(0x3E6E9C);
        g.fillRect(left + 3, top + 13, 10, 7);
        g.setColor(0x49372B);
        int step = animationFrame == 1 || animationFrame == 3 ? 2 : 0;
        g.fillRect(left + 3 + step, top + 20, 4, 4);
        g.fillRect(left + 9 - step, top + 20, 4, 4);
    }
}
