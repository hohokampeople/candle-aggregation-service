package exam.candle.aggregation.controller;

import exam.candle.aggregation.model.History;
import exam.candle.aggregation.service.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Candle History", description = "APIs for retrieving historical candle data")
@RestController
@RequiredArgsConstructor
public class CandleHistoryController {

  private final HistoryService historyService;

  @Operation(
      summary = "Get historical candle data",
      description = "Fetches a history of aggregated candle data for a given symbol and interval within a specified time range (as Unix timestamps in milliseconds)."
  )
  @ApiResponse(responseCode = "200", description = "Successfully retrieved candle history",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = History.class)))
  @GetMapping("/history")
  public ResponseEntity<History> getHistory(
      @RequestParam final String symbol,
      @RequestParam final String interval,
      @RequestParam final long from,
      @RequestParam final long to) {
    return ResponseEntity.ok(this.historyService.getHistory(symbol, interval, from, to));
  }
}
