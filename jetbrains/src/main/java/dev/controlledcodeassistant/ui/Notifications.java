package dev.controlledcodeassistant.ui;

import com.intellij.notification.NotificationGroupManager;
import com.intellij.notification.NotificationType;
import com.intellij.openapi.project.Project;

public class Notifications {
    private static final String GROUP_ID = "Controlled Code Assistant";

    public void info(Project project, String message) {
        notify(project, message, NotificationType.INFORMATION);
    }

    public void error(Project project, String message) {
        notify(project, message, NotificationType.ERROR);
    }

    private void notify(Project project, String message, NotificationType type) {
        NotificationGroupManager.getInstance()
                .getNotificationGroup(GROUP_ID)
                .createNotification(message, type)
                .notify(project);
    }
}
