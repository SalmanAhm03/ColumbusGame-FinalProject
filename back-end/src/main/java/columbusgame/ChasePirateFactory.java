package columbusgame;

/** Creates pirates that use the original greedy ChaseStrategy. */
public class ChasePirateFactory extends PirateFactory {

    @Override
    public PirateShip createPirate(
            int x,
            int y,
            boolean[][] oceanGrid) {
        return new PirateShip(
                x,
                y,
                oceanGrid,
                new ChaseStrategy());
    }
}
