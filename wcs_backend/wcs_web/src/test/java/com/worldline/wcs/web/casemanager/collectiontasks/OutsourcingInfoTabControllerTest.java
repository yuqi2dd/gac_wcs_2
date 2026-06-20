package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo.OutsourcingInfoCurrentDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo.OutsourcingInfoHistoryRowDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo.OutsourcingInfoTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo.OutsourcingInfoTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo.OutsourcingInfoTabService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class OutsourcingInfoTabControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OutsourcingInfoTabService outsourcingInfoTabService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new OutsourcingInfoTabController(outsourcingInfoTabService)).build();
    }

    @Test
    void detailReturnsApiResponse() throws Exception {
        when(outsourcingInfoTabService.detail(eq("CASE-1"), eq("POS-1")))
                .thenReturn(new OutsourcingInfoTabDto(
                        new OutsourcingInfoCurrentDto("示例外包公司", "收全款", "1", "2026-01-01", "2026-01-31", "1200", "张三", "123456", "5", "李四"),
                        true,
                        List.of(new OutsourcingInfoHistoryRowDto("历史公司", "收逾期款", "2", "2025-12-01", "2025-12-31", "900", "3", "王五"))));

        mockMvc.perform(get("/case-manager/collection-tasks/tabs/outsourcing-info")
                        .header("X-Position-Id", "POS-1")
                        .param("caseId", "CASE-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.currentOutsourcing.currentOutsourcingCompany").value("示例外包公司"))
                .andExpect(jsonPath("$.data.historyVisible").value(true))
                .andExpect(jsonPath("$.data.historyRecords[0].company").value("历史公司"));
    }
}
