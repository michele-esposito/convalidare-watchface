package it.convalidare.bridge;

/** Uses notification metadata only; never reads title, body, sender or OTPs. */
public final class Classifier {
  public static final int RED = 0, YELLOW = 1, GREEN = 2;

  public static int classify(String category) {
    if ("call".equals(category) || "missed_call".equals(category)) return GREEN;
    if ("msg".equals(category) || "email".equals(category)) return RED;
    return YELLOW;
  }

  public static boolean include(
      boolean ownPackage, boolean summary, boolean ongoing, String category) {
    if (ownPackage || summary) return false;
    return !ongoing || classify(category) != YELLOW;
  }
}
