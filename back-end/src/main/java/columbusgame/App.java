package columbusgame;

import java.awt.Point;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import fi.iki.elonen.NanoHTTPD;

/**
 * HTTP entry point for the final project backend.
 */
public class App extends NanoHTTPD {

    private static final String JSON_CONTENT_TYPE = "application/json";
    private final Gson gson = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create();

    // One lock keeps a read, move, restart, and serialization operation together.
    private final Object gameLock = new Object();

    public App() throws IOException {
        super(8080);
        start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
        System.out.println("ColumbusGame backend running on port 8080");
    }

    public static void main(String[] args) {
        try {
            new App();
        } catch (IOException exception) {
            System.err.println("Could not start ColumbusGame backend:");
            exception.printStackTrace();
        }
    }

    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();

        if ("/api/status".equals(uri)) {
            if (session.getMethod() != Method.GET) {
                return response(Response.Status.METHOD_NOT_ALLOWED,
                        "{\"status\":\"method_not_allowed\"}");
            }
            return response(Response.Status.OK,
                    "{\"status\":\"ok\",\"message\":\"ColumbusGame backend is running\"}");
        }

        if ("/api/state".equals(uri)) {
            if (session.getMethod() != Method.GET) {
                return response(Response.Status.METHOD_NOT_ALLOWED,
                        "{\"status\":\"method_not_allowed\"}");
            }
            synchronized (gameLock) {
                return gameStateResponse(GameManager.getInstance().getGame());
            }
        }

        if ("/api/move".equals(uri)) {
            if (session.getMethod() != Method.POST) {
                return response(Response.Status.METHOD_NOT_ALLOWED,
                        "{\"status\":\"method_not_allowed\"}");
            }
            return handleMove(session);
        }

        if ("/api/newgame".equals(uri)) {
            if (session.getMethod() != Method.POST) {
                return response(Response.Status.METHOD_NOT_ALLOWED,
                        "{\"status\":\"method_not_allowed\"}");
            }
            synchronized (gameLock) {
                return gameStateResponse(GameManager.getInstance().newGame());
            }
        }

        return response(Response.Status.NOT_FOUND, "{\"status\":\"not_found\"}");
    }

    /** Parses and executes a movement while holding the game-operation lock. */
    private Response handleMove(IHTTPSession session) {
        String direction;
        try {
            Map<String, String> body = new java.util.HashMap<>();
            session.parseBody(body);
            String postData = body.get("postData");
            if (postData == null || postData.isBlank()) {
                return badRequest();
            }

            Map<?, ?> request = gson.fromJson(postData, Map.class);
            Object directionValue = request == null ? null : request.get("direction");
            if (!(directionValue instanceof String)) {
                return badRequest();
            }
            direction = (String) directionValue;
        } catch (IOException | ResponseException | JsonParseException exception) {
            // Only request-body and JSON parsing failures are client errors.
            return badRequest();
        }

        // Gameplay and response serialization are outside the parsing catch block.
        synchronized (gameLock) {
            Game game = GameManager.getInstance().getGame();
            if (!move(game, direction)) {
                return badRequest();
            }
            return gameStateResponse(game);
        }
    }

    private boolean move(Game game, String direction) {
        switch (direction.toLowerCase(Locale.ROOT)) {
            case "east":
                game.goEast();
                return true;
            case "west":
                game.goWest();
                return true;
            case "north":
                game.goNorth();
                return true;
            case "south":
                game.goSouth();
                return true;
            default:
                return false;
        }
    }

    /** Serializes the same complete state shape for all gameplay endpoints. */
    private Response gameStateResponse(Game game) {
        Map<String, Object> state = new LinkedHashMap<>();
        state.put("map", game.getMap());
        state.put("columbusPosition", pointMap(game.getColumbusPosition()));
        state.put("piratePositions", pointMaps(game.getPiratePositions()));
        state.put("seaMonsterPositions", pointMaps(game.getSeaMonsterPositions()));
        state.put("treasurePosition", pointMap(game.getTreasurePosition()));
        state.put("moveCount", game.getMoveCount());
        state.put("gameOver", game.isGameOver());
        state.put("won", game.isWon());
        return response(Response.Status.OK, gson.toJson(state));
    }

    private Map<String, Integer> pointMap(Point point) {
        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("x", point.x);
        result.put("y", point.y);
        return result;
    }

    private List<Map<String, Integer>> pointMaps(List<Point> points) {
        return points.stream().map(this::pointMap).toList();
    }

    private Response badRequest() {
        return response(Response.Status.BAD_REQUEST,
                "{\"status\":\"bad_request\"}");
    }

    private Response response(Response.Status status, String body) {
        return newFixedLengthResponse(status, JSON_CONTENT_TYPE, body);
    }
}
