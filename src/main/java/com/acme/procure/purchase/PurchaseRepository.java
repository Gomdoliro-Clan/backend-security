package com.acme.procure.purchase;

import com.acme.procure.common.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PurchaseRepository {
  private final JdbcTemplate jdbc;

  public PurchaseRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  // 해당 조직의 구매 건을 공급업체 이름과 함께 최신순으로 최대 100건 조회하기
  public List<Map<String, Object>> list(UUID org) {
    return jdbc.queryForList(
        "SELECT p.*,s.name supplier_name FROM purchase_order p JOIN supplier s ON"
            + " s.id=p.supplier_id WHERE p.organization_id=? ORDER BY p.created_at DESC LIMIT 100",
        org);
  }

  // 조직과 구매 ID가 모두 맞는 행을 잠그고, 없으면 조회 실패로 처리하기
  public Map<String, Object> lock(UUID org, UUID id) {
    return jdbc
        .queryForList(
            "SELECT * FROM purchase_order WHERE organization_id=? AND id=? FOR UPDATE", org, id)
        .stream()
        .findFirst()
        .orElseThrow(ApiException::missing);
  }

  // 새 구매 건을 요청자 정보와 함께 SUBMITTED 상태로 저장하기
  public UUID create(UUID org, UUID actor, PurchaseRequest req) {
    UUID id = UUID.randomUUID();
    jdbc.update(
        "INSERT INTO"
            + " purchase_order(id,organization_id,supplier_id,created_by,title,department,amount,status)"
            + " VALUES (?,?,?,?,?,?,?,'SUBMITTED')",
        id,
        org,
        req.supplierId(),
        actor,
        req.title(),
        req.department(),
        req.amount());
    return id;
  }

  // 해당 조직의 구매 건을 APPROVED로 바꾸고 승인자 ID를 저장하기
  public void approve(UUID org, UUID id, UUID actor) {
    jdbc.update(
        "UPDATE purchase_order SET status='APPROVED',approved_by=? WHERE organization_id=? AND"
            + " id=?",
        actor,
        org,
        id);
  }
}
