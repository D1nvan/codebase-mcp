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
        elasticsearchVectorStore.add(documents);
    }

}
