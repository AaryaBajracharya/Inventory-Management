package controller;

import java.util.List;
import model.InventoryRepository;
import model.LoginModel;
import view.LoginView;

/** Checks the sign-in details and opens the main window when they are right. */
public final class LoginController {
    private final LoginView view;
    private final InventoryRepository repository;
    private final List<LoginModel> accounts;

    public LoginController(
            LoginView view, InventoryRepository repository, List<LoginModel> accounts) {
        this.view = view;
        this.repository = repository;
        this.accounts = accounts;
        view.setLoginHandler(this::login);
    }

    private void login(String username, String password) {
        if (LoginModel.authenticate(accounts, username, password).isPresent()) {
            InventoryController.openHome(repository);
            view.dispose();
        } else {
            view.showInvalidCredentials();
        }
    }
}
