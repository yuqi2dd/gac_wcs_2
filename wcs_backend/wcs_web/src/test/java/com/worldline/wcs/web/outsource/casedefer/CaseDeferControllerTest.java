package com.worldline.wcs.web.outsource.casedefer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.outsource.casedefer.controller.CaseDeferController;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.ApplyRequest;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.ApplyResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.CaseDeferRow;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.CheckResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.OptionItem;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.OptionsResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.PreApplyResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.QueryRequest;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.QueryResponse;
import com.worldline.wcs.web.outsource.casedefer.dto.CaseDeferDtos.SelectionRequest;
import com.worldline.wcs.web.outsource.casedefer.service.CaseDeferService;
import com.worldline.wcs.web.security.JwtService;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CaseDeferController.class)
@AutoConfigureMockMvc(addFilters = false)
class CaseDeferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CaseDeferService caseDeferService;

    @MockBean
    private JwtService jwtService;

    @Test
    void optionsReturnsContextAndEnums() throws Exception {
        when(caseDeferService.options()).thenReturn(new OptionsResponse(
                "u1",
                "p1",
                List.of("R9"),
                Map.of("agentList", List.of(new OptionItem("A1", "外包A")))));

        mockMvc.perform(get("/outsource/case-defer/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value("u1"))
                .andExpect(jsonPath("$.data.positionId").value("p1"));
    }

    @Test
    void queryReturnsPagedRows() throws Exception {
        when(caseDeferService.query(any())).thenReturn(new QueryResponse(
                List.of(new CaseDeferRow(
                        "T1", "C1", "华东", "上海", "上海", "张三", "CN001",
                        "30", "1000", "外包A", "1", "2026-01-01", "2026-03-01",
                        "5000", "外包队列", false)),
                1,
                1,
                10));

        QueryRequest request = new QueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setRegionCde("R1");

        mockMvc.perform(post("/outsource/case-defer/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].caseId").value("C1"));
    }

    @Test
    void checkReturnsPassed() throws Exception {
        when(caseDeferService.check(any())).thenReturn(new CheckResponse(true, "Y"));

        SelectionRequest request = new SelectionRequest();
        request.setSelectMode("selected");
        request.setCaseIds(List.of("C1"));
        request.setProlongDate("2026-12-31");

        mockMvc.perform(post("/outsource/case-defer/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.passed").value(true));
    }

    @Test
    void preApplyReturnsApprovers() throws Exception {
        when(caseDeferService.preApply(any())).thenReturn(new PreApplyResponse(
                "2026-12-31",
                List.of("C1"),
                List.of(new OptionItem("checker1", "复核人甲"))));

        SelectionRequest request = new SelectionRequest();
        request.setCaseIds(List.of("C1"));
        request.setProlongDate("2026-12-31");

        mockMvc.perform(post("/outsource/case-defer/pre-apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvers[0].value").value("checker1"));
    }

    @Test
    void applyReturnsCount() throws Exception {
        when(caseDeferService.apply(any())).thenReturn(new ApplyResponse(2));

        ApplyRequest request = new ApplyRequest();
        request.setCaseIds(List.of("C1", "C2"));
        request.setProlongDate("2026-12-31");
        request.setApprover("checker1");

        mockMvc.perform(post("/outsource/case-defer/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.appliedCount").value(2));
    }
}
