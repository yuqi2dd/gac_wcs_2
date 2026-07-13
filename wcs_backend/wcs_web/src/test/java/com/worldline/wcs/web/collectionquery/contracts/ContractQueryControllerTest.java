package com.worldline.wcs.web.collectionquery.contracts;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldline.wcs.web.collectionquery.contracts.controller.ContractQueryController;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractDetailResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractDetailSummary;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryRequest;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryResponse;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.ContractQueryRow;
import com.worldline.wcs.web.collectionquery.contracts.dto.ContractQueryDtos.PaymentAccountRow;
import com.worldline.wcs.web.collectionquery.contracts.service.ContractQueryService;
import com.worldline.wcs.web.security.JwtService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContractQueryController.class)
@AutoConfigureMockMvc(addFilters = false)
class ContractQueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ContractQueryService contractQueryService;

    @MockBean
    private JwtService jwtService;

    @Test
    void queryReturnsPagedContracts() throws Exception {
        when(contractQueryService.query(any())).thenReturn(new ContractQueryResponse(
                List.of(new ContractQueryRow("1", "CN001", "张三", "正常", "Retail", "N", "Y", "N")),
                1,
                1,
                10));

        ContractQueryRequest request = new ContractQueryRequest();
        request.setPage(1);
        request.setSize(10);
        request.setContractNo("CN001");

        mockMvc.perform(post("/collection-query/contracts/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].contractId").value("1"))
                .andExpect(jsonPath("$.data.list[0].contractNo").value("CN001"));
    }

    @Test
    void detailReturnsSummaryAndAccounts() throws Exception {
        when(contractQueryService.detail(eq(1L))).thenReturn(new ContractDetailResponse(
                new ContractDetailSummary(
                        "1", "CN001", "正常", "Retail", "2024-01-01", "2026-01-01", "2024-01-01",
                        "100000", "24", "20", "5.2", "90000", "10000", "80000", "70000",
                        "1000", "200", "15", "1200", "5000", "2026-07-01", "10", "3", "上海", "上海"),
                List.of(new PaymentAccountRow("张三", "6222", "招商银行", "浦东支行"))));

        mockMvc.perform(get("/collection-query/contracts/detail/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.summary.contractNo").value("CN001"))
                .andExpect(jsonPath("$.data.paymentAccounts[0].repaymentPerson").value("张三"));
    }
}
