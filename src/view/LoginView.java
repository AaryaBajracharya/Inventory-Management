package view;

import java.awt.*;
import javax.swing.*;

public class LoginView extends JFrame {

    public LoginView() {
        UiTheme.install();
        setTitle("StockFlow | Sign in");
        setSize(900, 580);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridLayout(1, 2));
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(UiTheme.SIDEBAR);
        brand.setBorder(BorderFactory.createEmptyBorder(70, 55, 50, 55));
        JLabel logo = new JLabel("StockFlow");
        logo.setFont(UiTheme.font(28f, Font.BOLD));
        logo.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("<html><b>Inventory, made clear.</b><br><br>Track products, fulfill orders,<br>and move stock with confidence.</html>");
        subtitle.setFont(UiTheme.font(16f));
        subtitle.setForeground(new Color(0xCBD5E1));
        subtitle.setBorder(BorderFactory.createEmptyBorder(45, 0, 0, 0));
        brand.add(logo);
        brand.add(subtitle);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UiTheme.SURFACE);
        panel.setBorder(BorderFactory.createEmptyBorder(75, 70, 50, 70));
        JLabel heading = new JLabel("Welcome back");
        heading.setFont(UiTheme.font(24f, Font.BOLD));
        heading.setForeground(UiTheme.TEXT);

        JLabel userLabel = new JLabel("Username");
        JTextField userField = new JTextField();
        UiTheme.styleTextField(userField);
        userField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JLabel passLabel = new JLabel("Password");
        JPasswordField passField = new JPasswordField();
        UiTheme.styleTextField(passField);
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JButton loginButton = UiTheme.primaryButton("Sign in");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Simple credential validation on click
        loginButton.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            if(loginHandler != null) {
                loginHandler.handleLogin(username, password);
            }

        });

        panel.add(heading);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        JLabel helper = new JLabel("Sign in to manage your inventory");
        helper.setForeground(UiTheme.MUTED);
        panel.add(helper);
        panel.add(Box.createRigidArea(new Dimension(0, 32)));
        panel.add(userLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 7)));
        panel.add(userField);
        panel.add(Box.createRigidArea(new Dimension(0, 16)));
        panel.add(passLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 7)));
        panel.add(passField);
        panel.add(Box.createRigidArea(new Dimension(0, 24)));
        panel.add(loginButton);

        root.add(brand);
        root.add(panel);
        add(root);
    }

    public interface LoginHandler {
    void handleLogin(String username, String password);
    }

    private LoginHandler loginHandler;

    public void setLoginHandler(LoginHandler loginHandler) {
        this.loginHandler = loginHandler;
    }

    public void showLoginResult(
        java.util.Optional<model.LoginModel> result) {
    if (result.isEmpty()) {
        JOptionPane.showMessageDialog(
                this,
                "Invalid credentials.",
                "Login error",
                JOptionPane.ERROR_MESSAGE);
    }
}
}