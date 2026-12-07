package byow.lab12;
import org.junit.Test;
import static org.junit.Assert.*;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import java.util.Random;

/**
 * Draws a world consisting of hexagonal regions.
 */
public class HexWorld {
    private static final int WIDTH = 50;
    private static final int HEIGHT = 50;
    private static final long SEED = 2873123;
    private static final Random RANDOM = new Random(SEED);

    /**
     * 表示二维网格中的一个坐标点 (x, y)。
     */
    private static class Position {
        int x;
        int y;

        Position(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }

    /**
     * 计算边长为 s 的六边形第 i 行的宽度（格子数量）。
     * @param s 六边形的边长
     * @param i 行号（i = 0 代表最底行，i = 2s - 1 代表最顶行）
     * @return 第 i 行的格子总数
     */
    public static int hexRowWidth(int s, int i) {
        // 1. 先假设就在下半部分，有效行号就是 i
        int effectiveI = i;
        // 2. 如果到了上半部分（i >= s），就把它镜像折叠回下半部分
        if (i >= s) {
            effectiveI = 2 * s - 1 - effectiveI;
        }

        return 2 * effectiveI + s;
    }

    /**
     * 计算第 i 行的最左端相对于最底行最左端（锚点）的 X 轴偏移量。
     * 例如最底行 (i = 0) 偏移为 0，往上一行向左突出 1 格，偏移为 -1。
     * @param s 六边形的边长
     * @param i 行号（i = 0 代表最底行）
     * @return 相对于最底行左端的 X 坐标偏移量（0 或负数）
     */
    public static int hexRowOffset(int s, int i) {
        int effectiveI = i;
        if (i >= s) {
            effectiveI = 2 * s - 1 - effectiveI;
        }
        return -effectiveI;
    }

    /**
     * 从指定起点 p 开始，向右绘制一行长度为 width 的瓦片。
     * @param world 二维瓦片世界数组
     * @param p     这一行最左端的起始坐标
     * @param width 这一行需要绘制的瓦片数量
     * @param t     要绘制的瓦片类型（如 Tileset.FLOWER）
     */
    public static void addRow(TETile[][] world, Position p, int width, TETile t) {
            for (int i = 0; i < width; i++) {
                world[p.x + i][p.y] = t;
            }
    }

    /**
     * 在世界 world 中以 p 为锚点，绘制一个边长为 s 的六边形。
     * @param world 二维瓦片世界数组
     * @param p     六边形最底行最左端格子的坐标
     * @param s     六边形的边长
     * @param t     填充六边形的瓦片类型
     */
    public static void addHexagon(TETile[][] world, Position p, int s, TETile t) {
        if (s < 2) {
            return;
        }

        for (int yi = 0; yi < 2*s; yi++) {
            int x = p.x + hexRowOffset(s, yi);
            int y = p.y + yi;
            int width = hexRowWidth(s, yi);

            addRow(world, new Position(x, y), width, t);
        }
    }

    /**
     * 从 p（最底下一个六边形的最底行最左端）开始，向上堆叠 count 个六边形。
     * 同一列中，上下相邻六边形的锚点相差 2s 行。
     */
    public static void addHexagonColumn(TETile[][] world, Position p, int s, int count) {
        for (int i = 0; i < count; i += 1) {
            Position hexP = new Position(p.x, p.y + i * 2 * s);
            addHexagon(world, hexP, s, Tileset.FLOWER);
        }
    }

    /**
     * 绘制 19 个六边形组成的蜂窝世界。
     * @param world        二维瓦片世界数组
     * @param centerBottom 中间一列最底下六边形的最底行最左端
     * @param s            六边形的边长
     */
    public static void addHexagonWorld(TETile[][] world, Position centerBottom, int s) {
        int[] counts = {3, 4, 5, 4, 3};
        for (int col = 0; col < counts.length; col += 1) {
            int distance = col - counts.length / 2;
            int x = centerBottom.x + distance * (2 * s - 1);
            int y = centerBottom.y + Math.abs(distance) * s;
            addHexagonColumn(world, new Position(x, y), s, counts[col]);
        }
    }

    /**
     * 程序入口：初始化渲染器与画布，绘制六边形并渲染到窗口。
     */
    public static void main(String[] args) {
        // 初始化一个窗口
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);

        // 创建画布
        TETile[][] world = new TETile[WIDTH][HEIGHT];
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y += 1) {
                world[x][y] = Tileset.NOTHING;
            }
        }

        // 画 19 个六边形组成的蜂窝世界
        addHexagonWorld(world, new Position(25, 10), 3);

        // 渲染窗口
        ter.renderFrame(world);
    }





     // ========== 单元测试 ==========
    @Test
    public void testHexRowWidth() {
        assertEquals(3, hexRowWidth(3, 5));
        assertEquals(5, hexRowWidth(3, 4));
        assertEquals(7, hexRowWidth(3, 3));
        assertEquals(7, hexRowWidth(3, 2));
        assertEquals(5, hexRowWidth(3, 1));
        assertEquals(3, hexRowWidth(3, 0));
    }

    @Test
    public void testHexRowOffset() {
        assertEquals(0, hexRowOffset(3, 5));
        assertEquals(-1, hexRowOffset(3, 4));
        assertEquals(-2, hexRowOffset(3, 3));
        assertEquals(-2, hexRowOffset(3, 2));
        assertEquals(-1, hexRowOffset(3, 1));
        assertEquals(0, hexRowOffset(3, 0));
    }
}
