package com.acme.procure.common;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
  private final HttpStatus status;

  public ApiException(HttpStatus status, String message) {
    // ApiErrors가 응답을 만들 때 쓸 메시지와 상태 코드 보관하기
    super(message);
    this.status = status;
  }

  /**
   * http상태코드 반환해주기
   * @return http
   */
  public HttpStatus status() {
    return status;
  }

  public static ApiException missing() {
    return new ApiException(HttpStatus.NOT_FOUND, "Resource not found");
  }

  public static ApiException invalid(String message) {
    return new ApiException(HttpStatus.BAD_REQUEST, message);
  }

  public static ApiException forbidden() {
    return new ApiException(HttpStatus.FORBIDDEN, "Operation is not permitted");
  }
}
