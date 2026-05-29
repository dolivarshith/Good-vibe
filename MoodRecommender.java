import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MoodRecommender {

    private static final int PORT = 8080;
    
    // Mapping mood emojis to recommendations JSON
    private static final Map<String, String> MOOD_DB = new HashMap<>();

    static {
        MOOD_DB.put("😊", "[\n" +
                "  {\"title\": \"Happy Hits\", \"description\": \"Upbeats for a joyful mood\", \"artist\": \"Spotify\", \"image\": \"https://i.scdn.co/image/ab67706f00000003b55ceb070bbaf264e16d97c7\"},\n" +
                "  {\"title\": \"Walking on Sunshine\", \"description\": \"Katrina & The Waves\", \"artist\": \"Katrina & The Waves\", \"image\": \"https://i.scdn.co/image/ab67616d0000b273b7548bdeaf5a3a2e307ee4b2\"}\n" +
                "]");
        MOOD_DB.put("😢", "[\n" +
                "  {\"title\": \"Sad Indie\", \"description\": \"For when you need to feel it all\", \"artist\": \"Spotify\", \"image\": \"https://i.scdn.co/image/ab67706f00000003a3d2e676ea9ffebd6ad67d94\"},\n" +
                "  {\"title\": \"Someone Like You\", \"description\": \"Adele\", \"artist\": \"Adele\", \"image\": \"https://i.scdn.co/image/ab67616d0000b27362df2f8c5b9f933f81e6e053\"}\n" +
                "]");
        MOOD_DB.put("🎶", "[\n" +
                "  {\"title\": \"Lo-Fi Beats\", \"description\": \"Beats to relax/study to\", \"artist\": \"Lofi Girl\", \"image\": \"https://i.scdn.co/image/ab67706c0000da84ff5f22e83afbc1ea4fe0c204\"},\n" +
                "  {\"title\": \"Chillout Lounge\", \"description\": \"Just kick back and relax\", \"artist\": \"Spotify\", \"image\": \"https://i.scdn.co/image/ab67706f00000003b0c5112e3ceccf09b2ac9d50\"}\n" +
                "]");
        MOOD_DB.put("🚀", "[\n" +
                "  {\"title\": \"Hype & Energy\", \"description\": \"Get ready to go fast\", \"artist\": \"Spotify\", \"image\": \"https://i.scdn.co/image/ab67706f00000003b41d227b203c914eec205cce\"},\n" +
                "  {\"title\": \"Till I Collapse\", \"description\": \"Eminem\", \"artist\": \"Eminem\", \"image\": \"https://i.scdn.co/image/ab67616d0000b273b64c7e6b72d257a44fef89e2\"}\n" +
                "]");
        MOOD_DB.put("🔥", "[\n" +
                "  {\"title\": \"Workout Motivation\", \"description\": \"Push yourself to the limit\", \"artist\": \"Spotify\", \"image\": \"https://i.scdn.co/image/ab67706f00000003612809f6b0fbb46fd4b2ba27\"},\n" +
                "  {\"title\": \"Eye of the Tiger\", \"description\": \"Survivor\", \"artist\": \"Survivor\", \"image\": \"https://i.scdn.co/image/ab67616d0000b2731d154ee42fa916629ad592b5\"}\n" +
                "]");
    }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/recommend", new ApiHandler());
        
        server.setExecutor(null); // creates a default executor
        server.start();
        System.out.println("Mood Recommender Server started on port " + PORT);
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if ("/".equals(path)) {
                path = "/index.html";
            }
            
            File file = new File("." + path);
            if (file.exists() && file.isFile()) {
                String mimeType = "text/plain";
                if (path.endsWith(".html")) mimeType = "text/html";
                else if (path.endsWith(".css")) mimeType = "text/css";
                else if (path.endsWith(".js")) mimeType = "application/javascript";

                exchange.getResponseHeaders().set("Content-Type", mimeType);
                exchange.sendResponseHeaders(200, file.length());
                
                try (OutputStream os = exchange.getResponseBody()) {
                    Files.copy(file.toPath(), os);
                }
            } else {
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
    }

    static class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
            
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            String query = exchange.getRequestURI().getQuery();
            String response = "[]";
            
            if (query != null && query.startsWith("mood=")) {
                String mood = java.net.URLDecoder.decode(query.substring(5), StandardCharsets.UTF_8.name());
                if (MOOD_DB.containsKey(mood)) {
                    response = MOOD_DB.get(mood);
                }
            }
            
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }
}
