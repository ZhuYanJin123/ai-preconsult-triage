package com.example.triage.web.api;

import com.example.triage.domain.CorrectionLog;
import com.example.triage.domain.Department;
import com.example.triage.domain.KnowledgeEntry;
import com.example.triage.domain.PatientConsult;
import com.example.triage.domain.SummaryVersion;
import com.example.triage.domain.TriageRule;
import com.example.triage.domain.User;
import com.example.triage.service.MaskingService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * REST 接口对外使用的数据传输对象，避免直接把 JPA 实体和密码哈希返回给前端。
 */
public final class ApiDtos {

    private ApiDtos() {
    }

    public record LoginRequest(String username, String password) {
    }

    public record RegisterRequest(String username, String displayName, String phone, String password) {
    }

    public record AuthResponse(String token, UserDto user) {
    }

    public record UserDto(Long id, String username, String displayName, String phone, String role,
                          boolean enabled, LocalDateTime createdAt) {
        public static UserDto from(User user) {
            return new UserDto(user.getId(), user.getUsername(), user.getDisplayName(), user.getPhone(),
                    user.getRole(), user.isEnabled(), user.getCreatedAt());
        }
    }

    public record ConsultDto(Long id, Long patientUserId, String patientName, String patientPhone,
                             String freeText, String mainComplaint, String presentIllness, String duration,
                             String pastHistory, String allergyHistory, String candidateDepartment,
                             String suggestedDepartment, Double confidence, boolean manualTriage,
                             String status, String triageExplanation, LocalDateTime createdAt) {
        public static ConsultDto from(PatientConsult c) {
            return new ConsultDto(c.getId(), c.getPatientUserId(), c.getPatientName(), c.getPatientPhone(),
                    c.getFreeText(), c.getMainComplaint(), c.getPresentIllness(), c.getDuration(),
                    c.getPastHistory(), c.getAllergyHistory(), c.getCandidateDepartment(),
                    c.getSuggestedDepartment(), c.getConfidence(), c.isManualTriage(), c.getStatus(),
                    c.getTriageExplanation(), c.getCreatedAt());
        }

        public static ConsultDto masked(PatientConsult c) {
            return new ConsultDto(c.getId(), c.getPatientUserId(),
                    MaskingService.maskName(c.getPatientName()),
                    MaskingService.maskPhone(c.getPatientPhone()),
                    null, c.getMainComplaint(), c.getPresentIllness(), c.getDuration(),
                    c.getPastHistory(), c.getAllergyHistory(), c.getCandidateDepartment(),
                    c.getSuggestedDepartment(), c.getConfidence(), c.isManualTriage(), c.getStatus(),
                    c.getTriageExplanation(), c.getCreatedAt());
        }
    }

    public record VersionDto(Long id, Long consultId, Integer version, String mainComplaint,
                             String presentIllness, String duration, String pastHistory,
                             String allergyHistory, boolean active, String updatedBy, LocalDateTime createdAt) {
        public static VersionDto from(SummaryVersion v) {
            return new VersionDto(v.getId(), v.getConsultId(), v.getVersion(), v.getMainComplaint(),
                    v.getPresentIllness(), v.getDuration(), v.getPastHistory(), v.getAllergyHistory(),
                    v.isActive(), v.getUpdatedBy(), v.getCreatedAt());
        }
    }

    public record CorrectionDto(Long id, Long consultId, Integer version, String fieldName,
                                String oldValue, String newValue, String correctedBy, LocalDateTime createdAt) {
        public static CorrectionDto from(CorrectionLog log) {
            return new CorrectionDto(log.getId(), log.getConsultId(), log.getVersion(), log.getFieldName(),
                    log.getOldValue(), log.getNewValue(), log.getCorrectedBy(), log.getCreatedAt());
        }
    }

    public record RuleDto(Long id, String departmentCode, String keywords, Integer weight, boolean enabled) {
        public static RuleDto from(TriageRule rule) {
            return new RuleDto(rule.getId(), rule.getDepartmentCode(), rule.getKeywords(),
                    rule.getWeight(), rule.isEnabled());
        }
    }

    public record DepartmentDto(Long id, String code, String name, boolean enabled) {
        public static DepartmentDto from(Department department) {
            return new DepartmentDto(department.getId(), department.getCode(), department.getName(),
                    department.isEnabled());
        }
    }

    public record KnowledgeDto(Long id, String symptomText, String mainComplaint, String presentIllness,
                               String duration, String pastHistory, String allergyHistory,
                               String department, String source, LocalDateTime createdAt) {
        public static KnowledgeDto from(KnowledgeEntry entry) {
            return new KnowledgeDto(entry.getId(), entry.getSymptomText(), entry.getMainComplaint(),
                    entry.getPresentIllness(), entry.getDuration(), entry.getPastHistory(),
                    entry.getAllergyHistory(), entry.getDepartment(), entry.getSource(), entry.getCreatedAt());
        }
    }

    public record ConsultRequest(String freeText) {
    }

    public record ConfirmRequest(String mainComplaint, String presentIllness, String duration,
                                 String pastHistory, String allergyHistory) {
    }

    public record RuleRequest(Long id, String departmentCode, String keywords, Integer weight, boolean enabled) {
    }

    public record UserRequest(String username, String displayName, String role, String password) {
    }

    public record DashboardDto(long total, long pending, long confirmed, long manual,
                               Map<String, Long> deptDist, List<ConsultDto> recent) {
    }
}
