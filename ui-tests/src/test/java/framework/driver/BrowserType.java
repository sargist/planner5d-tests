package framework.driver;

import java.util.Arrays;
import java.util.stream.Collectors;

public enum BrowserType {
    CHROME, FIREFOX, EDGE;

    public static BrowserType from(String name) {
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Unsupported browser: '" + name + "'. Supported: "
                        + Arrays.stream(values()).map(type -> type.name().toLowerCase()).collect(Collectors.joining(", "))));
    }
}
