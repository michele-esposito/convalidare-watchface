package it.convalidare.bridge;

import android.content.*;
import android.content.pm.PackageManager;
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester;
import com.google.android.gms.wearable.*;

public final class State {
  public static final String PATH = "/convalidare/v1/state";

  public static boolean watch(Context c) {
    return c.getPackageManager().hasSystemFeature(PackageManager.FEATURE_WATCH);
  }

  public static android.content.SharedPreferences prefs(Context c) {
    return c.getSharedPreferences("leds", 0);
  }

  public static int[] counts(Context c) {
    String s = prefs(c).getBoolean("phone", false) ? "remote" : "local";
    if (!prefs(c).getBoolean(s + "Connected", false)) return new int[3];
    return new int[] {
      prefs(c).getInt(s + 0, 0), prefs(c).getInt(s + 1, 0), prefs(c).getInt(s + 2, 0)
    };
  }

  public static void save(Context c, String source, int[] n, boolean connected, long time) {
    android.content.SharedPreferences.Editor e = prefs(c).edit();
    for (int i = 0; i < 3; i++) e.putInt(source + i, n[i]);
    e.putBoolean(source + "Connected", connected).putLong(source + "Time", time).apply();
    update(c);
  }

  public static void update(Context c) {
    if (!watch(c)) return;
    for (Class<?> k :
        new Class<?>[] {RedLedService.class, YellowLedService.class, GreenLedService.class})
      ComplicationDataSourceUpdateRequester.create(c, new ComponentName(c, k)).requestUpdateAll();
  }

  public static void log(Context c, String line) {
    String old = prefs(c).getString("log", "");
    String out =
        new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.ITALY)
                .format(new java.util.Date())
            + " "
            + line
            + "\n"
            + old;
    String[] rows = out.split("\n");
    StringBuilder b = new StringBuilder();
    for (int i = 0; i < Math.min(12, rows.length); i++) b.append(rows[i]).append('\n');
    prefs(c).edit().putString("log", b.toString()).apply();
  }

  public static void publish(Context c, int[] n, boolean connected) {
    if (watch(c)) return;
    PutDataMapRequest p = PutDataMapRequest.create(PATH);
    for (int i = 0; i < 3; i++) p.getDataMap().putInt("count" + i, n[i]);
    p.getDataMap().putBoolean("connected", connected);
    p.getDataMap().putLong("time", System.currentTimeMillis());
    Wearable.getDataClient(c)
        .putDataItem(p.asPutDataRequest().setUrgent())
        .addOnSuccessListener(
            x -> prefs(c).edit().putString("transport", "Stato inviato al Data Layer").apply())
        .addOnFailureListener(
            x ->
                prefs(c)
                    .edit()
                    .putString("transport", "Invio fallito: " + x.getClass().getSimpleName())
                    .apply());
  }

  public static void applyRemote(Context c, DataItem item) {
    if (!watch(c) || !PATH.equals(item.getUri().getPath())) return;
    DataMap d = DataMapItem.fromDataItem(item).getDataMap();
    int[] n = new int[] {d.getInt("count0"), d.getInt("count1"), d.getInt("count2")};
    save(c, "remote", n, d.getBoolean("connected"), d.getLong("time"));
    log(c, "Stato ricevuto dal telefono");
  }

  public static void requestPhone(Context c) {
    if (!watch(c)) return;
    Wearable.getDataClient(c)
        .getDataItems()
        .addOnSuccessListener(
            items -> {
              try {
                for (DataItem item : items) applyRemote(c, item);
              } finally {
                items.release();
              }
            })
        .addOnFailureListener(e -> log(c, "Lettura telefono fallita"));
    Wearable.getNodeClient(c)
        .getConnectedNodes()
        .addOnSuccessListener(
            nodes -> {
              prefs(c).edit().putInt("nodes", nodes.size()).apply();
              for (Node n : nodes)
                Wearable.getMessageClient(c)
                    .sendMessage(n.getId(), "/convalidare/v1/request", new byte[0]);
            })
        .addOnFailureListener(e -> log(c, "Telefono non raggiungibile"));
  }
}
