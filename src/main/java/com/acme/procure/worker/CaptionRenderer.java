package com.acme.procure.worker;

import java.util.Map;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

@Component
public class CaptionRenderer {
  private final SpelExpressionParser expressions = new SpelExpressionParser();

  public String render(String template, Map<String, Object> variables) {
    // StandardEvaluationContext는 자바 클래스 호출까지 허용하는 전체 기능 모드
    StandardEvaluationContext context = new StandardEvaluationContext();
    // supplier, total, currency를 #이름으로 쓸 수 있게 변수로 등록하기
    variables.forEach(context::setVariable);
    return expressions
        .parseExpression(template, new TemplateParserContext())
        .getValue(context, String.class);
  }
}
