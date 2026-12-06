package com.acme.procure.document;

import com.acme.procure.security.Actor;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class DocumentService {
  private final DocumentRepository repository;

  public DocumentService(DocumentRepository repository) {
    this.repository = repository;
  }

  public List<Map<String, Object>> list(Actor actor) {
    return repository.list(actor.organizationId());
  }

  public Map<String, Object> get(Actor actor, long id) {
    return repository.get(actor.organizationId(), id);
  }

  public String preview(Actor actor, long id) {
    var row = repository.rendition(actor.organizationId(), id); // 내 조직 id와 문서 id로 미리보기 조회
    return row.get("title") + "\n\n" + row.get("body"); // 제목과 본문 사이에 빈 줄 하나 넣어서 반환
  }
}
