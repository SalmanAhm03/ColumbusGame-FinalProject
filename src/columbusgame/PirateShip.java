package columbusgame;

import java.awt.Point;

public class PirateShip {

    // Stores the pirate ship's current position
    private Point currentLocation;

    // Creates a pirate ship at the given starting position
    public PirateShip(int x, int y) {
        currentLocation = new Point(x, y);
    }

    // Returns the pirate ship's current position
    public Point getShipLocation() {
        return currentLocation;
    }
}