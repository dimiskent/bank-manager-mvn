package be.skenteridis.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static final Properties props = new Properties();
    static {
        try(InputStream stream = ConfigManager.class.getClassLoader().getResourceAsStream("config.properties")) {
            props.load(stream);
        } catch (IOException e) {
            throw new RuntimeException("Cannot read configuration due to an error: " + e.getMessage());
        }
    }
    public static String get(String key) {
        return props.getProperty(key);
    }
}
