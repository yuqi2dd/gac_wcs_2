package com.worldline.wcs.web.outsource.agentcommissioninfo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AgentCommissionInfoController.class)
@AutoConfigureMockMvc(addFilters = false)
class AgentCommissionInfoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AgentCommissionInfoService agentCommissionInfoService;

    @Test
    void queryEndpointReturnsOk() throws Exception {
        AgentCommissionInfoDto row =
                new AgentCommissionInfoDto("S1", "A01", "外包公司A", 100.5, "202401", 200.0);
        when(agentCommissionInfoService.query(any()))
                .thenReturn(new AgentCommissionInfoQueryResponse(List.of(row), 1, 1, 10, 1, true, true));

        mockMvc.perform(post("/agent-commission-info/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AgentCommissionInfoQueryRequest(1, 10, null, "外包", "2024"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].agentId").value("A01"))
                .andExpect(jsonPath("$.data.items[0].agentName").value("外包公司A"));
    }
}
