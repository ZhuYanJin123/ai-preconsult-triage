package com.example.triage.repository;

import com.example.triage.domain.PatientConsult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientConsultRepository extends JpaRepository<PatientConsult, Long> {

    List<PatientConsult> findAllByOrderByCreatedAtDesc();

    List<PatientConsult> findByPatientUserIdOrderByCreatedAtDesc(Long patientUserId);

    long countByStatus(String status);

    long countByManualTriage(boolean manualTriage);

    List<PatientConsult> findTop5ByOrderByCreatedAtDesc();
}
