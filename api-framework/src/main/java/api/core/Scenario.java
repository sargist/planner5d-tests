package api.core;

import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

public final class Scenario {

    private static final Logger log = LoggerFactory.getLogger("scenario");

    private Scenario() {
    }

    public static <T> T step(String title, Supplier<T> block) {
        log.info("STEP  - {}", title);
        try {
            return Allure.step(title, (Allure.ThrowableRunnable<T>) block::get);
        } catch (Throwable t) {
            log.error("STEP failed - {}: {}", title, t.getMessage());
            throw t;
        }
    }

    public static void step(String title, Runnable block) {
        step(title, () -> {
            block.run();
            return null;
        });
    }

    public static void scenario(String name, Runnable block) {
        log.info("SCENARIO start - {}", name);
        long started = System.currentTimeMillis();
        try {
            block.run();
            log.info("SCENARIO done  - {} ({} ms)", name, System.currentTimeMillis() - started);
        } catch (Throwable t) {
            log.error("SCENARIO failed - {} ({} ms): {}", name, System.currentTimeMillis() - started, t.getMessage());
            throw t;
        }
    }
}
