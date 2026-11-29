package columbusgame;

import java.awt.Point;
import java.util.Observable;
import java.util.Observer;

/**
 * Observes Columbus and patrols a small area around its starting position.
 * Sea monsters do not chase Columbus; they move through a predictable patrol.
 */
@SuppressWarnings("deprecation")
public class SeaMonster implements Observer {

    private final Point currentLocation;
    private final Point startingPosition;
    private final boolean[][] oceanGrid;
    private final int minimumX;
    private final int maximumX;
    private final int minimumY;
    private final int maximumY;

    // Directions are tried in a predictable clockwise sequence.
    private int directionIndex;

    public SeaMonster(int x, int y, boolean[][] oceanGrid) {
        validateGrid(oceanGrid);
        if (!isOpenCell(oceanGrid, x, y)) {
            throw new IllegalArgumentException(
                    "Sea monster must start on a valid ocean cell.");
        }

        this.currentLocation = new Point(x, y);
        this.startingPosition = new Point(x, y);
        this.oceanGrid = oceanGrid;

        // Clamp the two-cell patrol area to the actual map dimensions.
        this.minimumX = Math.max(0, x - 2);
        this.maximumX = Math.min(oceanGrid.length - 1, x + 2);
        this.minimumY = Math.max(0, y - 2);
        this.maximumY = Math.min(oceanGrid[0].length - 1, y + 2);
        this.directionIndex = 0;
    }

    /** Returns a copy so callers cannot mutate the monster's position. */
    public Point getShipLocation() {
        return new Point(currentLocation);
    }

    public Point getStartingPosition() {
        return new Point(startingPosition);
    }

    /** Returns the patrol rectangle's horizontal and vertical limits. */
    public int getMinimumX() {
        return minimumX;
    }

    public int getMaximumX() {
        return maximumX;
    }

    public int getMinimumY() {
        return minimumY;
    }

    public int getMaximumY() {
        return maximumY;
    }

    /** Patrols once after each successful Columbus movement. */
    @Override
    public void update(Observable observable, Object arg) {
        patrolOneCell();
    }

    /**
     * Tries each direction at most once. This guarantees that a blocked
     * monster remains stationary instead of looping forever.
     */
    private void patrolOneCell() {
        for (int attempt = 0; attempt < 4; attempt++) {
            Point nextPosition = nextPositionForDirection(directionIndex);
            directionIndex = (directionIndex + 1) % 4;

            if (isValidPatrolCell(nextPosition.x, nextPosition.y)) {
                currentLocation.setLocation(nextPosition);
                return;
            }
        }
    }

    private Point nextPositionForDirection(int direction) {
        switch (direction) {
            case 0:
                return new Point(currentLocation.x + 1, currentLocation.y);
            case 1:
                return new Point(currentLocation.x, currentLocation.y + 1);
            case 2:
                return new Point(currentLocation.x - 1, currentLocation.y);
            default:
                return new Point(currentLocation.x, currentLocation.y - 1);
        }
    }

    private boolean isValidPatrolCell(int x, int y) {
        return x >= minimumX && x <= maximumX
                && y >= minimumY && y <= maximumY
                && isOpenCell(oceanGrid, x, y);
    }

    private static boolean isOpenCell(boolean[][] grid, int x, int y) {
        return x >= 0 && x < grid.length
                && y >= 0 && y < grid[0].length
                && !grid[x][y];
    }

    private static void validateGrid(boolean[][] grid) {
        if (grid == null || grid.length == 0
                || grid[0] == null || grid[0].length == 0) {
            throw new IllegalArgumentException("Ocean grid must not be empty.");
        }

        for (boolean[] row : grid) {
            if (row == null || row.length != grid[0].length) {
                throw new IllegalArgumentException(
                        "Ocean grid must be rectangular.");
            }
        }
    }
}
