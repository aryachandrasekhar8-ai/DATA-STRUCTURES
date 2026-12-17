import server.TrafficServer;
import java.io.File;

/**
 * Application Entry Point for Traffic Fine Management System.
 * Starts embedded HTTP server and serves both web UI and REST DSA APIs.
 */
public class Main {
    public static void main(String[] args) {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }

        // Locate web directory
        String webDir = "web";
        File dir = new File(webDir);
        if (!dir.exists() || !dir.isDirectory()) {
            // Check relative to current running folder
            File parentWeb = new File("../web");
            if (parentWeb.exists() && parentWeb.isDirectory()) {
                webDir = "../web";
            }
        }

        try {
            TrafficServer server = new TrafficServer(port, webDir);
            server.start();

            System.out.println("Traffic Fine Management System initialized successfully.");
            System.out.println("Open your web browser and navigate to: http://localhost:" + port);
            System.out.println("Default Login Credentials:");
            System.out.println("  - Admin:   username: 'admin'          password: 'traffic123'");
            System.out.println("  - Officer: username: 'officer_sharma' password: 'patrol2026'");
            System.out.println("Press Ctrl+C to stop the server.\n");

        } catch (Exception e) {
            if (e instanceof java.net.BindException) {
                System.err.println("Port " + port + " is already in use. Close the other service or run run.bat 8081.");
            } else {
                System.err.println("Fatal error starting TrafficServer: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }
}
