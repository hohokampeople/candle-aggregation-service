package exam.candle.aggregation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import exam.candle.aggregation.config.prop.IntervalProp;
import exam.candle.aggregation.model.BidAskEvent;
import exam.candle.aggregation.model.CandleMutable;
import exam.candle.aggregation.repository.entity.CandleId;
import exam.candle.aggregation.util.TimeBucketUtil;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CandleAggregatorServiceTest {

  private static final String SYMBOL = "BTC-USD";
  private static final String INTERVAL_1M = "1m";
  private static final String INTERVAL_5M = "5m";

  private static final long MOCK_EVENT_TIMESTAMP_START = Instant.parse("2023-01-01T10:00:00Z").toEpochMilli();
  private static final long MOCK_BUCKET_1M_TIMESTAMP = Instant.parse("2023-01-01T10:00:00Z").toEpochMilli(); // Assuming 1m aligns to itself
  private static final long MOCK_BUCKET_5M_TIMESTAMP = Instant.parse("2023-01-01T10:00:00Z").toEpochMilli(); // Assuming 5m aligns to 10:00:00

  @Mock
  private IntervalProp intervalProp;

  @InjectMocks
  private CandleAggregatorService candleAggregatorService;


  @Test
  void onEvent_createsNewCandle_forFirstEventInBucket() {
    when(intervalProp.intervals()).thenReturn(List.of(INTERVAL_1M));
    final BidAskEvent event = new BidAskEvent(SYMBOL, 100.0, 102.0, MOCK_EVENT_TIMESTAMP_START);

    try (MockedStatic<TimeBucketUtil> mockedTimeBucketUtil = mockStatic(TimeBucketUtil.class)) {
      mockedTimeBucketUtil.when(() -> TimeBucketUtil.align(MOCK_EVENT_TIMESTAMP_START, INTERVAL_1M))
          .thenReturn(MOCK_BUCKET_1M_TIMESTAMP);

      candleAggregatorService.onEvent(event);

      final CandleId expectedKey = new CandleId(SYMBOL, INTERVAL_1M, MOCK_BUCKET_1M_TIMESTAMP);
      final Map<CandleId, CandleMutable> candles = candleAggregatorService.getCandles();

      assertTrue(candles.containsKey(expectedKey), "Candle should be created in the map.");

      CandleMutable candle = candles.get(expectedKey);
      assertNotNull(candle);
      assertEquals(MOCK_BUCKET_1M_TIMESTAMP, candle.getTime(), "Candle time should match bucket timestamp.");
      assertEquals(101.0, candle.getOpen(), "Open price should be the first event's price.");
      assertEquals(101.0, candle.getHigh(), "High price should be the first event's price.");
      assertEquals(101.0, candle.getLow(), "Low price should be the first event's price.");
      assertEquals(101.0, candle.getClose(), "Close price should be the first event's price.");
      assertEquals(1, candle.getVolume(), "Volume should be 1 for the first event.");
    }
  }

  @Test
  void onEvent_updatesExistingCandle_withNewPriceData() {
    when(intervalProp.intervals()).thenReturn(List.of(INTERVAL_1M));

    try (MockedStatic<TimeBucketUtil> mockedTimeBucketUtil = mockStatic(TimeBucketUtil.class)) {
      mockedTimeBucketUtil.when(() -> TimeBucketUtil.align(anyLong(), eq(INTERVAL_1M)))
          .thenReturn(MOCK_BUCKET_1M_TIMESTAMP);

      final BidAskEvent event1 = new BidAskEvent(SYMBOL, 100.0, 102.0, MOCK_EVENT_TIMESTAMP_START);
      candleAggregatorService.onEvent(event1);

      final BidAskEvent event2 = new BidAskEvent(SYMBOL, 103.0, 105.0, MOCK_EVENT_TIMESTAMP_START + 1000);
      candleAggregatorService.onEvent(event2);

      final BidAskEvent event3 = new BidAskEvent(SYMBOL, 97.0, 99.0, MOCK_EVENT_TIMESTAMP_START + 2000);
      candleAggregatorService.onEvent(event3);

      final CandleId expectedKey = new CandleId(SYMBOL, INTERVAL_1M, MOCK_BUCKET_1M_TIMESTAMP);
      final Map<CandleId, CandleMutable> candles = candleAggregatorService.getCandles();

      assertTrue(candles.containsKey(expectedKey));
      final CandleMutable candle = candles.get(expectedKey);
      assertNotNull(candle);
      assertEquals(MOCK_BUCKET_1M_TIMESTAMP, candle.getTime());
      assertEquals(101.0, candle.getOpen(), "Open price should remain from the first event.");
      assertEquals(104.0, candle.getHigh(), "High price should be updated to the max.");
      assertEquals(98.0, candle.getLow(), "Low price should be updated to the min.");
      assertEquals(98.0, candle.getClose(), "Close price should be updated to the last event's price.");
      assertEquals(3, candle.getVolume(), "Volume should be incremented for each event.");
    }
  }

  @Test
  void onEvent_handlesMultipleIntervals_correctly() {
    when(intervalProp.intervals()).thenReturn(List.of(INTERVAL_1M, INTERVAL_5M));
    final BidAskEvent event = new BidAskEvent(SYMBOL, 100.0, 102.0, MOCK_EVENT_TIMESTAMP_START); // Price 101.0

    try (MockedStatic<TimeBucketUtil> mockedTimeBucketUtil = mockStatic(TimeBucketUtil.class)) {
      mockedTimeBucketUtil.when(() -> TimeBucketUtil.align(MOCK_EVENT_TIMESTAMP_START, INTERVAL_1M))
          .thenReturn(MOCK_BUCKET_1M_TIMESTAMP);
      mockedTimeBucketUtil.when(() -> TimeBucketUtil.align(MOCK_EVENT_TIMESTAMP_START, INTERVAL_5M))
          .thenReturn(MOCK_BUCKET_5M_TIMESTAMP);

      candleAggregatorService.onEvent(event);

      final Map<CandleId, CandleMutable> candles = candleAggregatorService.getCandles();

      final CandleId key1m = new CandleId(SYMBOL, INTERVAL_1M, MOCK_BUCKET_1M_TIMESTAMP);
      assertTrue(candles.containsKey(key1m), "Candle for 1m interval should be created.");
      assertEquals(101.0, candles.get(key1m).getClose());
      assertEquals(1, candles.get(key1m).getVolume());

      final CandleId key5m = new CandleId(SYMBOL, INTERVAL_5M, MOCK_BUCKET_5M_TIMESTAMP);
      assertTrue(candles.containsKey(key5m), "Candle for 5m interval should be created.");
      assertEquals(101.0, candles.get(key5m).getClose());
      assertEquals(1, candles.get(key5m).getVolume());
    }
  }
}