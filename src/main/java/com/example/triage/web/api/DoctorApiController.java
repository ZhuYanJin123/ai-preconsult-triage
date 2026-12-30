package com.example.triage.web.api;

import com.example.triage.domain.PatientConsult;
import com.example.triage.domain.User;
import com.example.triage.repository.CorrectionLogRepository;
import com.example.triage.repository.PatientConsultRepository;
import com.example.triage.repository.SummaryVersionRepository;
import com.example.triage.repository.UserRepository;
import com.example.triage.service.ConfirmResult;
import com.example.triage.service.ConsultService;
import com.example.triage.service.SummaryFields;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 医生工作台 REST 接口：列表脱敏，详情与确认修正。
 */
@RestController
@RequestMapping("/api/doctor")
public class DoctorApiController {

    private final PatientConsultRepository consultRepository;
    private final SummaryVersionRepository versionRepository;
    private final CorrectionLogRepository correctionLogRepository;
    private final ConsultService consultService;
    private final UserRepository userRepository;

    public DoctorApiController(PatientConsultRepository consultRepository,
                               SummaryVersionRepository versionRepository,
                               CorrectionLogRepository correctionLogRepository,
                               ConsultService consultService,
                               UserRepository userRepository) {
        this.consultRepository = consultRepository;
        this.versionRepository = versionRepository;
        this.correctionLogRepository = correctionLogRepository;
        this.consultService = consultService;
        this.userRepository = userRepository;
    }

    @GetMapping("/consults")
    public List<ApiDtos.ConsultDto> list() {
        return consultRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(ApiDtos.ConsultDto::masked)
                .toList();
    }

    @GetMapping("/consults/{id}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Long id) {
        PatientConsult consult = consultRepository.findById(id).orElseThrow();
        return ResponseEntity.ok(Map.of(
                "consult", ApiDtos.ConsultDto.from(consult),
                "versions", versionRepository.findByConsultIdOrderByVersionAsc(id).stream()
                        .map(ApiDtos.VersionDto::from).toList(),
                "logs", correctionLogRepository.findByConsultIdOrderByIdAsc(id).stream()
                        .map(ApiDtos.CorrectionDto::from).toList()));
    }

    @PostMapping("/consults/{id}/confirm")
    public ResponseEntity<Map<String, Object>> confirm(@PathVariable Long id,
                                                       @RequestBody ApiDtos.ConfirmRequest request,
                                                       Authentication authentication) {
        User doctor = userRepository.findByUsername(authentication.getName()).orElseThrow();
        SummaryFields fields = new SummaryFields(
                request.mainComplaint(), request.presentIllness(), request.duration(),
                request.pastHistory(), request.allergyHistory());
        ConfirmResult result = consultService.confirm(id, fields, doctor.getDisplayName());
        String message = (result.changes() > 0 ? "已确认，并记录 " + result.changes() + " 处修正" : "已确认，未修改")
                + "；重新分诊建议：" + result.suggestedDepartment()
                + (result.manualTriage() ? "（需人工分诊）" : "")
                + "，匹配度 " + Math.round(result.confidence() * 100) + "%";
        return ResponseEntity.ok(Map.of("message", message,
                "suggestedDepartment", result.suggestedDepartment(),
                "manualTriage", result.manualTriage(),
                "confidence", result.confidence()));
    }
}
