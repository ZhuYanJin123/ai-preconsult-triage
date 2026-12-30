package com.example.triage.repository;

import com.example.triage.domain.KnowledgeEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeEntryRepository extends JpaRepository<KnowledgeEntry, Long> {

    List<KnowledgeEntry> findAllByOrderByCreatedAtDesc();
}
