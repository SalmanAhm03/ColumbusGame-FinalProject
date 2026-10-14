package columbusgame;

import java.util.Random;

public class OceanMap {

    private final int dimension = 10;
    private boolean[][] myGrid;

    public OceanMap() {
        myGrid = new boolean[dimension][dimension];
        placeIslands();
    }

    private void placeIslands() {

        Random random = new Random();
        int islandsPlaced = 0;

        while (islandsPlaced < 10) {

            int x = random.nextInt(dimension);
            int y = random.nextInt(dimension);

            if (myGrid[x][y] == false && !(x == 5 && y == 5)) {
                myGrid[x][y] = true;
                islandsPlaced++;
            }
        }
    }

    public boolean[][] getMap() {
        return myGrid;
    }
}