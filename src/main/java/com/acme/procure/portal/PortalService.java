package com.acme.procure.portal;

import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class PortalService {
  private final RfqRepository rfqs;
  private final QuoteRepository quotes;

  public PortalService(RfqRepository rfqs, QuoteRepository quotes) {
    this.rfqs = rfqs;
    this.quotes = quotes;
  }

  // 공개 입찰 목록 그대로 넘기기
  public List<Map<String, Object>> list() {
    return rfqs.publicList();
  }

  // 열려 있는 입찰인지 먼저 확인한 뒤 견적 저장하기
  public UUID submit(String code, QuoteRequest req) {
    return quotes.submit(rfqs.open(code), req);
  }

  // 접수증 ID로 견적 처리 상태 조회하기
  public Map<String, Object> receipt(UUID id) {
    return quotes.receipt(id);
  }
}
