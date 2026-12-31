package view.components;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import javax.swing.*;
import view.theme.UiTheme;

/**
 * Darkens the whole window and shows one sub-panel in a card at its centre. The page
 * behind stays visible but cannot be used until the overlay is hidden.
 */
public final class PanelOverlay extends JPanel {
    static final Color SHADE = new Color(0, 0, 0, 130);

    private final JPanel card = new JPanel(new BorderLayout());
    private final JButton backButton;
    private final JLabel title = UiTheme.label("", UiTheme.bold(18), UiTheme.TEXT);
    private JPanel content;

    public PanelOverlay(JLayeredPane window, Runnable goBack) {
        super(new GridBagLayout());
        setOpaque(false);
        setVisible(false);
        addMouseListener(new MouseAdapter() {}); // Stops clicks reaching the page behind.
        setFocusCycleRoot(true); // Keeps the Tab key inside the card.

        backButton = UiTheme.button("\u2190 Back", goBack);
        title.setBorder(UiTheme.padding(5, 12, 5, 0));
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
                UiTheme.padding(6, 24, 6, 24)));
        header.add(backButton);
        header.add(title);
        card.add(header, BorderLayout.NORTH);
        add(card);

        // Above the page but below drop-down lists, which the forms open on top of the card.
        window.add(this, JLayeredPane.MODAL_LAYER);
        window.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) { fill(window); }
        });
    }

    private void fill(JLayeredPane window) {
        setBounds(0, 0, window.getWidth(), window.getHeight());
        revalidate();
    }

    /** Puts a panel in the card, replacing the last one, which keeps whatever was typed in it. */
    public void showPanel(JPanel panel, String panelTitle, String previousTitle) {
        if (content != null) {
            card.remove(content);
        }
        content = panel;
        card.add(panel, BorderLayout.CENTER);
        title.setText(panelTitle);
        backButton.setToolTipText("Back to " + previousTitle + " (Alt+Left)");
        setVisible(true);
        validate();
        repaint();

        Component firstField = getFocusTraversalPolicy().getFirstComponent(panel);
        if (firstField != null) {
            firstField.requestFocusInWindow();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        graphics.setColor(SHADE);
        graphics.fillRect(0, 0, getWidth(), getHeight());
    }
}
