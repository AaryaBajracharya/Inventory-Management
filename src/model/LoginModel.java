package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** A user account, and the check that signs a user in. */
public final class LoginModel {
    public enum Role { USER, ADMIN }

    private final String username;
    private final String password;
    private final Role role;

    private LoginModel(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public Role getRole() { return role; }

    /** Reads the accounts' passwords from the .env file. */
    public static List<LoginModel> loadAccounts(Path envFile) throws IOException {
        if (!Files.exists(envFile)) {
            throw new IOException("the .env file is missing. Copy .env.example to .env and "
                    + "fill in the passwords.");
        }
        List<String> lines = Files.readAllLines(envFile);
        return Arrays.asList(
                new LoginModel("user", readSetting(lines, "USER_PASSWORD"), Role.USER),
                new LoginModel("admin", readSetting(lines, "ADMIN_PASSWORD"), Role.ADMIN));
    }

    /** Finds the account with these credentials; empty if they are wrong. */
    public static Optional<LoginModel> authenticate(
            List<LoginModel> accounts, String username, String password) {
        String name = Validation.trimOrEmpty(username);
        return accounts.stream()
                .filter(account -> account.username.equals(name)
                        && account.password.equals(password))
                .findFirst();
    }

    /** The value of a KEY=value line; throws if it is missing or blank. */
    private static String readSetting(List<String> lines, String key) throws IOException {
        String prefix = key + "=";
        for (String line : lines) {
            if (line.startsWith(prefix)) {
                String value = line.substring(prefix.length()).trim();
                if (!value.isEmpty()) {
                    return value;
                }
            }
        }
        throw new IOException(key + " is not set in the .env file.");
    }
}
