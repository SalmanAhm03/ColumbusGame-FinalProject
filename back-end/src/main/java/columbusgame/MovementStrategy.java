package columbusgame;

import java.awt.Point;

/** Strategy interface for choosing one legal pirate movement. */
public interface MovementStrategy {

    Point nextPosition(
            Point piratePosition,
            Point columbusPosition,
            boolean[][] oceanGrid);
}
