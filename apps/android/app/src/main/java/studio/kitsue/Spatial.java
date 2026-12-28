package studio.kitsue;

/** K02 provider boundary. No detector or AR session is installed in K01. */
public interface Spatial extends AutoCloseable {
  enum Tracking {
    UNAVAILABLE,
    SEARCHING,
    TRACKING,
    LOST,
  }

  record Observation(
    String candidate,
    float confidence,
    String modelVersion,
    boolean needsConfirmation
  ) {}

  record Anchor(String markerId, float[] pose, long frameTime) {}

  record Procedure(
    String pattern,
    int revision,
    String asset,
    String[] checks
  ) {}

  Tracking availability();
  void resume();
  void pause();
  Anchor locate(String marker);
  Observation identify();
  boolean verified(Procedure procedure, Anchor anchor, String measurementId);
  void close();
}
