package com.acme.procure.security;

import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;

public record Actor(UUID id, UUID organizationId, String email, String role) {
  public static Actor current() { // 현재 로그인한 유저 정보를 가져옴
    return (Actor) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
  }

  public boolean manager() {
    return "MANAGER".equals(role); // 직급이 메니저인지 확인
  }
}
