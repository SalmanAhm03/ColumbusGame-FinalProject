package columbusgame;

/**
 * Singleton manager for the currently active game.
 *
 * The eager instance and private constructor ensure that normal callers use
 * one shared manager while still allowing Game itself to be created directly
 * for tests.
 */
public class GameManager {

    // Eager initialization creates the single manager when the class loads.
    private static final GameManager instance = new GameManager();

    private Game currentGame;

    /** Creates the initial active game and prevents outside construction. */
    private GameManager() {
        currentGame = new Game();
    }

    /** Returns the one shared GameManager instance. */
    public static GameManager getInstance() {
        return instance;
    }

    /** Returns the game currently managed by this Singleton. */
    public Game getGame() {
        return currentGame;
    }

    /** Replaces the active game and returns the new game for immediate use. */
    public Game newGame() {
        currentGame = new Game();
        return currentGame;
    }
}
