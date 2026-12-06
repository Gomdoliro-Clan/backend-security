package com.acme.procure.worker;

import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class PresentationOptions {
  // 조직 기본 설정 위에 견적의 preferences를 덮어써서 최종 표시 설정 만들기
  public Map<String, Object> resolve(
      Map<String, Object> defaults, Map<String, Object> preferences) {
    Map<String, Object> resolved = new LinkedHashMap<>(defaults);
    // 공급사는 locale, currency만 바꿀 수 있고 totalCaption 같은 나머지 설정은 조직 값 그대로 쓰기
    preferences.forEach((k, v) -> { if (Set.of("locale", "currency").contains(k)) resolved.put(k, v); });
    return Collections.unmodifiableMap(resolved);
  }
}
