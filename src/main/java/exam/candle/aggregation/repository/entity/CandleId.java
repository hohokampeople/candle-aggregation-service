package exam.candle.aggregation.repository.entity;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandleId implements Serializable {

  private String symbol;
  private String interval;
  private long time;
}
