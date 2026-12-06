package com.acme.procure.identity;

import jakarta.validation.constraints.*;

// 로그인 전에 이메일 형식과 두 입력값의 공백 여부, 길이 확인하기
public record LoginRequest(
    @Email @NotBlank @Size(max = 200) String email, @NotBlank @Size(max = 100) String password) {}
