package exam.candle.aggregation.config.prop;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "market.data")
public record IntervalProp(List<String> intervals) {
}
