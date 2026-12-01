package com.example.liquidglasslauncher;

import android.app.Notification;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.concurrent.CopyOnWriteArrayList;

public class GlassNotificationListener extends NotificationListenerService {
    public static final CopyOnWriteArrayList<String> ITEMS = new CopyOnWriteArrayList<>();

    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn == null || sbn.getNotification() == null) return;
        Notification n = sbn.getNotification();
        CharSequence title = n.extras == null ? null : n.extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence body = n.extras == null ? null : n.extras.getCharSequence(Notification.EXTRA_TEXT);
        String value = (title == null ? sbn.getPackageName() : title.toString());
        if (body != null && body.length() > 0) value += "\n" + body;
        ITEMS.remove(value);
        ITEMS.add(0, value);
        while (ITEMS.size() > 60) ITEMS.remove(ITEMS.size() - 1);
    }
}
