package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment.DdPaymentExportResult;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment.DdPaymentTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment.DdPaymentTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.ddpayment.DdPaymentTabService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class DdPaymentTabControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DdPaymentTabService ddPaymentTabService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DdPaymentTabController(ddPaymentTabService)).build();
    }

    @Test
    void detailReturnsApiResponse() throws Exception {
        when(ddPaymentTabService.detail(eq("CASE-1"), eq("success"), eq("TASK-1"), eq("CAT-1"), eq("POS-1")))
                .thenReturn(new DdPaymentTabDto(
                        "success",
                        true,
                        List.of(new DdPaymentTabDto.DdPaymentRow(
                                "2026-01-15",
                                "1000",
                                "张三",
                                "BK01",
                                "622200012345",
                                "DirectDeposit",
                                "",
                                "C"))));

        mockMvc.perform(get("/wcs/case-manager/collection-tasks/tabs/dd-payment")
                        .header("X-Position-Id", "POS-1")
                        .param("caseId", "CASE-1")
                        .param("deductionResult", "success")
                        .param("taskId", "TASK-1")
                        .param("taskCategoryId", "CAT-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.rows[0].payerName").value("张三"));
    }

    @Test
    void exportReturnsExcelAttachment() throws Exception {
        when(ddPaymentTabService.export(eq("CASE-1"), eq("success"), eq("TASK-1"), eq("CAT-1"), eq("POS-1")))
                .thenReturn(new DdPaymentExportResult("CONT-1.xls", "ok".getBytes(StandardCharsets.UTF_8)));

        mockMvc.perform(get("/wcs/case-manager/collection-tasks/tabs/dd-payment/export")
                        .header("X-Position-Id", "POS-1")
                        .param("caseId", "CASE-1")
                        .param("deductionResult", "success")
                        .param("taskId", "TASK-1")
                        .param("taskCategoryId", "CAT-1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "application/vnd.ms-excel"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("CONT-1.xls")));
    }
}
