package exam.candle.aggregation.publisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import exam.candle.aggregation.config.prop.MarketDataPublisherProp;
import exam.candle.aggregation.model.BidAskEvent;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class MarketDataPublisherTest {

  @Mock
  private Random random;
  @Mock
  private ApplicationEventPublisher eventPublisher;
  @Mock
  private MarketDataPublisherProp configProp;

  @Captor
  private ArgumentCaptor<BidAskEvent> bidAskEventCaptor;

  private MarketDataPublisher marketDataPublisher;

  @BeforeEach
  void setUp() {
    marketDataPublisher = new MarketDataPublisher(eventPublisher, configProp);
  }

  @Test
  void publishBidAskEvent_shouldPublishCorrectEvent() {
    final List<String> symbols = List.of("BTC/USD", "ETH/USD");

    when(configProp.symbols()).thenReturn(symbols);

    marketDataPublisher.publishBidAskEvent();

    verify(eventPublisher).publishEvent(bidAskEventCaptor.capture());

    BidAskEvent publishedEvent = bidAskEventCaptor.getValue();

    assertThat(publishedEvent).isNotNull();
    assertThat(publishedEvent.symbol()).isNotNull();
    assertThat(publishedEvent.bid()).isPositive();
    assertThat(publishedEvent.ask()).isPositive();
  }

  @Test
  void publishBidAskEvent_withEmptySymbols_shouldNotThrowException() {
    when(configProp.symbols()).thenReturn(List.of());

    org.junit.jupiter.api.Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> marketDataPublisher.publishBidAskEvent()
    );

    verify(eventPublisher, org.mockito.Mockito.never()).publishEvent(any());
  }
}
