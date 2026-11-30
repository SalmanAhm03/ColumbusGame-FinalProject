package columbusgame;

/** Creates pirates that use SmartChaseStrategy. */
public class SmartPirateFactory extends PirateFactory {

    @Override
    public PirateShip createPirate(
            int x,
            int y,
            boolean[][] oceanGrid) {
        return new PirateShip(
                x,
                y,
                oceanGrid,
                new SmartChaseStrategy());
    }
}
