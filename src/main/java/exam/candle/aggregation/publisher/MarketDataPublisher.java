package exam.candle.aggregation.publisher;

import exam.candle.aggregation.config.prop.MarketDataPublisherProp;
import exam.candle.aggregation.model.BidAskEvent;
import java.time.Instant;
import java.util.Random;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MarketDataPublisher {

  private final Random random = new Random();

  private final ApplicationEventPublisher eventPublisher;
  private final MarketDataPublisherProp configProp;

  @Scheduled(fixedRateString = "${market.data.publisher.fixed-rate:200}")
  public void publishBidAskEvent() {
    final BidAskEvent event = generateBidAskEvent();
    eventPublisher.publishEvent(event);
  }

  private BidAskEvent generateBidAskEvent() {
    final String symbol = this.configProp.symbols().get(random.nextInt(this.configProp.symbols().size()));
    final double basePrice = 30000.0;
    final double price = basePrice + (random.nextDouble() * 1000 - 500);
    final double bid = price - random.nextDouble() * 5;
    final double ask = price + random.nextDouble() * 5;
    final long timestamp = Instant.now().toEpochMilli();

    return new BidAskEvent(symbol, bid, ask, timestamp);
  }
}
