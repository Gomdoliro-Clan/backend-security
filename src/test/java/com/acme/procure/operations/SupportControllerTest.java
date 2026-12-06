package com.acme.procure.operations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;

class SupportControllerTest {
  @Test
  void bundleDoesNotExposeDatabaseUrlOrWorkingDirectory() throws Exception {
    DataSource source = mock(DataSource.class);
    Connection connection = mock(Connection.class);
    DatabaseMetaData metadata = mock(DatabaseMetaData.class);
    when(source.getConnection()).thenReturn(connection);
    when(connection.getMetaData()).thenReturn(metadata);
    when(metadata.getURL()).thenReturn("jdbc:postgresql://db:5432/procureflow");
    when(metadata.getDatabaseProductVersion()).thenReturn("17.0");
    when(metadata.getDriverVersion()).thenReturn("42.7");

    var bundle = new SupportController(source).bundle();

    assertFalse(bundle.containsKey("databaseUrl"));
    assertFalse(bundle.containsKey("workingDirectory"));
    assertFalse(bundle.containsValue("jdbc:postgresql://db:5432/procureflow"));
    assertEquals("17.0", bundle.get("databaseVersion"));
  }
}
