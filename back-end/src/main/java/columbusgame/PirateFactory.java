package columbusgame;

/**
 * Abstract creator for pirates. Concrete factories choose the Strategy used
 * by each PirateShip they create.
 */
public abstract class PirateFactory {

    public abstract PirateShip createPirate(
            int x,
            int y,
            boolean[][] oceanGrid);
}
