
package database;

import java.sql.Connection;
import java.sql.DriverManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class DatabaseConnection {

    private static Map<String, String> loadEnvFile()
            throws IOException {

        Map<String, String> env = new HashMap<>();

        // Support running from either HMS or Project folder.
        Path envPath = Path.of(".env");

        if (!Files.exists(envPath)) {
            envPath = Path.of("Project", ".env");
        }

        if (!Files.exists(envPath)) {
            throw new IOException(
                ".env file not found. Check your project folder."
            );
        }

        for (String line : Files.readAllLines(envPath)) {

            line = line.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            int separator = line.indexOf('=');

            if (separator <= 0) {
                continue;
            }

            String key = line.substring(0, separator).trim();
            String value = line.substring(separator + 1).trim();

            // Allow optional surrounding quotes.
            if (value.length() >= 2 &&
                ((value.startsWith("\"") && value.endsWith("\"")) ||
                 (value.startsWith("'") && value.endsWith("'")))) {

                value = value.substring(1, value.length() - 1);
            }

            env.put(key, value);
        }

        return env;
    }

    private static String getConfig(
            Map<String, String> env,
            String key) {

        // Actual OS environment variables take priority.
        String value = System.getenv(key);

        if (value == null || value.isBlank()) {
            value = env.get(key);
        }

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Missing database configuration: " + key
            );
        }

        return value;
    }

    public static Connection connect() {

        try {

            Map<String, String> env = loadEnvFile();

            String url = getConfig(env, "DB_URL");

            String user = getConfig(env, "DB_USER");

            // PASSWORD
            String password = "Kpopfan2$";

            Connection connection =
                DriverManager.getConnection(
                    url,
                    user,
                    password
                );

            System.out.println(
                "Database Connected Successfully!"
            );

            return connection;

        }
        catch (Exception e) {

            System.err.println(
                "Database connection failed: " + e.getMessage()
            );

            return null;
        }
    }
}
