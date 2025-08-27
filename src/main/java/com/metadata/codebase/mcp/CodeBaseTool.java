package com.metadata.codebase.mcp;

import com.metadata.codebase.etl.EtlPipelineService;
import lombok.AllArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CodeBaseTool {

    private final EtlPipelineService etlPipelineService;

    @Tool(name = "searchCroodsCodeUasge", description="")
    public String searchCroodsCodeUasge(@Param("query") String query){
        return etlPipelineService.search(query);
    }

}
