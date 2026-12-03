package api.tests;

import api.data.ProjectTemplates;
import api.model.ProjectInfo;
import org.testng.annotations.Test;

import java.util.List;
import java.util.stream.IntStream;

import static api.core.Scenario.scenario;
import static org.assertj.core.api.Assertions.assertThat;

public class ProjectApiTest extends BaseApiTest {

    private static final String SOFA = "57";

    @Test(groups = {"api", "smoke"}, description = "Project with a sofa saved through API is returned with the sofa")
    public void project_with_sofa_is_returned_with_sofa() {
        scenario("Sofa project round trip", () -> {
            String hash = track(
                    projectSteps.createProject(session, "API sofa", ProjectTemplates.roomProjectWithFurniture(SOFA)));

            ProjectInfo project = projectSteps.getProject(session, hash);

            projectSteps.projectShouldBeOwnedBy(project, session);
            projectSteps.projectShouldContainFurniture(project, SOFA);
            projectSteps.projectShouldBeListed(session, hash);
        });
    }

    @Test(groups = {"api", "regression"}, description = "New room project has one room and no furniture")
    public void new_room_project_has_no_furniture() {
        scenario("Empty room project", () -> {
            String hash = track(projectSteps.createProject(session, "API empty room"));

            ProjectInfo project = projectSteps.getProject(session, hash);

            assertThat(project.data().rooms()).hasSize(1);
            projectSteps.projectShouldHaveNoFurniture(project);
        });
    }

    @Test(groups = {"api", "regression"}, description = "Updating project replaces its name and furniture")
    public void update_replaces_name_and_furniture() {
        scenario("Project update", () -> {
            String hash = track(projectSteps.createProject(session, "API before update"));

            projectSteps.renameProject(session, hash, "API after update",
                    ProjectTemplates.roomProjectWithFurniture(SOFA, SOFA));
            ProjectInfo project = projectSteps.getProject(session, hash);

            assertThat(project.name()).isEqualTo("API after update");
            projectSteps.projectShouldContainFurniture(project, SOFA, 2);
        });
    }

    @Test(groups = {"api", "regression"}, description = "Deleted project is no longer returned")
    public void deleted_project_is_not_returned() {
        scenario("Project delete", () -> {
            String hash = projectSteps.createProject(session, "API to delete");

            projectSteps.deleteProject(session, hash);

            projectSteps.projectShouldNotExist(session, hash);
        });
    }

    @Test(groups = {"api", "regression", "negative"}, description = "Anonymous user cannot modify a project")
    public void anonymous_user_cannot_modify_project() {
        scenario("Anonymous update", () -> {
            String hash = track(projectSteps.createProject(session, "API protected"));

            projectSteps.anonymousUpdateShouldBeRejected(hash, ProjectTemplates.roomProjectWithFurniture(SOFA));

            projectSteps.projectShouldHaveNoFurniture(projectSteps.getProject(session, hash));
        });
    }

    @Test(groups = {"api", "regression"}, description = "Projects created concurrently are all stored")
    public void concurrent_projects_are_stored() {
        scenario("Concurrent create", () -> {
            List<String> names = IntStream.rangeClosed(1, 3).mapToObj(i -> "API concurrent " + i).toList();

            List<String> hashes = projectSteps.createProjectsConcurrently(session, names);
            hashes.forEach(this::track);

            assertThat(hashes).doesNotHaveDuplicates().hasSize(names.size());
            assertThat(hashes.stream().map(hash -> projectSteps.getProject(session, hash).name()).toList())
                    .containsExactlyInAnyOrderElementsOf(names);
        });
    }
}
