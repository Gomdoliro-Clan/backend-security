package com.acme.procure.document;

import com.acme.procure.security.Actor;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController // REST 엔드포인트를 처리하는 컨트롤러
@RequestMapping("/api/documents") // 문서 api경로
public class DocumentController {
  private final DocumentService service;

  public DocumentController(DocumentService service) {
    this.service = service;
  } // service생성

  @GetMapping
  public List<Map<String, Object>> list() {
    return service.list(Actor.current());
  }

  @GetMapping("/{id}")
  public Map<String, Object> get(@PathVariable long id) {
    return service.get(Actor.current(), id); // 로그인한 사용자 정보랑 문서 id를 같이 넘김
  }

  @GetMapping(value = "/{id}/preview", produces = "text/plain")
  public String preview(@PathVariable long id) {
    return service.preview(Actor.current(), id); // 상세 조회처럼 로그인한 사용자 정보랑 문서 id를 같이 넘김
  }
}
