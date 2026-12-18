package it.convalidare.bridge;

import androidx.wear.watchface.complications.data.*;

public final class LedDataFactory {
  private LedDataFactory() {}

  public static RangedValueComplicationData.Builder builder(String name, boolean on) {
    // Wear OS requires visible text or an image in addition to the numeric range.
    // The WFF renders only the range, so this text is metadata and does not alter the LED design.
    return new RangedValueComplicationData.Builder(
            on ? 1f : 0f,
            0f,
            1f,
            new PlainComplicationText.Builder(name + (on ? " presenti" : " assenti")).build())
        .setText(new PlainComplicationText.Builder(on ? "1" : "0").build());
  }
}
