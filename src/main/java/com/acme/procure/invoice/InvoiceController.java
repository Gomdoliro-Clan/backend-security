package com.acme.procure.invoice;

import com.acme.procure.audit.AuditService;
import com.acme.procure.security.Actor;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices") // 청구서 api 경로
public class InvoiceController {
  private final InvoiceRepository repository; // 청구서 저장
  private final AuditService audit; // 청구서 기록 저장

  public InvoiceController(InvoiceRepository repository, AuditService audit) { // 생성자
    this.repository = repository; // 청구서 생성
    this.audit = audit; // 감독기록 남김
  }

  /**
   * 청구서를 쓴 조직을 준다
   * @return 청구서를 쓴 조직의 데이터들
   */
  @GetMapping
  public List<Map<String, Object>> list() {
    return repository.list(Actor.current().organizationId());
  } // 청구서를 쓴 조직을 반환

  /**
   * 청구서 하나 조회
   * @param id 청구서 ID
   * @return 조건이 맞는 청구서 조회
   */
  @GetMapping("/{id}")
  public Map<String, Object> get(@PathVariable UUID id) { // id를 경로변수로 만듬
    return repository.get(Actor.current().organizationId(), id); // 청구서를 하나 조회
  }

  @PostMapping("/{id}/reconcile")
  @PreAuthorize("hasRole('MANAGER')") // MANAGER인지 검사
  @Transactional // 실패하면 롤백
  public Map<String, String> reconcile(@PathVariable UUID id) { // 청구서정보 바꾸는 함수
    Actor a = Actor.current(); // 현재 로그인한 사용자 정보 꺼내기
    repository.reconcile(a.organizationId(), id); // 업데이트
    audit.record(a, "invoice.reconcile", id); // 사용자, 한행동, 청구서 id를 감독기록에 남김
    return Map.of("status", "RECONCILED"); // 상태를 reconciled로 바꿨다고 반환
  }
}
