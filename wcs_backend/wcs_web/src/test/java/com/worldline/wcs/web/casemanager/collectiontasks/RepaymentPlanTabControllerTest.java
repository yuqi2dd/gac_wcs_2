package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan.RepaymentPlanTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan.RepaymentPlanTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.repaymentplan.RepaymentPlanTabService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class RepaymentPlanTabControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RepaymentPlanTabService repaymentPlanTabService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new RepaymentPlanTabController(repaymentPlanTabService)).build();
    }

    @Test
    void detailReturnsApiResponse() throws Exception {
        when(repaymentPlanTabService.detail(eq("CASE-1"), eq("TASK-1"), eq("CAT-1"), eq("POS-1")))
                .thenReturn(new RepaymentPlanTabDto(List.of(
                        new RepaymentPlanTabDto.RepaymentPlanRow(
                                "1",
                                "2026-01-15",
                                "1000",
                                "120",
                                "30",
                                "5.5",
                                "1120",
                                "900",
                                "5000",
                                "2026-01-20",
                                "3"))));

        mockMvc.perform(get("/wcs/case-manager/collection-tasks/tabs/repayment-plan")
                        .header("X-Position-Id", "POS-1")
                        .param("caseId", "CASE-1")
                        .param("taskId", "TASK-1")
                        .param("taskCategoryId", "CAT-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.rows[0].rentalId").value("1"));
    }
}
