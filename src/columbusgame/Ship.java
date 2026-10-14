package columbusgame;

import java.awt.Point;

public class Ship {

    private Point currentLocation;
    private boolean[][] oceanGrid;

    public Ship(boolean[][] oceanGrid) {
        this.oceanGrid = oceanGrid;
        currentLocation = new Point(5, 5);
    }

    public Point getShipLocation() {
        return currentLocation;
    }

    public void goEast() {

        if (currentLocation.x < 9 &&
            oceanGrid[currentLocation.x + 1][currentLocation.y] == false) {

            currentLocation.x++;
        }
    }

    public void goWest() {

        if (currentLocation.x > 0 &&
            oceanGrid[currentLocation.x - 1][currentLocation.y] == false) {

            currentLocation.x--;
        }
    }

    public void goNorth() {

        if (currentLocation.y > 0 &&
            oceanGrid[currentLocation.x][currentLocation.y - 1] == false) {

            currentLocation.y--;
        }
    }

    public void goSouth() {

        if (currentLocation.y < 9 &&
            oceanGrid[currentLocation.x][currentLocation.y + 1] == false) {

            currentLocation.y++;
        }
    }
}