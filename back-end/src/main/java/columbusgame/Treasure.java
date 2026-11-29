package columbusgame;

import java.awt.Point;

/** Represents the single treasure location in a game. */
public class Treasure {

    private final Point position;

    /** Creates treasure at a non-negative coordinate. */
    public Treasure(Point position) {
        if (position == null || position.x < 0 || position.y < 0) {
            throw new IllegalArgumentException(
                    "Treasure position must be a non-negative coordinate.");
        }

        // Keep a copy so callers cannot change the treasure after construction.
        this.position = new Point(position);
    }

    /** Returns a copy so the internal position remains protected. */
    public Point getPosition() {
        return new Point(position);
    }
}
