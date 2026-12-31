package view;

import java.awt.*;
import java.util.function.BiConsumer;
import javax.swing.*;
import view.components.Dialogs;
import view.theme.UiTheme;

/** The sign-in window. */
public final class LoginView extends JFrame {
    private final JTextField usernameField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final char hiddenCharacter = passwordField.getEchoChar();
    private final JCheckBox showPassword = new JCheckBox("Show password");
    private BiConsumer<String, String> loginHandler;

    public LoginView() {
        setTitle("Tickmark IMS | Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JButton signInButton = UiTheme.primaryButton("Sign in", this::signIn);
        showPassword.addActionListener(event -> updatePasswordVisibility());

        JPanel form = new JPanel(new GridLayout(0, 1, 0, 6));
        form.setBorder(UiTheme.padding(32, 48, 40, 48));
        form.add(UiTheme.label("Tickmark IMS", UiTheme.bold(22), UiTheme.TEXT));
        form.add(UiTheme.label("Username", UiTheme.font(13), UiTheme.MUTED));
        form.add(usernameField);
        form.add(UiTheme.label("Password", UiTheme.font(13), UiTheme.MUTED));
        form.add(passwordField);
        form.add(showPassword);
        form.add(signInButton);
        add(form);

        getRootPane().setDefaultButton(signInButton);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    /** Shows the typed password while the checkbox is ticked, and hides it otherwise. */
    private void updatePasswordVisibility() {
        passwordField.setEchoChar(showPassword.isSelected() ? (char) 0 : hiddenCharacter);
    }
    

    /** The handler receives the username and password when the user clicks Sign in. */
    public void setLoginHandler(BiConsumer<String, String> loginHandler) {
        this.loginHandler = loginHandler;
    }

    public void showInvalidCredentials() {
        Dialogs.showError(this, "Login error", "Invalid credentials.");
    }

    private void signIn() {
        loginHandler.accept(usernameField.getText(), new String(passwordField.getPassword()));
    }
}
