package api.steps;

import api.config.ApiConfig;
import api.data.ProjectTemplates;
import api.model.ProjectData;
import api.model.ProjectInfo;
import api.model.ProjectRequest;
import api.model.ProjectUpdateRequest;
import api.model.Session;
import api.services.ProjectService;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.StreamSupport;

import static api.core.Scenario.step;
import static org.assertj.core.api.Assertions.assertThat;

public class ProjectSteps {

    private static final String HASH_PATTERN = "[0-9a-f]{32}";
    private static final String FORBIDDEN_NOT_AUTHENTICATED = "forbidden_not_authenticated";

    private final ProjectService projects;

    public ProjectSteps() {
        this(new ProjectService());
    }

    public ProjectSteps(ProjectService projects) {
        this.projects = projects;
    }

    public String createProject(Session session, String name) {
        return createProject(session, name, ProjectTemplates.roomProject());
    }

    public String createProject(Session session, String name, JsonNode data) {
        return step("Create project '" + name + "'", () -> create(session, name, data));
    }

    public List<String> createProjectsConcurrently(Session session, List<String> names) {
        return step("Create " + names.size() + " projects concurrently", () -> inParallel(names.size(), pool -> {
            List<CompletableFuture<String>> futures = names.stream()
                    .map(name -> CompletableFuture.supplyAsync(
                            () -> create(session, name, ProjectTemplates.roomProject()), pool))
                    .toList();
            return futures.stream().map(CompletableFuture::join).toList();
        }));
    }

    public ProjectInfo getProject(Session session, String hash) {
        return step("Get project " + hash, () -> {
            JsonNode items = projects.get(session, hash).shouldSucceed().json().path("items");
            if (items.size() != 1) {
                throw new IllegalStateException("Expected exactly one project item but was " + items.size() + ": " + items);
            }
            JsonNode item = items.get(0);
            return new ProjectInfo(
                    item.path("id").asLong(),
                    item.path("hash").asText(),
                    item.path("name").asText(),
                    item.path("uid").asLong(),
                    new ProjectData(item.path("data")));
        });
    }

    public ProjectInfo getProjectAfter(Session session, String hash) {
        return getProjectAfter(session, hash, ApiConfig.saveDelay());
    }

    public ProjectInfo getProjectAfter(Session session, String hash, Duration wait) {
        return step("Get project " + hash + " after " + wait.toSeconds() + "s", () -> {
            sleep(wait);
            return getProject(session, hash);
        });
    }

    public void renameProject(Session session, String hash, String newName, JsonNode data) {
        step("Rename project " + hash + " to '" + newName + "'", () -> {
            projects.update(session, hash, new ProjectUpdateRequest(newName, data)).shouldSucceed();
        });
    }

    public void deleteProject(Session session, String hash) {
        step("Delete project " + hash, () -> {
            projects.delete(session, hash).shouldSucceed();
        });
    }

    public void deleteProjectsConcurrently(Session session, Collection<String> hashes) {
        inParallel(hashes.size(), pool -> {
            List<CompletableFuture<Void>> futures = hashes.stream()
                    .map(hash -> CompletableFuture.runAsync(() -> projects.delete(session, hash).shouldSucceed(), pool))
                    .toList();
            futures.forEach(CompletableFuture::join);
            return null;
        });
    }

    public void projectShouldBeListed(Session session, String hash) {
        step("Project " + hash + " is listed in user projects", () -> {
            JsonNode items = projects.list(session).shouldSucceed().json().path("items");
            List<String> hashes = StreamSupport.stream(items.spliterator(), false)
                    .map(item -> item.path("hash").asText())
                    .toList();
            assertThat(hashes).contains(hash);
        });
    }

    public void projectShouldNotExist(Session session, String hash) {
        step("Project " + hash + " no longer exists", () -> {
            JsonNode items = projects.get(session, hash).shouldSucceed().json().path("items");
            assertThat(items).describedAs("project items").isEmpty();
        });
    }

    public void projectShouldContainFurniture(ProjectInfo project, String catalogId) {
        projectShouldContainFurniture(project, catalogId, 1);
    }

    public void projectShouldContainFurniture(ProjectInfo project, String catalogId, int expectedCount) {
        String title = "Project " + project.hash() + " contains " + expectedCount
                + " item(s) with catalog id '" + catalogId + "'";
        step(title, () -> {
            assertThat(project.data().furnitureWithCatalogId(catalogId))
                    .describedAs("furniture '" + catalogId + "' in %s", project.data())
                    .hasSize(expectedCount);
        });
    }

    public void projectShouldHaveNoFurniture(ProjectInfo project) {
        step("Project " + project.hash() + " has no furniture", () -> {
            assertThat(project.data().furniture()).describedAs("furniture in project").isEmpty();
        });
    }

    public void projectShouldBeOwnedBy(ProjectInfo project, Session session) {
        step("Project " + project.hash() + " is owned by " + session.email(), () -> {
            assertThat(project.ownerId()).isEqualTo(session.userId());
        });
    }

    public void anonymousUpdateShouldBeRejected(String hash, JsonNode data) {
        step("Anonymous update of project " + hash + " is rejected", () -> {
            projects.update(null, hash, new ProjectUpdateRequest("anonymous change", data))
                    .shouldFailWith(FORBIDDEN_NOT_AUTHENTICATED);
        });
    }

    private String create(Session session, String name, JsonNode data) {
        String hash = projects.create(session, new ProjectRequest(name, data))
                .shouldSucceed()
                .json().path("hash").asText();
        assertThat(hash).describedAs("created project hash").matches(HASH_PATTERN);
        return hash;
    }

    private static <T> T inParallel(int tasks, Function<ExecutorService, T> work) {
        ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, tasks));
        try {
            return work.apply(pool);
        } finally {
            pool.shutdown();
        }
    }

    private static void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting " + duration, e);
        }
    }
}
