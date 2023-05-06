package de.lmu.sep.sephphh.client.viewModel.mainStage.phone.notifcations;

/**
 * Each notification has one entry.
 * The higher the ordinal of the notification's entry, the higher their view order is.
 * (e.g. reboot notification are always displayed above all other notifications)
 */
public enum NotificationsViewOrder {
    CHAT,
    CHECKPOINT,
    TIMER,
    REBOOT
}
