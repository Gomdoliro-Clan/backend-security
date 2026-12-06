package com.acme.procure.reporting;

import com.acme.procure.security.Actor;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// ANALYST와 MANAGER만 보고서 기능을 사용할 수 있음
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('ANALYST','MANAGER')")
public class ReportController {
  private final ReportRepository repository;
  private final DimensionCatalog dimensions;
  private final AggregateQuery query;
  private final ReportExportService exports;

  public ReportController(
      ReportRepository repository,
      DimensionCatalog dimensions,
      AggregateQuery query,
      ReportExportService exports) {
    this.repository = repository;
    this.dimensions = dimensions;
    this.query = query;
    this.exports = exports;
  }

  // 현재 사용자 조직의 보고서 정의 목록 조회하기
  @GetMapping
  public List<Map<String, Object>> list() {
    return repository.list(Actor.current().organizationId());
  }

  // 요청 본문 검증 후 현재 사용자를 작성자로 보고서 정의 저장하기
  @PostMapping
  public Map<String, UUID> create(@Valid @RequestBody ReportRequest req) {
    Actor a = Actor.current();
    return Map.of("id", repository.save(a.organizationId(), a.id(), req));
  }

  // 내 조직의 보고서 정의를 찾고, 허용 목록을 거친 dimension으로 집계 미리보기
  @GetMapping("/{id}/preview")
  public List<Map<String, Object>> preview(@PathVariable UUID id) {
    Actor a = Actor.current();
    var row = repository.get(a.organizationId(), id);
    return query.execute(a.organizationId(), dimensions.forPreview(repository.dimension(row)));
  }

  // 보고서 집계 결과를 CSV 문자열로 내려주기
  @GetMapping(value = "/{id}/export.csv", produces = "text/csv")
  public String export(@PathVariable UUID id) {
    return exports.export(Actor.current(), id);
  }
}
