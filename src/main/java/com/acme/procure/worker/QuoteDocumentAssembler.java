package com.acme.procure.worker;

import com.acme.procure.common.JsonCodec;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class QuoteDocumentAssembler {
  private final PresentationProfile profiles;
  private final PresentationOptions options;
  private final CaptionRenderer renderer;
  private final JsonCodec json;

  public QuoteDocumentAssembler(
      PresentationProfile profiles,
      PresentationOptions options,
      CaptionRenderer renderer,
      JsonCodec json) {
    this.profiles = profiles;
    this.options = options;
    this.renderer = renderer;
    this.json = json;
  }

  // 견적 하나로 표시 문구를 만들기
  public String assemble(Map<String, Object> quote) {
    // 견적 조직의 기본 설정과 공급사가 보낸 preferences 합치기
    var presentation =
        options.resolve(
            profiles.load((UUID) quote.get("organization_id")),
            json.object(quote.get("preferences").toString()));
    // 템플릿에서 쓸 공급사 이름, 금액, 통화 준비하기
    var variables =
        Map.<String, Object>of(
            "total",
            quote.get("total"),
            "supplier",
            quote.get("supplier_name"),
            "currency",
            presentation.getOrDefault("currency", "KRW"));
    // 최종 설정의 totalCaption 템플릿으로 문구 만들기
    return renderer.render(presentation.get("totalCaption").toString(), variables);
  }
}
