package com.metadata.codebase.mcp;

import com.metadata.codebase.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CodeBaseTool {

    @Lazy
    @Autowired
    private RagService ragService;

    @Tool(name = "searchCroodsUasge", description="Help answer questions about the code usage of the Croods framework")
    public String searchCroodsUasge(@Param("query") String query){
        if (ragService != null) {
            return ragService.search(query);
        } else {
            log.warn("RagService not available for searchCroodsUasge tool");
            return "Service not available";
        }
    }

}
