package com.acme.procure.supplier;

import com.acme.procure.common.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SupplierRepository {
  private final JdbcTemplate jdbc;

  public SupplierRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  /**
   * 내 조직의 공급자 조회
   * @param org 조직ID
   * @return 공급자
   */
  public List<Map<String, Object>> list(UUID org) {
    return jdbc.queryForList(
        "SELECT id,name,contact_email,category,status FROM supplier WHERE organization_id=? ORDER"
            + " BY name LIMIT 200",
        org);
  }

  /**
   * 조직 id가 org면서 공급자ID가 id인 청구서 조회
   * @param org 조직id
   * @param id 공급자 id
   * @return 공급자 하나
   */
  public Map<String, Object> get(UUID org, UUID id) {
    return jdbc
        .queryForList(
            "SELECT id,name,contact_email,category,status FROM supplier WHERE organization_id=? AND"
                + " id=?",
            org,
            id)
        .stream()
        .findFirst()
        .orElseThrow(ApiException::missing);
  }

  /**
   * 내 조직에 공급자 등록
   * @param org 로그인한 사용자의 조직 ID
   * @param req 입력한 공급자 이름, 연락 이메일, 분류
   * @return 새로 등록한 공급자 ID
   */
  public UUID create(UUID org, SupplierRequest req) {
    UUID id = UUID.randomUUID();
    jdbc.update(
        "INSERT INTO supplier(id,organization_id,name,contact_email,category,status) VALUES"
            + " (?,?,?,?,?,'ACTIVE')",
        id,
        org,
        req.name(),
        req.contactEmail(),
        req.category());
    return id;
  }
}
