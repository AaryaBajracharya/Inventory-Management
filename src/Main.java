import controller.InventoryController;
import controller.LoginController;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.InventoryRepository;
import model.LoginModel;
import view.LoginView;
import view.theme.UiTheme;

/** Starts the app. Pass --skip-login to go straight to the main window. */
public class Main {
    private static final Path DATA_FILE = Paths.get("data", "inventory-state.bin");
    private static final Path ENV_FILE = Paths.get(".env");

    public static void main(String[] args) {
        boolean skipLogin = Arrays.asList(args).contains("--skip-login");
        SwingUtilities.invokeLater(() -> start(skipLogin));
    }

    private static void start(boolean skipLogin) {
        try {
            UiTheme.install();
            InventoryRepository repository = new InventoryRepository(DATA_FILE);
            if (skipLogin) {
                InventoryController.openHome(repository);
            } else {
                LoginView login = new LoginView();
                new LoginController(login, repository, LoginModel.loadAccounts(ENV_FILE));
                login.setVisible(true);
            }
        } catch (IOException | RuntimeException exception) {
            JOptionPane.showMessageDialog(null,
                    "Could not start the inventory app: " + exception.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
