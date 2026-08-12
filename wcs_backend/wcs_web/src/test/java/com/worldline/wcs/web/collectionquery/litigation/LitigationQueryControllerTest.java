package com.worldline.wcs.web.collectionquery.litigation;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.collectionquery.litigation.controller.LitigationQueryController;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryOptionsResponse;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryRequest;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryResponse;
import com.worldline.wcs.web.collectionquery.litigation.dto.LitigationQueryDtos.LitigationQueryRow;
import com.worldline.wcs.web.collectionquery.litigation.service.LitigationQueryService;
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
 * 诉讼案件查询 Controller 冒烟测试（standalone，避免拉起完整 WebMvc/Security 上下文）。
 */
@ExtendWith(MockitoExtension.class)
class LitigationQueryControllerTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private LitigationQueryService litigationQueryService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new LitigationQueryController(litigationQueryService)).build();
    }

    @Test
    void queryReturnsPagedLitigationCases() throws Exception {
        when(litigationQueryService.query(any())).thenReturn(new LitigationQueryResponse(
                List.of(new LitigationQueryRow(
                        "CASE-1", "CONTRACT-ID-1", "张三", "12", "800.00", "华东", "上海",
                        "CN001", "N", "N", "一审", "上海法院", "立案")),
                1,
                1,
                10));

        LitigationQueryRequest request = new LitigationQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setContractNo("CN001");

        mockMvc.perform(post("/collection-query/litigation-cases/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].caseId").value("CASE-1"))
                .andExpect(jsonPath("$.data.list[0].contractNo").value("CN001"))
                .andExpect(jsonPath("$.data.list[0].courtName").value("上海法院"));
    }

    @Test
    void optionsReturnsOptionGroups() throws Exception {
        when(litigationQueryService.options()).thenReturn(new LitigationQueryOptionsResponse(new LinkedHashMap<>()));

        mockMvc.perform(get("/collection-query/litigation-cases/options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
