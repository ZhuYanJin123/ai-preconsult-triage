package com.example.triage.service;

import com.example.triage.domain.KnowledgeEntry;
import com.example.triage.repository.KnowledgeEntryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 轻量 RAG 检索：不依赖向量数据库，使用字符二元组（2-gram）重合度做相似度检索。
 * 医生确认后的问诊会沉淀为知识库条目，供大模型整理时作为少样本上下文。
 */
@Service
public class KnowledgeBaseService {

    private static final double DEDUPE_THRESHOLD = 0.78;

    private final KnowledgeEntryRepository repository;

    public KnowledgeBaseService(KnowledgeEntryRepository repository) {
        this.repository = repository;
    }

    public List<KnowledgeEntry> retrieve(String query, int topK) {
        List<KnowledgeEntry> entries = repository.findAll();
        if (entries.isEmpty()) {
            return List.of();
        }
        return entries.stream()
                .sorted(Comparator.comparingDouble(
                        (KnowledgeEntry e) -> similarity(query, e.getSymptomText())).reversed())
                .limit(topK)
                .toList();
    }

    public void addIfUseful(String symptomText, String mainComplaint, String presentIllness,
                            String duration, String pastHistory, String allergyHistory,
                            String department) {
        double best = repository.findAll().stream()
                .mapToDouble(e -> similarity(symptomText, e.getSymptomText()))
                .max()
                .orElse(0.0);
        if (best > DEDUPE_THRESHOLD) {
            return;
        }
        KnowledgeEntry entry = new KnowledgeEntry();
        entry.setSymptomText(symptomText);
        entry.setMainComplaint(mainComplaint);
        entry.setPresentIllness(presentIllness);
        entry.setDuration(duration);
        entry.setPastHistory(pastHistory);
        entry.setAllergyHistory(allergyHistory);
        entry.setDepartment(department);
        entry.setSource("医生确认");
        entry.setCreatedAt(LocalDateTime.now());
        repository.save(entry);
    }

    public double similarity(String a, String b) {
        Set<String> sa = shingles(a);
        Set<String> sb = shingles(b);
        if (sa.isEmpty() || sb.isEmpty()) {
            return 0;
        }
        Set<String> intersection = new HashSet<>(sa);
        intersection.retainAll(sb);
        return intersection.size() / Math.sqrt((double) sa.size() * sb.size());
    }

    private Set<String> shingles(String text) {
        String cleaned = text == null ? "" : text.replaceAll("\\s+", "");
        Set<String> result = new HashSet<>();
        for (int i = 0; i + 1 < cleaned.length(); i++) {
            result.add(cleaned.substring(i, i + 2));
        }
        return result;
    }
}
