package com.acme.procure.invoice;

import com.acme.procure.common.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class InvoiceRepository {
  private final JdbcTemplate jdbc;

  public InvoiceRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  /**
   * 내 조직의 목록 조사
   * @param org 조직 id
   * @return 내 조직의 청구서 목록 100개까지 조회
   */
  public List<Map<String, Object>> list(UUID org) {
    return jdbc.queryForList(
        "SELECT id,number,department,total,status,issued_on FROM invoice WHERE organization_id=?" // 조직 id가 org인 invoice테이블 조사
            + " ORDER BY issued_on DESC LIMIT 100", // 청구서 최근순으로 최대 100개까지
        org);
  }

  public Map<String, Object> get(UUID org, UUID id) {
    return jdbc
        .queryForList(
            "SELECT id,number,department,total,status,issued_on,memo FROM invoice WHERE"
                + " organization_id=? AND id=?", // 조직 id가 org면서 청구서ID가 id인 청구서 조회
            org,
            id)
        .stream() // 뒤에거 쓸려고 하는거
        .findFirst() // 조건에 맞는것들중 첫번째거 조사 (근데 원래 1개 아니면 0개 아님?)
        .orElseThrow(ApiException::missing); // 없으면 missing예외 던짐
  }

  /**
   * 청구서의 상태를 업데이트 한다
   * @param org 조직id
   * @param id 청구서 id
   */
  public void reconcile(UUID org, UUID id) {
    if (jdbc.update( // 청구서 업데이트
            "UPDATE invoice SET status='RECONCILED' WHERE organization_id=? AND id=? AND"
                + " status='ISSUED'", // 상태가 issued인걸 c 업데이트
            org,
            id)
        != 1) throw ApiException.invalid("Invoice is not available for reconciliation"); // 안되면 예외 던지기
  }
}
