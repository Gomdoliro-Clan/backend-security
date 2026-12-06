package com.acme.procure.reporting;

import jakarta.validation.constraints.*;

// 보고서 이름과 dimension은 필수이며 공백만 입력할 수 없음
// 이름은 최대 100자, dimension은 최대 1500자로 제한하기
public record ReportRequest(
    @NotBlank @Size(max = 100) String name, @NotBlank @Size(max = 1500) String dimension) {}
