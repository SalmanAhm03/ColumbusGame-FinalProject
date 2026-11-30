package columbusgame;

import java.awt.Point;
import java.util.Observable;
import java.util.Observer;

/**
 * Observes Columbus and delegates one-cell movement to a Strategy.
 */
@SuppressWarnings("deprecation")
public class PirateShip implements Observer {

    private final Point currentLocation;
    private final boolean[][] oceanGrid;
    private final MovementStrategy movementStrategy;
    private Point columbusLocation;

    public PirateShip(int x, int y, boolean[][] oceanGrid) {
        this(x, y, oceanGrid, new ChaseStrategy());
    }

    /** Creates a pirate with the selected movement Strategy implementation. */
    public PirateShip(
            int x,
            int y,
            boolean[][] oceanGrid,
            MovementStrategy movementStrategy) {
        validateGrid(oceanGrid);
        if (!isOpenCell(oceanGrid, x, y)) {
            throw new IllegalArgumentException("Pirate must start on a valid ocean cell.");
        }
        if (movementStrategy == null) {
            throw new IllegalArgumentException("Movement strategy cannot be null.");
        }

        currentLocation = new Point(x, y);
        this.oceanGrid = oceanGrid;
        this.movementStrategy = movementStrategy;
    }

    public Point getShipLocation() {
        return new Point(currentLocation);
    }

    public Point getColumbusLocation() {
        return columbusLocation == null ? null : new Point(columbusLocation);
    }

    /** Exposes the selected Strategy type for simple verification and tests. */
    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }

    /** Receives a copied position so observers do not share mutable state. */
    @Override
    public void update(Observable observable, Object arg) {
        if (arg instanceof Point) {
            columbusLocation = new Point((Point) arg);
            Point nextPosition = movementStrategy.nextPosition(
                    currentLocation,
                    columbusLocation,
                    oceanGrid);

            // Strategies choose the destination, while PirateShip enforces
            // the shared one-cell, non-diagonal movement rule.
            if (isValidSingleStep(nextPosition)) {
                currentLocation.setLocation(nextPosition);
            }
        }
    }

    /** Ensures every Strategy obeys the common one-cell movement contract. */
    private boolean isValidSingleStep(Point nextPosition) {
        if (nextPosition == null) {
            return false;
        }

        int distance = Math.abs(nextPosition.x - currentLocation.x)
                + Math.abs(nextPosition.y - currentLocation.y);
        return distance <= 1
                && isOpenCell(oceanGrid, nextPosition.x, nextPosition.y);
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
