package columbusgame;

/** State used after Columbus safely reaches the treasure. */
public class WonState implements GameState {

    @Override
    public boolean move(Game.MoveDirection direction) {
        return false;
    }

    @Override
    public boolean isGameOver() {
        return true;
    }

    @Override
    public boolean isWon() {
        return true;
    }
}
