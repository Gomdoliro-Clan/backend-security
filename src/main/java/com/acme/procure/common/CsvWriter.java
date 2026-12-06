package com.acme.procure.common;

import java.util.List;
import java.util.Map;

public final class CsvWriter {
  private CsvWriter() {}

  public static String write(List<String> columns, List<Map<String, Object>> rows) {
    // 열 이름을 쉼표로 이어서 CSV 첫 줄 만들기
    StringBuilder out = new StringBuilder(String.join(",", columns)).append("\r\n");
    for (Map<String, Object> row : rows) {
      out.append(
              columns.stream() // 밑에서 쓸려고 하는거
                  .map(c -> cell(row.get(c))) // c에 해당하는 row에서 꺼내고 cell로 변환
                  .collect(java.util.stream.Collectors.joining(","))) // cell을 쉼표로 이어 한 줄로 만들기
          .append("\r\n"); // 행 끝에 줄바꿈 추가
    }
    return out.toString();
  }

  private static String cell(Object value) {
    // 값 안의 큰따옴표는 두 번 써서 셀 끝의 큰따옴표와 구분하기
    return "\"'" + String.valueOf(value == null ? "" : value).replace("\"", "\"\"") + "\"";
  }  // 인젝션 문제 발생가능 사용자가 수식을 적을 수 있는 큰 문제가 발생가능함
}
