package api.tests;

import api.model.Session;
import api.steps.AuthSteps;
import api.steps.ProjectSteps;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public abstract class BaseApiTest {

    protected final AuthSteps authSteps = new AuthSteps();
    protected final ProjectSteps projectSteps = new ProjectSteps();

    protected Session session;

    private final Queue<String> createdProjects = new ConcurrentLinkedQueue<>();

    @BeforeClass(alwaysRun = true)
    public void signIn() {
        session = authSteps.login();
    }

    @AfterClass(alwaysRun = true)
    public void cleanUp() {
        if (!createdProjects.isEmpty()) {
            projectSteps.deleteProjectsConcurrently(session, createdProjects);
        }
    }

    protected String track(String hash) {
        createdProjects.add(hash);
        return hash;
    }
}
