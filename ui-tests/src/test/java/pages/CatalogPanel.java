package pages;

import framework.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class CatalogPanel extends BasePage {

    private static final String LIVING_ROOM = "Living room";
    private static final String SOFAS = "Sofas";
    private static final String IMAGE_PATH_MARKER = "/images/220/";
    private static final String SCROLL_TO_CENTER_JS = "arguments[0].scrollIntoView({block: 'center'});";
    private static final By ITEM_IMAGE = By.cssSelector(".catalog-grid .catalog-item.is-draggable img");
    private static final By FREE_ITEM = By.cssSelector(".catalog-grid .catalog-item.is-draggable:not(.is-lock)");
    private static final By LOCKED_ITEM = By.cssSelector(".catalog-grid .catalog-item.is-lock");
    private static final By PAYWALL =
            By.cssSelector("#modal-lock-item.is-active, [data-feature-paywall][data-feature='catalog']");
    private static final By PAYWALL_CLOSE =
            By.cssSelector("#modal-lock-item.is-active .js-modal-close, .ai-studio-credits-paywall__close");
    private static final By ANY_ITEM = By.cssSelector(".catalog-grid .catalog-item");
    private static final long SETTLE_INTERVAL_MS = 1500L;

    @FindBy(css = ".catalog.is-active .catalog-button-close")
    private WebElement closeButton;

    public CatalogPanel openSofas(String subcategory) {
        openTile(LIVING_ROOM);
        openTile(SOFAS);
        click(subcategoryLocator(subcategory));
        waitVisible(ITEM_IMAGE);
        waitUntilItemsSettled();
        log.info("Opened sofa subcategory '{}'", subcategory);
        return this;
    }

    public List<CatalogItem> freeItems() {
        return items(FREE_ITEM);
    }

    public List<CatalogItem> lockedItems() {
        return items(LOCKED_ITEM);
    }

    public CatalogItem randomFreeItem() {
        List<CatalogItem> free = freeItems();
        if (free.isEmpty()) {
            throw new IllegalStateException("No free items in the opened catalog category");
        }
        CatalogItem item = free.get(ThreadLocalRandom.current().nextInt(free.size()));
        log.info("Picked catalog item '{}'", item.catalogId());
        return item;
    }

    public void add(CatalogItem item) {
        log.info("Clicking catalog item '{}'", item.catalogId());
        js(SCROLL_TO_CENTER_JS, item.element());
        click(item.element());
    }

    public boolean isPaywallShown() {
        try {
            visibleElement(PAYWALL);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public void closePaywall() {
        click(visibleElement(PAYWALL_CLOSE));
    }

    public void close() {
        click(closeButton);
    }

    private void waitUntilItemsSettled() {
        String[] previous = {""};
        waitUntil("Catalog items did not settle", () -> {
            String current = driver().findElements(ANY_ITEM).stream()
                    .map(item -> Objects.requireNonNullElse(item.getAttribute("class"), ""))
                    .collect(Collectors.joining(", "));
            boolean settled = current.equals(previous[0]);
            previous[0] = current;
            if (!settled) {
                pause(SETTLE_INTERVAL_MS);
            }
            return settled;
        });
    }

    private void openTile(String title) {
        click(By.xpath("//div[contains(@class,'catalog-item')][b[normalize-space()='" + title + "']]"));
    }

    private By subcategoryLocator(String title) {
        return By.xpath("//ul[contains(@class,'catalog-menu')]/li[normalize-space(text())='" + title + "']");
    }

    private List<CatalogItem> items(By locator) {
        return driver().findElements(locator).stream()
                .map(element -> new CatalogItem(catalogIdOf(element), element))
                .toList();
    }

    private String catalogIdOf(WebElement item) {
        String src = Objects.requireNonNullElse(item.findElement(By.tagName("img")).getAttribute("src"), "");
        int marker = src.indexOf(IMAGE_PATH_MARKER);
        String path = marker >= 0 ? src.substring(marker + IMAGE_PATH_MARKER.length()) : src;
        int dot = path.lastIndexOf('.');
        return dot >= 0 ? path.substring(0, dot) : path;
    }

    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    public record CatalogItem(String catalogId, WebElement element) {
    }
}
