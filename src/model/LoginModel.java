package model;

import java.util.ArrayList;
import java.util.Optional;

public final class LoginModel {
    public enum Role {
        USER,
        ADMIN
    }

    private static final ArrayList<LoginModel> ACCOUNTS = new ArrayList<>();

    static {
        ACCOUNTS.add(new LoginModel("user", "user123", Role.USER));
        ACCOUNTS.add(new LoginModel("admin", "admin123", Role.ADMIN));
    }

    private final String username;
    private final String password;

    private LoginModel(String username, String password, Role role) {
        this.username = username;
        this.password = password;
    }

    public static Optional<LoginModel> authenticate(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        String normalizedUsername = username.trim();

        for (LoginModel account : ACCOUNTS) {
            if (account.username.equals(normalizedUsername)
                    && account.password.equals(password)) {
                return Optional.of(account);
            }
        }

        return Optional.empty();
    }

   
}