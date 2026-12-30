package com.example.triage.web.api;

import com.example.triage.config.TriageProperties;
import com.example.triage.domain.TriageRule;
import com.example.triage.repository.DepartmentRepository;
import com.example.triage.repository.TriageRuleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * 分诊规则配置 REST 接口（仅管理员）。
 */
@RestController
@RequestMapping("/api/rules")
public class RuleApiController {

    private final TriageRuleRepository ruleRepository;
    private final DepartmentRepository departmentRepository;
    private final TriageProperties properties;

    public RuleApiController(TriageRuleRepository ruleRepository,
                             DepartmentRepository departmentRepository,
                             TriageProperties properties) {
        this.ruleRepository = ruleRepository;
        this.departmentRepository = departmentRepository;
        this.properties = properties;
    }

    @GetMapping
    public Map<String, Object> list() {
        return Map.of(
                "rules", ruleRepository.findAllByOrderByIdAsc().stream().map(ApiDtos.RuleDto::from).toList(),
                "departments", departmentRepository.findAllByOrderByNameAsc().stream()
                        .map(ApiDtos.DepartmentDto::from).toList(),
                "threshold", properties.getConfidenceThreshold());
    }

    @PostMapping
    public ResponseEntity<ApiDtos.RuleDto> save(@RequestBody ApiDtos.RuleRequest request) {
        TriageRule rule = new TriageRule();
        apply(rule, request);
        return ResponseEntity.ok(ApiDtos.RuleDto.from(ruleRepository.save(rule)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiDtos.RuleDto> update(@PathVariable Long id,
                                                  @RequestBody ApiDtos.RuleRequest request) {
        TriageRule rule = ruleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        apply(rule, request);
        return ResponseEntity.ok(ApiDtos.RuleDto.from(ruleRepository.save(rule)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ruleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private void apply(TriageRule rule, ApiDtos.RuleRequest request) {
        if (request.departmentCode() == null || request.departmentCode().isBlank()
                || request.keywords() == null || request.keywords().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "科室和关键词不能为空");
        }
        rule.setDepartmentCode(request.departmentCode());
        rule.setKeywords(request.keywords());
        rule.setWeight(request.weight() == null || request.weight() < 1 ? 1 : request.weight());
        rule.setEnabled(request.enabled());
    }
}
