package exam.candle.aggregation.listener;

import exam.candle.aggregation.model.BidAskEvent;
import exam.candle.aggregation.service.CandleAggregatorService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MarketDataListener {

  private static final Logger LOG = LoggerFactory.getLogger(MarketDataListener.class);

  private final CandleAggregatorService aggregatorService;

  @Async("bidAskEventExecutor")
  @EventListener
  public void handle(final BidAskEvent event) {
    LOG.info("Received event: {}", event);
    aggregatorService.onEvent(event);
  }
}