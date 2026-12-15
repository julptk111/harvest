package harvest.world;

import javax.microedition.lcdui.Graphics;

/**
 * Small deterministic village map. Map data is separated from rendering so
 * later farming plots and dungeon maps can use the same collision interface.
 */
public final class VillageMap {
    public static final int TILE_SIZE = 16;
    private static final int MAP_WIDTH = 32;
    private static final int MAP_HEIGHT = 28;

    private static final int GRASS = 0;
    private static final int PATH = 1;
    private static final int WATER = 2;
    private static final int TREE = 3;
    private static final int ROOF = 4;
    private static final int WALL = 5;
    private static final int DOOR = 6;
    private static final int FLOWER = 7;
    private static final int SOIL = 8;
    private static final int WELL = 9;

    private final int[][] tiles;

    public VillageMap() {
        tiles = new int[MAP_HEIGHT][MAP_WIDTH];
        createMap();
    }

    public int getPixelWidth() {
        return MAP_WIDTH * TILE_SIZE;
    }

    public int getPixelHeight() {
        return MAP_HEIGHT * TILE_SIZE;
    }

    private void createMap() {
        int x;
        int y;

        for (y = 0; y < MAP_HEIGHT; y++) {
            for (x = 0; x < MAP_WIDTH; x++) {
                tiles[y][x] = GRASS;
                if (x == 0 || y == 0 || x == MAP_WIDTH - 1 || y == MAP_HEIGHT - 1) {
                    tiles[y][x] = TREE;
                }
            }
        }

        // Main village lanes.
        for (x = 1; x < MAP_WIDTH - 1; x++) {
            tiles[15][x] = PATH;
        }
        for (y = 2; y < MAP_HEIGHT - 1; y++) {
            tiles[y][15] = PATH;
        }
        for (x = 3; x < 12; x++) {
            tiles[21][x] = PATH;
        }

        // Player's farmhouse.
        fillArea(5, 5, 9, 6, ROOF);
        fillArea(5, 7, 9, 8, WALL);
        tiles[8][7] = DOOR;

        // Community barn and workshop.
        fillArea(21, 17, 25, 18, ROOF);
        fillArea(21, 19, 25, 20, WALL);
        tiles[20][23] = DOOR;

        // Small pond and its bank.
        fillArea(22, 4, 25, 8, WATER);
        tiles[21][5] = WATER;
        tiles[26][6] = WATER;
        tiles[22][9] = WATER;

        // Future crop field: prepared soil, not yet interactable.
        fillArea(3, 22, 10, 25, SOIL);
        for (x = 3; x < 11; x++) {
            tiles[21][x] = PATH;
        }

        // Trees around the edge and village corners.
        setTree(3, 4);
        setTree(3, 8);
        setTree(11, 4);
        setTree(12, 6);
        setTree(18, 4);
        setTree(19, 8);
        setTree(28, 5);
        setTree(29, 9);
        setTree(3, 18);
        setTree(11, 18);
        setTree(12, 19);
        setTree(18, 22);
        setTree(27, 19);
        setTree(29, 23);
        setTree(13, 25);

        tiles[12][18] = WELL;
        tiles[11][13] = FLOWER;
        tiles[12][12] = FLOWER;
        tiles[18][16] = FLOWER;
        tiles[19][17] = FLOWER;
        tiles[10][10] = FLOWER;
        tiles[9][11] = FLOWER;
    }

    private void fillArea(int x1, int y1, int x2, int y2, int tile) {
        int x;
        int y;
        for (y = y1; y <= y2; y++) {
            for (x = x1; x <= x2; x++) {
                tiles[y][x] = tile;
            }
        }
    }

    private void setTree(int x, int y) {
        tiles[y][x] = TREE;
    }

    public boolean isSolidWorld(int worldX, int worldY) {
        if (worldX < 0 || worldY < 0) {
            return true;
        }
        int tileX = worldX / TILE_SIZE;
        int tileY = worldY / TILE_SIZE;
        if (tileX >= MAP_WIDTH || tileY >= MAP_HEIGHT) {
            return true;
        }

        int tile = tiles[tileY][tileX];
        return tile == WATER || tile == TREE || tile == ROOF || tile == WALL || tile == WELL;
    }

    public void draw(Graphics g, int cameraX, int cameraY, int viewTop,
            int viewHeight, int viewWidth) {
        int firstX = cameraX / TILE_SIZE;
        int firstY = cameraY / TILE_SIZE;
        int lastX = (cameraX + viewWidth) / TILE_SIZE + 1;
        int lastY = (cameraY + viewHeight) / TILE_SIZE + 1;
        int x;
        int y;

        if (lastX >= MAP_WIDTH) {
            lastX = MAP_WIDTH - 1;
        }
        if (lastY >= MAP_HEIGHT) {
            lastY = MAP_HEIGHT - 1;
        }

        for (y = firstY; y <= lastY; y++) {
            for (x = firstX; x <= lastX; x++) {
                drawTile(g, tiles[y][x], x * TILE_SIZE - cameraX,
                        viewTop + y * TILE_SIZE - cameraY, x, y);
            }
        }
    }

