package com.seed4j.server.statistic.domain;

import com.seed4j.server.statistic.domain.criteria.StatisticsCriteria;

public interface StatisticsRepository {
  void save(AppliedModule moduleApplied);

  Statistics get(StatisticsCriteria criteria);
}
