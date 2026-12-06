package com.acme.procure.purchase;

import com.acme.procure.security.Actor;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
  private final PurchaseService service;

  public PurchaseController(PurchaseService service) {
    this.service = service;
  }

  // 현재 사용자 기준으로 구매 목록 조회하기
  @GetMapping
  public List<Map<String, Object>> list() {
    return service.list(Actor.current());
  }

  // BUYER와 MANAGER만 등록 가능하며, 서비스 호출 전에 요청 본문 검증하기
  @PostMapping
  @PreAuthorize("hasAnyRole('BUYER','MANAGER')")
  public Map<String, UUID> create(@Valid @RequestBody PurchaseRequest request) {
    return Map.of("id", service.create(Actor.current(), request));
  }

  // MANAGER만 경로에 지정된 구매 건의 승인을 요청할 수 있음
  @PostMapping("/{id}/approve")
  @PreAuthorize("hasRole('MANAGER')")
  public Map<String, String> approve(@PathVariable UUID id) {
    service.approve(Actor.current(), id);
    return Map.of("status", "APPROVED");
  }
}
