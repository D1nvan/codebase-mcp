package com.metadata.codebase.etl;

import com.alibaba.cloud.ai.transformer.splitter.SentenceSplitter;
import org.springframework.ai.document.Document;
import org.springframework.ai.document.DocumentTransformer;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResourceTransformer implements DocumentTransformer {

    @Override
    public List<Document> apply(List<Document> documents) {
//        TextSplitter textSplitter = TokenTextSplitter.builder()
//                .withChunkSize(700)
//                .withMinChunkSizeChars(200)
//                .withMinChunkLengthToEmbed(5)
//                .withMaxNumChunks(100)
//                .withKeepSeparator(true)
//                .build();
        SentenceSplitter sentenceSplitter = new SentenceSplitter(700);
        return sentenceSplitter.apply(documents);
    }

}
