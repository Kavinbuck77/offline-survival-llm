import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class SurvivalAPI {

    private static final int PORT = 8080;
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    public static void main(String[] args) throws IOException {
        // Initialize the Main class components
        initializeMainComponents();

        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("Survival Assistant API running on port " + PORT);

        while (true) {
            Socket clientSocket = serverSocket.accept();
            executor.submit(() -> handleRequest(clientSocket));
        }
    }

    private static void initializeMainComponents() {
        // Initialize all the components that Main.main() would normally initialize
        Main.initializeComponents();
    }

    private static void handleRequest(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
             PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

            String requestLine = in.readLine();
            if (requestLine != null && requestLine.startsWith("GET /query?")) {
                String query = extractQuery(requestLine);
                if (query != null) {
                    // Call your existing Main.handleQuery method
                    String response = Main.handleQuery(query);
                    out.println("HTTP/1.1 200 OK");
                    out.println("Content-Type: text/plain");
                    out.println("Access-Control-Allow-Origin: *");
                    out.println();
                    out.println(response);
                } else {
                    out.println("HTTP/1.1 400 Bad Request");
                    out.println();
                    out.println("Missing query parameter");
                }
            } else {
                out.println("HTTP/1.1 404 Not Found");
                out.println();
                out.println("Use: GET /query?text=your+survival+question");
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static String extractQuery(String requestLine) {
        try {
            String queryPart = requestLine.split(" ")[1]; // GET /query?text=... HTTP/1.1
            if (queryPart.startsWith("/query?")) {
                String params = queryPart.substring(7); // text=...
                for (String param : params.split("&")) {
                    if (param.startsWith("text=")) {
                        return URLDecoder.decode(param.substring(5), "UTF-8");
                    }
                }
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }
}