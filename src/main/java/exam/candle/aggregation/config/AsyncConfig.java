package exam.candle.aggregation.config;

import java.util.concurrent.Executor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfig {

    @Bean("bidAskEventExecutor")
    public Executor bidAskEventExecutor(
        @Value("${async.bid-ask-event.executor.core-pool-size:4}") final int corePoolSize,
        @Value("${async.bid-ask-event.executor.max-pool-size:8}") final int maxPoolSize,
        @Value("${async.bid-ask-event.executor.queue-capacity:10000}") final int queueCapacity,
        @Value("${async.bid-ask-event.executor.thread-name-prefix:event-worker-}") final String threadNamePrefix) {

      final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
      executor.setCorePoolSize(corePoolSize);
      executor.setMaxPoolSize(maxPoolSize);
      executor.setQueueCapacity(queueCapacity);
      executor.setThreadNamePrefix(threadNamePrefix);
      executor.initialize();
      return executor;
    }
}
