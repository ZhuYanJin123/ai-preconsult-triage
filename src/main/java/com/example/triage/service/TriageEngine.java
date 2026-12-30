package com.example.triage.service;

import com.example.triage.config.TriageProperties;
import com.example.triage.domain.Department;
import com.example.triage.domain.TriageRule;
import com.example.triage.repository.DepartmentRepository;
import com.example.triage.repository.TriageRuleRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 症状-科室匹配规则引擎。
 * 每个科室规则带关键词与权重；命中关键词累加得分，覆盖率低于阈值时提示人工分诊。
 * 结果中附带可解释的匹配依据，便于患者与医生理解“为什么建议这个科室”。
 */
@Service
public class TriageEngine {

    private final TriageRuleRepository ruleRepository;
    private final DepartmentRepository departmentRepository;
    private final TriageProperties properties;

    public TriageEngine(TriageRuleRepository ruleRepository,
                        DepartmentRepository departmentRepository,
                        TriageProperties properties) {
        this.ruleRepository = ruleRepository;
        this.departmentRepository = departmentRepository;
        this.properties = properties;
    }

    public TriageResult triage(String text) {
        String content = text == null ? "" : text;
        List<TriageRule> rules = ruleRepository.findByEnabledTrue();
        if (rules.isEmpty()) {
            return new TriageResult(null, "人工分诊", 0.0, true, "暂无可用分诊规则，建议人工分诊");
        }

        Map<String, Double> scoreByDept = new HashMap<>();
        Map<String, Double> possibleByDept = new HashMap<>();
        Map<String, List<String>> matchedByDept = new HashMap<>();

        for (TriageRule rule : rules) {
            String code = rule.getDepartmentCode();
            double score = scoreByDept.getOrDefault(code, 0.0);
            double possible = possibleByDept.getOrDefault(code, 0.0);
            List<String> matched = matchedByDept.computeIfAbsent(code, key -> new ArrayList<>());
            for (String keyword : splitKeywords(rule.getKeywords())) {
                if (keyword.isBlank()) {
                    continue;
                }
                possible += rule.getWeight();
                if (content.contains(keyword)) {
                    score += rule.getWeight();
                    matched.add(keyword);
                }
            }
            scoreByDept.put(code, score);
            possibleByDept.put(code, possible);
        }

        String bestCode = null;
        double bestScore = 0;
        double bestConfidence = 0;
        for (String code : scoreByDept.keySet()) {
            double score = scoreByDept.get(code);
            double possible = possibleByDept.getOrDefault(code, 0.0);
            double confidence = possible > 0 ? score / possible : 0;
            if (score > bestScore || (score == bestScore && confidence > bestConfidence)) {
                bestCode = code;
                bestScore = score;
                bestConfidence = confidence;
            }
        }

        if (bestCode == null || bestScore == 0) {
            return new TriageResult(null, "人工分诊", 0.0, true, "未命中任何科室关键词，建议人工分诊");
        }

        String departmentName = departmentRepository.findByCode(bestCode)
                .map(Department::getName)
                .orElse(bestCode);
        double confidence = Math.round(bestConfidence * 100) / 100.0;
        boolean manual = confidence < properties.getConfidenceThreshold();
        String suggested = manual ? "人工分诊" : departmentName;
        String explanation = buildExplanation(scoreByDept, possibleByDept, matchedByDept, manual, confidence);
        return new TriageResult(departmentName, suggested, confidence, manual, explanation);
    }

    private String buildExplanation(Map<String, Double> scoreByDept,
                                    Map<String, Double> possibleByDept,
                                    Map<String, List<String>> matchedByDept,
                                    boolean manual,
                                    double bestConfidence) {
        List<String> lines = new ArrayList<>();
        scoreByDept.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(entry -> {
                    String code = entry.getKey();
                    double possible = possibleByDept.getOrDefault(code, 0.0);
                    double confidence = possible > 0 ? entry.getValue() / possible : 0;
                    String name = departmentRepository.findByCode(code)
                            .map(Department::getName)
                            .orElse(code);
                    List<String> keywords = matchedByDept.getOrDefault(code, List.of());
                    lines.add(name + "：命中[" + String.join("、", keywords) + "]，覆盖率 "
                            + formatPercent(confidence));
                });

        if (lines.isEmpty()) {
            return "未命中任何科室关键词，建议人工分诊";
        }
        String explanation = String.join("；", lines);
        if (manual) {
            explanation += "。最接近科室匹配度 " + formatPercent(bestConfidence)
                    + "，低于阈值 " + formatPercent(properties.getConfidenceThreshold()) + "，建议人工分诊";
        }
        return explanation;
    }

    private String formatPercent(double value) {
        return Math.round(value * 100) + "%";
    }

    private List<String> splitKeywords(String keywords) {
        return List.of(keywords.split("[,，、;；\\s]+"));
    }
}
