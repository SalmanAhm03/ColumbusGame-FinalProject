package columbusgame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/** Tests public game behavior using fixed random seeds and small maps. */
class GameTest {

    @Test
    void defaultGameHasExpectedInitialState() {
        Game game = new Game(new Random(1234));

        assertEquals(20, game.getMap().length);
        assertEquals(20, game.getMap()[0].length);
        assertEquals(30, countIslands(game.getMap()));
        assertEquals(3, game.getPiratePositions().size());
        assertEquals(2, game.getSeaMonsterPositions().size());
        assertEquals(5, game.getEnemyObserverCount());
        assertEquals(0, game.getMoveCount());
        assertFalse(game.isGameOver());
        assertFalse(game.isWon());
        assertTrue(isReachable(game.getMap(), game.getColumbusPosition(), game.getTreasurePosition()));
    }

    @Test
    void treasureIsOnReachableOceanCell() {
        Game game = new Game(new OceanMap(4, 0, new Random(1)), new Random(15));

        Point treasure = game.getTreasurePosition();
        assertFalse(game.getMap()[treasure.x][treasure.y]);
        assertFalse(treasure.equals(game.getColumbusPosition()));
        assertFalse(game.getPiratePositions().contains(treasure));
        assertFalse(game.getSeaMonsterPositions().contains(treasure));
        assertTrue(isReachable(game.getMap(), game.getColumbusPosition(), treasure));
    }

    @Test
    void successfulMovementIncreasesMoveCount() {
        Game game = openGame(15);

        assertTrue(game.goEast());
        assertEquals(1, game.getMoveCount());
    }

    @Test
    void blockedMovementPreservesCountAndEnemyPositions() {
        OceanMap map = new OceanMap(4, 0, new Random(1));
        map.getMap()[3][2] = true;
        Game game = new Game(map, new Random(15));
        List<Point> pirates = game.getPiratePositions();
        List<Point> monsters = game.getSeaMonsterPositions();

        assertFalse(game.goEast());
        assertEquals(0, game.getMoveCount());
        assertEquals(pirates, game.getPiratePositions());
        assertEquals(monsters, game.getSeaMonsterPositions());
    }

    @Test
    void safeTreasureCollectionWins() {
        Game game = openGame(15);

        assertTrue(game.goEast());
        assertTrue(game.isWon());
        assertTrue(game.isGameOver());
    }

    @Test
    void pirateCollisionLoses() {
        Game game = openGame(6);

        assertTrue(game.getPiratePositions().contains(new Point(3, 2)));
        assertTrue(game.goEast());
        assertTrue(game.isGameOver());
        assertFalse(game.isWon());
    }

    @Test
    void seaMonsterCollisionLoses() {
        Game game = openGame(0);

        assertTrue(game.getSeaMonsterPositions().contains(new Point(3, 2)));
        assertTrue(game.goEast());
        assertTrue(game.isGameOver());
        assertFalse(game.isWon());
    }

    @Test
    void movementStopsAfterVictoryOrDefeat() {
        Game wonGame = openGame(15);
        wonGame.goEast();
        Point wonPosition = wonGame.getColumbusPosition();
        int wonMoves = wonGame.getMoveCount();

        assertFalse(wonGame.goWest());
        assertEquals(wonPosition, wonGame.getColumbusPosition());
        assertEquals(wonMoves, wonGame.getMoveCount());

        Game lostGame = openGame(6);
        lostGame.goEast();
        Point lostPosition = lostGame.getColumbusPosition();
        int lostMoves = lostGame.getMoveCount();

        assertFalse(lostGame.goWest());
        assertEquals(lostPosition, lostGame.getColumbusPosition());
        assertEquals(lostMoves, lostGame.getMoveCount());
    }

    @Test
    void seededGamesAreReproducible() {
        Game first = new Game(new Random(9876));
        Game second = new Game(new Random(9876));

        assertTrue(Arrays.deepEquals(first.getMap(), second.getMap()));
        assertEquals(first.getColumbusPosition(), second.getColumbusPosition());
        assertEquals(first.getPiratePositions(), second.getPiratePositions());
        assertEquals(first.getSeaMonsterPositions(), second.getSeaMonsterPositions());
        assertEquals(first.getTreasurePosition(), second.getTreasurePosition());
    }

    private Game openGame(int seed) {
        return new Game(new OceanMap(4, 0, new Random(1)), new Random(seed));
    }

    private int countIslands(boolean[][] map) {
        int count = 0;
        for (boolean[] column : map) {
            for (boolean island : column) {
                if (island) count++;
            }
        }
        return count;
    }

    /** Uses four-direction BFS, matching the game's terrain reachability rule. */
    private boolean isReachable(boolean[][] map, Point start, Point target) {
        boolean[][] visited = new boolean[map.length][map[0].length];
        Deque<Point> queue = new ArrayDeque<>();
        queue.add(new Point(start));
        visited[start.x][start.y] = true;

        while (!queue.isEmpty()) {
            Point current = queue.removeFirst();
            if (current.equals(target)) return true;

            for (Point next : neighbors(current)) {
                if (next.x >= 0 && next.x < map.length
                        && next.y >= 0 && next.y < map[0].length
                        && !map[next.x][next.y] && !visited[next.x][next.y]) {
                    visited[next.x][next.y] = true;
                    queue.addLast(next);
                }
            }
        }
        return false;
    }

    private List<Point> neighbors(Point point) {
        List<Point> result = new ArrayList<>();
        result.add(new Point(point.x + 1, point.y));
        result.add(new Point(point.x - 1, point.y));
        result.add(new Point(point.x, point.y + 1));
        result.add(new Point(point.x, point.y - 1));
        return result;
    }
}
