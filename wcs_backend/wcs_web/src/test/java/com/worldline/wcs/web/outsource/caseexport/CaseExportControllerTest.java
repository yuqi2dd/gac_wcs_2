package com.worldline.wcs.web.outsource.caseexport;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportQueryResponse;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.CaseExportRow;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.InitResponse;
import com.worldline.wcs.web.outsource.caseexport.CaseExportDtos.OptionItem;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;

/**
 * 外包案件导出 Controller 冒烟测试。
 */
@WebMvcTest(CaseExportController.class)
@AutoConfigureMockMvc(addFilters = false)
class CaseExportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CaseExportService caseExportService;

    @Test
    void initEndpointReturnsOptions() throws Exception {
        when(caseExportService.init()).thenReturn(new InitResponse(
                List.of(new OptionItem("A01", "外包A")),
                List.of(new OptionItem("Q01", "队列1")),
                List.of(new OptionItem("1100", "华北")),
                "u1",
                "p1"));

        mockMvc.perform(get("/outsource/case-export/init"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.userId").value("u1"))
                .andExpect(jsonPath("$.data.regions[0].value").value("1100"));
    }

    @Test
    void queryEndpointReturnsPage() throws Exception {
        CaseExportRow row = new CaseExportRow(
                "T1", "C1", "华北", "北京", "北京", "张三", "HT001",
                "10", "1000", "外包A", "1", "2026-01-01", "2026-02-01", "2000", "外包队列");
        when(caseExportService.query(any())).thenReturn(new CaseExportQueryResponse(List.of(row), 1, 1, 10));

        mockMvc.perform(post("/outsource/case-export/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"regionCde\":\"1100\",\"page\":1,\"size\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].caseId").value("C1"));
    }

    @Test
    void exportEndpointReturnsExcel() throws Exception {
        when(caseExportService.export(any())).thenReturn(ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''case_export.xls")
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(new byte[] {1, 2, 3}));

        mockMvc.perform(post("/outsource/case-export/export")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"selectMode\":\"selected\",\"caseIds\":[\"C1\"]}"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.ms-excel"));

        verify(caseExportService).export(any());
    }
}
