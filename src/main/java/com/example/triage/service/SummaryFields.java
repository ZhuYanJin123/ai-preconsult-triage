package com.example.triage.service;

/**
 * 结构化摘要字段：主诉 / 现病史 / 持续时间 / 既往史 / 过敏史。
 */
public class SummaryFields {

    private String mainComplaint;
    private String presentIllness;
    private String duration;
    private String pastHistory;
    private String allergyHistory;

    public SummaryFields() {
    }

    public SummaryFields(String mainComplaint, String presentIllness, String duration,
                         String pastHistory, String allergyHistory) {
        this.mainComplaint = mainComplaint;
        this.presentIllness = presentIllness;
        this.duration = duration;
        this.pastHistory = pastHistory;
        this.allergyHistory = allergyHistory;
    }

    public String getMainComplaint() {
        return mainComplaint;
    }

    public void setMainComplaint(String mainComplaint) {
        this.mainComplaint = mainComplaint;
    }

    public String getPresentIllness() {
        return presentIllness;
    }

    public void setPresentIllness(String presentIllness) {
        this.presentIllness = presentIllness;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getPastHistory() {
        return pastHistory;
    }

    public void setPastHistory(String pastHistory) {
        this.pastHistory = pastHistory;
    }

    public String getAllergyHistory() {
        return allergyHistory;
    }

    public void setAllergyHistory(String allergyHistory) {
        this.allergyHistory = allergyHistory;
    }
}
