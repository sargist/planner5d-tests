package tests;

import framework.image.ImageDiff;
import org.testng.annotations.Test;
import pages.CatalogPanel;
import pages.CatalogPanel.CatalogItem;
import pages.EditorPage;

import java.awt.image.BufferedImage;

import static api.core.Scenario.scenario;
import static api.core.Scenario.step;
import static org.assertj.core.api.Assertions.assertThat;

public class Sofa3DTest extends BaseTest {

    private static final String STRAIGHT = "Straight";
    private static final int MIN_CHANGED_PIXELS = 3000;

    @Test(groups = {"ui", "smoke"}, description = "Sofa added in 3D mode is visible in the 3D view")
    public void sofa_added_in_3d_is_visible() {
        scenario("Sofa visible in 3D", () -> {
            EditorPage editor = step("Open project in 3D mode", () -> openEditor().switchTo3D());

            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            CatalogItem sofa = catalog.randomFreeItem();
            step("Click sofa '" + sofa.catalogId() + "' and close catalog", () -> {
                catalog.add(sofa);
                catalog.close();
                editor.clearSelection();
            });
            step("Sofa model is rendered in the 3D scene", () -> {
                editor.waitUntilFurnitureRenderedIn3D(sofa.catalogId());
            });
            BufferedImage withSofa = step("Capture 3D view with sofa", editor::stableViewportImage);

            BufferedImage withoutSofa = step("Undo sofa and capture 3D view without it", () -> {
                editor.undo();
                editor.waitUntilFurnitureCount(0);
                return editor.stableViewportImage();
            });

            step("Sofa makes a visible difference in the 3D view", () -> {
                int changed = ImageDiff.changedPixels(withoutSofa, withSofa, ImageDiff.Area.ROOM);
                log.info("Pixels changed by the sofa: {}", changed);
                assertThat(changed).describedAs("pixels changed by the sofa").isGreaterThan(MIN_CHANGED_PIXELS);
            });
        });
    }

    @Test(groups = {"ui", "regression"}, description = "Sofa added in 2D mode is rendered after switching to 3D")
    public void sofa_added_in_2d_is_rendered_in_3d() {
        scenario("Sofa from 2D to 3D", () -> {
            EditorPage editor = openEditor();
            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            CatalogItem sofa = catalog.randomFreeItem();
            catalog.add(sofa);
            editor.waitUntilFurnitureCount(1);
            catalog.close();

            step("Switch to 3D", () -> {
                editor.switchTo3D();
            });

            step("Sofa '" + sofa.catalogId() + "' is rendered in 3D", () -> {
                editor.waitUntilFurnitureRenderedIn3D(sofa.catalogId());
                assertThat(editor.isFurnitureRenderedIn3D(sofa.catalogId())).isTrue();
            });
        });
    }
}
