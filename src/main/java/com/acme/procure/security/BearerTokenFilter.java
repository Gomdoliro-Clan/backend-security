package com.acme.procure.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public class BearerTokenFilter extends OncePerRequestFilter {
  private final TokenService tokens;

  public BearerTokenFilter(TokenService tokens) {
    this.tokens = tokens;
  } // 토큰 확인에 사용할 토큰을 받아서 저장

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain) // 요청정보, http코드, 필터들 모아놓을거 입력받음
      throws ServletException, IOException { // 저 두 예외는 바로 호출한 쪽으로 넘김
    String header = request.getHeader("Authorization"); // 헤더읽기
    if (header != null && header.startsWith("Bearer ") && header.length() < 512) { // 헤더가 존재하고, Bearer로 시작하고, 길이가 512미만이면
      tokens
          .resolve(header.substring(7)) // 토큰중에 Bearer제거
          .ifPresent( // 값이 있다면
              a ->
                  SecurityContextHolder.getContext() // 누가 하는지 조회 사용자데이터
                      .setAuthentication( // 완료됬다 하기
                          new UsernamePasswordAuthenticationToken( // 사용자 로그인했다 말하기
                              a, null, List.of(new SimpleGrantedAuthority("ROLE_" + a.role())))));
    }
    chain.doFilter(request, response);
  }
}
