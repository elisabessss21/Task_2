package stellar.api;

import java.util.Map;
import java.util.UUID;

public class UserData {
    public final String email;
    public final String password;
    public final String name;
    public UserData(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }
    public static UserData random() {
        return new UserData("test-" + UUID.randomUUID() + "@example.com", "Pass-" + UUID.randomUUID(), "Test User");
    }
    public Map<String, String> registration() {
        return Map.of("email", email, "password", password, "name", name);
    }
    public Map<String, String> credentials() {
        return Map.of("email", email, "password", password);
    }
}
