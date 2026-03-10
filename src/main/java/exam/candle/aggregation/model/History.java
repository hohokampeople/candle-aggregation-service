package exam.candle.aggregation.model;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class History {
  private String s;
  private List<Long> t;
  private List<Double> o;
  private List<Double> h;
  private List<Double> l;
  private List<Double> c;
  private List<Long> v;
}
