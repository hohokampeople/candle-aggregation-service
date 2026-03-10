package exam.candle.aggregation.repository.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "candles")
@IdClass(CandleId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CandleEntity {

  @Id
  private String symbol;

  @Id
  private String interval;

  @Id
  private long time;

  private double open;
  private double high;
  private double low;
  private double close;
  private long volume;
}
