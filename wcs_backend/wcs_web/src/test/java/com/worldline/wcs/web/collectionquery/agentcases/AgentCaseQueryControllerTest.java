package com.worldline.wcs.web.collectionquery.agentcases;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.collectionquery.agentcases.controller.AgentCaseQueryController;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryRequest;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryResponse;
import com.worldline.wcs.web.collectionquery.agentcases.dto.AgentCaseQueryDtos.AgentCaseQueryRow;
import com.worldline.wcs.web.collectionquery.agentcases.service.AgentCaseQueryService;
import java.util.LinkedHashMap;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * 外包查询 Controller 冒烟测试（standalone，避免拉起完整 WebMvc/Security 上下文）。
 */
@ExtendWith(MockitoExtension.class)
class AgentCaseQueryControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private AgentCaseQueryService agentCaseQueryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new AgentCaseQueryController(agentCaseQueryService)).build();
    }

    @Test
    void queryReturnsPagedAgentCases() throws Exception {
        when(agentCaseQueryService.query(any())).thenReturn(new AgentCaseQueryResponse(
                List.of(new AgentCaseQueryRow(
                        "T-1", "CASE-1", "CONTRACT-ID-1", "华东", "上海", "上海", "张三", "CN001",
                        "12", "800.00", "外包A", "1", "2026-01-01", "2026-02-01", "1000",
                        "N", "N", null, "队列1", "L", "N")),
                1,
                1,
                10));

        AgentCaseQueryRequest request = new AgentCaseQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setContractNo("CN001");

        mockMvc.perform(post("/collection-query/agent-cases/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].caseId").value("CASE-1"))
                .andExpect(jsonPath("$.data.list[0].contractNo").value("CN001"))
                .andExpect(jsonPath("$.data.list[0].agentName").value("外包A"));
    }

    @Test
    void optionsReturnsOptionGroups() throws Exception {
        when(agentCaseQueryService.options()).thenReturn(new AgentCaseQueryOptionsResponse(new LinkedHashMap<>()));

        mockMvc.perform(get("/collection-query/agent-cases/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
