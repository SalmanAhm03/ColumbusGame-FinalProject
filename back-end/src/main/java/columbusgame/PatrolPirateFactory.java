package columbusgame;

/** Creates pirates that use an independent PatrolStrategy instance. */
public class PatrolPirateFactory extends PirateFactory {

    @Override
    public PirateShip createPirate(
            int x,
            int y,
            boolean[][] oceanGrid) {
        return new PirateShip(
                x,
                y,
                oceanGrid,
                new PatrolStrategy());
    }
}