    private void drawTile(Graphics g, int tile, int x, int y, int mapX, int mapY) {
        if (tile == GRASS) {
            drawGrass(g, x, y, mapX, mapY);
        } else if (tile == PATH) {
            drawPath(g, x, y, mapX, mapY);
        } else if (tile == WATER) {
            drawWater(g, x, y, mapX, mapY);
        } else if (tile == TREE) {
            drawTree(g, x, y);
        } else if (tile == ROOF) {
            drawRoof(g, x, y, mapX);
        } else if (tile == WALL) {
            drawWall(g, x, y);
        } else if (tile == DOOR) {
            drawDoor(g, x, y);
        } else if (tile == FLOWER) {
            drawFlower(g, x, y);
        } else if (tile == SOIL) {
            drawSoil(g, x, y, mapX, mapY);
        } else if (tile == WELL) {
            drawWell(g, x, y);
        }
    }

    private void drawGrass(Graphics g, int x, int y, int mapX, int mapY) {
        int pattern = (mapX * 7 + mapY * 11) % 4;
        g.setColor(0x4D8545);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0x649653);
        g.drawLine(x + 3 + pattern, y + 4, x + 4 + pattern, y + 2);
        g.drawLine(x + 10, y + 12 - pattern, x + 11, y + 10 - pattern);
        if (pattern == 1) {
            g.setColor(0x3E733C);
            g.fillRect(x + 7, y + 7, 2, 1);
        }
    }

    private void drawPath(Graphics g, int x, int y, int mapX, int mapY) {
        g.setColor(0xB98D5A);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0xCBA575);
        g.drawLine(x + 2, y + 5 + (mapX % 3), x + 5, y + 4 + (mapX % 3));
        g.setColor(0x9D744A);
        g.drawLine(x + 9, y + 11, x + 13, y + 10);
        if ((mapX + mapY) % 3 == 0) {
            g.fillRect(x + 6, y + 7, 2, 1);
        }
    }

    private void drawWater(Graphics g, int x, int y, int mapX, int mapY) {
        g.setColor(0x397EB0);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0x75B6CF);
        g.drawLine(x + 2, y + 4 + (mapX % 3), x + 8, y + 4 + (mapX % 3));
        g.drawLine(x + 7, y + 11 - (mapY % 3), x + 13, y + 11 - (mapY % 3));
        g.setColor(0x2B6796);
        g.drawLine(x + 1, y + 14, x + 5, y + 14);
    }

    private void drawTree(Graphics g, int x, int y) {
        g.setColor(0x315A35);
        g.fillRect(x + 6, y + 8, 5, 8);
        g.setColor(0x244A32);
        g.fillArc(x + 1, y, 15, 14, 0, 360);
        g.setColor(0x3E7741);
        g.fillArc(x + 2, y + 1, 12, 11, 0, 360);
        g.setColor(0x70A65A);
        g.fillRect(x + 5, y + 3, 3, 2);
    }

    private void drawRoof(Graphics g, int x, int y, int mapX) {
        g.setColor(0x78453E);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0xA65B4B);
        g.fillRect(x + 1, y + 2, 14, 5);
        g.setColor(0x5B3936);
        g.drawLine(x, y + 14, x + 15, y + 14);
        g.setColor(0xD18A65);
        g.drawLine(x + (mapX % 4) + 2, y + 4, x + (mapX % 4) + 5, y + 4);
    }

    private void drawWall(Graphics g, int x, int y) {
        g.setColor(0xD4B681);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0xA98A60);
        g.drawLine(x, y + 5, x + 15, y + 5);
        g.drawLine(x, y + 11, x + 15, y + 11);
        g.setColor(0xE8D2A1);
        g.drawLine(x + 4, y + 1, x + 4, y + 4);
        g.drawLine(x + 11, y + 7, x + 11, y + 10);
    }

    private void drawDoor(Graphics g, int x, int y) {
        g.setColor(0xD4B681);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0x65442F);
        g.fillRect(x + 4, y + 2, 8, 14);
        g.setColor(0xDDAE58);
        g.fillRect(x + 10, y + 8, 1, 2);
    }

    private void drawFlower(Graphics g, int x, int y) {
        g.setColor(0x4D8545);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0xF0D16B);
        g.fillRect(x + 7, y + 5, 3, 3);
        g.setColor(0xF5E9D0);
        g.fillRect(x + 6, y + 4, 2, 2);
        g.fillRect(x + 9, y + 4, 2, 2);
        g.fillRect(x + 6, y + 7, 2, 2);
        g.fillRect(x + 9, y + 7, 2, 2);
        g.setColor(0x34703D);
        g.drawLine(x + 8, y + 9, x + 8, y + 13);
    }

    private void drawSoil(Graphics g, int x, int y, int mapX, int mapY) {
        g.setColor(0x795638);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0x9B7148);
        g.drawLine(x + 1, y + 4, x + 14, y + 4);
        g.drawLine(x + 1, y + 10, x + 14, y + 10);
        if ((mapX + mapY) % 2 == 0) {
            g.setColor(0xB78B58);
            g.drawLine(x + 4, y + 7, x + 7, y + 7);
        }
    }

    private void drawWell(Graphics g, int x, int y) {
        g.setColor(0x4D8545);
        g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
        g.setColor(0x78634A);
        g.fillRect(x + 2, y + 4, 12, 10);
        g.setColor(0xC6B28A);
        g.drawRect(x + 2, y + 4, 11, 9);
        g.setColor(0x397EB0);
        g.fillRect(x + 5, y + 7, 6, 4);
        g.setColor(0x60432F);
        g.drawLine(x + 4, y + 2, x + 12, y + 2);
    }
}
