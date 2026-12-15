package harvest.entity;

import javax.microedition.lcdui.Graphics;
import harvest.world.VillageMap;

/**
 * Player world position is stored in pixels; collision uses a compact body box.
 */
public final class Player {
    private int x;
    private int y;
    private int facing;
    private int animationClock;
    private int animationFrame;

    public Player(int startX, int startY) {
        x = startX;
        y = startY;
        facing = 0;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void move(int dx, int dy, VillageMap map) {
        if (dx < 0) {
            facing = 1;
        } else if (dx > 0) {
            facing = 2;
        } else if (dy < 0) {
            facing = 3;
        } else if (dy > 0) {
            facing = 0;
        }

        if (dx != 0 && !blockedAt(x + dx, y, map)) {
            x += dx;
        }
        if (dy != 0 && !blockedAt(x, y + dy, map)) {
            y += dy;
        }
    }

    private boolean blockedAt(int centerX, int centerY, VillageMap map) {
        return map.isSolidWorld(centerX - 4, centerY - 3)
                || map.isSolidWorld(centerX + 4, centerY - 3)
                || map.isSolidWorld(centerX - 4, centerY + 5)
                || map.isSolidWorld(centerX + 4, centerY + 5);
    }

    public void updateAnimation(boolean moving) {
        if (!moving) {
            animationClock = 0;
            animationFrame = 0;
            return;
        }
        animationClock++;
        if (animationClock >= 7) {
            animationClock = 0;
            animationFrame = 1 - animationFrame;
        }
    }

    public void draw(Graphics g, int centerX, int centerY) {
        int left = centerX - 7;
        int top = centerY - 10;

        g.setColor(0x29432F);
        g.fillArc(left + 2, top + 15, 12, 5, 0, 360);

        // Hair and face.
        g.setColor(0x563B2D);
        g.fillRect(left + 4, top + 1, 8, 7);
        g.setColor(0xE8B889);
        g.fillRect(left + 4, top + 4, 8, 6);

        // Tunic.
        g.setColor(0x3E6E9C);
        g.fillRect(left + 3, top + 9, 10, 7);
        g.setColor(0xD7C58A);
        g.fillRect(left + 2, top + 10, 2, 5);
        g.fillRect(left + 12, top + 10, 2, 5);

        // Boots move by one pixel on alternate walk frames.
        int step = animationFrame == 0 ? 0 : 1;
        if (facing == 1 || facing == 2) {
            g.setColor(0x49372B);
            g.fillRect(left + 3 + step, top + 16, 4, 3);
            g.fillRect(left + 9 - step, top + 16, 4, 3);
        } else {
            g.setColor(0x49372B);
            g.fillRect(left + 3 + step, top + 16, 4, 3);
            g.fillRect(left + 9 - step, top + 16, 4, 3);
        }

        // Small highlight keeps the sprite readable on grass and paths.
        g.setColor(0xF4D7A2);
        g.fillRect(left + 6, top + 5, 1, 1);
    }
}
