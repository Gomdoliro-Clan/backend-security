package com.acme.procure.portal;

import com.acme.procure.common.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class QuoteRepository {
  private final JdbcTemplate jdbc;
  private final JsonCodec json;

  public QuoteRepository(JdbcTemplate jdbc, JsonCodec json) {
    this.jdbc = jdbc;
    this.json = json;
  }

  // 입찰의 조직으로 견적을 PENDING 상태로 저장하고 preferences는 JSON으로 그대로 넣기
  public UUID submit(Map<String, Object> rfq, QuoteRequest req) {
    UUID id = UUID.randomUUID();
    jdbc.update(
        "INSERT INTO"
            + " supplier_quote(id,rfq_id,organization_id,supplier_name,contact_email,total,preferences,state)"
            + " VALUES (?,?,?,?,?,?,?::jsonb,'PENDING')",
        id,
        rfq.get("id"),
        rfq.get("organization_id"),
        req.supplierName(),
        req.contactEmail(),
        req.total(),
        json.write(req.preferences()));
    return id;
  }

  // 견적 상태, 금액, 생성된 문구를 조회하고 없으면 조회 실패로 처리하기
  public Map<String, Object> receipt(UUID id) {
    return jdbc
        .queryForList(
            "SELECT q.id,q.state,q.total,coalesce(d.caption,'') caption FROM supplier_quote q LEFT"
                + " JOIN quote_document d ON d.quote_id=q.id WHERE q.id=?",
            id)
        .stream()
        .findFirst()
        .orElseThrow(ApiException::missing);
  }

  // 해당 조직의 견적을 최신순으로 최대 100건 조회하기
  public List<Map<String, Object>> list(UUID org) {
    return jdbc.queryForList(
        "SELECT id,rfq_id,supplier_name,total,state FROM supplier_quote WHERE organization_id=?"
            + " ORDER BY created_at DESC LIMIT 100",
        org);
  }

  // 대기 중인 견적을 오래된 순으로 최대 10건 PROCESSING으로 바꾸고 가져오기
  // SKIP LOCKED로 다른 작업이 잡은 행은 건너뛰어 같은 견적을 두 번 처리하지 않기
  public List<Map<String, Object>> claim() {
    return jdbc.queryForList(
        "UPDATE supplier_quote SET state='PROCESSING' WHERE id IN (SELECT id FROM supplier_quote"
            + " WHERE state='PENDING' ORDER BY created_at FOR UPDATE SKIP LOCKED LIMIT 10)"
            + " RETURNING *");
  }

  // 생성된 문구를 저장하고 견적을 READY로 바꾸기
  public void complete(UUID id, String caption) {
    jdbc.update(
        "INSERT INTO quote_document(quote_id,caption) VALUES (?,?) ON CONFLICT(quote_id) DO UPDATE"
            + " SET caption=excluded.caption",
        id,
        caption);
    jdbc.update("UPDATE supplier_quote SET state='READY' WHERE id=?", id);
  }

  // 문서 생성에 실패한 견적을 FAILED로 바꾸기
  public void fail(UUID id) {
    jdbc.update("UPDATE supplier_quote SET state='FAILED' WHERE id=?", id);
  }
}
