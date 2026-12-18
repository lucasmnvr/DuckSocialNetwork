package com.ducktaskrunner;

import com.ducktaskrunner.UserInterface.UI;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class  Main
{
    public static void main(String[] args)
    {
        Map<String, String> config;
        try
        {
            config = loadDotEnv();
        }
        catch (IOException e)
        {
            System.err.println("Could not read .env: " + e.getMessage());
            return;
        }

        String databaseUrl = getConfig(config, "DUCK_DB_URL", "jdbc:postgresql://localhost:5432/DuckSocialNetwork");
        String databaseUser = getConfig(config, "DUCK_DB_USER", "postgres");
        String databasePassword = getConfig(config, "DUCK_DB_PASSWORD", null);
        if (databasePassword == null || databasePassword.isBlank())
        {
            System.err.println("Set DUCK_DB_PASSWORD in .env or in the process environment before starting the application.");
            return;
        }

        try(Connection conn= DriverManager.getConnection(databaseUrl,databaseUser,databasePassword))
        {
            System.out.println("Connected to database");
            UI ui=new UI(conn);
            ui.run();
        }
        catch(SQLException e)
        {
            e.printStackTrace();
        }
    }

    private static String getConfig(Map<String, String> dotEnv, String key, String defaultValue)
    {
        String environmentValue = System.getenv(key);
        return environmentValue != null && !environmentValue.isBlank()
                ? environmentValue : dotEnv.getOrDefault(key, defaultValue);
    }

    private static Map<String, String> loadDotEnv() throws IOException
    {
        Map<String, String> values = new HashMap<>();
        Path file = Path.of(".env");
        if (!Files.exists(file)) return values;

        for (String line : Files.readAllLines(file))
        {
            String entry = line.strip();
            if (entry.isEmpty() || entry.startsWith("#")) continue;
            if (entry.startsWith("export ")) entry = entry.substring(7).strip();
            int separator = entry.indexOf('=');
            if (separator <= 0) continue;

            String key = entry.substring(0, separator).strip();
            String value = entry.substring(separator + 1).strip();
            if (value.length() >= 2 &&
                ((value.startsWith("\"") && value.endsWith("\"")) ||
                 (value.startsWith("'") && value.endsWith("'"))))
            {
                value = value.substring(1, value.length() - 1);
            }
            values.put(key, value);
        }
        return values;
    }
}
