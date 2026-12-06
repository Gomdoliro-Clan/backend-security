package com.acme.procure.worker;

import com.acme.procure.portal.QuoteRepository;
import java.util.UUID;
import org.slf4j.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class QuoteDocumentWorker {
  private static final Logger LOG = LoggerFactory.getLogger(QuoteDocumentWorker.class);
  private final QuoteRepository quotes;
  private final QuoteDocumentAssembler assembler;

  public QuoteDocumentWorker(QuoteRepository quotes, QuoteDocumentAssembler assembler) {
    this.quotes = quotes;
    this.assembler = assembler;
  }

  // 2000ms 간격으로 대기 중인 견적을 가져와 문서 만들기
  @Scheduled(fixedDelayString = "${lab.worker-delay-ms}")
  public void run() {
    for (var quote : quotes.claim()) {
      UUID id = (UUID) quote.get("id");
      try {
        // 문구를 저장하고 READY로 바꾸기
        quotes.complete(id, assembler.assemble(quote));
      } catch (Exception e) {
        // 실패하면 FAILED로 바꾸고 예외 이름만 로그에 남기기
        quotes.fail(id);
        LOG.warn("Quote document failed for {}: {}", id, e.getClass().getSimpleName());
      }
    }
  }
}
