package exam.candle.aggregation.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import exam.candle.aggregation.model.History;
import exam.candle.aggregation.service.HistoryService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class CandleHistoryControllerTest {

  @Mock
  private HistoryService historyService;

  @InjectMocks
  private CandleHistoryController candleHistoryController;

  @Test
  void getHistory_whenServiceReturnsData_shouldReturn200AndHistory() {
    final String symbol = "BTC-USD";
    final String interval = "1m";
    final long from = 1672531200000L;
    final long to = 1672531260000L;

    History mockHistory = new History(
        "ok",
        List.of(1672531200000L),
        List.of(16500.0),
        List.of(16550.5),
        List.of(16490.0),
        List.of(16545.0),
        List.of(120L)
    );

    when(historyService.getHistory(symbol, interval, from, to)).thenReturn(mockHistory);

    ResponseEntity<History> response = candleHistoryController.getHistory(symbol, interval, from, to);

    assertNotNull(response);
    assertEquals(HttpStatus.OK, response.getStatusCode());

    History responseBody = response.getBody();
    assertNotNull(responseBody);
    assertEquals("ok", responseBody.getS());
    assertEquals(1, responseBody.getT().size());
    assertEquals(1672531200000L, responseBody.getT().get(0));
    assertEquals(16550.5, responseBody.getH().get(0));
  }
}