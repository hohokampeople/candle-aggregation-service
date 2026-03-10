package exam.candle.aggregation.repository;

import exam.candle.aggregation.repository.entity.CandleEntity;
import exam.candle.aggregation.repository.entity.CandleId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CandleRepository extends JpaRepository<CandleEntity, CandleId> {

  List<CandleEntity> findBySymbolAndIntervalAndTimeBetweenOrderByTime(
      String symbol,
      String interval,
      long from,
      long to
  );
}
