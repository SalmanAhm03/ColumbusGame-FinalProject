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
    
    // Stores the two pirate ships
    PirateShip pirate1;
    PirateShip pirate2;

    // Displays the pirate ships on the ocean
    ImageView pirateImageView1;
    ImageView pirateImageView2;

    // Tracks whether a pirate has caught Columbus
    boolean gameOver = false;

    @Override
    public void start(Stage oceanStage) throws Exception {

        oceanMap = new OceanMap();
        root = new AnchorPane();

        drawMap();

        ship = new Ship(oceanGrid);
        loadShipImage();

        // Create and display the pirate ships
        createPirates();
        loadPirateImages();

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

    // Creates two pirate ships in empty ocean cells
    private void createPirates() {
        java.util.Random random = new java.util.Random();

        int x1;
        int y1;
        int x2;
        int y2;

        // Find an empty position for the first pirate
        do {
            x1 = random.nextInt(dimensions);
            y1 = random.nextInt(dimensions);
        } while (oceanGrid[x1][y1] ||
             (x1 == ship.getShipLocation().x &&
              y1 == ship.getShipLocation().y));

        pirate1 = new PirateShip(x1, y1, oceanGrid);

        // Find an empty position for the second pirate
        do {
            x2 = random.nextInt(dimensions);
            y2 = random.nextInt(dimensions);
        } while (oceanGrid[x2][y2] ||
             (x2 == ship.getShipLocation().x &&
              y2 == ship.getShipLocation().y) ||
             (x2 == x1 && y2 == y1));

        pirate2 = new PirateShip(x2, y2, oceanGrid);

        // Register both pirates to receive Columbus's movements
        ship.addObserver(pirate1);
        ship.addObserver(pirate2);
    }

    // Loads and displays both pirate ship images
    private void loadPirateImages() {
        // Load the pirate ship image
        Image pirateImage = new Image(
            "file:img/pirateShip.png",
            50,
            50,
            true,
            true
        );

        // Display the first pirate
        pirateImageView1 = new ImageView(pirateImage);

        pirateImageView1.setX(pirate1.getShipLocation().x * scale);
        pirateImageView1.setY(pirate1.getShipLocation().y * scale);

        root.getChildren().add(pirateImageView1);

        // Display the second pirate
        pirateImageView2 = new ImageView(pirateImage);

        pirateImageView2.setX(pirate2.getShipLocation().x * scale);
        pirateImageView2.setY(pirate2.getShipLocation().y * scale);

        root.getChildren().add(pirateImageView2);
    }

    
    private void startSailing(Scene scene) {
        scene.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent ke) {
                // Stop movement after the game ends
                if (gameOver) {
                    return;
                }

                // Move Columbus using the arrow keys
                switch (ke.getCode()) {
                    case RIGHT: ship.goEast(); break;
                    case LEFT: ship.goWest(); break;
                    case UP: ship.goNorth(); break;
                    case DOWN: ship.goSouth(); break;
                    default: return;
                }

                // Update Columbus's image position
                shipImageView.setX(ship.getShipLocation().x * scale);
                shipImageView.setY(ship.getShipLocation().y * scale);

                // Update the first pirate's image position
                pirateImageView1.setX(pirate1.getShipLocation().x * scale);
                pirateImageView1.setY(pirate1.getShipLocation().y * scale);

                // Update the second pirate's image position
                pirateImageView2.setX(pirate2.getShipLocation().x * scale);
                pirateImageView2.setY(pirate2.getShipLocation().y * scale);

                // Check if a pirate has caught Columbus
                checkCollisions();
            }
        });
    }


    // Checks whether either pirate has caught Columbus
    private void checkCollisions() {
        // Compare Columbus's position with both pirates
        if (ship.getShipLocation().equals(pirate1.getShipLocation()) ||
            ship.getShipLocation().equals(pirate2.getShipLocation())) {

            gameOver = true;

            // Display a message when Columbus is caught
            javafx.scene.control.Alert alert =
                new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.INFORMATION
                );

            alert.setTitle("Game Over");
            alert.setHeaderText("Columbus has been captured!");
            alert.setContentText("A pirate ship caught Christopher Columbus.");
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}