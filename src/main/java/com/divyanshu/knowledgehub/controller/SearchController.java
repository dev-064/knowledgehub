package com.divyanshu.knowledgehub.controller;

import com.divyanshu.knowledgehub.application.service.SearchService;
import com.divyanshu.knowledgehub.controller.response.search.SearchResponse;
import com.divyanshu.knowledgehub.domain.model.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/search")
public class SearchController {

    private static final Logger log = LoggerFactory.getLogger(SearchController.class);

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public List<SearchResponse> searchDocuments(@RequestParam String query, @RequestParam UUID workspaceId) {
        log.info("Search request received: query='{}' workspaceId={}", query, workspaceId);

        List<Document> relevantDocuments = searchService.search(query, workspaceId);

        List<SearchResponse> response = relevantDocuments.stream()
                .map(doc -> new SearchResponse(
                        doc.getId(),
                        doc.getTitle(),
                        doc.getSourceUrl(),
                        doc.getDocumentType(),
                        doc.getUploadedReference(),
                        doc.getStatus(),
                        doc.getCreatedAt(),
                        doc.getUpdatedAt()
                ))
                .toList();

        log.info("Search completed: query='{}' workspaceId={} results={}", query, workspaceId, response.size());
        return response;
    }
}
