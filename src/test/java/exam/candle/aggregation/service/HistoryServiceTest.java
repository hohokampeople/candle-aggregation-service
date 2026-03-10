package exam.candle.aggregation.service;

import exam.candle.aggregation.model.CandleMutable;
import exam.candle.aggregation.model.History;
import exam.candle.aggregation.repository.CandleRepository;
import exam.candle.aggregation.repository.entity.CandleEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoryServiceTest {

  @Mock
  private CandleRepository candleRepository;

  @Mock
  private CandleAggregatorService aggregatorService;

  @InjectMocks
  private HistoryService historyService;

  @Test
  void getHistory_shouldReturnOnlyDbCandles_whenNoInMemoryCandleExists() {
    final String symbol = "BTC-USD";
    final String interval = "1m";
    final long from = 1000L;
    final long to = 3000L;

    final CandleEntity dbCandle1 = new CandleEntity(symbol, interval, 1500L, 10.0, 12.0, 9.0, 11.0, 100L);
    final List<CandleEntity> dbCandles = new ArrayList<>(List.of(dbCandle1));

    when(candleRepository.findBySymbolAndIntervalAndTimeBetweenOrderByTime(symbol, interval, from, to))
        .thenReturn(dbCandles);
    when(aggregatorService.getInMemoryCandle(symbol, interval)).thenReturn(null);

    final History result = historyService.getHistory(symbol, interval, from, to);

    assertThat(result.getS()).isEqualTo("ok");
    assertThat(result.getT()).containsExactly(1500L);
    assertThat(result.getO()).containsExactly(10.0);
    assertThat(result.getH()).containsExactly(12.0);
    assertThat(result.getL()).containsExactly(9.0);
    assertThat(result.getC()).containsExactly(11.0);
    assertThat(result.getV()).containsExactly(100L);
  }

  @Test
  void getHistory_shouldReturnOnlyInMemoryCandle_whenNoDbCandlesExist() {
    final String symbol = "ETH-USD";
    final String interval = "5m";
    final long from = 5000L;
    final long to = 6000L;

    final CandleMutable inMemoryCandle = new CandleMutable(5500L, 20.0, 22.0, 19.0, 21.0, 200L);

    when(candleRepository.findBySymbolAndIntervalAndTimeBetweenOrderByTime(anyString(), anyString(), anyLong(), anyLong()))
        .thenReturn(new ArrayList<>());
    when(aggregatorService.getInMemoryCandle(symbol, interval)).thenReturn(inMemoryCandle);

    final History result = historyService.getHistory(symbol, interval, from, to);

    assertThat(result.getS()).isEqualTo("ok");
    assertThat(result.getT()).containsExactly(5500L);
    assertThat(result.getO()).containsExactly(20.0);
    assertThat(result.getH()).containsExactly(22.0);
    assertThat(result.getL()).containsExactly(19.0);
    assertThat(result.getC()).containsExactly(21.0);
    assertThat(result.getV()).containsExactly(200L);
  }

  @Test
  void getHistory_shouldReturnEmptyHistory_whenInMemoryCandleIsOutsideTimeRange() {
    final String symbol = "ETHUSD";
    final String interval = "5m";
    final long from = 5000L;
    final long to = 6000L;

    final CandleMutable inMemoryCandle = new CandleMutable(4999L, 20.0, 22.0, 19.0, 21.0, 200L);

    when(candleRepository.findBySymbolAndIntervalAndTimeBetweenOrderByTime(anyString(), anyString(), anyLong(), anyLong()))
        .thenReturn(Collections.emptyList());
    when(aggregatorService.getInMemoryCandle(symbol, interval)).thenReturn(inMemoryCandle);

    final History result = historyService.getHistory(symbol, interval, from, to);

    assertThat(result.getS()).isEqualTo("ok");
    assertThat(result.getT()).isEmpty();
    assertThat(result.getO()).isEmpty();
    assertThat(result.getH()).isEmpty();
    assertThat(result.getL()).isEmpty();
    assertThat(result.getC()).isEmpty();
    assertThat(result.getV()).isEmpty();
  }

  @Test
  void getHistory_shouldReturnCombinedAndSortedCandles_whenBothDbAndInMemoryExist() {
    final String symbol = "BTC-USD";
    final String interval = "1m";
    final long from = 1000L;
    final long to = 4000L;

    final CandleEntity dbCandle1 = new CandleEntity(symbol, interval, 1500L, 10.0, 12.0, 9.0, 11.0, 100L);
    final CandleEntity dbCandle3 = new CandleEntity(symbol, interval, 3500L, 15.0, 17.0, 14.0, 16.0, 300L);

    final List<CandleEntity> dbCandles = new ArrayList<>(List.of(dbCandle1, dbCandle3));

    final CandleMutable inMemoryCandle2 = new CandleMutable(2500L, 13.0, 14.0, 12.0, 13.5, 200L);

    when(candleRepository.findBySymbolAndIntervalAndTimeBetweenOrderByTime(symbol, interval, from, to))
        .thenReturn(dbCandles);
    when(aggregatorService.getInMemoryCandle(symbol, interval)).thenReturn(inMemoryCandle2);

    final History result = historyService.getHistory(symbol, interval, from, to);

    assertThat(result.getS()).isEqualTo("ok");
    assertThat(result.getT()).containsExactly(1500L, 2500L, 3500L);
    assertThat(result.getO()).containsExactly(10.0, 13.0, 15.0);
    assertThat(result.getH()).containsExactly(12.0, 14.0, 17.0);
    assertThat(result.getL()).containsExactly(9.0, 12.0, 14.0);
    assertThat(result.getC()).containsExactly(11.0, 13.5, 16.0);
    assertThat(result.getV()).containsExactly(100L, 200L, 300L);
  }

  @Test
  void getHistory_shouldReturnEmptyHistory_whenNoCandlesFound() {
    final String symbol = "DOGEUSD";
    final String interval = "1h";
    final long from = 10000L;
    final long to = 20000L;

    when(candleRepository.findBySymbolAndIntervalAndTimeBetweenOrderByTime(symbol, interval, from, to))
        .thenReturn(Collections.emptyList());
    when(aggregatorService.getInMemoryCandle(symbol, interval)).thenReturn(null);

    final History result = historyService.getHistory(symbol, interval, from, to);

    assertThat(result.getS()).isEqualTo("ok");
    assertThat(result.getT()).isEmpty();
    assertThat(result.getO()).isEmpty();
    assertThat(result.getH()).isEmpty();
    assertThat(result.getL()).isEmpty();
    assertThat(result.getC()).isEmpty();
    assertThat(result.getV()).isEmpty();
  }
}