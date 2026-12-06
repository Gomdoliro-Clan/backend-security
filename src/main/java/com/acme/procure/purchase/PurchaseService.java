package com.acme.procure.purchase;

import com.acme.procure.audit.AuditService;
import com.acme.procure.security.Actor;
import com.acme.procure.supplier.SupplierRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseService {
  private final PurchaseRepository repository;
  private final SupplierRepository suppliers;
  private final AuditService audit;

  public PurchaseService(
      PurchaseRepository repository, SupplierRepository suppliers, AuditService audit) {
    this.repository = repository;
    this.suppliers = suppliers;
    this.audit = audit;
  }

  // 현재 사용자가 속한 조직의 구매 건만 조회하기
  public List<Map<String, Object>> list(Actor actor) {
    return repository.list(actor.organizationId());
  }

  // 구매 등록과 감사 기록을 한 트랜잭션에서 처리하기
  @Transactional
  public UUID create(Actor actor, PurchaseRequest req) {
    // 요청자가 속한 조직의 공급업체인지 확인하기
    suppliers.get(actor.organizationId(), req.supplierId());
    UUID id = repository.create(actor.organizationId(), actor.id(), req);
    audit.record(actor, "purchase.submit", id);
    return id;
  }

  // 승인 정책을 확인한 뒤 상태 변경과 감사 기록을 한 트랜잭션에서 처리하기
  @Transactional
  public void approve(Actor actor, UUID id) {
    // 동시에 들어온 승인 요청이 모두 상태 검사를 통과하지 않도록 갱신까지 행 잠금 유지하기
    var row = repository.lock(actor.organizationId(), id);
    PurchasePolicy.approve(actor, (UUID) row.get("created_by"), row.get("status").toString());
    repository.approve(actor.organizationId(), id, actor.id());
    audit.record(actor, "purchase.approve", id);
  }
}
