package com.example.triage.repository;

import com.example.triage.domain.CorrectionLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CorrectionLogRepository extends JpaRepository<CorrectionLog, Long> {

    List<CorrectionLog> findByConsultIdOrderByIdAsc(Long consultId);
}
