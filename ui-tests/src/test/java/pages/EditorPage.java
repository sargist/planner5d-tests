package pages;

import framework.config.TestConfig;
import framework.image.ImageDiff;
import framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Objects;

public class EditorPage extends BasePage {

    private static final String ACTIVE = "is-active";
    private static final int BOOT_ATTEMPTS = 2;
    private static final int POINTER_MARGIN = 120;
    private static final By VIEW_2D_BUTTON = viewSwitch("2d", "2D");
    private static final By VIEW_3D_BUTTON = viewSwitch("3d", "3D");
    private static final By VIEWPORT = By.tagName("canvas");
    private static final By UNDO_BUTTON =
            By.cssSelector("[data-testid='header-menu-undo'], .editor-history .undo-button");
    private static final int STABILITY_ATTEMPTS = 20;
    private static final long STABILITY_INTERVAL_MS = 1500L;
    private static final double STABILITY_THRESHOLD = 0.001;

    private static final String EDITOR_READY_JS = """
            return !!(window.Editor && Editor._project && Editor._project._allObjects
                && Object.values(Editor._project._allObjects).some(o => o._type === 'Room')
                && !Editor.states.busy);
            """;

    private static final String PLACED_FURNITURE_JS = """
            return Object.values(Editor._project._allObjects)
                .filter(o => o._type === 'Ns' && !o.isDestroyed)
                .map(o => String(o.getItemId()));
            """;

    private static final String RENDERED_IN_3D_JS = """
            const items = Object.values(Editor._project._allObjects)
                .filter(o => o._type === 'Ns' && !o.isDestroyed && String(o.getItemId()) === arguments[0]);
            return items.length > 0 && items.every(o => o._loaded3d === true && !!o._l3d && o._l3d.visible === true);
            """;

    @FindBy(css = "[data-testid='catalog-interior']")
    private WebElement furnishButton;

    public EditorPage open(String projectHash) {
        navigate(TestConfig.baseUrl() + "/editor?key=" + projectHash);
        waitUntilLoaded();
        return this;
    }

    public EditorPage reload() {
        driver().navigate().refresh();
        waitUntilLoaded();
        return this;
    }

    public CatalogPanel openFurnishCatalog() {
        click(furnishButton);
        return new CatalogPanel();
    }

    public EditorPage switchTo3D() {
        click(visibleElement(VIEW_3D_BUTTON));
        waitUntil("3D view is not active", this::is3DActive);
        return this;
    }

    public EditorPage switchTo2D() {
        click(visibleElement(VIEW_2D_BUTTON));
        waitUntil("2D view is not active", () -> !is3DActive());
        return this;
    }

    public boolean is3DActive() {
        return Objects.requireNonNullElse(visibleElement(VIEW_3D_BUTTON).getAttribute("class"), "").contains(ACTIVE);
    }

    public void undo() {
        click(visibleElement(UNDO_BUTTON));
    }

    public void clearSelection() {
        pressKey(Keys.ESCAPE);
    }

    public List<String> placedFurniture() {
        return js(PLACED_FURNITURE_JS);
    }

    public List<String> waitUntilFurnitureCount(int expected) {
        waitUntil("Expected " + expected + " furniture item(s), found " + placedFurniture(),
                () -> placedFurniture().size() == expected);
        return placedFurniture();
    }

    public boolean isFurnitureRenderedIn3D(String catalogId) {
        return Boolean.TRUE.equals(js(RENDERED_IN_3D_JS, catalogId));
    }

    public void waitUntilFurnitureRenderedIn3D(String catalogId) {
        int[] frame = {0};
        waitUntil(TestConfig.editorLoadTimeout(), "Furniture '" + catalogId + "' was not rendered in 3D", () -> {
            nudgePointer(frame[0]++);
            return isFurnitureRenderedIn3D(catalogId);
        });
    }

    public BufferedImage stableViewportImage() {
        nudgePointer(0);
        BufferedImage previous = screenshotOf(viewport());
        for (int frame = 0; frame < STABILITY_ATTEMPTS; frame++) {
            nudgePointer(frame + 1);
            pause(STABILITY_INTERVAL_MS);
            BufferedImage current = screenshotOf(viewport());
            if (ImageDiff.changedRatio(previous, current) < STABILITY_THRESHOLD) {
                return current;
            }
            previous = current;
        }
        log.warn("Viewport did not stabilise, using the latest frame");
        return previous;
    }

    private void nudgePointer(int frame) {
        WebElement canvas = viewport();
        int x = canvas.getSize().getWidth() / 2 - POINTER_MARGIN + frame % 2;
        int y = -canvas.getSize().getHeight() / 4;
        new Actions(driver()).moveToElement(canvas, x, y).perform();
    }

    private WebElement viewport() {
        return visibleElement(VIEWPORT);
    }

    private void waitUntilLoaded() {
        for (int attempt = 1; attempt <= BOOT_ATTEMPTS; attempt++) {
            try {
                waitUntil(TestConfig.editorLoadTimeout(), "Editor did not finish loading project",
                        () -> Boolean.TRUE.equals(js(EDITOR_READY_JS)));
                break;
            } catch (RuntimeException e) {
                if (attempt == BOOT_ATTEMPTS) {
                    throw e;
                }
                log.warn("Editor did not boot on attempt {}, reloading page", attempt);
                driver().navigate().refresh();
            }
        }
        waitVisible(furnishButton);
        log.info("Editor loaded: {}", currentUrl());
    }

    private static By viewSwitch(String testId, String label) {
        return By.xpath("//*[@data-testid='header-menu-" + testId + "']"
                + " | //*[contains(@class,'header-switcher')]//button[normalize-space()='" + label + "']");
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }
}
