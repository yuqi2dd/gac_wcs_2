package com.worldline.wcs.web.casemanager.collectiontasks;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseinfo.CaseInfoTabController;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseinfo.CaseInfoTabDto;
import com.worldline.wcs.web.casemanager.collectiontasks.tabs.caseinfo.CaseInfoTabService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CaseInfoTabControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CaseInfoTabService caseInfoTabService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CaseInfoTabController(caseInfoTabService)).build();
    }

    @Test
    void detailReturnsApiResponse() throws Exception {
        when(caseInfoTabService.detail(eq("CASE-1"), eq("TASK-1"), eq("CAT-1"), eq("POS-1")))
                .thenReturn(emptyDto());

        mockMvc.perform(get("/wcs/case-manager/collection-tasks/tabs/case-info")
                        .header("X-Position-Id", "POS-1")
                        .param("caseId", "CASE-1")
                        .param("taskId", "TASK-1")
                        .param("taskCategoryId", "CAT-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.header.caseId").value("CASE-1"));
    }

    private CaseInfoTabDto emptyDto() {
        return new CaseInfoTabDto(
                new CaseInfoTabDto.HeaderInfo("CASE-1", null, "CN001", null, null, null, null, null, null, null, "N"),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of());
    }
}
