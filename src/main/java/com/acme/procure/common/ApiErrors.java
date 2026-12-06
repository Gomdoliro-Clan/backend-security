package com.acme.procure.common;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiErrors {
  private static final Logger LOG = LoggerFactory.getLogger(ApiErrors.class);

  @ExceptionHandler(ApiException.class) // ApiException 예외가 발생했다면
  ResponseEntity<?> api(ApiException e) { // http 상태코드 보냄
    return ResponseEntity.status(e.status()).body(Map.of("error", e.getMessage())); // 상태 바디에 error메세지 보냄
  }

  @ExceptionHandler({
    MethodArgumentNotValidException.class,
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class
  }) // 저 예외들이 발생했다면
  ResponseEntity<?> validation(Exception e) {
    return ResponseEntity.badRequest().body(Map.of("error", "Invalid request")); // BedRequest응답 반환
  }

  @ExceptionHandler(AccessDeniedException.class) // 권한이 없을때 발생하는 예외라면
  ResponseEntity<?> access(Exception e) {
    return ResponseEntity.status(403).body(Map.of("error", "Operation is not permitted")); // 권한없다고 반환
  }

  @ExceptionHandler(Exception.class) // 저 위에것들에 속하지 않으면
  ResponseEntity<?> unexpected(Exception e) {
    // 로그에는 예외 이름만 남기고 응답에는 내부 오류 내용 숨기기
    LOG.warn("Request failed: {}", e.getClass().getSimpleName());
    return ResponseEntity.internalServerError()
        .body(Map.of("error", "Request could not be completed"));
  }
}
