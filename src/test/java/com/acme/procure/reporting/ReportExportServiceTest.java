package com.acme.procure.reporting;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.acme.procure.common.ApiException;
import com.acme.procure.security.Actor;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class ReportExportServiceTest {
  private final UUID org = UUID.randomUUID();
  private final UUID reportId = UUID.randomUUID();
  private final Actor analyst = new Actor(UUID.randomUUID(), org, "analyst@example.test", "ANALYST");
  private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
  private final ReportRepository definitions = mock(ReportRepository.class);
  private final ReportExportService exports =
      new ReportExportService(definitions, new AggregateQuery(jdbc));

  private void storedDimension(String dimension) {
    Map<String, Object> row = Map.of("options", "{}");
    when(definitions.get(org, reportId)).thenReturn(row);
    when(definitions.dimension(row)).thenReturn(dimension);
  }

  @Test
  void storedSqlDimensionIsRejectedBeforeQuery() {
    storedDimension("(SELECT string_agg(email, ',') FROM app_user)");

    assertThrows(ApiException.class, () -> exports.export(analyst, reportId));
    verifyNoInteractions(jdbc);
  }

  @Test
  void allowedDimensionIsExported() {
    storedDimension("department");
    when(jdbc.queryForList(argThat((String s) -> s.startsWith("SELECT department AS label")), eq(org)))
        .thenReturn(List.of(Map.of("label", "Engineering", "amount", 1000)));

    String csv = exports.export(analyst, reportId);

    assertTrue(csv.startsWith("label,amount\r\n"));
    assertTrue(csv.contains("Engineering"));
  }
}
