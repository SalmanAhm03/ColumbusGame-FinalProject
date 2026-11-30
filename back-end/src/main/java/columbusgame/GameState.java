package columbusgame;

/** Defines the behavior that changes with the current game state. */
public interface GameState {

    /** Attempts one player movement in the requested direction. */
    boolean move(Game.MoveDirection direction);

    boolean isGameOver();

    boolean isWon();
}
