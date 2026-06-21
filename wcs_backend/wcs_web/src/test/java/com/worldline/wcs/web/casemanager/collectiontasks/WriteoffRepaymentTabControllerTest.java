package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.base.exception.GlobalExceptionHandler;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.writeoffrepayment.WriteoffRepaymentTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.writeoffrepayment.WriteoffRepaymentTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.writeoffrepayment.WriteoffRepaymentTabService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class WriteoffRepaymentTabControllerTest {

    @Mock
    private WriteoffRepaymentTabService writeoffRepaymentTabService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new WriteoffRepaymentTabController(writeoffRepaymentTabService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void detailReturnsApiResponse() throws Exception {
        when(writeoffRepaymentTabService.detail("CASE-1", "TASK-1", "CAT-1", "POS-1"))
                .thenReturn(new WriteoffRepaymentTabDto(
                        new WriteoffRepaymentTabDto.BasicInfo(
                                "CN-001", null, null, null, null, null, null, null, null, null, null,
                                null, null, null, null, null, null, null, null, null, null, null,
                                null, null, null, null),
                        List.of(new WriteoffRepaymentTabDto.RepaymentRecord(
                                "ENTRY-1", "100.00", "80.00", "10.00", "10.00", "Alice",
                                "2024-01-01 10:00:00", "u01", "Has Entry", null, null, "N", false)),
                        new WriteoffRepaymentTabDto.RepaymentTotals("100.00", "80.00", "10.00", "10.00"),
                        List.of(new WriteoffRepaymentTabDto.InterestHistoryRow(
                                "500.00", "50.00", "10.00", "20.00", "2024-01-01 10:00"))));

        mockMvc.perform(get("/case-manager/collection-tasks/tabs/writeoff-repayment")
                        .header("X-Position-Id", "POS-1")
                        .param("caseId", "CASE-1")
                        .param("taskId", "TASK-1")
                        .param("taskCategoryId", "CAT-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.basicInfo.contractNo").value("CN-001"))
                .andExpect(jsonPath("$.data.repaymentRecords[0].entryId").value("ENTRY-1"))
                .andExpect(jsonPath("$.data.repaymentTotals.totalRepaymentAmt").value("100.00"))
                .andExpect(jsonPath("$.data.interestHistory[0].wcsDate").value("2024-01-01 10:00"));
    }
}
