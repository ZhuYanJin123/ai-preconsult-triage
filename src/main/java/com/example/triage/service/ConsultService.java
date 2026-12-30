package com.example.triage.service;

import com.example.triage.domain.CorrectionLog;
import com.example.triage.domain.PatientConsult;
import com.example.triage.domain.SummaryVersion;
import com.example.triage.repository.CorrectionLogRepository;
import com.example.triage.repository.PatientConsultRepository;
import com.example.triage.repository.SummaryVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 问诊主流程：提交问诊（生成摘要 + 分诊）、医生确认/修正（生成新版本并留痕）。
 */
@Service
public class ConsultService {

    private final PatientConsultRepository consultRepository;
    private final SummaryVersionRepository versionRepository;
    private final CorrectionLogRepository correctionLogRepository;
    private final SummaryService summaryService;
    private final TriageEngine triageEngine;
    private final KnowledgeBaseService knowledgeBaseService;

    public ConsultService(PatientConsultRepository consultRepository,
                          SummaryVersionRepository versionRepository,
                          CorrectionLogRepository correctionLogRepository,
                          SummaryService summaryService,
                          TriageEngine triageEngine,
                          KnowledgeBaseService knowledgeBaseService) {
        this.consultRepository = consultRepository;
        this.versionRepository = versionRepository;
        this.correctionLogRepository = correctionLogRepository;
        this.summaryService = summaryService;
        this.triageEngine = triageEngine;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @Transactional
    public Long submit(String patientName, String patientPhone, String freeText, Long patientUserId) {
        SummaryFields summary = summaryService.extract(freeText);
        TriageResult triage = triageEngine.triage(freeText);

        PatientConsult consult = new PatientConsult();
        consult.setPatientName(patientName);
        consult.setPatientPhone(patientPhone);
        consult.setPatientUserId(patientUserId);
        consult.setFreeText(freeText);
        consult.setMainComplaint(summary.getMainComplaint());
        consult.setPresentIllness(summary.getPresentIllness());
        consult.setDuration(summary.getDuration());
        consult.setPastHistory(summary.getPastHistory());
        consult.setAllergyHistory(summary.getAllergyHistory());
        consult.setCandidateDepartment(triage.getCandidateDepartment());
        consult.setSuggestedDepartment(triage.getSuggestedDepartment());
        consult.setTriageExplanation(triage.getExplanation());
        consult.setConfidence(triage.getConfidence());
        consult.setManualTriage(triage.isManualTriage());
        consult.setStatus("TRIAGED");
        consult.setCreatedAt(LocalDateTime.now());
        consult = consultRepository.save(consult);

        SummaryVersion version = new SummaryVersion();
        version.setConsultId(consult.getId());
        version.setVersion(1);
        version.setMainComplaint(summary.getMainComplaint());
        version.setPresentIllness(summary.getPresentIllness());
        version.setDuration(summary.getDuration());
        version.setPastHistory(summary.getPastHistory());
        version.setAllergyHistory(summary.getAllergyHistory());
        version.setActive(true);
        version.setUpdatedBy(patientName);
        version.setCreatedAt(LocalDateTime.now());
        versionRepository.save(version);

        return consult.getId();
    }

    @Transactional
    public ConfirmResult confirm(Long consultId, SummaryFields incoming, String doctorName) {
        PatientConsult consult = consultRepository.findById(consultId).orElseThrow();
        SummaryVersion latest = versionRepository.findTopByConsultIdOrderByVersionDesc(consultId).orElse(null);
        int nextVersion = (latest == null ? 0 : latest.getVersion()) + 1;

        SummaryFields normalized = new SummaryFields(
                nvl(incoming.getMainComplaint()),
                nvl(incoming.getPresentIllness()),
                nvl(incoming.getDuration()),
                nvl(incoming.getPastHistory()),
                nvl(incoming.getAllergyHistory()));

        int changes = 0;
        changes += diff(consultId, nextVersion, "主诉",
                consult.getMainComplaint(), normalized.getMainComplaint(), doctorName);
        changes += diff(consultId, nextVersion, "现病史",
                consult.getPresentIllness(), normalized.getPresentIllness(), doctorName);
        changes += diff(consultId, nextVersion, "持续时间",
                consult.getDuration(), normalized.getDuration(), doctorName);
        changes += diff(consultId, nextVersion, "既往史",
                consult.getPastHistory(), normalized.getPastHistory(), doctorName);
        changes += diff(consultId, nextVersion, "过敏史",
                consult.getAllergyHistory(), normalized.getAllergyHistory(), doctorName);

        if (changes > 0) {
            if (latest != null) {
                latest.setActive(false);
                versionRepository.save(latest);
            }
            SummaryVersion version = new SummaryVersion();
            version.setConsultId(consultId);
            version.setVersion(nextVersion);
            version.setMainComplaint(normalized.getMainComplaint());
            version.setPresentIllness(normalized.getPresentIllness());
            version.setDuration(normalized.getDuration());
            version.setPastHistory(normalized.getPastHistory());
            version.setAllergyHistory(normalized.getAllergyHistory());
            version.setActive(true);
            version.setUpdatedBy(doctorName);
            version.setCreatedAt(LocalDateTime.now());
            versionRepository.save(version);

            consult.setMainComplaint(normalized.getMainComplaint());
            consult.setPresentIllness(normalized.getPresentIllness());
            consult.setDuration(normalized.getDuration());
            consult.setPastHistory(normalized.getPastHistory());
            consult.setAllergyHistory(normalized.getAllergyHistory());
        }

        consult.setStatus("CONFIRMED");

        // 修正后自动重新分诊：用医生确认后的摘要再次跑规则引擎
        String triageText = normalized.getMainComplaint() + " " + normalized.getPresentIllness();
        TriageResult reTriage = triageEngine.triage(triageText);
        consult.setCandidateDepartment(reTriage.getCandidateDepartment());
        consult.setSuggestedDepartment(reTriage.getSuggestedDepartment());
        consult.setTriageExplanation(reTriage.getExplanation());
        consult.setConfidence(reTriage.getConfidence());
        consult.setManualTriage(reTriage.isManualTriage());
        consultRepository.save(consult);

        // 沉淀知识库，供后续大模型整理时检索增强
        knowledgeBaseService.addIfUseful(
                triageText,
                normalized.getMainComplaint(),
                normalized.getPresentIllness(),
                normalized.getDuration(),
                normalized.getPastHistory(),
                normalized.getAllergyHistory(),
                reTriage.isManualTriage()
                        ? (reTriage.getCandidateDepartment() != null
                            ? reTriage.getCandidateDepartment()
                            : "人工分诊")
                        : reTriage.getSuggestedDepartment());

        return new ConfirmResult(changes, reTriage.getSuggestedDepartment(),
                reTriage.isManualTriage(), reTriage.getConfidence());
    }

    private String nvl(String value) {
        return value == null ? "" : value;
    }

    private int diff(Long consultId, int version, String fieldName,
                     String oldValue, String newValue, String doctorName) {
        String safeNew = newValue == null ? "" : newValue;
        if (Objects.equals(oldValue, safeNew)) {
            return 0;
        }
        CorrectionLog log = new CorrectionLog();
        log.setConsultId(consultId);
        log.setVersion(version);
        log.setFieldName(fieldName);
        log.setOldValue(oldValue);
        log.setNewValue(safeNew);
        log.setCorrectedBy(doctorName);
        log.setCreatedAt(LocalDateTime.now());
        correctionLogRepository.save(log);
        return 1;
    }
}
