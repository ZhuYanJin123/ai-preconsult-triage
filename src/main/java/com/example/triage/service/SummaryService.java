package com.example.triage.service;

import com.example.triage.domain.KnowledgeEntry;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 结构化摘要服务：优先尝试大模型，失败或未开启时回退到规则提取。
 */
@Service
public class SummaryService {

    private static final Pattern DURATION = Pattern.compile("(\\d+)\\s*(天|日|周|个?月|年|小时|分钟)");

    private static final String[] HISTORY_HINTS = {
            "既往", "病史", "高血压", "糖尿病", "冠心病", "手术", "哮喘", "乙肝", "慢性", "史"
    };

    private final LlmClient llmClient;
    private final KnowledgeBaseService knowledgeBaseService;

    public SummaryService(LlmClient llmClient, KnowledgeBaseService knowledgeBaseService) {
        this.llmClient = llmClient;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    public SummaryFields extract(String freeText) {
        SummaryFields fields = llmClient.extract(freeText, buildContext(freeText));
        if (fields == null) {
            fields = ruleExtract(freeText);
        }
        fillDefaults(fields, freeText);
        return fields;
    }

    private String buildContext(String freeText) {
        List<KnowledgeEntry> entries = knowledgeBaseService.retrieve(freeText, 3);
        if (entries.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (KnowledgeEntry entry : entries) {
            sb.append("- 症状：").append(entry.getSymptomText()).append("\n")
                    .append("  主诉：").append(entry.getMainComplaint())
                    .append("；现病史：").append(entry.getPresentIllness())
                    .append("；持续时间：").append(entry.getDuration())
                    .append("；既往史：").append(entry.getPastHistory())
                    .append("；过敏史：").append(entry.getAllergyHistory())
                    .append("\n");
        }
        return sb.toString();
    }

    private SummaryFields ruleExtract(String freeText) {
        String text = freeText == null ? "" : freeText.trim();
        SummaryFields fields = new SummaryFields();
        fields.setPresentIllness(text);
        fields.setMainComplaint(firstSentence(text));

        Matcher matcher = DURATION.matcher(text);
        fields.setDuration(matcher.find() ? matcher.group(0) : "未提及");

        List<String> clauses = splitClauses(text);
        fields.setPastHistory(findMatchingClauses(clauses, HISTORY_HINTS));
        fields.setAllergyHistory(findAllergyClauses(clauses));
        return fields;
    }

    private void fillDefaults(SummaryFields fields, String freeText) {
        String text = freeText == null ? "" : freeText.trim();
        if (blank(fields.getMainComplaint())) {
            fields.setMainComplaint(firstSentence(text));
        }
        if (blank(fields.getPresentIllness())) {
            fields.setPresentIllness(text);
        }
        if (blank(fields.getDuration())) {
            fields.setDuration("未提及");
        }
        if (blank(fields.getPastHistory())) {
            fields.setPastHistory("未提及");
        }
        if (blank(fields.getAllergyHistory())) {
            fields.setAllergyHistory("未提及");
        }
    }

    private String firstSentence(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String[] parts = text.split("[。！？!?；;\n]");
        String first = parts[0].trim();
        return first.isEmpty() ? text : first;
    }

    private List<String> splitClauses(String text) {
        List<String> result = new ArrayList<>();
        for (String part : text.split("[，,、；;。！？!?\n]")) {
            String s = part.trim();
            if (!s.isEmpty()) {
                result.add(s);
            }
        }
        return result;
    }

    private String findMatchingClauses(List<String> clauses, String[] hints) {
        StringBuilder sb = new StringBuilder();
        for (String clause : clauses) {
            for (String hint : hints) {
                if (clause.contains(hint)) {
                    if (sb.length() > 0) {
                        sb.append("；");
                    }
                    sb.append(clause);
                    break;
                }
            }
        }
        return sb.length() == 0 ? "未提及" : sb.toString();
    }

    private String findAllergyClauses(List<String> clauses) {
        StringBuilder sb = new StringBuilder();
        for (String clause : clauses) {
            if (clause.contains("过敏") && !clause.contains("史")) {
                if (sb.length() > 0) {
                    sb.append("；");
                }
                sb.append(clause);
            }
        }
        return sb.length() == 0 ? "未提及" : sb.toString();
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
