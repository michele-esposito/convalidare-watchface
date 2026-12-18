package it.convalidare.bridge;

import android.app.PendingIntent;
import android.content.Intent;
import androidx.wear.watchface.complications.data.*;
import androidx.wear.watchface.complications.datasource.*;
import java.time.Instant;

public abstract class LedService extends ComplicationDataSourceService {
  protected abstract int index();

  private ComplicationData data(boolean preview) {
    int i = index();
    long until = State.prefs(this).getLong("demoUntil", 0);
    boolean demo = until > System.currentTimeMillis();
    boolean on =
        preview || (demo ? State.prefs(this).getInt("demo", -1) == i : State.counts(this)[i] > 0);
    String name = new String[] {"Messaggi", "Altre notifiche", "Telefonate"}[i];
    RangedValueComplicationData.Builder b = LedDataFactory.builder(name, on);
    b.setTapAction(
        PendingIntent.getActivity(
            this,
            0,
            new Intent(this, MainActivity.class),
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
    if (demo) b.setValidTimeRange(TimeRange.between(Instant.now(), Instant.ofEpochMilli(until)));
    return b.build();
  }

  @Override
  public void onComplicationRequest(
      ComplicationRequest request, ComplicationRequestListener listener) {
    try {
      listener.onComplicationData(data(false));
    } catch (android.os.RemoteException e) {
      State.log(this, "Aggiornamento LED interrotto dal sistema");
    }
  }

  @Override
  public ComplicationData getPreviewData(ComplicationType type) {
    return type == ComplicationType.RANGED_VALUE ? data(true) : null;
  }
}
