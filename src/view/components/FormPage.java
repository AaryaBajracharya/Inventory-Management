package view.components;

import java.awt.*;
import java.util.function.Predicate;
import javax.swing.*;
import view.theme.UiTheme;

/**
 * A sub-panel holding a labelled form with Save and Cancel buttons.
 *
 * @param <T> the input object the form produces
 */
public abstract class FormPage<T> extends JPanel {
    private final JPanel fields = new JPanel(new GridBagLayout());
    private final JButton saveButton;
    private final Runnable close;
    private Predicate<T> saveHandler;
    private int rowCount;

    protected FormPage(String saveLabel, Runnable close) {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        this.close = close;
        setBorder(UiTheme.padding(20, 24, 20, 24));

        saveButton = UiTheme.primaryButton(saveLabel, this::submit);
        JButton cancelButton = UiTheme.button("Cancel", close);

        JPanel form = new JPanel(new BorderLayout(0, 14));
        form.add(fields, BorderLayout.CENTER);
        form.add(UiTheme.row(FlowLayout.RIGHT, cancelButton, saveButton), BorderLayout.SOUTH);
        add(form);
    }

    /**
     * Reads the fields. Throws IllegalArgumentException, with a message for the user,
     * if they cannot be read.
     */
    protected abstract T readInput();

    /** Sets what Save does; the handler returns true once the input is stored. */
    protected final void setSaveHandler(Predicate<T> saveHandler) {
        this.saveHandler = saveHandler;
    }

    public final JButton getSaveButton() { return saveButton; }

    /** Saves the input and closes the panel; on failure it stays open with its contents. */
    private void submit() {
        T input;
        try {
            input = readInput();
        } catch (IllegalArgumentException exception) {
            Dialogs.showError(this, exception.getMessage());
            return;
        }
        if (saveHandler.test(input)) {
            close.run();
        }
    }

    // ----- Building the form -----

    protected final JTextField addTextField(String label) {
        JTextField field = new JTextField();
        addField(label, field);
        return field;
    }

    protected final void addField(String label, JComponent field) {
        addRow(label, field, field);
    }

    /** Adds a field with a button to its right. */
    protected final void addField(String label, JComponent field, JButton sideButton) {
        JPanel pair = new JPanel(new BorderLayout(8, 0));
        pair.add(field, BorderLayout.CENTER);
        pair.add(sideButton, BorderLayout.EAST);
        addRow(label, field, pair);
    }

    private void addRow(String label, JComponent field, JComponent cell) {
        JLabel caption = new JLabel(label);
        caption.setLabelFor(field);
        cell.setPreferredSize(new Dimension(440, 36));
        cell.setMinimumSize(new Dimension(260, 36));

        GridBagConstraints position = new GridBagConstraints();
        position.gridy = rowCount++;
        position.anchor = GridBagConstraints.WEST;
        position.insets = new Insets(5, 0, 5, 14);
        fields.add(caption, position);

        position.insets = new Insets(5, 0, 5, 0);
        position.fill = GridBagConstraints.HORIZONTAL;
        position.weightx = 1;
        fields.add(cell, position);
    }

    // ----- Reading numbers -----

    protected static int wholeNumber(JTextField field) {
        return Integer.parseInt(field.getText().trim());
    }

    protected static double decimal(JTextField field) {
        return Double.parseDouble(field.getText().trim());
    }
}
