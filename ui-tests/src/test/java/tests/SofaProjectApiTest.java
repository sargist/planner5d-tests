package tests;

import api.model.ProjectInfo;
import org.testng.annotations.Test;
import pages.CatalogPanel;
import pages.CatalogPanel.CatalogItem;
import pages.EditorPage;

import static api.core.Scenario.scenario;
import static api.core.Scenario.step;
import static org.assertj.core.api.Assertions.assertThat;

public class SofaProjectApiTest extends BaseTest {

    private static final String STRAIGHT = "Straight";

    @Test(groups = {"api", "ui", "smoke"}, description = "Get project API returns the sofa 10 seconds after it was clicked in the editor")
    public void project_api_returns_clicked_sofa() {
        scenario("Project API contains sofa", () -> {
            EditorPage editor = openEditor();
            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            CatalogItem sofa = catalog.randomFreeItem();
            catalog.add(sofa);
            editor.waitUntilFurnitureCount(1);

            ProjectInfo project = projectSteps.getProjectAfter(session(), projectHash());

            projectSteps.projectShouldBeOwnedBy(project, session());
            projectSteps.projectShouldContainFurniture(project, sofa.catalogId());
            step("Sofa is the only furniture and the room is kept", () -> {
                assertThat(project.data().furniture()).hasSize(1);
                assertThat(project.data().rooms()).hasSize(1);
            });
        });
    }

    @Test(groups = {"api", "ui", "regression"}, description = "Saved sofa is shown again after the editor is reloaded")
    public void saved_sofa_survives_editor_reload() {
        scenario("Sofa persists after reload", () -> {
            EditorPage editor = openEditor();
            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            CatalogItem sofa = catalog.randomFreeItem();
            catalog.add(sofa);
            projectSteps.projectShouldContainFurniture(
                    projectSteps.getProjectAfter(session(), projectHash()), sofa.catalogId());

            step("Reload editor", editor::reload);

            step("Sofa '" + sofa.catalogId() + "' is loaded from the saved project", () -> {
                assertThat(editor.waitUntilFurnitureCount(1)).containsExactly(sofa.catalogId());
            });
        });
    }

    @Test(groups = {"api", "ui", "regression"}, description = "Undone sofa is not returned by the get project API")
    public void undone_sofa_is_not_saved() {
        scenario("Undone sofa not saved", () -> {
            EditorPage editor = openEditor();
            CatalogPanel catalog = editor.openFurnishCatalog().openSofas(STRAIGHT);
            catalog.add(catalog.randomFreeItem());
            editor.waitUntilFurnitureCount(1);
            editor.undo();
            editor.waitUntilFurnitureCount(0);

            projectSteps.projectShouldHaveNoFurniture(projectSteps.getProjectAfter(session(), projectHash()));
        });
    }
}
