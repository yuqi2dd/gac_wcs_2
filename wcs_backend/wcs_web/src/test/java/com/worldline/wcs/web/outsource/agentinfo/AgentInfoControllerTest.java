package com.worldline.wcs.web.outsource.agentinfo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoDto;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoOptionsResponse;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.AgentInfoQueryResponse;
import com.worldline.wcs.web.outsource.agentinfo.dto.AgentInfoDtos.PositionCheckResponse;
import com.worldline.wcs.web.security.JwtService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = AgentInfoController.class)
@AutoConfigureMockMvc(addFilters = false)
class AgentInfoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AgentInfoService agentInfoService;

    @MockBean
    private JwtService jwtService;

    @Test
    void queryEndpointReturnsOk() throws Exception {
        when(agentInfoService.query(any())).thenReturn(new AgentInfoQueryResponse(List.of(), 0, 1, 10));

        mockMvc.perform(post("/outsource/agent-info/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void detailEndpointReturnsOk() throws Exception {
        when(agentInfoService.detail("A123456789")).thenReturn(sampleDto());

        mockMvc.perform(get("/outsource/agent-info/detail/A123456789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.agentId").value("A123456789"));
    }

    @Test
    void optionsEndpointReturnsOk() throws Exception {
        when(agentInfoService.options(null))
                .thenReturn(new AgentInfoOptionsResponse(List.of(), List.of(), List.of(), List.of(), List.of(), null));

        mockMvc.perform(get("/outsource/agent-info/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void checkPositionEndpointReturnsOk() throws Exception {
        when(agentInfoService.checkPosition(eq("POS1"), eq(null)))
                .thenReturn(new PositionCheckResponse(true, null));

        mockMvc.perform(get("/outsource/agent-info/check-position").param("positionId", "POS1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.available").value(true));
    }

    @Test
    void createEndpointAcceptsPayload() throws Exception {
        mockMvc.perform(post("/outsource/agent-info/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "agentId":"A123456789",
                                  "agentName":"测试公司",
                                  "shortName":"简称",
                                  "isKey":"Y",
                                  "agentType":"ORA",
                                  "positionId":"POS1",
                                  "partnerShip":"合作中正常派案",
                                  "partnerStartDate":"2020-01-01",
                                  "partnerEndDate":"2099-12-31",
                                  "city":"上海"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void updateEndpointAcceptsPayload() throws Exception {
        mockMvc.perform(put("/outsource/agent-info/update/A123456789")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "agentName":"测试公司",
                                  "shortName":"简称",
                                  "isKey":"Y",
                                  "agentType":"ORA",
                                  "positionId":"POS1",
                                  "partnerShip":"合作中正常派案",
                                  "partnerStartDate":"2020-01-01",
                                  "partnerEndDate":"2099-12-31",
                                  "city":"上海"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void deleteEndpointReturnsOk() throws Exception {
        mockMvc.perform(delete("/outsource/agent-info/delete/A123456789"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    private AgentInfoDto sampleDto() {
        return new AgentInfoDto(
                "A123456789",
                "测试公司",
                "简称",
                "Y",
                "ORA",
                "POS1",
                "外包岗1",
                "合作中正常派案",
                "2020-01-01",
                "2099-12-31",
                null,
                null,
                "上海",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }
}
