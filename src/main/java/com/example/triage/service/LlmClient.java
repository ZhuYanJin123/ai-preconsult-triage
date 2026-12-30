package com.example.triage.service;

import com.example.triage.config.TriageProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 可选的大模型接入：调用 OpenAI 兼容的 /chat/completions 接口，
 * 把自由文本整理成结构化摘要。未开启、无密钥或调用失败时返回 null，
 * 由 SummaryService 回退到规则提取，保证不联网也能完整演示。
 */
@Service
public class LlmClient {

    private static final Logger log = LoggerFactory.getLogger(LlmClient.class);

    private static final String SYSTEM_PROMPT =
            "你是一名医院预问诊助理，只做信息整理，不做诊断。"
            + "请把患者的自由描述整理为以下 JSON 字段："
            + "mainComplaint（主诉）、presentIllness（现病史）、duration（持续时间）、"
            + "pastHistory（既往史）、allergyHistory（过敏史）。"
            + "没有提到的字段填“未提及”。只输出 JSON，不要输出其他内容。";

    private final TriageProperties properties;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public LlmClient(TriageProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        int timeoutSeconds = Math.max(5, properties.getLlm().getTimeoutSeconds());
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        requestFactory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));
        this.restClient = RestClient.builder()
                .baseUrl(properties.getLlm().getBaseUrl())
                .requestFactory(requestFactory)
                .build();
    }

    public SummaryFields extract(String freeText, String context) {
        TriageProperties.Llm llm = properties.getLlm();
        if (!llm.isEnabled() || llm.getApiKey() == null || llm.getApiKey().isBlank()) {
            return null;
        }
        try {
            String userContent = "患者描述：\n" + freeText;
            if (context != null && !context.isBlank()) {
                userContent = "参考已确认的历史案例：\n" + context + "\n\n" + userContent;
            }
            Map<String, Object> body = new HashMap<>();
            body.put("model", llm.getModel());
            body.put("temperature", 0.1);
            body.put("messages", List.of(
                    Map.of("role", "system", "content", SYSTEM_PROMPT),
                    Map.of("role", "user", "content", userContent)
            ));

            Map<?, ?> response = restClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + llm.getApiKey())
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            String content = extractContent(response);
            return content == null ? null : parse(content);
        } catch (Exception e) {
            log.warn("大模型调用失败，回退到规则提取：{}", e.getMessage());
            return null;
        }
    }

    private String extractContent(Map<?, ?> response) {
        try {
            List<?> choices = (List<?>) response.get("choices");
            Map<?, ?> first = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) first.get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            return null;
        }
    }

    private SummaryFields parse(String content) {
        try {
            String json = extractJson(content);
            if (json == null || json.isBlank()) {
                return null;
            }
            JsonNode node = objectMapper.readTree(json);
            SummaryFields fields = new SummaryFields();
            fields.setMainComplaint(text(node, "mainComplaint"));
            fields.setPresentIllness(text(node, "presentIllness"));
            fields.setDuration(text(node, "duration"));
            fields.setPastHistory(text(node, "pastHistory"));
            fields.setAllergyHistory(text(node, "allergyHistory"));
            return fields;
        } catch (Exception e) {
            log.warn("大模型返回内容解析失败：{}", e.getMessage());
            return null;
        }
    }

    private String extractJson(String content) {
        if (content == null) {
            return null;
        }
        String text = content.trim();
        // 去掉代码块围栏，再截取最外层 JSON 对象，兼容模型偶尔在 JSON 前后附加说明文字的情况
        text = text.replaceFirst("(?s)^```[a-zA-Z]*\\s*", "").replaceFirst("(?s)\\s*```$", "").trim();
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    private String text(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull() ? node.get(field).asText() : null;
    }
}
