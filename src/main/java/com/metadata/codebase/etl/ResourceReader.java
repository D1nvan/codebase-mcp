package com.metadata.codebase.etl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.jsoup.JsoupDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.util.Assert;

import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ResourceReader{

    public List<Document> read(Resource resource) {
        // 获取文件名，根据文件后缀来决定使用哪个DocumentReader
        try {
            String filename = resource.getFilename();
            Assert.hasText(filename, "Filename cannot be empty");
            
            String extension = getFileExtension(filename).toLowerCase();

            switch (extension) {
                case "pdf" -> {
                    log.info("Reading PDF document: {}", filename);
                    return new PagePdfDocumentReader(resource).get();
                }
                case "md" -> {
                    log.info("Reading Markdown document with custom splitter: {}", filename);
                    String content = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                    return Arrays.stream(content.split("---"))
                            .map(segment -> new Document(segment.trim()))
                            .collect(Collectors.toList());
                }
                case "txt" -> {
                    log.info("Reading Txt document: {}", filename);
                    return new TextReader(resource).get();
                }
                case "html" -> {
                    log.info("Reading Html document: {}", filename);
                    return new JsoupDocumentReader(resource).get();
                }
                case "doc", "docx", "ppt", "pptx", "xls", "xlsx" -> {
                    log.info("Reading document with Tika: {}", filename);
                    return new TikaDocumentReader(resource).get();
                }
                default -> {
                    log.warn("Unsupported file extension: {}, using Tika as fallback", extension);
                    TikaDocumentReader fallbackReader = new TikaDocumentReader(resource);
                    return fallbackReader.get();
                }
            }
        } catch (Exception e) {
            log.error("Error reading resource: {}", resource.getDescription(), e);
            throw new RuntimeException("Failed to read resource", e);
        }
    }
    
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1);
        }
        return "";
    }

}
