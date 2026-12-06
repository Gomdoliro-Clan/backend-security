package com.acme.procure.purchase;

import com.acme.procure.common.ApiException;
import com.acme.procure.security.Actor;
import java.util.UUID;

public final class PurchasePolicy {
  private PurchasePolicy() {}

  public static void approve(Actor actor, UUID creator, String status) {
    // 요청자 본인이 아닌 MANAGER만 승인할 수 있음
    if (!actor.manager() || actor.id().equals(creator)) throw ApiException.forbidden();
    // 제출 상태인 구매 건만 승인할 수 있음
    if (!"SUBMITTED".equals(status))
      throw ApiException.invalid("Only submitted purchases may be approved");
  }
}
