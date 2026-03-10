package exam.candle.aggregation.listener;

import static org.mockito.Mockito.only;
import static org.mockito.Mockito.verify;

import exam.candle.aggregation.model.BidAskEvent;
import exam.candle.aggregation.service.CandleAggregatorService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MarketDataListenerTest {

  @Mock
  private CandleAggregatorService aggregatorService;

  @InjectMocks
  private MarketDataListener marketDataListener;

  @Test
  void handle_whenEventIsReceived_shouldCallAggregatorService() {
    final long timestamp = System.currentTimeMillis();
    final BidAskEvent event = new BidAskEvent("BTC/USD", 50000.0, 50001.0, timestamp);

    marketDataListener.handle(event);

    verify(aggregatorService, only()).onEvent(event);
  }
}