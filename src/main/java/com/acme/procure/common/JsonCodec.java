package com.acme.procure.common;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class JsonCodec {
  private final ObjectMapper mapper;

  public JsonCodec(ObjectMapper mapper) {
    this.mapper = mapper;
  }

  public String write(Object value) { // 자바 값을 JSON 문자열로 바꿈
    try {
      return mapper.writeValueAsString(value);
    } catch (Exception e) {
      throw new IllegalArgumentException("Cannot encode record", e);
    }
  }

  public Map<String, Object> object(String value) { // JSON 객체를 Map으로 읽음. 허용된 키인지는 여기서 확인 안 함
    try {
      return mapper.readValue(value, new TypeReference<Map<String, Object>>() {});
    } catch (Exception e) {
      throw new IllegalArgumentException("Cannot decode record", e);
    }
  }
}
