package it.convalidare.bridge;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
  private TextView status, log;
  private Preview preview;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private final Runnable tick =
      new Runnable() {
        public void run() {
          refresh();
          handler.postDelayed(this, 2000);
        }
      };

  @Override
  public void onCreate(Bundle b) {
    super.onCreate(b);
    handleDiagnosticIntent(getIntent());
    boolean watch = State.watch(this);
    ScrollView scroll = new ScrollView(this);
    LinearLayout layout = new LinearLayout(this);
    layout.setOrientation(LinearLayout.VERTICAL);
    layout.setPadding(watch ? 36 : 24, watch ? 48 : 32, watch ? 36 : 24, watch ? 48 : 32);
    layout.setBackgroundColor(Color.rgb(13, 19, 16));
    scroll.addView(layout);
    setContentView(scroll);
    TextView title = text("CONVALIDARE", 23);
    title.setTextColor(0xff9edb55);
    layout.addView(title);
    layout.addView(text(watch ? "Diagnostica orologio" : "Diagnostica telefono", 16));
    preview = new Preview(this);
    layout.addView(preview, new LinearLayout.LayoutParams(-1, watch ? 210 : 300));
    status = text("", 14);
    layout.addView(status);
    button(layout, "Apri accesso notifiche", () -> openAccess());
    button(
        layout,
        "Ricollega e aggiorna",
        () -> {
          NotificationListenerService.requestRebind(
              new ComponentName(this, NotificationProbe.class));
          NotificationProbe.refreshNow();
          State.requestPhone(this);
          refresh();
        });
    if (watch) {
      Switch phone = new Switch(this);
      phone.setText("Usa notifiche del telefono");
      phone.setTextColor(0xffeeeeee);
      phone.setChecked(State.prefs(this).getBoolean("phone", false));
      phone.setOnCheckedChangeListener(
          (v, on) -> {
            State.prefs(this).edit().putBoolean("phone", on).putLong("demoUntil", 0).apply();
            State.requestPhone(this);
            State.update(this);
            refresh();
          });
      layout.addView(phone);
    }
    layout.addView(text("Prova grafica (30 secondi, eventi simulati)", 14));
    button(layout, "Prova ROSSO", () -> demo(0));
    button(layout, "Prova GIALLO", () -> demo(1));
    button(layout, "Prova VERDE", () -> demo(2));
    button(
        layout,
        "Termina prova",
        () -> {
          State.prefs(this).edit().putLong("demoUntil", 0).apply();
          State.update(this);
          refresh();
        });
    layout.addView(
        text(
            "Le spie reali seguono le notifiche presenti, non lo stato letto/non letto nelle app."
                + " Chiamate: solo se pubblicano una notifica riconoscibile. Le schermate di"
                + " chiamata del sistema possono coprire il quadrante.",
            13));
    log = text("", 12);
    layout.addView(log);
    button(
        layout,
        "Cancella registro locale",
        () -> {
          State.prefs(this).edit().remove("log").apply();
          refresh();
        });
    layout.addView(
        text(
            "Nessun testo dei messaggi viene letto o salvato. Il registro conserva solo gli ultimi"
                + " 12 eventi: orario, pacchetto e categoria. Al telefono/orologio vengono"
                + " sincronizzati tre conteggi e lo stato del listener. Nessun server del"
                + " progetto.",
            12));
  }

  private void handleDiagnosticIntent(Intent intent) {
    if ((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) == 0)
      return;
    if (intent.hasExtra("diagnostic_local"))
      State.prefs(this)
          .edit()
          .putBoolean("phone", !intent.getBooleanExtra("diagnostic_local", false))
          .apply();
    if (intent.hasExtra("diagnostic_led")) {
      int i = intent.getIntExtra("diagnostic_led", -1);
      State.prefs(this)
          .edit()
          .putInt("demo", i)
          .putLong("demoUntil", i >= 0 && i < 3 ? System.currentTimeMillis() + 120000 : 0)
          .apply();
    }
    State.update(this);
  }

  @Override
  protected void onNewIntent(Intent intent) {
    super.onNewIntent(intent);
    setIntent(intent);
    handleDiagnosticIntent(intent);
    refresh();
  }

  private TextView text(String s, int size) {
    TextView v = new TextView(this);
    v.setText(s);
    v.setTextSize(size);
    v.setTextColor(0xffdddddd);
    v.setPadding(0, 8, 0, 8);
    return v;
  }

  private void button(LinearLayout l, String s, Runnable action) {
    Button b = new Button(this);
    b.setText(s);
    b.setTextSize(13);
    b.setAllCaps(false);
    b.setOnClickListener(v -> action.run());
    l.addView(b, new LinearLayout.LayoutParams(-1, -2));
  }

  private void openAccess() {
    try {
      startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
    } catch (ActivityNotFoundException | SecurityException e) {
      Toast.makeText(this, "Schermata non disponibile: vedi guida ADB inclusa", Toast.LENGTH_LONG)
          .show();
    }
  }

  private void demo(int i) {
    State.prefs(this)
        .edit()
        .putInt("demo", i)
        .putLong("demoUntil", System.currentTimeMillis() + 30000)
        .apply();
    State.update(this);
    handler.postDelayed(
        () -> {
          State.update(this);
          refresh();
        },
        30500);
    refresh();
  }

  private boolean granted() {
    return ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
        .isNotificationListenerAccessGranted(new ComponentName(this, NotificationProbe.class));
  }

  private void refresh() {
    if (status == null) return;
    int[] n = State.counts(this);
    boolean remote = State.prefs(this).getBoolean("phone", false);
    String src = remote ? "remote" : "local";
    long t = State.prefs(this).getLong(src + "Time", 0);
    String when =
        t == 0 ? "mai" : new SimpleDateFormat("dd/MM HH:mm:ss", Locale.ITALY).format(new Date(t));
    long left = (State.prefs(this).getLong("demoUntil", 0) - System.currentTimeMillis()) / 1000;
    status.setText(
        "Accesso locale: "
            + (granted() ? "CONCESSO" : "NON CONCESSO")
            + "\nListener locale: "
            + (NotificationProbe.connected() ? "COLLEGATO" : "NON COLLEGATO")
            + "\nSorgente LED: "
            + (remote ? "TELEFONO" : "QUESTO DISPOSITIVO")
            + "\nStato sorgente: "
            + (State.prefs(this).getBoolean(src + "Connected", false)
                ? "ultimo stato collegato"
                : "non disponibile")
            + "\nRosso "
            + n[0]
            + " · Giallo "
            + n[1]
            + " · Verde "
            + n[2]
            + "\nUltimo aggiornamento: "
            + when
            + (left > 0 ? "\nPROVA SIMULATA · " + left + " s" : "")
            + (!State.watch(this)
                ? "\n" + State.prefs(this).getString("transport", "")
                : "\nApri Ricollega per sincronizzare il telefono"));
    log.setText("Registro (metadati)\n" + State.prefs(this).getString("log", "Nessun evento"));
    preview.invalidate();
  }

  @Override
  protected void onResume() {
    super.onResume();
    State.requestPhone(this);
    handler.post(tick);
  }

  @Override
  protected void onPause() {
    handler.removeCallbacks(tick);
    super.onPause();
  }

  private class Preview extends View {
    final Paint p = new Paint(3);
    Bitmap bg;
    Typeface face;
    final Bitmap[] lamps = new Bitmap[3];
    final RectF full = new RectF(0, 0, 480, 480);
    final RectF[] bounds = {
      new RectF(68, 104, 172, 176), new RectF(190, 104, 294, 176), new RectF(308, 104, 412, 176)
    };
    final SimpleDateFormat tf = new SimpleDateFormat("HH:mm", Locale.ITALY),
        df = new SimpleDateFormat("dd-MM-yyyy", Locale.ITALY);
    final Date now = new Date();

    Preview(Context c) {
      super(c);
      bg = BitmapFactory.decodeResource(getResources(), R.drawable.panel);
      face = Typeface.createFromAsset(getAssets(), "dotmatrix.ttf");
      int[] ids = {R.drawable.led_red, R.drawable.led_yellow, R.drawable.led_green};
      for (int i = 0; i < 3; i++) lamps[i] = BitmapFactory.decodeResource(getResources(), ids[i]);
    }

    protected void onDraw(Canvas c) {
      super.onDraw(c);
      float size = Math.min(getWidth(), getHeight());
      c.save();
      c.translate((getWidth() - size) / 2, (getHeight() - size) / 2);
      c.scale(size / 480, size / 480);
      c.drawBitmap(bg, null, full, p);
      now.setTime(System.currentTimeMillis());
      int[] n = State.counts(MainActivity.this);
      boolean demo =
          State.prefs(MainActivity.this).getLong("demoUntil", 0) > System.currentTimeMillis();
      for (int i = 0; i < 3; i++) {
        boolean on = demo ? State.prefs(MainActivity.this).getInt("demo", -1) == i : n[i] > 0;
        if (on) {
          c.drawBitmap(lamps[i], null, bounds[i], p);
        }
      }
      p.setTypeface(face);
      p.setTextAlign(Paint.Align.CENTER);
      p.setColor(0xff102400);
      p.setTextSize(50);
      c.drawText("CONVALIDARE", 240, 237, p);
      p.setTextSize(104);
      c.drawText(tf.format(now), 240, 318, p);
      p.setTextSize(44);
      c.drawText(df.format(now), 240, 363, p);
      c.restore();
    }
  }
}
