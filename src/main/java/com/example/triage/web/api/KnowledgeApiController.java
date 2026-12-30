package com.example.triage.web.api;

import com.example.triage.domain.KnowledgeEntry;
import com.example.triage.repository.KnowledgeEntryRepository;
import com.example.triage.service.KnowledgeBaseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 知识库 REST 接口（医生/管理员）。
 */
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeApiController {

    private final KnowledgeEntryRepository repository;
    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeApiController(KnowledgeEntryRepository repository,
                                  KnowledgeBaseService knowledgeBaseService) {
        this.repository = repository;
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @GetMapping
    public List<ApiDtos.KnowledgeDto> list(@RequestParam(required = false) String q) {
        List<KnowledgeEntry> entries = (q != null && !q.isBlank())
                ? knowledgeBaseService.retrieve(q, 10)
                : repository.findAllByOrderByCreatedAtDesc();
        return entries.stream().map(ApiDtos.KnowledgeDto::from).toList();
    }
}
