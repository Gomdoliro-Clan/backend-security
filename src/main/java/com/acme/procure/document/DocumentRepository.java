package com.acme.procure.document;

import com.acme.procure.common.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentRepository {
  private final JdbcTemplate jdbc;

  public DocumentRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public List<Map<String, Object>> list(UUID org) {
    return jdbc.queryForList(
        "SELECT id,title,kind,created_at FROM document WHERE organization_id=? ORDER BY id DESC"
            + " LIMIT 100",
        org); // 조직 아이디가 org인 기록 최대 100개 확인
  }

  public Map<String, Object> get(UUID org, long id) {
    // 조직 id와 문서 id가 둘 다 맞는 문서만 가져옴
    return jdbc
        .queryForList(
            "SELECT id,title,kind,body FROM document WHERE organization_id=? AND id=?", org, id)
        .stream()
        .findFirst()
        .orElseThrow(ApiException::missing);
  }

  public Map<String, Object> rendition(UUID org, long id) {
    return jdbc
        .queryForList("SELECT title,body FROM document WHERE organization_id=? AND id=? AND archived=false", org, id)
        .stream()
        .findFirst()
        .orElseThrow(ApiException::missing);
  } // 내 조직의 보관되지 않은 문서의 제목과 본문을 가져옴
}
