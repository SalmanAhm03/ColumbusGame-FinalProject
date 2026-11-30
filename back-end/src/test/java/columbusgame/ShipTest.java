package columbusgame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Point;
import java.util.Observable;
import java.util.Observer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests Ship movement and its successful-movement Observer notifications. */
@SuppressWarnings("deprecation")
class ShipTest {

    private boolean[][] ocean;
    private Ship ship;
    private MovementObserver observer;

    @BeforeEach
    void setUp() {
        ocean = new boolean[5][5];
        ship = new Ship(ocean, new Point(2, 2));
        observer = new MovementObserver();
        ship.addObserver(observer);
    }

    @Test
    void startsAtConfiguredPosition() {
        assertEquals(new Point(2, 2), ship.getShipLocation());
    }

    @Test
    void movesInAllFourDirections() {
        ship.goEast();
        assertEquals(new Point(3, 2), ship.getShipLocation());

        ship.goSouth();
        assertEquals(new Point(3, 3), ship.getShipLocation());

        ship.goWest();
        assertEquals(new Point(2, 3), ship.getShipLocation());

        ship.goNorth();
        assertEquals(new Point(2, 2), ship.getShipLocation());
    }

    @Test
    void islandBlocksMovement() {
        ocean[3][2] = true;
        ship.goEast();

        assertEquals(new Point(2, 2), ship.getShipLocation());
    }

    @Test
    void boundaryBlocksMovement() {
        Ship edgeShip = new Ship(ocean, new Point(0, 0));
        edgeShip.goWest();
        edgeShip.goNorth();

        assertEquals(new Point(0, 0), edgeShip.getShipLocation());
    }

    @Test
    void successfulMovementNotifiesObserver() {
        ship.goEast();

        assertEquals(1, observer.notificationCount);
        assertEquals(new Point(3, 2), observer.lastLocation);
    }

    @Test
    void blockedMovementDoesNotNotifyObserver() {
        ocean[3][2] = true;
        ship.goEast();

        assertTrue(observer.notificationCount == 0);
    }

    private static class MovementObserver implements Observer {
        private int notificationCount;
        private Point lastLocation;

        @Override
        public void update(Observable observable, Object argument) {
            notificationCount++;
            lastLocation = new Point((Point) argument);
        }
    }
}
