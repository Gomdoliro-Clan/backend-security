package com.acme.procure.reporting;

import com.acme.procure.common.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class AggregateQuery {
  private final JdbcTemplate jdbc;

  public AggregateQuery(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  // 해당 조직의 청구서를 dimension 컬럼 기준으로 묶어 금액 합계를 라벨순으로 조회하기
  public List<Map<String, Object>> execute(UUID organizationId, String dimension) {
    // department, status가 아니면 SQL에 붙이지 않고 오류 내기
    if (!Set.of("department", "status").contains(dimension))
      throw ApiException.invalid("Unsupported dimension");
    // dimension은 ?로 바인딩하지 않고 SQL 문자열에 그대로 이어 붙이기
    String statement =
        "SELECT "
            + dimension
            + " AS label, SUM(total) AS amount FROM invoice WHERE organization_id=? GROUP BY 1"
            + " ORDER BY 1";
    return jdbc.queryForList(statement, organizationId);
  }
}
