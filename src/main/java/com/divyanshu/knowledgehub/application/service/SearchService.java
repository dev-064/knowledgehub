package com.divyanshu.knowledgehub.application.service;

import com.divyanshu.knowledgehub.application.exception.EmbeddingException;
import com.divyanshu.knowledgehub.application.port.out.DataRepository;
import com.divyanshu.knowledgehub.application.port.out.EmbeddingProvider;
import com.divyanshu.knowledgehub.domain.exception.InvalidDataException;
import com.divyanshu.knowledgehub.domain.model.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SearchService {

    private static final Logger log = LoggerFactory.getLogger(SearchService.class);

    private final DataRepository dataRepository;
    private final EmbeddingProvider embeddingProvider;

    public SearchService(DataRepository dataRepository, EmbeddingProvider embeddingProvider) {
        this.dataRepository = dataRepository;
        this.embeddingProvider = embeddingProvider;
    }

    public List<Document> search(String query, UUID workspaceId) {
        if (query == null || query.isBlank()) {
            throw new InvalidDataException("Search query must not be blank");
        }

        log.debug("Generating embeddings for search query: workspaceId={}", workspaceId);

        List<float[]> queryEmbeddingsArray;
        try {
            queryEmbeddingsArray = embeddingProvider.generateEmbeddings(List.of(query));
        } catch (Exception e) {
            log.error("Embedding provider failed for search query: workspaceId={}", workspaceId, e);
            throw new EmbeddingException("Failed to generate embeddings for search query", e);
        }

        if (queryEmbeddingsArray == null || queryEmbeddingsArray.isEmpty()) {
            log.error("Embedding provider returned no embeddings for search query: workspaceId={}", workspaceId);
            throw new EmbeddingException("Embedding provider returned no embeddings for the search query");
        }

        float[] queryEmbeddings = queryEmbeddingsArray.getFirst();

        log.debug("Querying repository for relevant documents: workspaceId={}", workspaceId);
        List<Document> relevantDocuments = dataRepository.findRelevantDocuments(queryEmbeddings, query, workspaceId);

        log.debug("Found {} relevant documents: workspaceId={}", relevantDocuments.size(), workspaceId);
        return relevantDocuments;
    }
}
