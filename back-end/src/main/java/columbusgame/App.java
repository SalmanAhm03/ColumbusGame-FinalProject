package columbusgame;

import java.io.IOException;

import fi.iki.elonen.NanoHTTPD;

/**
 * Minimal HTTP entry point for the final project backend.
 *
 * The game model will be added in later stages. For now, this endpoint
 * confirms that the React frontend can communicate with Java over HTTP.
 */
public class App extends NanoHTTPD {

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
        if ("/api/status".equals(session.getUri())) {
            return newFixedLengthResponse(
                    Response.Status.OK,
                    "application/json",
                    "{\"status\":\"ok\",\"message\":\"ColumbusGame backend is running\"}");
        }

        return newFixedLengthResponse(
                Response.Status.NOT_FOUND,
                "application/json",
                "{\"status\":\"not_found\"}");
    }
}
