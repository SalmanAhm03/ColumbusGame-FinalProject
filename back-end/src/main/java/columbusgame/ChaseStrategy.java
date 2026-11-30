package columbusgame;

import java.awt.Point;

/** Preserves Assignment 2's simple horizontal-first chase. */
public class ChaseStrategy implements MovementStrategy {

    @Override
    public Point nextPosition(
            Point piratePosition,
            Point columbusPosition,
            boolean[][] oceanGrid) {

        int x = piratePosition.x;
        int y = piratePosition.y;

        if (columbusPosition.x > x && isOpenCell(oceanGrid, x + 1, y)) {
            return new Point(x + 1, y);
        }
        if (columbusPosition.x < x && isOpenCell(oceanGrid, x - 1, y)) {
            return new Point(x - 1, y);
        }
        if (columbusPosition.y > y && isOpenCell(oceanGrid, x, y + 1)) {
            return new Point(x, y + 1);
        }
        if (columbusPosition.y < y && isOpenCell(oceanGrid, x, y - 1)) {
            return new Point(x, y - 1);
        }

        return new Point(piratePosition);
    }

    static boolean isOpenCell(boolean[][] grid, int x, int y) {
        return x >= 0 && x < grid.length
                && y >= 0 && y < grid[0].length
                && !grid[x][y];
    }
}
