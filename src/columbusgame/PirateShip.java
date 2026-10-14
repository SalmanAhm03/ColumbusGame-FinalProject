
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

    // Stores the ocean grid to check for islands
    private boolean[][] oceanGrid;

    // Creates a pirate ship at the given starting position
    public PirateShip(int x, int y, boolean[][] oceanGrid) {
        currentLocation = new Point(x, y);
        this.oceanGrid = oceanGrid;
    }

    // Returns the pirate ship's current position
    public Point getShipLocation() {
        return currentLocation;
    }

    // Returns the most recently received Columbus position
    public Point getColumbusLocation() {
        return columbusLocation;
    }

    // Receives updates whenever Columbus moves
    @Override
    public void update(Observable observable, Object arg) {

        // Save Columbus's updated position
        if (arg instanceof Point) {
            columbusLocation = new Point((Point) arg);

            // Move one square toward Columbus
            chaseColumbus();
            System.out.println("Pirate moved to: " + currentLocation);
        }
    }

    // Moves the pirate toward Columbus
    private void chaseColumbus() {

        int x = currentLocation.x;
        int y = currentLocation.y;

        // Try moving horizontally toward Columbus
        if (columbusLocation.x > x && canMove(x + 1, y)) {
            currentLocation.x++;
        }
        else if (columbusLocation.x < x && canMove(x - 1, y)) {
            currentLocation.x--;
        }

        // Otherwise, try moving vertically toward Columbus
        else if (columbusLocation.y > y && canMove(x, y + 1)) {
            currentLocation.y++;
        }
        else if (columbusLocation.y < y && canMove(x, y - 1)) {
            currentLocation.y--;
        }
    }

    // Checks if the next position is inside the ocean and not an island
    private boolean canMove(int x, int y) {

        if (x < 0 || x >= oceanGrid.length ||
            y < 0 || y >= oceanGrid[0].length) {
            return false;
        }

        return oceanGrid[x][y] == false;
    }
}
