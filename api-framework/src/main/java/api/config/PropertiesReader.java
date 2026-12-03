package api.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public class PropertiesReader {

    private final Logger log = LoggerFactory.getLogger(getClass());

    private final String baseName;
    private Properties props;

    public PropertiesReader(String baseName) {
        this.baseName = baseName;
    }

    private synchronized Properties props() {
        if (props == null) {
            props = load();
        }
        return props;
    }

    private Properties load() {
        Properties merged = new Properties();
        loadResource(merged, "/" + baseName + ".properties", true);

        String env = System.getProperty("env", "");
        if (!env.isBlank()) {
            loadResource(merged, "/" + baseName + "-" + env + ".properties", false);
        }

        for (String key : merged.stringPropertyNames()) {
            String override = System.getProperty(key);
            if (override == null) {
                override = System.getenv(toEnvName(key));
            }
            if (override != null) {
                merged.setProperty(key, override);
            }
        }

        log.info("Loaded {} config (env='{}')", baseName, env.isBlank() ? "<none>" : env);
        return merged;
    }

    private void loadResource(Properties target, String path, boolean required) {
        try (InputStream stream = PropertiesReader.class.getResourceAsStream(path)) {
            if (stream == null) {
                if (required) {
                    throw new IllegalStateException("Required config resource not found on classpath: " + path);
                }
                log.debug("Optional config resource not found, skipping: {}", path);
                return;
            }
            target.load(stream);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read config resource " + path, e);
        }
    }

    private static String toEnvName(String key) {
        return "P5D_" + key.toUpperCase().replace('.', '_');
    }

    public String get(String key) {
        String value = props().getProperty(key);
        if (value == null) {
            throw new IllegalStateException("Missing required config key: '" + key + "'");
        }
        return value;
    }

    public String getOrDefault(String key, String defaultValue) {
        return props().getProperty(key, defaultValue);
    }
}
