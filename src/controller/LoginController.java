package controller;

import java.util.Optional;
import model.InventoryRepository;
import model.LoginModel;
import view.HomeView;
import view.LoginView;

public final class LoginController {
    private final LoginView view;
    private final InventoryRepository repository;

    public LoginController(LoginView view, InventoryRepository repository) {
        this.view = view;
        this.repository = repository;
        view.setLoginHandler(this::login);
    }


    private void login(String username, String password) {
    Optional<LoginModel> result =
            LoginModel.authenticate(username, password);

    if (result.isPresent()) {
        HomeView home = new HomeView();
        new InventoryController(home, repository);
        home.setVisible(true);
        view.dispose();
    } else {
        view.showLoginResult(result);
    }
 }
}
