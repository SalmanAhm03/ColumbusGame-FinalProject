package columbusgame;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Creates the ocean grid and places islands on it.
 *
 * The random generator is supplied through a constructor so tests can use a
 * fixed seed while normal games can continue to use random placement.
 */
public class OceanMap {

    public static final int DEFAULT_DIMENSION = 20;
    public static final int DEFAULT_ISLAND_COUNT = 30;

    private final int dimension;
    private final int islandCount;
    private final boolean[][] myGrid;
    private final Point startingPosition;

    /** Creates the final project's default 20 by 20 map with 30 islands. */
    public OceanMap() {
        this(DEFAULT_DIMENSION, DEFAULT_ISLAND_COUNT, new Random());
    }

    /** Creates a map with random placement using a new random generator. */
    public OceanMap(int dimension, int islandCount) {
        this(dimension, islandCount, new Random());
    }

    /**
     * Creates a map with an injected random generator for repeatable tests.
     */
    public OceanMap(int dimension, int islandCount, Random random) {
        if (dimension <= 0) {
            throw new IllegalArgumentException("Map dimension must be positive.");
        }
        if (islandCount < 0 || islandCount > dimension * dimension - 1) {
            throw new IllegalArgumentException(
                    "Island count must fit on the map outside the starting cell.");
        }
        if (random == null) {
            throw new IllegalArgumentException("Random generator cannot be null.");
        }

        this.dimension = dimension;
        this.islandCount = islandCount;
        this.myGrid = new boolean[dimension][dimension];
        this.startingPosition = new Point(dimension / 2, dimension / 2);
        placeIslands(random);
    }

    /**
     * Selects from a finite list of valid cells instead of retrying forever
     * when a map is nearly full.
     */
    private void placeIslands(Random random) {
        List<Point> availableCells = new ArrayList<>();
        for (int x = 0; x < dimension; x++) {
            for (int y = 0; y < dimension; y++) {
                if (!startingPosition.equals(new Point(x, y))) {
                    availableCells.add(new Point(x, y));
                }
            }
        }

        Collections.shuffle(availableCells, random);
        for (int index = 0; index < islandCount; index++) {
            Point island = availableCells.get(index);
            myGrid[island.x][island.y] = true;
        }
    }

    public boolean[][] getMap() {
        return myGrid;
    }

    public int getDimension() {
        return dimension;
    }

    public int getIslandCount() {
        return islandCount;
    }

    public Point getStartingPosition() {
        return new Point(startingPosition);
    }
}
