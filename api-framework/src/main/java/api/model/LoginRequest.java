package api.model;

public record LoginRequest(String email, String pass, String from, boolean embedded) {

    public LoginRequest(String email, String pass) {
        this(email, pass, "web", false);
    }
}
