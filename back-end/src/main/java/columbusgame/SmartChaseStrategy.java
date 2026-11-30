package columbusgame;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.Deque;

/** Uses breadth-first search to find a shortest legal path to Columbus. */
public class SmartChaseStrategy implements MovementStrategy {

    @Override
    public Point nextPosition(
            Point piratePosition,
            Point columbusPosition,
            boolean[][] oceanGrid) {

        if (piratePosition.equals(columbusPosition)) {
            return new Point(piratePosition);
        }

        boolean[][] visited = new boolean[oceanGrid.length][oceanGrid[0].length];
        Point[][] previous = new Point[oceanGrid.length][oceanGrid[0].length];
        Deque<Point> queue = new ArrayDeque<>();
        queue.add(new Point(piratePosition));
        visited[piratePosition.x][piratePosition.y] = true;

        int[][] directions = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        // BFS explores equally distant cells first, so the first route found
        // to Columbus is a shortest route through open ocean cells.
        while (!queue.isEmpty()) {
            Point current = queue.removeFirst();
            if (current.equals(columbusPosition)) {
                return firstStep(piratePosition, columbusPosition, previous);
            }

            for (int[] direction : directions) {
                int nextX = current.x + direction[0];
                int nextY = current.y + direction[1];
                if (ChaseStrategy.isOpenCell(oceanGrid, nextX, nextY)
                        && !visited[nextX][nextY]) {
                    visited[nextX][nextY] = true;
                    previous[nextX][nextY] = current;
                    queue.addLast(new Point(nextX, nextY));
                }
            }
        }

        return new Point(piratePosition);
    }

    private Point firstStep(
            Point start,
            Point destination,
            Point[][] previous) {
        Point current = new Point(destination);

        while (previous[current.x][current.y] != null
                && !previous[current.x][current.y].equals(start)) {
            current = previous[current.x][current.y];
        }

        return new Point(current);
    }
}
