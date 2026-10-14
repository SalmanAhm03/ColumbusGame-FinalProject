package columbusgame;

import java.awt.Point;
import java.util.Observable;

@SuppressWarnings("deprecation")
public class Ship extends Observable {

    // Stores the ship's current position
    private Point currentLocation;

    // Stores the ocean grid to check for islands
    private boolean[][] oceanGrid;

    // Creates the ship at its starting position
    public Ship(boolean[][] oceanGrid) {
        this.oceanGrid = oceanGrid;
        currentLocation = new Point(5, 5);
    }

    // Returns the ship's current position
    public Point getShipLocation() {
        return currentLocation;
    }

    // Notifies observers when the ship moves
    private void notifyShipMovement() {
        setChanged();
        notifyObservers(new Point(currentLocation));
    }

    // Moves the ship east if the next cell is empty
    public void goEast() {
        if (currentLocation.x < 9 &&
            oceanGrid[currentLocation.x + 1][currentLocation.y] == false) {

            currentLocation.x++;
            notifyShipMovement();
        }
    }

    // Moves the ship west if the next cell is empty
    public void goWest() {
        if (currentLocation.x > 0 &&
            oceanGrid[currentLocation.x - 1][currentLocation.y] == false) {

            currentLocation.x--;
            notifyShipMovement();
        }
    }

    // Moves the ship north if the next cell is empty
    public void goNorth() {
        if (currentLocation.y > 0 &&
            oceanGrid[currentLocation.x][currentLocation.y - 1] == false) {

            currentLocation.y--;
            notifyShipMovement();
        }
    }

    // Moves the ship south if the next cell is empty
    public void goSouth() {
        if (currentLocation.y < 9 &&
            oceanGrid[currentLocation.x][currentLocation.y + 1] == false) {

            currentLocation.y++;
            notifyShipMovement();
        }
    }
}