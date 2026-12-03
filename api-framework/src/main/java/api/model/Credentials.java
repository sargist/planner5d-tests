package api.model;

public record Credentials(String email, String password) {

    @Override
    public String toString() {
        return "Credentials(email=" + email + ", password=***)";
    }
}
