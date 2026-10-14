package columbusgame;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.event.EventHandler;
import javafx.scene.input.KeyEvent;

public class OceanExplorer extends Application {

    final int dimensions = 10;
    final int scale = 50;

    OceanMap oceanMap;
    boolean[][] oceanGrid;
    AnchorPane root;

    Ship ship;
    ImageView shipImageView;

    @Override
    public void start(Stage oceanStage) throws Exception {

        oceanMap = new OceanMap();
        root = new AnchorPane();

        drawMap();

        ship = new Ship(oceanGrid);
        loadShipImage();

        Scene scene = new Scene(root, 500, 500);

        startSailing(scene);

        oceanStage.setScene(scene);
        oceanStage.setTitle("Christopher Columbus Sails the Ocean Blue");
        oceanStage.show();
    }

    private void drawMap() {

        oceanGrid = oceanMap.getMap();

        for (int x = 0; x < dimensions; x++) {

            for (int y = 0; y < dimensions; y++) {

                Rectangle rect = new Rectangle(
                    x * scale,
                    y * scale,
                    scale,
                    scale
                );

                rect.setStroke(Color.BLACK);

                if (oceanGrid[x][y] == true) {
                    rect.setFill(Color.GREEN);
                } else {
                    rect.setFill(Color.PALETURQUOISE);
                }

                root.getChildren().add(rect);
            }
        }
    }

    private void loadShipImage() {

        Image shipImage = new Image(
            "file:img/ship.png",
            50,
            50,
            true,
            true
        );

        shipImageView = new ImageView(shipImage);

        shipImageView.setX(ship.getShipLocation().x * scale);
        shipImageView.setY(ship.getShipLocation().y * scale);

        root.getChildren().add(shipImageView);
    }

    private void startSailing(Scene scene) {

    scene.setOnKeyPressed(new EventHandler<KeyEvent>() {

        @Override
        public void handle(KeyEvent ke) {

            switch (ke.getCode()) {

                case RIGHT:
                    ship.goEast();
                    break;

                case LEFT:
                    ship.goWest();
                    break;

                case UP:
                    ship.goNorth();
                    break;

                case DOWN:
                    ship.goSouth();
                    break;

                default:
                    break;
            }

            shipImageView.setX(ship.getShipLocation().x * scale);
            shipImageView.setY(ship.getShipLocation().y * scale);
        }
    });
}

    public static void main(String[] args) {
        launch(args);
    }
}