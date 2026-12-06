package com.acme.procure.portal;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Map;

// 공급사 이름, 이메일, 금액, preferences는 필수이며 금액은 0.01 이상 1억 이하로 제한하기
// preferences는 최대 8개, 키는 40자, 값은 500자까지만 받고 어떤 키인지는 검사하지 않음
public record QuoteRequest(
    @NotBlank @Size(max = 120) String supplierName,
    @NotBlank @Email @Size(max = 200) String contactEmail,
    @NotNull @DecimalMin("0.01") @DecimalMax("100000000") BigDecimal total,
    @NotNull @Size(max = 8)
        Map<@NotBlank @Size(max = 40) String, @NotNull @Size(max = 500) String> preferences) {}
