package com.acme.procure.common;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CsvWriterTest {
  private String row(Object value) {
    return CsvWriter.write(List.of("name"), List.of(Map.of("name", value))).split("\r\n")[1];
  }

  @Test
  void formulaCellIsWrittenAsText() {
    assertEquals("\"'=1+1\"", row("=1+1"));
    assertEquals("\"'@SUM(A1)\"", row("@SUM(A1)"));
  }

  @Test
  void quoteInsideCellIsEscaped() {
    assertEquals("\"'a\"\",=1+1\"", row("a\",=1+1"));
  }
}
