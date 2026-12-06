package com.acme.procure.worker;

import java.util.Map;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.stereotype.Component;

@Component
public class CaptionRenderer {
  private final SpelExpressionParser expressions = new SpelExpressionParser();

  public String render(String template, Map<String, Object> variables) {
    // SimpleEvaluationContext는 변수 읽기만 허용하고 T, new, 메서드 호출은 막는다
    SimpleEvaluationContext context = SimpleEvaluationContext.forReadOnlyDataBinding().build();
    // supplier, total, currency를 #이름으로 쓸 수 있게 변수로 등록하기
    variables.forEach(context::setVariable);
    return expressions
        .parseExpression(template, new TemplateParserContext())
        .getValue(context, String.class);
  }
}
