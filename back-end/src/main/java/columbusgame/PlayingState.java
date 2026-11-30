package columbusgame;

/** State used while Columbus can still play the game. */
public class PlayingState implements GameState {

    private final Game game;

    public PlayingState(Game game) {
        this.game = game;
    }

    @Override
    public boolean move(Game.MoveDirection direction) {
        // PlayingState delegates the existing movement algorithm to Game.
        return game.moveShip(direction);
    }

    @Override
    public boolean isGameOver() {
        return false;
    }

    @Override
    public boolean isWon() {
        return false;
    }
}
