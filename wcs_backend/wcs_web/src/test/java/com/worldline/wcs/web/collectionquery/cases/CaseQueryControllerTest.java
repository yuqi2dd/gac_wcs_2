package com.worldline.wcs.web.collectionquery.cases;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.collectionquery.cases.controller.CaseQueryController;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryRequest;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryResponse;
import com.worldline.wcs.web.collectionquery.cases.dto.CaseQueryDtos.CaseQueryRow;
import com.worldline.wcs.web.collectionquery.cases.service.CaseQueryService;
import com.worldline.wcs.web.security.JwtService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CaseQueryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CaseQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CaseQueryService caseQueryService;

    @MockBean
    private JwtService jwtService;

    @Test
    void queryReturnsPagedCases() throws Exception {
        when(caseQueryService.query(any())).thenReturn(new CaseQueryResponse(
                List.of(new CaseQueryRow(
                        "CASE-1", "CONTRACT-ID-1", "张三", "CN001", "N", "12", "800.00",
                        "上海", "PTP", "KEEP", "Active", "N", "N", "Y", "N", null)),
                1,
                1,
                10));

        CaseQueryRequest request = new CaseQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setContractNo("CN001");

        mockMvc.perform(post("/collection-query/cases/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].caseId").value("CASE-1"))
                .andExpect(jsonPath("$.data.list[0].contractNo").value("CN001"));
    }

    @Test
    void optionsReturnsOptionGroups() throws Exception {
        mockMvc.perform(get("/collection-query/cases/options"))
                .andExpect(status().isOk());
    }
}
