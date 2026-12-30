package com.example.triage.repository;

import com.example.triage.domain.SummaryVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SummaryVersionRepository extends JpaRepository<SummaryVersion, Long> {

    Optional<SummaryVersion> findTopByConsultIdOrderByVersionDesc(Long consultId);

    List<SummaryVersion> findByConsultIdOrderByVersionAsc(Long consultId);
}
