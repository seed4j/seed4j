package com.seed4j.server.statistic.infrastructure.secondary;

import com.seed4j.api.error.Assert;
import com.seed4j.server.statistic.domain.AppliedModule;
import com.seed4j.server.statistic.domain.Statistics;
import com.seed4j.server.statistic.domain.StatisticsRepository;
import com.seed4j.server.statistic.domain.criteria.StatisticsCriteria;
import org.springframework.stereotype.Repository;

@Repository
@WithPostgreSQL
class PostgreSQLStatisticsRepository implements StatisticsRepository {

  private final JpaStatisticsRepository statistics;

  public PostgreSQLStatisticsRepository(JpaStatisticsRepository statistics) {
    this.statistics = statistics;
  }

  @Override
  public void save(AppliedModule moduleApplied) {
    Assert.notNull("moduleApplied", moduleApplied);

    statistics.save(AppliedModuleEntity.from(moduleApplied));
  }

  @Override
  public Statistics get(StatisticsCriteria criteria) {
    Assert.notNull("criteria", criteria);

    return new Statistics(statistics.count(StatisticsCriteriaSpecificationFactory.from(criteria)));
  }
}
