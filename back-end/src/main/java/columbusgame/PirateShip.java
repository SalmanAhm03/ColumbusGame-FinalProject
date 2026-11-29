package columbusgame;

import java.awt.Point;
import java.util.Observable;
import java.util.Observer;

/**
 * Observes Columbus and performs the original one-square greedy chase.
 */
@SuppressWarnings("deprecation")
public class PirateShip implements Observer {

    private final Point currentLocation;
    private final boolean[][] oceanGrid;
    private Point columbusLocation;

    public PirateShip(int x, int y, boolean[][] oceanGrid) {
        validateGrid(oceanGrid);
        if (!isOpenCell(oceanGrid, x, y)) {
            throw new IllegalArgumentException("Pirate must start on a valid ocean cell.");
        }

        currentLocation = new Point(x, y);
        this.oceanGrid = oceanGrid;
    }

    public Point getShipLocation() {
        return new Point(currentLocation);
    }

    public Point getColumbusLocation() {
        return columbusLocation == null ? null : new Point(columbusLocation);
    }

    /** Receives a copied position so observers do not share mutable state. */
    @Override
    public void update(Observable observable, Object arg) {
        if (arg instanceof Point) {
            columbusLocation = new Point((Point) arg);
            chaseColumbus();
        }
    }

    /** Preserves Assignment 2's horizontal-then-vertical greedy movement. */
    private void chaseColumbus() {
        int x = currentLocation.x;
        int y = currentLocation.y;

        if (columbusLocation.x > x && canMove(x + 1, y)) {
            currentLocation.x++;
        } else if (columbusLocation.x < x && canMove(x - 1, y)) {
            currentLocation.x--;
        } else if (columbusLocation.y > y && canMove(x, y + 1)) {
            currentLocation.y++;
        } else if (columbusLocation.y < y && canMove(x, y - 1)) {
            currentLocation.y--;
        }
    }

    /** Checks the actual grid dimensions and prevents island movement. */
    private boolean canMove(int x, int y) {
        return isOpenCell(oceanGrid, x, y);
    }

    private static boolean isOpenCell(boolean[][] grid, int x, int y) {
        return x >= 0 && x < grid.length
                && y >= 0 && y < grid[0].length
                && !grid[x][y];
    }

    /** Validates every row before any grid dimensions are used. */
    private static void validateGrid(boolean[][] grid) {
        if (grid == null || grid.length == 0
                || grid[0] == null || grid[0].length == 0) {
            throw new IllegalArgumentException("Ocean grid must not be empty.");
        }

        for (boolean[] row : grid) {
            if (row == null || row.length != grid[0].length) {
                throw new IllegalArgumentException("Ocean grid must be rectangular.");
            }
        }
    }
}
