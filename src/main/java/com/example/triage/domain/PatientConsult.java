package com.example.triage.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "patient_consult")
public class PatientConsult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String patientName;

    private String patientPhone;

    /** 关联的患者账号 ID，患者只能查看自己的记录。 */
    private Long patientUserId;

    /** 患者填写的原始自由文本。 */
    @Column(columnDefinition = "TEXT")
    private String freeText;

    @Column(length = 1000)
    private String mainComplaint;

    @Column(columnDefinition = "TEXT")
    private String presentIllness;

    private String duration;

    @Column(columnDefinition = "TEXT")
    private String pastHistory;

    @Column(columnDefinition = "TEXT")
    private String allergyHistory;

    /** 规则引擎给出的最接近科室，人工分诊时也会保留。 */
    private String candidateDepartment;

    /** 最终建议：科室名，或“人工分诊”。 */
    private String suggestedDepartment;

    /** 规则引擎给出的可解释匹配依据，患者与医生均可查看。 */
    @Column(columnDefinition = "TEXT")
    private String triageExplanation;

    private Double confidence;

    private boolean manualTriage;

    /** TRIAGED：已分诊；CONFIRMED：医生已确认。 */
    private String status = "TRIAGED";

    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
    }

    public Long getPatientUserId() {
        return patientUserId;
    }

    public void setPatientUserId(Long patientUserId) {
        this.patientUserId = patientUserId;
    }

    public String getFreeText() {
        return freeText;
    }

    public void setFreeText(String freeText) {
        this.freeText = freeText;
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

    public String getCandidateDepartment() {
        return candidateDepartment;
    }

    public void setCandidateDepartment(String candidateDepartment) {
        this.candidateDepartment = candidateDepartment;
    }

    public String getSuggestedDepartment() {
        return suggestedDepartment;
    }

    public void setSuggestedDepartment(String suggestedDepartment) {
        this.suggestedDepartment = suggestedDepartment;
    }

    public String getTriageExplanation() {
        return triageExplanation;
    }

    public void setTriageExplanation(String triageExplanation) {
        this.triageExplanation = triageExplanation;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public boolean isManualTriage() {
        return manualTriage;
    }

    public void setManualTriage(boolean manualTriage) {
        this.manualTriage = manualTriage;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
