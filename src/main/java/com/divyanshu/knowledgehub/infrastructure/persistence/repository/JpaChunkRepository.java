package com.divyanshu.knowledgehub.infrastructure.persistence.repository;

import com.divyanshu.knowledgehub.infrastructure.persistence.entity.ChunksEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaChunkRepository extends JpaRepository<ChunksEntity, UUID> {

    List<ChunksEntity> findByDocumentIdOrderByChunkIndex(UUID documentId);

    @Query(value = """
            SELECT id, chunk_text, chunk_index,
                   document_id, workspace_id, title, source_url,
                   type, content_hash, uploaded_reference, status,
                   created_at, updated_at, combined_score
            FROM (
                SELECT c.id, c.chunk_text, c.chunk_index,
                       d.id AS document_id, d.workspace_id, d.title, d.source_url,
                       d.type, d.content_hash, d.uploaded_reference, d.status,
                       d.created_at, d.updated_at,
                       (0.7 * (1 - (c.embedding_vector <=> CAST(:queryVector AS vector))))
                       + (0.3 * ts_rank(to_tsvector('english', c.chunk_text), plainto_tsquery('english', :query))) AS combined_score
                FROM chunks c
                INNER JOIN document d ON c.document_id = d.id
                WHERE d.workspace_id = :workspaceId
                  AND c.embedding_vector IS NOT NULL
            ) ranked
            WHERE combined_score >= :minCombinedScore
            ORDER BY combined_score DESC
            LIMIT :topK
            """, nativeQuery = true)
    List<Object[]> findTopKByWorkspaceId(@Param("queryVector") String queryVector, @Param("query") String query, @Param("workspaceId") UUID workspaceId, @Param("topK") int topK, @Param("minCombinedScore") double minCombinedScore);
}
