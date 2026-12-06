package com.acme.procure.document;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.acme.procure.common.ApiException;
import com.acme.procure.security.Actor;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class DocumentPreviewTest {
  private final UUID org = UUID.randomUUID();
  private final Actor reader = new Actor(UUID.randomUUID(), org, "reader@example.test", "READER");
  private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
  private final DocumentService service = new DocumentService(new DocumentRepository(jdbc));

  @Test
  void previewIsScopedToActorOrganization() {
    when(jdbc.queryForList(
            argThat((String s) -> s.contains("organization_id=?") && s.contains("id=?")),
            eq(org),
            eq(7L)))
        .thenReturn(List.of(Map.of("title", "Policy", "body", "Text")));

    assertEquals("Policy\n\nText", service.preview(reader, 7L));
  }

  @Test
  void otherOrganizationDocumentIsNotFound() {
    when(jdbc.queryForList(anyString(), eq(org), eq(8L))).thenReturn(List.of());

    assertThrows(ApiException.class, () -> service.preview(reader, 8L));
  }
}
