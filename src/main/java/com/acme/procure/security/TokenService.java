package com.acme.procure.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service // 서비스 컴포턴트
public class TokenService {
  private final JdbcTemplate jdbc;
  private final SecureRandom random = new SecureRandom();

  public TokenService(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public String issue(UUID userId) {
    byte[] bytes = new byte[32]; // 32byte짜리 배열 만듬
    random.nextBytes(bytes); // 배열에 random값넣기
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes); // 무작위 값을 문자열로 바꿈
    jdbc.update(
        "INSERT INTO access_token(token_hash,user_id,expires_at) VALUES (?,?,now()+interval '8"
            + " hours')",
        hash(token),
        userId); // userid가 8시간 뒤에 만료되는 토큰을 발급
    return token;
  }

  public Optional<Actor> resolve(String token) {
    return jdbc
        .query(
            "SELECT u.id,u.organization_id,u.email,u.role FROM access_token t JOIN app_user u ON"
                + " u.id=t.user_id WHERE t.token_hash=? AND t.expires_at>now() AND u.active", // 토큰이 유요하고 활성 사용자라면
            (rs, n) ->
                new Actor(
                    rs.getObject(1, UUID.class), // 사용자 아이디
                    rs.getObject(2, UUID.class), // 조직 id
                    rs.getString(3), // 이메일
                    rs.getString(4)), // 역할
            hash(token))
        .stream()
        .findFirst();
  }

  /**
   * 토큰 못쓰게 바꿈
   * @param token
   */
  public void revoke(String token) {
    jdbc.update("DELETE FROM access_token WHERE token_hash=?", hash(token));
  }

  private String hash(String value) {
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8))); // utf-8로 바꾸고 SHA-256해시 계산
    } catch (Exception e) {
      throw new IllegalStateException(e);
    }
  }
}
