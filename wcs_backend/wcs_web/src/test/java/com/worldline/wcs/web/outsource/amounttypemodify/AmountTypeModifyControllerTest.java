package com.worldline.wcs.web.outsource.amounttypemodify;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.InitResponse;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.ModifyRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.ModifyResult;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.OptionItem;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.QueryRequest;
import com.worldline.wcs.web.outsource.amounttypemodify.dto.AmountTypeModifyDtos.Row;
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

@WebMvcTest(AmountTypeModifyController.class)
@AutoConfigureMockMvc(addFilters = false)
class AmountTypeModifyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AmountTypeModifyService amountTypeModifyService;

    @MockBean
    private JwtService jwtService;

    @Test
    void initReturnsOptions() throws Exception {
        when(amountTypeModifyService.init()).thenReturn(new InitResponse(
                "u1",
                "p1",
                List.of(new OptionItem("A1", "公司A")),
                List.of(new OptionItem("T1", "队列1")),
                List.of(new OptionItem("R1", "区域1")),
                List.of(new OptionItem("A", "外包收全款")),
                List.of(new OptionItem("ASC", "升序"))));

        mockMvc.perform(get("/outsource/amount-type-modify/init"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.userId").value("u1"))
                .andExpect(jsonPath("$.data.placTypes[0].value").value("A"));
    }

    @Test
    void queryReturnsPagedRows() throws Exception {
        when(amountTypeModifyService.query(any())).thenReturn(PageInfo.of(
                1,
                10,
                1,
                List.of(new Row(
                        "TASK-1",
                        "CASE-1",
                        "浦东",
                        "上海",
                        "上海",
                        "张三",
                        "CN001",
                        12,
                        "800.00",
                        "公司A",
                        "1",
                        "2026-01-01",
                        "O",
                        "外包收逾期款",
                        "2026-02-01",
                        "800.00",
                        "M1"))));

        SearchCommonVO<QueryRequest> request = new SearchCommonVO<>();
        request.setPageIndex(1);
        request.setPageSize(10);
        request.setFilters(new QueryRequest(
                null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                "R1", null, "ASC"));

        mockMvc.perform(post("/outsource/amount-type-modify/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].caseId").value("CASE-1"));
    }

    @Test
    void modifyReturnsUpdatedCount() throws Exception {
        when(amountTypeModifyService.modify(any())).thenReturn(new ModifyResult(2));

        ModifyRequest request = new ModifyRequest(List.of("CASE-1", "CASE-2"), "PAGE", "A", null);

        mockMvc.perform(post("/outsource/amount-type-modify/modify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.updatedCount").value(2));
    }
}
