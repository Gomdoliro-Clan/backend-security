package com.acme.procure.operations;

import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
public class HealthController {
  @GetMapping("/")
  public Map<String, String> index() {
    return Map.of("service", "ProcureFlow", "api", "/api/health", "documentation", "docs/API.md");
  } // 서비스 이름이랑 상태 확인 주소

  @GetMapping("/api/health")
  public Map<String, String> health() {
    return Map.of("status", "UP");
  } // 서버가 응답하는지만 확인
}
