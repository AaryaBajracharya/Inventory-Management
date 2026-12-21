import controller.LoginController;
import controller.InventoryController;
import java.util.Arrays;
import java.io.IOException;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import model.InventoryRepository;
import view.HomeView;
import view.LoginView;
import view.UiTheme;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UiTheme.install();
                InventoryRepository repository =
                        new InventoryRepository(Paths.get("data", "inventory-state.bin"));
                if (Arrays.asList(args).contains("--skip-login")) {
                    HomeView home = new HomeView();
                    new InventoryController(home, repository);
                    home.setVisible(true);
                } else {
                    LoginView login = new LoginView();
                    new LoginController(login, repository);
                    login.setVisible(true);
                }
            } catch (IOException | RuntimeException exception) {
                JOptionPane.showMessageDialog(
                        null, "Could not start the inventory app: " + exception.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
