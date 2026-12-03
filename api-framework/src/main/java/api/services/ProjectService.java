package api.services;

import api.client.ApiResponse;
import api.client.RestClient;
import api.model.ProjectRequest;
import api.model.ProjectUpdateRequest;
import api.model.Session;

public class ProjectService {

    private static final String PROJECT = "/api/project";
    private static final String PROJECTS = "/api/projects";

    private final RestClient client;

    public ProjectService() {
        this(new RestClient());
    }

    public ProjectService(RestClient client) {
        this.client = client;
    }

    public ApiResponse create(Session session, ProjectRequest request) {
        return client.post(PROJECT, request, session);
    }

    public ApiResponse get(Session session, String hash) {
        return client.get(PROJECT + "/" + hash, session);
    }

    public ApiResponse update(Session session, String hash, ProjectUpdateRequest request) {
        return client.put(PROJECT + "/" + hash, request, session);
    }

    public ApiResponse delete(Session session, String hash) {
        return client.delete(PROJECT + "/" + hash, session);
    }

    public ApiResponse list(Session session) {
        return client.get(PROJECTS, session);
    }
}
