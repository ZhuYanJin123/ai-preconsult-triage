package com.example.triage.web.api;

import com.example.triage.domain.PatientConsult;
import com.example.triage.repository.PatientConsultRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理员数据看板 REST 接口。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminApiController {

    private final PatientConsultRepository consultRepository;

    public AdminApiController(PatientConsultRepository consultRepository) {
        this.consultRepository = consultRepository;
    }

    @GetMapping("/dashboard")
    public ApiDtos.DashboardDto dashboard() {
        List<PatientConsult> all = consultRepository.findAll();
        Map<String, Long> deptDist = all.stream()
                .collect(Collectors.groupingBy(c -> c.getSuggestedDepartment() == null
                                ? "未分配" : c.getSuggestedDepartment(),
                        LinkedHashMap::new, Collectors.counting()));
        List<ApiDtos.ConsultDto> recent = consultRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(ApiDtos.ConsultDto::masked)
                .toList();
        return new ApiDtos.DashboardDto(
                all.size(),
                consultRepository.countByStatus("TRIAGED"),
                consultRepository.countByStatus("CONFIRMED"),
                consultRepository.countByManualTriage(true),
                deptDist,
                recent);
    }
}
