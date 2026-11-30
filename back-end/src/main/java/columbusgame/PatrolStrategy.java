package columbusgame;

import java.awt.Point;

/** Moves clockwise through the four cardinal directions. */
public class PatrolStrategy implements MovementStrategy {

    private int directionIndex;

    public PatrolStrategy() {
        directionIndex = 0;
    }

    @Override
    public Point nextPosition(
            Point piratePosition,
            Point columbusPosition,
            boolean[][] oceanGrid) {

        // Try at most four directions so a fully blocked pirate stays still.
        for (int attempt = 0; attempt < 4; attempt++) {
            Point next = nextPositionForDirection(piratePosition, directionIndex);
            directionIndex = (directionIndex + 1) % 4;

            if (ChaseStrategy.isOpenCell(oceanGrid, next.x, next.y)) {
                return next;
            }
        }

        return new Point(piratePosition);
    }

    private Point nextPositionForDirection(Point position, int direction) {
        switch (direction) {
            case 0:
                return new Point(position.x + 1, position.y);
            case 1:
                return new Point(position.x, position.y + 1);
            case 2:
                return new Point(position.x - 1, position.y);
            default:
                return new Point(position.x, position.y - 1);
        }
    }
}
