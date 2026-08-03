package com.worldline.wcs.web.outsource.autoassignrules;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaCreateRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OcaDto;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OptionItem;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OverlapCheckRequest;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.OverlapCheckResponse;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.RuleDto;
import com.worldline.wcs.web.outsource.autoassignrules.AutoAssignRulesDtos.RuleSaveRequest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AutoAssignRulesController.class)
@AutoConfigureMockMvc(addFilters = false)
class AutoAssignRulesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AutoAssignRulesService autoAssignRulesService;

    @Test
    void queryEndpointReturnsRules() throws Exception {
        when(autoAssignRulesService.query())
                .thenReturn(List.of(new RuleDto(
                        "1",
                        1,
                        30,
                        "C",
                        "外包收车",
                        "HAND_TYPE",
                        "手别",
                        "CURRENT_MONTH",
                        "当月存量",
                        null,
                        2,
                        "1")));

        mockMvc.perform(post("/outsource/auto-assign-rules/query"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].id").value("1"))
                .andExpect(jsonPath("$.data[0].placTypeLabel").value("外包收车"));
    }

    @Test
    void optionsEndpointReturnsOk() throws Exception {
        when(autoAssignRulesService.options())
                .thenReturn(new OptionsResponse(
                        List.of(new OptionItem("C", "外包收车")),
                        List.of(new OptionItem("HAND_TYPE", "手别")),
                        List.of(new OptionItem("CURRENT_MONTH", "当月存量"))));

        mockMvc.perform(get("/outsource/auto-assign-rules/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.placTypes[0].value").value("C"));
    }

    @Test
    void checkOverlapEndpointReturnsResult() throws Exception {
        when(autoAssignRulesService.checkOverdueOverlap(any(OverlapCheckRequest.class)))
                .thenReturn(new OverlapCheckResponse(true, "Y"));

        mockMvc.perform(post("/outsource/auto-assign-rules/check-overdue-overlap")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new OverlapCheckRequest(1, 10, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.passed").value(true));
    }

    @Test
    void createEndpointAcceptsPayload() throws Exception {
        RuleSaveRequest request = new RuleSaveRequest(1, 10, "C", "HAND_TYPE", "CURRENT_MONTH", null, 2);

        mockMvc.perform(post("/outsource/auto-assign-rules/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(autoAssignRulesService).create(any(RuleSaveRequest.class));
    }

    @Test
    void updateEndpointAcceptsPayload() throws Exception {
        RuleSaveRequest request = new RuleSaveRequest(1, 10, "C", "HAND_TYPE", "CURRENT_MONTH", null, 2);

        mockMvc.perform(put("/outsource/auto-assign-rules/update/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(autoAssignRulesService).update(eq("1"), any(RuleSaveRequest.class));
    }

    @Test
    void deleteEndpointCallsService() throws Exception {
        mockMvc.perform(delete("/outsource/auto-assign-rules/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        verify(autoAssignRulesService).delete("1");
    }

    @Test
    void queryOcaEndpointReturnsRows() throws Exception {
        when(autoAssignRulesService.queryOca("1"))
                .thenReturn(List.of(new OcaDto("1", "A1", "公司A", "P1", 10)));

        mockMvc.perform(get("/outsource/auto-assign-rules/1/oca/query"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].agentId").value("A1"));
    }

    @Test
    void createOcaEndpointAcceptsPayload() throws Exception {
        OcaCreateRequest request = new OcaCreateRequest("A1", "P1", 8);

        mockMvc.perform(post("/outsource/auto-assign-rules/1/oca/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(autoAssignRulesService).createOca(eq("1"), any(OcaCreateRequest.class));
    }

    @Test
    void deleteOcaEndpointUsesQueryParams() throws Exception {
        mockMvc.perform(delete("/outsource/auto-assign-rules/1/oca/delete")
                        .param("agentId", "A1")
                        .param("positionId", "P1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(autoAssignRulesService)
                .deleteOca(eq("1"), any(AutoAssignRulesDtos.OcaDeleteRequest.class));
    }
}
