package exam.candle.aggregation.service;

import exam.candle.aggregation.model.CandleMutable;
import exam.candle.aggregation.model.History;
import exam.candle.aggregation.repository.CandleRepository;
import exam.candle.aggregation.repository.entity.CandleEntity;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HistoryService {

  private final CandleRepository repository;
  private final CandleAggregatorService aggregatorService;

  public History getHistory(final String symbol, final String interval, final long from, final long to) {
      final List<CandleEntity> dbCandles = repository.findBySymbolAndIntervalAndTimeBetweenOrderByTime(symbol, interval, from, to);

      final CandleMutable inMemoryCandle = aggregatorService.getInMemoryCandle(symbol, interval);
      if (inMemoryCandle != null && inMemoryCandle.getTime() >= from && inMemoryCandle.getTime() <= to) {
        dbCandles.add(toEntity(inMemoryCandle, symbol, interval));
      }
     dbCandles.sort(Comparator.comparingLong(CandleEntity::getTime));

    return new History(
        "ok",
        dbCandles.stream().map(CandleEntity::getTime).toList(),
        dbCandles.stream().map(CandleEntity::getOpen).toList(),
        dbCandles.stream().map(CandleEntity::getHigh).toList(),
        dbCandles.stream().map(CandleEntity::getLow).toList(),
        dbCandles.stream().map(CandleEntity::getClose).toList(),
        dbCandles.stream().map(CandleEntity::getVolume).toList()
    );
  }

  private CandleEntity toEntity(CandleMutable candle, String symbol, String interval) {
    return new CandleEntity(
        symbol,
        interval,
        candle.getTime(),
        candle.getOpen(),
        candle.getHigh(),
        candle.getLow(),
        candle.getClose(),
        candle.getVolume()
    );
  }
}

