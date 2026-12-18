package it.convalidare.bridge;

import static org.junit.Assert.*;

import org.junit.Test;

public class ClassifierTest {
  @Test
  public void metadataCategories() {
    assertEquals(0, Classifier.classify("msg"));
    assertEquals(0, Classifier.classify("email"));
    assertEquals(2, Classifier.classify("call"));
    assertEquals(2, Classifier.classify("missed_call"));
    assertEquals(1, Classifier.classify(null));
    assertEquals(1, Classifier.classify("social"));
  }

  @Test
  public void preventSummariesAndPersistentNoiseWithoutLosingCalls() {
    assertFalse(Classifier.include(true, false, false, "msg"));
    assertFalse(Classifier.include(false, true, false, "msg"));
    assertFalse(Classifier.include(false, false, true, "service"));
    assertTrue(Classifier.include(false, false, true, "call"));
    assertTrue(Classifier.include(false, false, false, null));
  }
}
