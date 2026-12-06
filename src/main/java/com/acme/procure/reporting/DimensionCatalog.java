package com.acme.procure.reporting;

import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class DimensionCatalog {
  // 허용된 department, status만 그대로 쓰고 나머지 값은 department로 바꾸기
  public String forPreview(String key) {
    return Set.of("department", "status").contains(key) ? key : "department";
  }
}
