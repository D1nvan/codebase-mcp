package com.metadata.codebase.service;

import com.metadata.codebase.etl.ResourceReader;
import com.metadata.codebase.etl.ResourceTransformer;
import com.metadata.codebase.etl.ResourceWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.elasticsearch.ElasticsearchVectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RagService {

    private final ResourceReader resourceReader;
    private final ResourceTransformer resourceTransformer;
    private final ResourceWriter resourceWriter;
    private final ElasticsearchVectorStore elasticsearchVectorStore;
    private final ChatClient chatClient;

    private final static String SYSTEM_PROMPT = """
            You are a helpful assistant.
            Your goal is to answer user questions based on all information provided to you, `DO NOT FABRICATED ANY THINGS`.
            If no extra information was given to you, just return you don't know.
            """;

    public RagService(ResourceReader resourceReader, ResourceTransformer resourceTransformer, ResourceWriter resourceWriter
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

    public void add(List<String> list) {
        List<Document> documents = list.stream()
                .map(doc -> new Document(doc.trim()))
                .collect(Collectors.toList());
        resourceWriter.accept(documents);
    }

    public List<Document> retrieve(String query){
        VectorStoreDocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(elasticsearchVectorStore)
                .similarityThreshold(0.4)
                .topK(5)
                .build();
        List<Document> documents = retriever.retrieve(new Query(query));

        return documents;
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

        return chatClient.prompt(SYSTEM_PROMPT)
                .user(query)
                .advisors(retrievalAugmentationAdvisor)
                .call().content();
    }
}
