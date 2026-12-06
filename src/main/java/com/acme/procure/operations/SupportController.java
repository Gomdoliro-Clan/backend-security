package com.acme.procure.operations;

import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
public class SupportController {

  @GetMapping("/bundle")
  @PreAuthorize("hasRole('MANAGER')")
  public Map<String, Object> bundle() {
    return Map.of("service", "procureflow");
  }
}