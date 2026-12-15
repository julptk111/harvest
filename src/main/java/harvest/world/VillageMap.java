package harvest.world;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;

/** Textured 16x16 tile map for Willowbrook village. */
public final class VillageMap {
    public static final int TILE_SIZE = 16;
    private static final int MAP_WIDTH = 32;
    private static final int MAP_HEIGHT = 28;

    private static final int GRASS = 0, GRASS_ALT = 1, FLOWER_GRASS = 2;
    private static final int PATH = 3, PATH_H = 4, PATH_V = 5, WATER = 6;
    private static final int SOIL = 7, WET_SOIL = 8, BUSH = 9, TREE = 10;
    private static final int ROCK = 11, FENCE = 12, ROOF = 13, WALL = 14, DOOR = 15;

    private final int[][] tiles;
    private Image tileSet;
    private Image treeImage;
    private Image pondImage;

    public VillageMap() {
        tiles = new int[MAP_HEIGHT][MAP_WIDTH];
        tileSet = loadImage("/assets/tiles.png");
        treeImage = loadImage("/assets/tree.png");
        pondImage = loadImage("/assets/pond.png");
        createMap();
    }

    private Image loadImage(String path) {
        try { return Image.createImage(path); }
        catch (Exception e) { return null; }
    }

    public int getPixelWidth() { return MAP_WIDTH * TILE_SIZE; }
    public int getPixelHeight() { return MAP_HEIGHT * TILE_SIZE; }

    private void createMap() {
        int x, y;
        for (y = 0; y < MAP_HEIGHT; y++) {
            for (x = 0; x < MAP_WIDTH; x++) {
                int pattern = (x * 7 + y * 11) % 13;
                tiles[y][x] = pattern == 0 ? FLOWER_GRASS
                        : ((x + y) % 3 == 0 ? GRASS_ALT : GRASS);
                if (x == 0 || y == 0 || x == MAP_WIDTH - 1 || y == MAP_HEIGHT - 1)
                    tiles[y][x] = TREE;
            }
        }

        for (x = 1; x < MAP_WIDTH - 1; x++) tiles[15][x] = PATH_H;
        for (y = 2; y < MAP_HEIGHT - 1; y++) tiles[y][15] = PATH_V;
        tiles[15][15] = PATH;
        for (x = 3; x < 12; x++) tiles[21][x] = PATH_H;

        fillArea(5, 5, 9, 6, ROOF);
        fillArea(5, 7, 9, 8, WALL);
        tiles[8][7] = DOOR;
        fillArea(21, 17, 25, 18, ROOF);
        fillArea(21, 19, 25, 20, WALL);
        tiles[20][23] = DOOR;

        fillArea(22, 4, 25, 7, WATER);

        fillArea(3, 22, 10, 25, SOIL);
        for (x = 3; x < 11; x++) {
            tiles[21][x] = PATH_H;
            tiles[22][x] = FENCE;
            tiles[25][x] = FENCE;
        }
        for (y = 22; y <= 25; y++) {
            tiles[y][2] = FENCE;
            tiles[y][11] = FENCE;
        }

        setTree(3,4); setTree(3,8); setTree(11,4); setTree(12,6);
        setTree(18,4); setTree(19,8); setTree(28,5); setTree(29,9);
        setTree(3,18); setTree(11,18); setTree(12,19); setTree(18,22);
        setTree(27,19); setTree(29,23);

        tiles[10][10] = ROCK;
        tiles[12][18] = ROCK;
        tiles[19][17] = BUSH;
        tiles[10][12] = FLOWER_GRASS;
        tiles[11][13] = FLOWER_GRASS;
        tiles[18][16] = FLOWER_GRASS;
        tiles[20][17] = FLOWER_GRASS;
    }

    private void fillArea(int x1, int y1, int x2, int y2, int tile) {
        int x, y;
        for (y = y1; y <= y2; y++)
            for (x = x1; x <= x2; x++)
                tiles[y][x] = tile;
    }

