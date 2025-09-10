package com.metadata.codebase.controller;

import com.metadata.codebase.service.RagService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/rag")
@Slf4j
@AllArgsConstructor
public class RagController {

    private final RagService ragService;

    @PostMapping("/upload")
    public void upload(@RequestParam("file") MultipartFile file) throws IOException {
        log.info("Uploading file: {}", file.getOriginalFilename());
        // 将MultipartFile转换为Resource
        Resource resource = file.getResource();
        ragService.save(resource);
    }

    @GetMapping("/retrieve")
    public List<Document> retrieve(String query) {
        log.info("start retrieve data");
        return ragService.retrieve(query);
    }

    @PostMapping("/categorySync")
    public void upload(@RequestBody List<String> list)  {
        log.info("wirte data: {}", list.toString());
        ragService.add(list);
    }

}
