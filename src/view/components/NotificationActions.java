package view.components;

/** What the user can do with the low-stock queue from the header's notification panel. */
public interface NotificationActions {
    void processNextNotification();
    void processAllNotifications();
}
