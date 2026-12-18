package it.convalidare.bridge;

import com.google.android.gms.wearable.*;

public class RelayService extends WearableListenerService {
  @Override
  public void onDataChanged(DataEventBuffer events) {
    for (DataEvent e : events) {
      if (!State.PATH.equals(e.getDataItem().getUri().getPath())) continue;
      if (e.getType() == DataEvent.TYPE_CHANGED) State.applyRemote(this, e.getDataItem());
      else State.save(this, "remote", new int[3], false, System.currentTimeMillis());
    }
  }

  @Override
  public void onMessageReceived(MessageEvent e) {
    if ("/convalidare/v1/request".equals(e.getPath()) && !State.watch(this)) {
      if (NotificationProbe.connected()) NotificationProbe.refreshNow();
      else State.publish(this, new int[3], false);
    }
  }
}
