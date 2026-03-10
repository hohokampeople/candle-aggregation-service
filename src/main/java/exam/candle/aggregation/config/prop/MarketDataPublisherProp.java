package exam.candle.aggregation.config.prop;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "market.data.publisher")
public record MarketDataPublisherProp(List<String> symbols) {
}

