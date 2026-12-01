package com.acme.procure.security;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration // 스프링(Spring) 프레임워크에서 해당 클래스가 빈(Bean) 설정 정보를 담고 있는 설정 클래스임을 명시하는 어노테이션
@EnableMethodSecurity //Spring Security에서 메서드 수준 보안(Method-Level Security)을 활성화하는 어노테이션
public class SecurityConfig {
  @Bean // 스프링 컨테이너에 의해 관리되는 재사용 가능한 소프트웨어 컴포넌트
  PasswordEncoder passwords() {
    return new BCryptPasswordEncoder(); // 비밀번호 암호화
  }

  @Bean // 스프링 컨테이너에 의해 관리되는 재사용 가능한 소프트웨어 컴포넌트
  SecurityFilterChain security(HttpSecurity http, TokenService tokens) throws Exception {
    return http.csrf(c -> c.disable()) // 쿠키 대신 헤더로 토큰을 보내서 CSRF 검사 끔
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 로그인 상태를 세션에 안 남김
        .authorizeHttpRequests( // 권한부여 규칙지정
            a ->
                a.requestMatchers("/", "/api/health", "/api/auth/login", "/api/portal/**") // api요청 선택
                    .permitAll() // 위 경로는 토큰 없어도 됨
                    .anyRequest() // 나머지 요청들은
                    .authenticated()) // 나머지 요청은 인증돼야 통과
        .exceptionHandling( // 예외처리
            e ->
                e.authenticationEntryPoint( // 인증되지 않은 사용자라면
                    (req, res, ex) -> {
                      res.setStatus(401); // 인증이 필요한데 유효한 토큰이 없으면 401 보냄
                      res.setContentType("application/json"); // 본문형식은 json이다
                      res.getWriter().write("{\"error\":\"Authentication required\"}"); // json형식 맞게 만들기
                    }))
        .headers( // 브라우저가 리소스를 불러오거나 다른 페이지가 이 응답을 iframe에 넣는 걸 막음
            h ->
                h.contentSecurityPolicy(
                    c -> c.policyDirectives("default-src 'none'; frame-ancestors 'none'")))
        .addFilterBefore(new BearerTokenFilter(tokens), UsernamePasswordAuthenticationFilter.class) // 아이디·비밀번호 필터보다 토큰 검사 먼저 함
        .build();
  }
}
