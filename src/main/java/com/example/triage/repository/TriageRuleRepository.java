package com.example.triage.repository;

import com.example.triage.domain.TriageRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TriageRuleRepository extends JpaRepository<TriageRule, Long> {

    List<TriageRule> findByEnabledTrue();

    List<TriageRule> findAllByOrderByIdAsc();
}
