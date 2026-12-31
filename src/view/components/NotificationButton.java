package view.components;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import model.NotificationModel;
import view.theme.UiTheme;

/**
 * The header's Alerts button: shows how many alerts are waiting. Pressing it opens a table of
 * them over a darkened window, and pressing it again closes the table.
 */
public final class NotificationButton extends JPanel {
    private final JButton button = UiTheme.button("Alerts", this::toggleAlerts);
    private final AlertTable alerts = new AlertTable();
    private final AlertOverlay overlay = new AlertOverlay();

    public NotificationButton(JLayeredPane window) {
        super(new BorderLayout());
        add(button);
        window.add(overlay, JLayeredPane.MODAL_LAYER);
        window.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent event) {
                overlay.setBounds(0, 0, window.getWidth(), window.getHeight());
                overlay.revalidate();
            }
        });
    }

    public void setActions(NotificationActions actions) {
        alerts.actions = actions;
    }

    /** Updates the count and the table, which stays open if it is showing. */
    public void display(List<NotificationModel> pending, List<NotificationModel> processed) {
        button.setText(pending.isEmpty() ? "Alerts" : "Alerts (" + pending.size() + ")");
        alerts.display(pending, processed);
    }

    private void toggleAlerts() {
        overlay.setVisible(!overlay.isVisible());
        if (overlay.isVisible()) {
            overlay.revalidate();
            alerts.table.requestFocusInWindow();
        }
    }

    /**
     * Darkens everything except the Alerts button, which stays clickable, and shows the table
     * under it. Clicking the dark area or pressing Escape also closes it.
     */
    private final class AlertOverlay extends JPanel {
        AlertOverlay() {
            super(null); // doLayout places the table.
            setOpaque(false);
            setVisible(false);
            setFocusCycleRoot(true); // Keeps the Tab key inside the table.
            add(alerts);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent event) {
                    if (!alerts.getBounds().contains(event.getPoint())) {
                        setVisible(false);
                    }
                }
            });
            registerKeyboardAction(event -> setVisible(false),
                    KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                    JComponent.WHEN_IN_FOCUSED_WINDOW);
        }

        private Rectangle buttonArea() {
            return SwingUtilities.convertRectangle(
                    button.getParent(), button.getBounds(), this);
        }

        @Override
        public void doLayout() {
            Rectangle area = buttonArea();
            Dimension size = alerts.getPreferredSize();
            alerts.setBounds(area.x + area.width - size.width, area.y + area.height + 4,
                    size.width, size.height);
        }

        /** Leaves a gap over the button, so clicks there reach it. */
        @Override
        public boolean contains(int x, int y) {
            return super.contains(x, y) && !buttonArea().contains(x, y);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Rectangle area = buttonArea();
            int right = area.x + area.width;
            int bottom = area.y + area.height;
            graphics.setColor(PanelOverlay.SHADE);
            graphics.fillRect(0, 0, getWidth(), area.y);
            graphics.fillRect(0, area.y, area.x, area.height);
            graphics.fillRect(right, area.y, getWidth() - right, area.height);
            graphics.fillRect(0, bottom, getWidth(), getHeight() - bottom);
        }
    }

    /** Waiting alerts, oldest first, then the recently processed ones. */
    private static final class AlertTable extends TablePage {
        private NotificationActions actions;
        private final JButton next =
                addPrimaryButton("Process next", () -> actions.processNextNotification());
        private final JButton all =
                addButton("Process all", () -> actions.processAllNotifications());

        AlertTable() {
            super("Product", "Model No", "Brand", "Stock", "Reorder at", "Raised", "Status");
            setPreferredSize(new Dimension(760, 420));
        }

        void display(List<NotificationModel> pending, List<NotificationModel> processed) {
            next.setEnabled(!pending.isEmpty());
            all.setEnabled(!pending.isEmpty());
            List<Object[]> rows = new ArrayList<>();
            pending.forEach(alert -> rows.add(
                    row(alert, alert.isOutOfStock() ? "Out of stock" : "Low stock")));
            processed.forEach(alert -> rows.add(row(alert, "Processed")));
            showRows(rows, row -> row);
        }

        private static Object[] row(NotificationModel alert, String status) {
            return new Object[] {alert.getProductName(), alert.getModelNo(), alert.getBrand(),
                alert.getStock(), alert.getReorderThreshold(), alert.getRaisedAt(), status};
        }
    }
}
