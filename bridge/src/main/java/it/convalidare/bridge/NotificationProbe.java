package it.convalidare.bridge;

import android.app.Notification;
import android.service.notification.*;

public class NotificationProbe extends NotificationListenerService {
  private static volatile NotificationProbe instance;

  public static boolean connected() {
    return instance != null;
  }

  public static void refreshNow() {
    NotificationProbe p = instance;
    if (p != null) p.refresh();
  }

  @Override
  public void onListenerConnected() {
    super.onListenerConnected();
    instance = this;
    State.log(this, "Listener collegato");
    refresh();
  }

  @Override
  public void onListenerDisconnected() {
    instance = null;
    State.save(this, "local", new int[3], false, System.currentTimeMillis());
    State.publish(this, new int[3], false);
    State.log(this, "Listener scollegato");
    super.onListenerDisconnected();
  }

  @Override
  public void onDestroy() {
    if (instance == this) instance = null;
    super.onDestroy();
  }

  @Override
  public void onNotificationPosted(StatusBarNotification s) {
    if (s != null && !getPackageName().equals(s.getPackageName()))
      State.log(this, s.getPackageName() + " · categoria " + s.getNotification().category);
    refresh();
  }

  @Override
  public void onNotificationRemoved(StatusBarNotification s) {
    refresh();
  }

  private void refresh() {
    try {
      int[] n = new int[3];
      StatusBarNotification[] all = getActiveNotifications();
      if (all != null)
        for (StatusBarNotification s : all) {
          Notification a = s.getNotification();
          if (Classifier.include(
              getPackageName().equals(s.getPackageName()),
              (a.flags & Notification.FLAG_GROUP_SUMMARY) != 0,
              s.isOngoing(),
              a.category)) n[Classifier.classify(a.category)]++;
        }
      State.save(this, "local", n, true, System.currentTimeMillis());
      State.publish(this, n, true);
    } catch (SecurityException e) {
      State.log(this, "Accesso notifiche negato");
      State.save(this, "local", new int[3], false, System.currentTimeMillis());
      State.publish(this, new int[3], false);
    }
  }
}
