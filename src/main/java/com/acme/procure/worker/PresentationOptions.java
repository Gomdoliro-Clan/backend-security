package com.acme.procure.worker;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class PresentationOptions {

  public Map<String, Object> resolve(
          Map<String, Object> defaults,
          Map<String, Object> preferences) {

    // 서버에 저장된 조직별 표시 설정을 복사
    Map<String, Object> resolved = new LinkedHashMap<>(defaults);

    // 공개 입력에서는 문자열 타입의 locale만 반영
    // 내부 템플릿(totalCaption)과 통화(currency)는 변경x
    Object locale = preferences.get("locale");
    if (locale instanceof String) {
      resolved.put("locale", locale);
    }

    // 다른 코드에서 직접 변경하지 못하게 함
    return Collections.unmodifiableMap(resolved);
  }
}