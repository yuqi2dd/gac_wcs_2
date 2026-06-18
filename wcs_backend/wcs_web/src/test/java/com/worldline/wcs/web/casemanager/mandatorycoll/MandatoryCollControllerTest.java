package com.worldline.wcs.web.casemanager.mandatorycoll;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.casemanager.mandatorycoll.controller.MandatoryCollController;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollBatchActionResult;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollBatchUpdateRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollCreateQueryRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollCreateRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollHistoryRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollManageQueryRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollManageRow;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollStageOption;
import com.worldline.wcs.web.casemanager.mandatorycoll.dto.MandatoryCollSubmitRequest;
import com.worldline.wcs.web.casemanager.mandatorycoll.service.MandatoryCollService;
import com.worldline.wcs.web.security.JwtService;
import com.worldline.wcs.web.system.base.dto.PageInfo;
import com.worldline.wcs.web.system.base.dto.SearchCommonVO;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MandatoryCollController.class)
@AutoConfigureMockMvc(addFilters = false)
class MandatoryCollControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MandatoryCollService mandatoryCollService;

    @MockBean
    private JwtService jwtService;

    @Test
    void stagesReturnsOptions() throws Exception {
        when(mandatoryCollService.stages()).thenReturn(List.of(new MandatoryCollStageOption("PC", "电催阶段")));

        mockMvc.perform(get("/wcs/case-manager/mandatory-coll/stages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].value").value("PC"));
    }

    @Test
    void createQueryReturnsPagedRows() throws Exception {
        when(mandatoryCollService.queryCreate(any())).thenReturn(PageInfo.of(
                1,
                10,
                1,
                List.of(new MandatoryCollCreateRow("1", "C001", "张三", "正常", "贷款产品", "T1", "PHONE_COLL", "USER", true))));

        SearchCommonVO<MandatoryCollCreateQueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new MandatoryCollCreateQueryRequest());

        mockMvc.perform(post("/wcs/case-manager/mandatory-coll/create/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].contractNo").value("C001"));
    }

    @Test
    void submitCreateReturnsBatchResult() throws Exception {
        when(mandatoryCollService.submitCreate(eq("u1"), eq("p1"), any(MandatoryCollSubmitRequest.class)))
                .thenReturn(new MandatoryCollBatchActionResult(2, 0, List.of()));

        mockMvc.perform(post("/wcs/case-manager/mandatory-coll/create/submit")
                        .header("X-User-Id", "u1")
                        .header("X-Position-Id", "p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MandatoryCollSubmitRequest(List.of("C001", "C002"), "PC"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.successCount").value(2));
    }

    @Test
    void manageQueryReturnsPagedRows() throws Exception {
        when(mandatoryCollService.queryManage(any())).thenReturn(PageInfo.of(
                1,
                10,
                1,
                List.of(new MandatoryCollManageRow("1", "C001", "张三", "正常", "贷款产品", "PC", null, null, "2026-06-18 10:00:00", "2026-06-18 10:00:00", "u1", "T1", "PHONE_COLL", "USER", true))));

        SearchCommonVO<MandatoryCollManageQueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new MandatoryCollManageQueryRequest());

        mockMvc.perform(post("/wcs/case-manager/mandatory-coll/manage/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list[0].stageTag").value("PC"));
    }

    @Test
    void updateStageReturnsBatchResult() throws Exception {
        when(mandatoryCollService.updateStage(eq("u1"), eq("p1"), any(MandatoryCollBatchUpdateRequest.class)))
                .thenReturn(new MandatoryCollBatchActionResult(1, 1, List.of("C002")));

        mockMvc.perform(post("/wcs/case-manager/mandatory-coll/manage/update-stage")
                        .header("X-User-Id", "u1")
                        .header("X-Position-Id", "p1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MandatoryCollBatchUpdateRequest(List.of("C001", "C002"), "CC"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.successCount").value(1))
                .andExpect(jsonPath("$.data.skippedCount").value(1));
    }

    @Test
    void historyReturnsOperationRows() throws Exception {
        when(mandatoryCollService.history("C001"))
                .thenReturn(List.of(new MandatoryCollHistoryRow("C001", "C", "新增", "PC", "电催阶段", "u1", "2026-06-18 10:00:00")));

        mockMvc.perform(get("/wcs/case-manager/mandatory-coll/manage/history/C001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].operationType").value("C"))
                .andExpect(jsonPath("$.data[0].operationTypeLabel").value("新增"));
    }
}