    private void setTree(int x, int y) { tiles[y][x] = TREE; }

    public boolean isSolidWorld(int worldX, int worldY) {
        if (worldX < 0 || worldY < 0) return true;
        int tileX = worldX / TILE_SIZE;
        int tileY = worldY / TILE_SIZE;
        if (tileX >= MAP_WIDTH || tileY >= MAP_HEIGHT) return true;
        int tile = tiles[tileY][tileX];
        return tile == WATER || tile == TREE || tile == ROOF
                || tile == WALL || tile == ROCK;
    }

    public void drawGround(Graphics g, int cameraX, int cameraY, int viewTop,
            int viewHeight, int viewWidth) {
        int firstX = cameraX / TILE_SIZE;
        int firstY = cameraY / TILE_SIZE;
        int lastX = Math.min(MAP_WIDTH - 1, (cameraX + viewWidth) / TILE_SIZE + 1);
        int lastY = Math.min(MAP_HEIGHT - 1, (cameraY + viewHeight) / TILE_SIZE + 1);
        int x, y;

        for (y = firstY; y <= lastY; y++) {
            for (x = firstX; x <= lastX; x++) {
                int tile = tiles[y][x];
                int drawTile = tile;
                if (tile == TREE) drawTile = ((x + y) & 1) == 0 ? GRASS : GRASS_ALT;
                else if (tile == BUSH) drawTile = FLOWER_GRASS;
                drawAtlasTile(g, drawTile, x * TILE_SIZE - cameraX,
                        viewTop + y * TILE_SIZE - cameraY);
            }
        }

        if (pondImage != null) {
            g.drawImage(pondImage, 22 * TILE_SIZE - cameraX,
                    viewTop + 4 * TILE_SIZE - cameraY, Graphics.TOP | Graphics.LEFT);
        }

        for (y = firstY; y <= lastY; y++) {
            for (x = firstX; x <= lastX; x++) {
                if (tiles[y][x] == ROCK || tiles[y][x] == BUSH) {
                    drawAtlasTile(g, tiles[y][x], x * TILE_SIZE - cameraX,
                            viewTop + y * TILE_SIZE - cameraY);
                }
            }
        }
    }

    public void drawTrees(Graphics g, int cameraX, int cameraY, int viewTop,
            int viewHeight, int viewWidth, int playerWorldY, boolean foreground) {
        if (treeImage == null) return;
        int firstX = cameraX / TILE_SIZE;
        int firstY = cameraY / TILE_SIZE;
        int lastX = Math.min(MAP_WIDTH - 1, (cameraX + viewWidth) / TILE_SIZE + 1);
        int lastY = Math.min(MAP_HEIGHT - 1, (cameraY + viewHeight) / TILE_SIZE + 1);
        int x, y;

        for (y = firstY; y <= lastY; y++) {
            for (x = firstX; x <= lastX; x++) {
                if (tiles[y][x] == TREE) {
                    int baseY = (y + 1) * TILE_SIZE;
                    if ((baseY >= playerWorldY) == foreground) {
                        g.drawImage(treeImage, x * TILE_SIZE - cameraX - 8,
                                viewTop + y * TILE_SIZE - cameraY - 20,
                                Graphics.TOP | Graphics.LEFT);
                    }
                }
            }
        }
    }

    private void drawAtlasTile(Graphics g, int tile, int x, int y) {
        if (tileSet != null) {
            g.drawRegion(tileSet, (tile & 3) * TILE_SIZE,
                    (tile >> 2) * TILE_SIZE, TILE_SIZE, TILE_SIZE,
                    Sprite.TRANS_NONE, x, y, Graphics.TOP | Graphics.LEFT);
            return;
        }
        int color = tile == WATER ? 0x397EB0
                : (tile == PATH || tile == PATH_H || tile == PATH_V ? 0xB98D5A
                : (tile == SOIL || tile == WET_SOIL ? 0x795638 : 0x4D8545));
        g.setColor(color);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
    }
}
