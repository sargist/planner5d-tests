package tests;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CatalogPanel;
import pages.CatalogPanel.CatalogItem;
import pages.EditorPage;

import static api.core.Scenario.scenario;
import static api.core.Scenario.step;
import static org.assertj.core.api.Assertions.assertThat;

public class SofaCatalogTest extends BaseTest {

    private static final String STRAIGHT = "Straight";

    @DataProvider(name = "sofaSubcategories")
    public Object[][] sofaSubcategories() {
        return new Object[][]{{"Straight"}, {"Corner"}, {"U-shaped"}, {"Round and oval"}};
    }

    @Test(groups = {"ui", "smoke"}, dataProvider = "sofaSubcategories",
            description = "Clicking a sofa from a subcategory adds it to the project")
    public void clicking_sofa_adds_it_to_project(String subcategory) {
        scenario("Add " + subcategory + " sofa", () -> {
            EditorPage editor = step("Open project in editor", this::openEditor);
            step("Project has no furniture yet", () -> {
                assertThat(editor.placedFurniture()).isEmpty();
            });

            CatalogPanel catalog = step("Open sofas '" + subcategory + "'",
                    () -> editor.openFurnishCatalog().openSofas(subcategory));
            CatalogItem sofa = catalog.randomFreeItem();
            step("Click sofa '" + sofa.catalogId() + "'", () -> {
                catalog.add(sofa);
            });

            step("Sofa '" + sofa.catalogId() + "' is placed in the project", () -> {
                assertThat(editor.waitUntilFurnitureCount(1)).containsExactly(sofa.catalogId());
            });
        });
    }

    @Test(groups = {"ui", "regression"}, description = "Clicking the same sofa twice adds two sofas")
    public void clicking_sofa_twice_adds_two_sofas() {
        scenario("Add sofa twice", () -> {
            EditorPage editor = openEditor();
            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            CatalogItem sofa = catalog.randomFreeItem();

            step("Click sofa '" + sofa.catalogId() + "' twice", () -> {
                catalog.add(sofa);
                editor.waitUntilFurnitureCount(1);
                catalog.add(sofa);
            });

            step("Two sofas '" + sofa.catalogId() + "' are placed", () -> {
                assertThat(editor.waitUntilFurnitureCount(2)).containsOnly(sofa.catalogId());
            });
        });
    }

    @Test(groups = {"ui", "regression", "negative"}, description = "Clicking a premium sofa on a free plan shows the paywall and adds nothing")
    public void clicking_locked_sofa_shows_paywall() {
        scenario("Locked sofa", () -> {
            EditorPage editor = openEditor();
            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            CatalogItem lockedSofa = catalog.lockedItems().get(0);

            step("Click premium sofa '" + lockedSofa.catalogId() + "'", () -> {
                catalog.add(lockedSofa);
            });

            step("Paywall is shown and nothing is placed", () -> {
                assertThat(catalog.isPaywallShown()).describedAs("paywall shown").isTrue();
                assertThat(editor.placedFurniture()).isEmpty();
            });
            catalog.closePaywall();
        });
    }

    @Test(groups = {"ui", "regression"}, description = "Undo removes the added sofa")
    public void undo_removes_added_sofa() {
        scenario("Undo sofa", () -> {
            EditorPage editor = openEditor();
            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            catalog.add(catalog.randomFreeItem());
            editor.waitUntilFurnitureCount(1);

            step("Undo last action", editor::undo);

            step("No sofa is placed", () -> {
                assertThat(editor.waitUntilFurnitureCount(0)).isEmpty();
            });
        });
    }
}
