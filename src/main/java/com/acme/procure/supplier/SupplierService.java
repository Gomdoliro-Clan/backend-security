package com.acme.procure.supplier;

import com.acme.procure.audit.AuditService;
import com.acme.procure.common.CsvWriter;
import com.acme.procure.security.Actor;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {
  private final SupplierRepository repository;
  private final AuditService audit;

  public SupplierService(SupplierRepository repository, AuditService audit) {
    this.repository = repository;
    this.audit = audit;
  }

  public List<Map<String, Object>> list(Actor actor) {
    return repository.list(actor.organizationId()); // 로그인한 사용자의 조직 ID로 내 조직의 공급능만 조회
  } // 이걸 왜씀?

  public Map<String, Object> get(Actor actor, UUID id) {
    return repository.get(actor.organizationId(), id);
  }

  /**
   * 내 조직에 공급자를 등록하고 누가 등록했는지 감사 기록에 남김
   * @param actor 로그인한 사용자
   * @param request 등록할 공급자 정보
   * @return 새로 등록한 공급자 ID
   */
  @Transactional
  public UUID create(Actor actor, SupplierRequest request) {
    UUID id = repository.create(actor.organizationId(), request); // db에 하나 생성
    audit.record(actor, "supplier.create", id); // 기록남기기
    return id; // id반음
  }

  public String export(Actor actor) {
    return CsvWriter.write(
        List.of("id", "name", "contact_email", "category", "status"), list(actor)); // csv파일로 만들기 listof순으로 actor안ㅇ 있는걸
  }
}
