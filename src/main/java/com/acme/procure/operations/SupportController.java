package com.acme.procure.operations;

import java.util.*;
import javax.sql.DataSource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
public class SupportController {
  private final DataSource source;

  public SupportController(DataSource source) {
    this.source = source;
  }

  @GetMapping("/bundle")
  @PreAuthorize("hasRole('MANAGER')") // 메니저만 이용 가능
  public Map<String, Object> bundle() throws Exception {
    try (var connection = source.getConnection()) { // 예외가 발생해도 close코드 실행
      var metadata = connection.getMetaData(); // 설정정보 가져옴
      return Map.of(
          "service", "procureflow", // 서비스 이름은 procureflow로 고정후 반환
          "javaVersion", System.getProperty("java.version"), // 자바버전 가져
//          "workingDirectory", System.getProperty("user.dir"), // 디렉터리 구조 가져옴
//          "databaseUrl", metadata.getURL(), // 데이터베이스 url가져옴
          "databaseVersion", metadata.getDatabaseProductVersion(), // 데이터베이스 서버의 제품 버전을 가져옴
          "driver", metadata.getDriverVersion()); // JDBC 드라이버의 버전 정보를
    } //저것들 반환
  }
}
