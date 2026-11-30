package columbusgame;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Coordinates the backend game entities without depending on JavaFX.
 *
 * This class currently contains the core game loop, treasure victory rule,
 * and simple sea-monster enemy behavior. Game states will be added later.
 */
public class Game {

    private static final int PIRATE_COUNT = 3;
    private static final int SEA_MONSTER_COUNT = 2;
    private static final int MAX_INITIALIZATION_ATTEMPTS = 100;

    private final OceanMap oceanMap;
    private final Ship ship;
    private final List<PirateShip> pirates;
    private final List<SeaMonster> seaMonsters;
    private final Treasure treasure;

    private int moveCount;
    private boolean gameOver;
    private boolean won;

    /** Creates a normal game using the default map and random placement. */
    public Game() {
        this(new Random());
    }

    /**
     * Creates a normal game with controlled randomness for repeatable tests.
     */
    public Game(Random random) {
        this(createRandomSetup(requireRandom(random)));
    }

    /** Uses a completed setup so all final game fields are assigned once. */
    private Game(GameSetup setup) {
        this.oceanMap = setup.oceanMap;
        this.ship = setup.ship;
        this.pirates = setup.pirates;
        this.seaMonsters = setup.seaMonsters;
        this.treasure = setup.treasure;
        this.moveCount = 0;
        this.gameOver = false;
        this.won = false;
        registerEnemyObservers();
    }

    /**
     * Creates a game from a supplied map. This keeps map construction
     * deterministic in tests and makes spawning rules easy to verify.
     */
    public Game(OceanMap oceanMap, Random random) {
        if (oceanMap == null) {
            throw new IllegalArgumentException("Ocean map cannot be null.");
        }
        requireRandom(random);

        this.oceanMap = oceanMap;
        this.ship = new Ship(oceanMap.getMap(), oceanMap.getStartingPosition());
        this.pirates = createPirates(oceanMap, random);
        this.treasure = createTreasure(oceanMap, pirates, random);
        this.seaMonsters = createSeaMonsters(oceanMap, pirates, treasure, random);
        this.moveCount = 0;
        this.gameOver = false;
        this.won = false;
        registerEnemyObservers();
    }

    /** Registers every enemy as an observer after construction is complete. */
    private void registerEnemyObservers() {
        // Ship notifications are synchronous, so each pirate responds during
        // the movement method call rather than in a later background task.
        for (PirateShip pirate : pirates) {
            ship.addObserver(pirate);
        }
        for (SeaMonster seaMonster : seaMonsters) {
            ship.addObserver(seaMonster);
        }
    }

    /**
     * Builds a normal randomized game. Only the specific no-treasure case is
     * retried; invalid arguments and programming errors are not hidden.
     */
    private static GameSetup createRandomSetup(Random random) {
        for (int attempt = 1; attempt <= MAX_INITIALIZATION_ATTEMPTS; attempt++) {
            OceanMap map = new OceanMap(
                    OceanMap.DEFAULT_DIMENSION,
                    OceanMap.DEFAULT_ISLAND_COUNT,
                    random);
            Ship ship = new Ship(map.getMap(), map.getStartingPosition());
            List<PirateShip> pirates = createPirates(map, random);

            try {
                Treasure treasure = createTreasure(map, pirates, random);
                List<SeaMonster> seaMonsters = createSeaMonsters(
                        map, pirates, treasure, random);
                return new GameSetup(
                        map, ship, pirates, seaMonsters, treasure);
            } catch (NoTreasurePositionException
                    | NoSeaMonsterPositionException exception) {
                // A new map may provide a different reachable region. The
                // loop remains bounded by MAX_INITIALIZATION_ATTEMPTS.
            }
        }

        throw new IllegalArgumentException(
                "Could not create a reachable treasure after "
                        + MAX_INITIALIZATION_ATTEMPTS + " attempts.");
    }

    private static Random requireRandom(Random random) {
        if (random == null) {
            throw new IllegalArgumentException(
                    "Random generator cannot be null.");
        }
        return random;
    }

