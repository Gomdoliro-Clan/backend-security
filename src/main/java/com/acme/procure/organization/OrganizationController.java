package com.acme.procure.organization;

import com.acme.procure.security.Actor;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organization")
public class OrganizationController {
  private final JdbcTemplate jdbc;

  public OrganizationController(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  } // 데이터베이스 작업가능하게 함

  @GetMapping
  public Map<String, Object> current() {
    return jdbc.queryForMap(
        "SELECT id,name,currency FROM organization WHERE id=?", Actor.current().organizationId());
  } // 내 조직의 id의 조직을 가저옴

  @GetMapping("/members")
  public List<Map<String, Object>> members() {
    return jdbc.queryForList(
        "SELECT id,email,display_name,role FROM app_user WHERE organization_id=? AND active ORDER"
            + " BY display_name",
        Actor.current().organizationId());
  } // 조직의 유저들을 가져온다
}
