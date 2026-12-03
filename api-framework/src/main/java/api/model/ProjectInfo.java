package api.model;

public record ProjectInfo(long id, String hash, String name, long ownerId, ProjectData data) {
}
