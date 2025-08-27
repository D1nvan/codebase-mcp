package com.metadata.codebase.etl;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class EtlPipelineService {

    private final ResourceReader resourceReader;
    private final ResourceTransformer resourceTransformer;
    private final ResourceWriter resourceWriter;
    private final ElasticsearchVectorStore elasticsearchVectorStore;
    private final ChatClient chatClient;

    private final String systemPrompt = """
            You are a helpful assistant.
            Your goal is to answer user questions based on all information provided to you, `DO NOT FABRICATED ANY THINGS`.
            """;

    public EtlPipelineService(ResourceReader resourceReader, ResourceTransformer resourceTransformer, ResourceWriter resourceWriter
            , ElasticsearchVectorStore elasticsearchVectorStore, ChatClient.Builder builder) {
        this.resourceReader = resourceReader;
        this.resourceTransformer = resourceTransformer;
        this.resourceWriter = resourceWriter;
        this.elasticsearchVectorStore = elasticsearchVectorStore;
        this.chatClient = builder.build();
    }

    public void save(Resource resource) {
        resourceWriter.accept(resourceTransformer.apply(resourceReader.read(resource)));
    }

    public String search(String query){
        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(elasticsearchVectorStore)
                        .similarityThreshold(0.4)
                        .topK(2)
                        .build())
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(true)
                        .build())
                .build();

        return chatClient.prompt(systemPrompt)
                .user(query)
                .advisors(retrievalAugmentationAdvisor)
                .call().content();
    }
}
