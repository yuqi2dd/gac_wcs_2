package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo.ViewLitigationInfoTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo.ViewLitigationInfoTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.viewlitigationinfo.ViewLitigationInfoTabService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ViewLitigationInfoTabControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ViewLitigationInfoTabService viewLitigationInfoTabService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ViewLitigationInfoTabController(viewLitigationInfoTabService)).build();
    }

    @Test
    void detailReturnsApiResponse() throws Exception {
        when(viewLitigationInfoTabService.detail(eq("CASE-1")))
                .thenReturn(new ViewLitigationInfoTabDto(
                        new ViewLitigationInfoTabDto.BasicInfo("张三", "CN-1", "LS-1", "ID-1", null, "等候开庭", "1001", null, null, null, "上海", "浦东", "沪A12345", "2026-01-01", "诉讼流程", "商品房", "是", "否", "是", "否", "是"),
                        new ViewLitigationInfoTabDto.ClaimInfo(null, null, null, null, null, null),
                        new ViewLitigationInfoTabDto.FirstTrialInfo(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null),
                        new ViewLitigationInfoTabDto.SecondTrialInfo(null, null, null, null, null, null, null, null, null, null, null),
                        new ViewLitigationInfoTabDto.RetrialInfo(null, null, null, null, null, null, null, null, null, null, null, null, null),
                        new ViewLitigationInfoTabDto.AwardInfo(null, null, null, null, null, null, null, null),
                        new ViewLitigationInfoTabDto.PropertyPreservationInfo(null, null, null, null, null, null, null),
                        new ViewLitigationInfoTabDto.ExecutionInfo(null, null, null, null, null, null, null, null),
                        new ViewLitigationInfoTabDto.PaymentInfo(null, null, null),
                        new ViewLitigationInfoTabDto.OperatorInfo(null, null, null, null, null, null, null),
                        List.of(new ViewLitigationInfoTabDto.FeeRow("仲裁费", "1200", "2026-01-01", "李四", "已报销", "USER1")),
                        List.of(),
                        List.of()));

        mockMvc.perform(get("/case-manager/collection-tasks/tabs/view-litigation-info")
                        .param("caseId", "CASE-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.basicInfo.customerName").value("张三"))
                .andExpect(jsonPath("$.data.fees[0].feeType").value("仲裁费"));
    }
}
