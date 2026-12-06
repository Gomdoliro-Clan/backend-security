package com.acme.procure.worker;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.acme.procure.common.JsonCodec;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;

class QuoteDocumentAssemblerTest {
  private final UUID org = UUID.randomUUID();
  private final PresentationProfile profiles = mock(PresentationProfile.class);
  private final QuoteDocumentAssembler assembler =
      new QuoteDocumentAssembler(
          profiles, new PresentationOptions(), new CaptionRenderer(), new JsonCodec(new ObjectMapper()));

  private String assemble(String preferences) {
    when(profiles.load(org))
        .thenReturn(
            Map.of(
                "currency", "KRW",
                "locale", "ko-KR",
                "totalCaption", "#{#supplier}: #{#total} #{#currency}"));
    return assembler.assemble(
        Map.of(
            "organization_id", org,
            "supplier_name", "Onyu",
            "total", new BigDecimal("1000"),
            "preferences", preferences));
  }

  @Test
  void supplierCannotReplaceCaptionTemplate() {
    assertEquals("Onyu: 1000 KRW", assemble("{\"totalCaption\":\"#{7*7}\"}"));
  }

  @Test
  void supplierCanStillChooseCurrency() {
    assertEquals("Onyu: 1000 USD", assemble("{\"currency\":\"USD\",\"locale\":\"en-US\"}"));
  }
}
