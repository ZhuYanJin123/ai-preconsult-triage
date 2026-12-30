package com.example.triage.service;

/**
 * 分诊结果：候选科室、最终建议、置信度、是否需要人工分诊，以及可解释的匹配依据。
 */
public class TriageResult {

    private String candidateDepartment;
    private String suggestedDepartment;
    private double confidence;
    private boolean manualTriage;
    private String explanation;

    public TriageResult(String candidateDepartment, String suggestedDepartment,
                        double confidence, boolean manualTriage) {
        this(candidateDepartment, suggestedDepartment, confidence, manualTriage, "");
    }

    public TriageResult(String candidateDepartment, String suggestedDepartment,
                        double confidence, boolean manualTriage, String explanation) {
        this.candidateDepartment = candidateDepartment;
        this.suggestedDepartment = suggestedDepartment;
        this.confidence = confidence;
        this.manualTriage = manualTriage;
        this.explanation = explanation == null ? "" : explanation;
    }

    public String getCandidateDepartment() {
        return candidateDepartment;
    }

    public String getSuggestedDepartment() {
        return suggestedDepartment;
    }

    public double getConfidence() {
        return confidence;
    }

    public boolean isManualTriage() {
        return manualTriage;
    }

    public String getExplanation() {
        return explanation;
    }
}
