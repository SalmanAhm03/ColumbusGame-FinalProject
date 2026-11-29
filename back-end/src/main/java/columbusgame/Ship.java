package columbusgame;

import java.awt.Point;
import java.util.Observable;

/**
 * Represents Columbus's ship and notifies observers after successful moves.
 */
@SuppressWarnings("deprecation")
public class Ship extends Observable {

    private final Point currentLocation;
    private final boolean[][] oceanGrid;

    /** Starts Columbus at the center of the supplied grid. */
    public Ship(boolean[][] oceanGrid) {
        // Validate before reading dimensions so invalid grids fail clearly.
        this(oceanGrid, centerOfValidGrid(oceanGrid));
    }

    /** Starts Columbus at a caller-supplied valid location. */
    public Ship(boolean[][] oceanGrid, Point startingPosition) {
        validateGrid(oceanGrid);
        if (startingPosition == null || !canMoveTo(oceanGrid, startingPosition.x, startingPosition.y)) {
            throw new IllegalArgumentException("Starting position must be a valid ocean cell.");
        }

        this.oceanGrid = oceanGrid;
        this.currentLocation = new Point(startingPosition);
    }

    public Point getShipLocation() {
        return new Point(currentLocation);
    }

    /** Notifies pirates only after the location has actually changed. */
    private void notifyShipMovement() {
        setChanged();
        notifyObservers(new Point(currentLocation));
    }

    public void goEast() {
        if (canMoveTo(currentLocation.x + 1, currentLocation.y)) {
            currentLocation.x++;
            notifyShipMovement();
        }
    }

    public void goWest() {
        if (canMoveTo(currentLocation.x - 1, currentLocation.y)) {
            currentLocation.x--;
            notifyShipMovement();
        }
    }

    public void goNorth() {
        if (canMoveTo(currentLocation.x, currentLocation.y - 1)) {
            currentLocation.y--;
            notifyShipMovement();
        }
    }

    public void goSouth() {
        if (canMoveTo(currentLocation.x, currentLocation.y + 1)) {
            currentLocation.y++;
            notifyShipMovement();
        }
    }

    /** Uses the actual rectangular grid dimensions instead of fixed limits. */
    private boolean canMoveTo(int x, int y) {
        return canMoveTo(oceanGrid, x, y);
    }

    private static boolean canMoveTo(boolean[][] grid, int x, int y) {
        return x >= 0 && x < grid.length
                && y >= 0 && y < grid[0].length
                && !grid[x][y];
    }

    private static void validateGrid(boolean[][] grid) {
        if (grid == null || grid.length == 0 || grid[0] == null || grid[0].length == 0) {
            throw new IllegalArgumentException("Ocean grid must not be empty.");
        }
        for (boolean[] column : grid) {
            if (column == null || column.length != grid[0].length) {
                throw new IllegalArgumentException("Ocean grid must be rectangular.");
            }
        }
    }

    private static Point centerOfValidGrid(boolean[][] grid) {
        validateGrid(grid);
        return new Point(grid.length / 2, grid[0].length / 2);
    }
}
