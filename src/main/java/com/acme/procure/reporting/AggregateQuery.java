package com.acme.procure.reporting;

import com.acme.procure.common.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

// 보고서의 청구 금액 집계
@Component
public class AggregateQuery {
  private final JdbcTemplate jdbc;

  public AggregateQuery(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public List<Map<String, Object>> execute(UUID organizationId, String dimension) {
    // 집계 기준이 없으면 거부함
    if (dimension == null) {
      throw ApiException.invalid("Unsupported report dimension");
    }

    // SQL에 직접 붙이지 않고, 허용된 집계 기준에 대응하는 고정 쿼리만 선택
    String statement = switch (dimension) {
      // 부서별 청구 금액의 합계
      case "department" ->
              "SELECT department AS label, SUM(total) AS amount"
                      + " FROM invoice WHERE organization_id=?"
                      + " GROUP BY 1 ORDER BY 1";
      case "status" ->
              "SELECT status AS label, SUM(total) AS amount"
                      + " FROM invoice WHERE organization_id=?"
                      + " GROUP BY 1 ORDER BY 1";
      // 허용하지 않은 값은 오류로 처리
      default ->
              throw ApiException.invalid("Unsupported report dimension");
    };

    // 현재 조직의 데이터만 집계함
    return jdbc.queryForList(statement, organizationId);
  }
}