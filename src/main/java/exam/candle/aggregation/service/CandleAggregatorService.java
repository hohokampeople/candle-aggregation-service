package exam.candle.aggregation.service;

import exam.candle.aggregation.config.prop.IntervalProp;
import exam.candle.aggregation.model.BidAskEvent;
import exam.candle.aggregation.model.CandleMutable;
import exam.candle.aggregation.repository.CandleRepository;
import exam.candle.aggregation.repository.entity.CandleEntity;
import exam.candle.aggregation.repository.entity.CandleId;
import exam.candle.aggregation.util.TimeBucketUtil;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CandleAggregatorService {

  @Getter
  private final Map<CandleId, CandleMutable> candles = new ConcurrentHashMap<>();

  private final IntervalProp intervalProp;
  private final CandleRepository candleRepository;

  public void onEvent(final BidAskEvent event) {
    final double price = (event.bid() + event.ask()) / 2.0;
    final long eventTimestamp = event.timestamp();

    for (String interval : intervalProp.intervals()) {
      long bucketTimestamp = TimeBucketUtil.align(eventTimestamp, interval);
      CandleId key = new CandleId(event.symbol(), interval, bucketTimestamp);

      getCandles().compute(key, (k, candle) -> {
        if (candle == null) {
          return new CandleMutable(bucketTimestamp, price, price, price, price, 1);
        }

        candle.setHigh(Math.max(candle.getHigh(), price));
        candle.setLow(Math.min(candle.getLow(), price));
        candle.setClose(price);
        candle.setVolume(candle.getVolume() + 1);
        return candle;
      });
    }
  }

  public CandleMutable getInMemoryCandle(final String symbol, final String interval) {
    final long nowMillis = Instant.now().toEpochMilli();
    final long bucketStart = TimeBucketUtil.align(nowMillis, interval);

    final CandleId key = new CandleId(symbol, interval, bucketStart);
    return candles.get(key);
  }

  @Scheduled(fixedDelayString = "${candle.flush-rate:1000}")
  public void flushCompletedBuckets() {
    final long now = Instant.now().toEpochMilli();
    final List<CandleId> keys = new ArrayList<>(candles.keySet());

    for (CandleId id : keys) {
      CandleMutable candle = candles.get(id);
      if (candle == null) continue;

      long intervalMillis = TimeBucketUtil.intervalToMillis(id.getInterval());

      if (candle.getTime() + (2 * intervalMillis) <= now) {
        boolean removed = candles.remove(id, candle);
        if (removed) {
          candleRepository.save(createCandleEntity(id, candle));
        }
      }
    }
  }

  private CandleEntity createCandleEntity(final CandleId id, final CandleMutable candle) {
    return new CandleEntity(
        id.getSymbol(),
        id.getInterval(),
        id.getTime(),
        candle.getOpen(),
        candle.getHigh(),
        candle.getLow(),
        candle.getClose(),
        candle.getVolume()
    );
  }
}


