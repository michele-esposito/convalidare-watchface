package it.convalidare.bridge;

import static org.junit.Assert.*;

import androidx.wear.watchface.complications.data.*;
import org.junit.Test;

public class LedDataFactoryTest {
  @Test
  public void everyLedStatePassesWearOsValidation() {
    for (String name : new String[] {"Messaggi", "Altre notifiche", "Telefonate"})
      for (boolean on : new boolean[] {false, true}) {
        RangedValueComplicationData data = LedDataFactory.builder(name, on).build();
        data.validate();
        assertNotNull(data.getText());
        assertEquals(on ? 1f : 0f, data.getValue(), 0f);
      }
  }

  @Test(expected = IllegalArgumentException.class)
  public void rejectsOldPayloadWithoutVisibleTextOrImage() {
    new RangedValueComplicationData.Builder(
            1f, 0f, 1f, new PlainComplicationText.Builder("Messaggi").build())
        .build()
        .validate();
  }
}
