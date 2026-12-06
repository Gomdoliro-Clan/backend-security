package com.acme.procure.supplier;

import jakarta.validation.constraints.*;

/**
 * 계정설정 규칙
 * @param name 문자로 최대 120자 비면안됨
 * @param contactEmail 문자로 최대 200자 비면 안됨 이메일이여야 함
 * @param category 문자로 최대 80자
 */
public record SupplierRequest(
    @NotBlank @Size(max = 120) String name,
    @Email @NotBlank @Size(max = 200) String contactEmail,
    @NotBlank @Size(max = 80) String category) {}