    /**
     * Places pirates by shuffling a finite list of valid cells. This avoids an
     * indefinite retry loop when a small custom map has too few free cells.
     */
    private static List<PirateShip> createPirates(
            OceanMap oceanMap,
            Random random) {
        List<Point> availableCells = new ArrayList<>();
        Point startingPosition = oceanMap.getStartingPosition();
        boolean[][] grid = oceanMap.getMap();

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[0].length; y++) {
                if (!grid[x][y] && !startingPosition.equals(new Point(x, y))) {
                    availableCells.add(new Point(x, y));
                }
            }
        }

        if (availableCells.size() < PIRATE_COUNT) {
            throw new IllegalArgumentException(
                    "The map does not have enough valid pirate positions.");
        }

        Collections.shuffle(availableCells, random);
        List<PirateShip> createdPirates = new ArrayList<>();
        // The three pirates demonstrate three independent Strategy objects.
        MovementStrategy[] strategies = {
                new ChaseStrategy(),
                new SmartChaseStrategy(),
                new PatrolStrategy()
        };
        for (int index = 0; index < PIRATE_COUNT; index++) {
            Point position = availableCells.get(index);
            createdPirates.add(new PirateShip(
                    position.x,
                    position.y,
                    grid,
                    strategies[index]));
        }
        return createdPirates;
    }

    /**
     * Creates exactly one treasure from reachable, unoccupied ocean cells.
     * BFS is used so disconnected ocean regions cannot receive the treasure.
     */
    private static Treasure createTreasure(
            OceanMap oceanMap,
            List<PirateShip> pirates,
            Random random) {
        List<Point> reachableCells = findReachableCells(oceanMap);
        Point startingPosition = oceanMap.getStartingPosition();
        List<Point> availableCells = new ArrayList<>();

        for (Point cell : reachableCells) {
            if (!cell.equals(startingPosition)
                    && !containsPiratePosition(pirates, cell)) {
                availableCells.add(cell);
            }
        }

        if (availableCells.isEmpty()) {
            throw new NoTreasurePositionException(
                    "The map has no reachable cell available for treasure.");
        }

        // Selecting from a finite list preserves seeded randomness and cannot
        // loop forever when a custom map has very few valid cells.
        Point selectedCell = availableCells.get(random.nextInt(availableCells.size()));
        return new Treasure(selectedCell);
    }

    /**
     * Finds every open cell reachable from Columbus using four-direction BFS.
     * The visited array prevents cells from being queued repeatedly.
     */
    private static List<Point> findReachableCells(OceanMap oceanMap) {
        boolean[][] grid = oceanMap.getMap();
        boolean[][] visited = new boolean[grid.length][grid[0].length];
        Deque<Point> queue = new ArrayDeque<>();
        List<Point> reachableCells = new ArrayList<>();
        Point start = oceanMap.getStartingPosition();

        queue.add(new Point(start));
        visited[start.x][start.y] = true;

        int[][] directions = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        while (!queue.isEmpty()) {
            Point current = queue.removeFirst();
            reachableCells.add(current);

            for (int[] direction : directions) {
                int nextX = current.x + direction[0];
                int nextY = current.y + direction[1];

                if (isValidOpenCell(grid, nextX, nextY)
                        && !visited[nextX][nextY]) {
                    visited[nextX][nextY] = true;
                    queue.addLast(new Point(nextX, nextY));
                }
            }
        }

        return reachableCells;
    }

    private static boolean isValidOpenCell(boolean[][] grid, int x, int y) {
        return x >= 0 && x < grid.length
                && y >= 0 && y < grid[0].length
                && !grid[x][y];
    }

    private static boolean containsPiratePosition(
            List<PirateShip> pirates,
            Point target) {
        for (PirateShip pirate : pirates) {
            if (target.equals(pirate.getShipLocation())) {
                return true;
            }
        }
        return false;
    }

    /** Attempts to move Columbus east. */
    public boolean goEast() {
        return moveShip(MoveDirection.EAST);
    }

    /** Attempts to move Columbus west. */
    public boolean goWest() {
        return moveShip(MoveDirection.WEST);
    }

    /** Attempts to move Columbus north. */
    public boolean goNorth() {
        return moveShip(MoveDirection.NORTH);
    }

    /** Attempts to move Columbus south. */
    public boolean goSouth() {
        return moveShip(MoveDirection.SOUTH);
    }

    /**
     * Coordinates one player turn. A move is successful only when Ship's
     * position changes; blocked moves do not notify pirates or advance turns.
     */
    private boolean moveShip(MoveDirection direction) {
        if (gameOver) {
            return false;
        }

        // Save pirate positions before Ship notifies its observers. This lets
        // us detect entering a pirate's old cell even if that pirate moves
        // away immediately during synchronous Observer notification.
        List<Point> piratePositionsBeforeMove = getPiratePositions();
        List<Point> monsterPositionsBeforeMove = getSeaMonsterPositions();
        Point shipPositionBeforeMove = ship.getShipLocation();

        switch (direction) {
            case EAST:
                ship.goEast();
                break;
            case WEST:
                ship.goWest();
                break;
            case NORTH:
                ship.goNorth();
                break;
            case SOUTH:
                ship.goSouth();
                break;
            default:
                throw new IllegalArgumentException("Unknown movement direction.");
        }

        Point shipPositionAfterMove = ship.getShipLocation();
        if (shipPositionBeforeMove.equals(shipPositionAfterMove)) {
            return false;
        }

        moveCount++;

        if (containsPosition(piratePositionsBeforeMove, shipPositionAfterMove)
                || isPirateCollision(shipPositionAfterMove)
                || containsPosition(monsterPositionsBeforeMove, shipPositionAfterMove)
                || isSeaMonsterCollision(shipPositionAfterMove)) {
            gameOver = true;
            return true;
        }

        // Collision is checked first so defeat takes priority over victory.
        if (shipPositionAfterMove.equals(treasure.getPosition())) {
            won = true;
            gameOver = true;
        }

        return true;
    }

    /** Checks the pirates' post-notification positions. */
    private boolean isPirateCollision(Point shipPosition) {
        for (PirateShip pirate : pirates) {
            if (shipPosition.equals(pirate.getShipLocation())) {
                return true;
            }
        }
        return false;
    }

    /** Checks sea-monster positions after synchronous Observer notification. */
    private boolean isSeaMonsterCollision(Point shipPosition) {
        for (SeaMonster seaMonster : seaMonsters) {
            if (shipPosition.equals(seaMonster.getShipLocation())) {
                return true;
            }
        }
        return false;
    }

    private boolean containsPosition(List<Point> positions, Point target) {
        for (Point position : positions) {
            if (position.equals(target)) {
                return true;
            }
        }
        return false;
    }

    public boolean[][] getMap() {
        boolean[][] source = oceanMap.getMap();
        boolean[][] copy = new boolean[source.length][];
        for (int x = 0; x < source.length; x++) {
            copy[x] = source[x].clone();
        }
        return copy;
    }

    public Point getColumbusPosition() {
        return ship.getShipLocation();
    }

    /** Returns copied positions so callers cannot mutate pirate state. */
    public List<Point> getPiratePositions() {
        List<Point> positions = new ArrayList<>();
        for (PirateShip pirate : pirates) {
            positions.add(pirate.getShipLocation());
        }
        return Collections.unmodifiableList(positions);
    }

    /** Returns defensive copies of the current sea-monster positions. */
    public List<Point> getSeaMonsterPositions() {
        List<Point> positions = new ArrayList<>();
        for (SeaMonster seaMonster : seaMonsters) {
            positions.add(seaMonster.getShipLocation());
        }
        return Collections.unmodifiableList(positions);
    }

    public int getMoveCount() {
        return moveCount;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public Point getTreasurePosition() {
        return treasure.getPosition();
    }

    public boolean isWon() {
        return won;
    }

    /** Returns the number of registered pirate observers, which is three. */
    public int getPirateObserverCount() {
        return pirates.size();
    }

    /** Returns the total number of pirate and sea-monster observers. */
    public int getEnemyObserverCount() {
        return ship.countObservers();
    }

    /** Holds one complete initialization without changing the public API. */
    private static class GameSetup {
        private final OceanMap oceanMap;
        private final Ship ship;
        private final List<PirateShip> pirates;
        private final List<SeaMonster> seaMonsters;
        private final Treasure treasure;

        private GameSetup(
                OceanMap oceanMap,
                Ship ship,
                List<PirateShip> pirates,
                List<SeaMonster> seaMonsters,
                Treasure treasure) {
            this.oceanMap = oceanMap;
            this.ship = ship;
            this.pirates = pirates;
            this.seaMonsters = seaMonsters;
            this.treasure = treasure;
        }
    }

    /** Places both sea monsters on distinct valid cells. */
    private static List<SeaMonster> createSeaMonsters(
            OceanMap oceanMap,
            List<PirateShip> pirates,
            Treasure treasure,
            Random random) {
        List<Point> availableCells = new ArrayList<>();
        Point startingPosition = oceanMap.getStartingPosition();
        boolean[][] grid = oceanMap.getMap();

        for (int x = 0; x < grid.length; x++) {
            for (int y = 0; y < grid[0].length; y++) {
                Point position = new Point(x, y);
                if (!grid[x][y]
                        && !startingPosition.equals(position)
                        && !containsPiratePosition(pirates, position)
                        && !treasure.getPosition().equals(position)) {
                    availableCells.add(position);
                }
            }
        }

        if (availableCells.size() < SEA_MONSTER_COUNT) {
            throw new NoSeaMonsterPositionException(
                    "The map does not have enough valid sea-monster positions.");
        }

        Collections.shuffle(availableCells, random);
        List<SeaMonster> createdMonsters = new ArrayList<>();
        for (int index = 0; index < SEA_MONSTER_COUNT; index++) {
            Point position = availableCells.get(index);
            createdMonsters.add(new SeaMonster(position.x, position.y, grid));
        }
        return createdMonsters;
    }

    /** Marks only the recoverable randomized-map setup failure. */
    private static class NoTreasurePositionException
            extends IllegalArgumentException {
        private NoTreasurePositionException(String message) {
            super(message);
        }
    }

    /** Marks only the recoverable sea-monster placement failure. */
    private static class NoSeaMonsterPositionException
            extends IllegalArgumentException {
        private NoSeaMonsterPositionException(String message) {
            super(message);
        }
    }

    private enum MoveDirection {
        EAST,
        WEST,
        NORTH,
        SOUTH
    }
}
