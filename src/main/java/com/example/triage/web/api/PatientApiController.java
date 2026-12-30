package com.example.triage.web.api;

import com.example.triage.domain.PatientConsult;
import com.example.triage.domain.User;
import com.example.triage.repository.PatientConsultRepository;
import com.example.triage.repository.SummaryVersionRepository;
import com.example.triage.repository.UserRepository;
import com.example.triage.service.ConsultService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 患者门户 REST 接口：查看自己的问诊、发起预问诊。
 */
@RestController
@RequestMapping("/api/patient")
public class PatientApiController {

    private final ConsultService consultService;
    private final PatientConsultRepository consultRepository;
    private final SummaryVersionRepository versionRepository;
    private final UserRepository userRepository;

    public PatientApiController(ConsultService consultService,
                                PatientConsultRepository consultRepository,
                                SummaryVersionRepository versionRepository,
                                UserRepository userRepository) {
        this.consultService = consultService;
        this.consultRepository = consultRepository;
        this.versionRepository = versionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/consults")
    public List<ApiDtos.ConsultDto> myConsults(Authentication authentication) {
        User user = currentUser(authentication);
        return consultRepository.findByPatientUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(ApiDtos.ConsultDto::from)
                .toList();
    }

    @PostMapping("/consults")
    public ResponseEntity<ApiDtos.ConsultDto> submit(@RequestBody ApiDtos.ConsultRequest request,
                                                     Authentication authentication) {
        String freeText = request.freeText() == null ? "" : request.freeText().trim();
        if (freeText.length() < 5 || freeText.length() > 2000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "症状描述请控制在 5-2000 字之间");
        }
        User user = currentUser(authentication);
        Long id = consultService.submit(user.getDisplayName(), user.getPhone(), freeText, user.getId());
        PatientConsult consult = consultRepository.findById(id).orElseThrow();
        return ResponseEntity.ok(ApiDtos.ConsultDto.from(consult));
    }

    @GetMapping("/consults/{id}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Long id, Authentication authentication) {
        PatientConsult consult = consultRepository.findById(id).orElseThrow();
        User user = currentUser(authentication);
        if (!"ADMIN".equals(user.getRole()) && !Objects.equals(consult.getPatientUserId(), user.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(Map.of(
                "consult", ApiDtos.ConsultDto.from(consult),
                "versions", versionRepository.findByConsultIdOrderByVersionAsc(id).stream()
                        .map(ApiDtos.VersionDto::from).toList()));
    }

    private User currentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName()).orElseThrow();
    }
}
