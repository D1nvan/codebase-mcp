package com.metadata.codebase.etl;

import lombok.AllArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentWriter;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class ResourceWriter implements DocumentWriter {

    private final ElasticsearchVectorStore elasticsearchVectorStore;

    @Override
    public void accept(List<Document> documents) {
        int batchSize = 25;
        for (int i = 0; i < documents.size(); i += batchSize) {
            int end = Math.min(i + batchSize, documents.size());
            List<Document> batch = documents.subList(i, end);
            elasticsearchVectorStore.add(batch);
        }

    }

}
