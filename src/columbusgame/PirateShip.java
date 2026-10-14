package columbusgame;

import java.awt.Point;
import java.util.Observable;
import java.util.Observer;

@SuppressWarnings("deprecation")
public class PirateShip implements Observer {

    // Stores the pirate ship's current position
    private Point currentLocation;

    // Stores the latest position of Columbus
    private Point columbusLocation;

    // Creates a pirate ship at the given starting position
    public PirateShip(int x, int y) {
        currentLocation = new Point(x, y);
    }

    // Returns the pirate ship's current position
    public Point getShipLocation() {
        return currentLocation;
    }

    // Receives updates whenever Columbus moves
    @Override
    public void update(Observable observable, Object arg) {

        // Save the updated location of Columbus
        if (arg instanceof Point) {
            columbusLocation = new Point((Point) arg);
        }
    }

    // Returns the most recently received Columbus position
    public Point getColumbusLocation() {
        return columbusLocation;
    }
}
