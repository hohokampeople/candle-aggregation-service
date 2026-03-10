package exam.candle.aggregation.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;


class TimeBucketUtilTest {

  @Nested
  class IntervalToMillisTests {
    @ParameterizedTest(name = "interval \"{0}\" should return {1} ms")
    @CsvSource({
        "1s, 1000",
        "5s, 5000",
        "1m, 60000",
        "15m, 900000",
        "1h, 3600000"
    })
    void testValidIntervals(String interval, long expectedMillis) {
      assertEquals(expectedMillis, TimeBucketUtil.intervalToMillis(interval));
    }

    @ParameterizedTest(name = "invalid interval \"{0}\" should throw IllegalArgumentException")
    @ValueSource(strings = {"", "2s", "10m", "2h", "invalid"})
    void testInvalidIntervalThrowsException(String invalidInterval) {
      IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> TimeBucketUtil.intervalToMillis(invalidInterval));
      assertTrue(thrown.getMessage().contains("Unknown interval: " + invalidInterval));
    }

    @Test
    void testNullIntervalThrowsException() {
      assertThrows(NullPointerException.class, () -> TimeBucketUtil.intervalToMillis(null));
    }
  }

  @Nested
  class AlignTests {
    @ParameterizedTest(name = "timestamp {0} with interval \"{1}\" should align to {2}")
    @CsvSource({
        "-1, 1s, 0",
        "-999, 1s, 0",
        "-1000, 1s, -1000",
        "-1001, 1s, -1000",
        "-5000, 1s, -5000",

        "1678886400000, 1h, 1678885200000",
    })
    void testAlignsCorrectly(long timestampMillis, String interval, long expectedAlignedTimestamp) {
      assertEquals(expectedAlignedTimestamp, TimeBucketUtil.align(timestampMillis, interval));
    }

    @Test
    void testAlignWithInvalidIntervalThrowsException() {
      long timestamp = System.currentTimeMillis();
      String invalidInterval = "2s";
      IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> TimeBucketUtil.align(timestamp, invalidInterval));
      assertTrue(thrown.getMessage().contains("Unknown interval: " + invalidInterval));
    }

    @Test
    void testAlignWithZeroTimestampAndAnyInterval() {
      assertEquals(0, TimeBucketUtil.align(0, "1s"));
      assertEquals(0, TimeBucketUtil.align(0, "1m"));
      assertEquals(0, TimeBucketUtil.align(0, "1h"));
    }
  }
}