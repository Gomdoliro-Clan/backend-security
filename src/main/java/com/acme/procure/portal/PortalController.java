package com.acme.procure.portal;

import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;

// 로그인 없이 누구나 쓰는 공개 견적 API
@RestController
@RequestMapping("/api/portal")
public class PortalController {
  private final PortalService service;

  public PortalController(PortalService service) {
    this.service = service;
  }

  // 마감되지 않은 공개 입찰 목록 조회하기
  @GetMapping("/rfqs")
  public List<Map<String, Object>> rfqs() {
    return service.list();
  }

  // 입찰 공개 코드로 견적을 접수하고 접수증 ID 돌려주기
  @PostMapping("/rfqs/{code}/quotes")
  public Map<String, UUID> submit(@PathVariable String code, @Valid @RequestBody QuoteRequest req) {
    return Map.of("receipt", service.submit(code, req));
  }

  // 접수증 ID를 아는 사람만 처리 상태와 생성된 문구 조회하기
  @GetMapping("/receipts/{id}")
  public Map<String, Object> receipt(@PathVariable UUID id) {
    return service.receipt(id);
  }
}
