package com.acme.procure.worker;

import com.acme.procure.common.ApiException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class CaptionRenderer {

  // 기존에 사용하는 세가지 표시자만 허용
  private static final Pattern PLACEHOLDER =
          Pattern.compile("#\\{#(supplier|total|currency)\\}");

  public String render(String template, Map<String, Object> variables) {
    if (template == null) {
      throw ApiException.invalid("Missing caption template");
    }

    // 표현식 문법은 거부함
    String remaining = PLACEHOLDER.matcher(template).replaceAll("");
    if (remaining.contains("#{")) {
      throw ApiException.invalid("Unsupported caption template");
    }

    Matcher matcher = PLACEHOLDER.matcher(template);
    StringBuffer result = new StringBuffer();

    while (matcher.find()) {
      String key = matcher.group(1);

      if (!variables.containsKey(key)) {
        throw ApiException.invalid("Missing caption variable");
      }

      // 삽입한 값을 다시 해석하지 않고 문자열로 한 번만 삽입
      String value = String.valueOf(variables.get(key));
      matcher.appendReplacement(result, Matcher.quoteReplacement(value));
    }

    matcher.appendTail(result);
    return result.toString();
  }
}