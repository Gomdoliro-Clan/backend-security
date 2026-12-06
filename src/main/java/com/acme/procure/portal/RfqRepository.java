package com.acme.procure.portal;

import com.acme.procure.common.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RfqRepository {
  private final JdbcTemplate jdbc;

  public RfqRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  // 열려 있고 마감일이 지나지 않은 입찰을 마감 임박순으로 최대 100건 조회하기
  public List<Map<String, Object>> publicList() {
    return jdbc.queryForList(
        "SELECT public_code,title,closes_on,currency FROM rfq WHERE status='OPEN' AND"
            + " closes_on>=current_date ORDER BY closes_on LIMIT 100");
  }

  // 공개 코드로 열려 있는 입찰을 찾고, 없거나 마감됐으면 조회 실패로 처리하기
  public Map<String, Object> open(String code) {
    return jdbc
        .queryForList(
            "SELECT id,organization_id,title,currency FROM rfq WHERE public_code=? AND"
                + " status='OPEN' AND closes_on>=current_date",
            code)
        .stream()
        .findFirst()
        .orElseThrow(ApiException::missing);
  }
}
