package exam.candle.aggregation.util;

public class TimeBucketUtil {

  public static long align(long timestampMillis, String interval) {
    long intervalMillis = intervalToMillis(interval);
    return (timestampMillis / intervalMillis) * intervalMillis;
  }

  public static long intervalToMillis(String interval) {
    return switch (interval) {
      case "1s" -> 1000L;
      case "5s" -> 5 * 1000L;
      case "1m" -> 60 * 1000L;
      case "15m" -> 15 * 60 * 1000L;
      case "1h" -> 60 * 60 * 1000L;
      default -> throw new IllegalArgumentException("Unknown interval: " + interval);
    };
  }
}
