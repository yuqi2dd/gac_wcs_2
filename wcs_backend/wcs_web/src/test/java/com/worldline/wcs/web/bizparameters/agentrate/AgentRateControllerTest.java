package com.worldline.wcs.web.bizparameters.agentrate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AgentRateController.class)
@AutoConfigureMockMvc(addFilters = false)
class AgentRateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AgentRateService agentRateService;

    @Test
    void queryEndpointReturnsOk() throws Exception {
        AgentRateDto row = new AgentRateDto(
                "A01",
                "外包公司A",
                new BigDecimal("1.11"),
                new BigDecimal("1.22"),
                new BigDecimal("1.33"),
                new BigDecimal("1.44"),
                new BigDecimal("1.55"),
                new BigDecimal("1.66"),
                new BigDecimal("1.77"),
                new BigDecimal("1.88"));
        when(agentRateService.query(1, 10))
                .thenReturn(new AgentRateQueryResponse(List.of(row), 1, 1, 10, 1, true, true));

        mockMvc.perform(get("/wcs/agentrate/query").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].agentId").value("A01"));
    }

    @Test
    void updateEndpointAcceptsPayload() throws Exception {
        AgentRateSaveRequest request = new AgentRateSaveRequest(
                "A01",
                new BigDecimal("1.11"),
                new BigDecimal("1.11"),
                new BigDecimal("1.11"),
                new BigDecimal("1.11"),
                new BigDecimal("1.11"),
                new BigDecimal("1.11"),
                new BigDecimal("1.11"),
                new BigDecimal("1.11"));

        mockMvc.perform(post("/wcs/agentrate/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
