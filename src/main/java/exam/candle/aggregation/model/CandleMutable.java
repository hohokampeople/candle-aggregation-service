package exam.candle.aggregation.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CandleMutable {

  long time;
  double open;
  double high;
  double low;
  double close;
  long volume;

}
