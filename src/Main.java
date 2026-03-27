import server.APIServer;

public class Main {
    public static void main(String[] args) {
        System.out.println("Starting AI Interview Coding Practice System...");
        
        try {
            APIServer server = new APIServer(8080);
            server.start();
        } catch (Exception e) {
            System.err.println("Failed to start server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
