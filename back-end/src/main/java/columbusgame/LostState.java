package columbusgame;

/** State used after Columbus is caught by an enemy. */
public class LostState implements GameState {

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
        return false;
    }
}
