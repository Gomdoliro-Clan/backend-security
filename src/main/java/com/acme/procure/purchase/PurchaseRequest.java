package com.acme.procure.purchase;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

// 공급업체 ID, 제목, 부서명, 금액은 필수이며 제목과 부서명은 공백만 입력할 수 없음
// 제목은 최대 160자, 부서명은 최대 60자, 금액은 0.01 이상 1억 이하로 제한하기
public record PurchaseRequest(
    @NotNull UUID supplierId,
    @NotBlank @Size(max = 160) String title,
    @NotBlank @Size(max = 60) String department,
    @NotNull @DecimalMin("0.01") @DecimalMax("100000000") BigDecimal amount) {}
